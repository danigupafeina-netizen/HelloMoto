package com.hellomoto.missatges

import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended
import org.eclipse.paho.client.mqttv3.MqttClient
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttMessage
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

/** Connexió amb el comandament (mateixos servidors que l'app de trucades). */
object Mqtt {
    private val URLS = listOf(
        "tcp://broker.emqx.io:1883",
        "tcp://broker.hivemq.com:1883",
        "tcp://test.mosquitto.org:1883"
    )
    private val NAMES = listOf("emqx", "hivemq", "mosquitto")

    val ME: String = randomId()

    @Volatile private var clients: List<MqttClient> = emptyList()
    @Volatile private var exec: ScheduledExecutorService? = null
    @Volatile private var gen = 0
    @Volatile private var currentKey: String? = null
    @Volatile var base = ""
        private set
    @Volatile var grup = 1

    private val seen = LinkedHashSet<String>()

    @Volatile var onCommand: ((JSONObject) -> Unit)? = null

    fun randomId(): String = UUID.randomUUID().toString().replace("-", "").take(8)

    @Synchronized
    fun ensure(code: String, g: Int) {
        grup = g
        val key = "$code/$g"
        if (key != currentKey || clients.isEmpty()) start(code, key)
    }

    @Synchronized
    private fun start(code: String, key: String) {
        stop()
        currentKey = key
        base = "hmob/" + code.lowercase().replace(Regex("[^a-z0-9]"), "")
        val myGen = gen
        val ex = Executors.newScheduledThreadPool(4)
        exec = ex
        val topic = "$base/cmd"
        clients = URLS.map { url ->
            val c = MqttClient(url, "hmM_" + randomId(), MemoryPersistence())
            c.setCallback(object : MqttCallbackExtended {
                override fun connectComplete(reconnect: Boolean, serverURI: String?) {
                    try { c.subscribe(topic, 0) } catch (_: Exception) {}
                }
                override fun connectionLost(cause: Throwable?) {}
                override fun messageArrived(t: String?, message: MqttMessage?) {
                    val payload = message?.payload ?: return
                    handle(payload)
                }
                override fun deliveryComplete(token: IMqttDeliveryToken?) {}
            })
            c
        }
        clients.forEach { c -> ex.execute { connectLoop(c, topic, myGen) } }
        ex.scheduleAtFixedRate(Runnable { hb() }, 1, 3, TimeUnit.SECONDS)
    }

    private fun connectLoop(c: MqttClient, topic: String, myGen: Int) {
        val opts = MqttConnectOptions().apply {
            isAutomaticReconnect = true
            isCleanSession = true
            keepAliveInterval = 20
            connectionTimeout = 10
            maxReconnectDelay = 10000
        }
        while (myGen == gen && !c.isConnected) {
            try {
                c.connect(opts)
                try { c.subscribe(topic, 0) } catch (_: Exception) {}
                return
            } catch (_: Exception) {
                try { Thread.sleep(5000) } catch (_: InterruptedException) { return }
            }
        }
    }

    @Synchronized
    fun stop() {
        gen++
        exec?.shutdownNow()
        exec = null
        currentKey = null
        val old = clients
        clients = emptyList()
        Thread {
            old.forEach { c ->
                try { if (c.isConnected) c.disconnectForcibly(300, 300) } catch (_: Exception) {}
                try { c.close() } catch (_: Exception) {}
            }
        }.start()
    }

    private fun handle(payload: ByteArray) {
        val d = try { JSONObject(String(payload)) } catch (_: Exception) { return }
        val m = d.optString("m", "")
        if (m.isNotEmpty()) {
            synchronized(seen) {
                if (!seen.add(m)) return
                if (seen.size > 200) { val it = seen.iterator(); it.next(); it.remove() }
            }
        }
        val g = d.optInt("g", 0)
        if (g != 0 && g != grup) return
        onCommand?.invoke(d)
    }

    private fun publish(topic: String, o: JSONObject) {
        val ex = exec ?: return
        val list = clients
        val bytes = o.toString().toByteArray()
        try {
            ex.execute {
                list.forEach { c ->
                    try { if (c.isConnected) c.publish(topic, bytes, 0, false) } catch (_: Exception) {}
                }
            }
        } catch (_: Exception) {}
    }

    private fun hb() {
        publish("$base/hb", JSONObject().put("id", ME).put("g", grup).put("s", "ready").put("estat", Store.estat))
    }

    fun evt(e: String, extra: String = "") {
        if (base.isEmpty()) return
        publish("$base/evt", JSONObject().put("id", ME).put("g", grup).put("e", e).put("x", extra))
    }

    fun statusText(): String {
        val list = clients
        if (list.isEmpty()) return "sense connexió"
        return "sala " + base.removePrefix("hmob/") + " · " +
            list.mapIndexed { i, c -> NAMES[i] + if (c.isConnected) " ✓" else " ✗" }.joinToString(" · ")
    }

    fun anyConnected(): Boolean = clients.any { it.isConnected }
}

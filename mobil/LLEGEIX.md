# Mòbil de l'Àlex: com canviar el contingut

Tot el que arriba a les tablets és al fitxer `guio.json` d'aquesta carpeta. Quan el canvieu a GitHub, l'app es torna a generar sola i podeu descarregar-la de nou.

## Fases
Hi ha tres fases (IC1, IC2, IC3). Cada element té `grups` (a quines tablets arriba). Si no en té, arriba a totes.

## Tipus d'element
- `xat`: missatge. `xat` és el nom del xat, `de` qui l'envia (`jo` = l'Àlex). Pot tenir `text`, `foto`, `video` o `veu`.
- `post`: publicació a la Xarxa. `autor`, `imatge` o `video`, `text`, `likes`, `magrada` (true si l'Àlex hi ha posat m'agrada), `meu` (true si és seva), `vistes`, `comentaris`.
- `story`: història. `autor` i `imatge` o `video`.
- `clip`: vídeo curt. `autor`, `video`, `text`, `likes`, `comentaris`.
- `video`: vídeo que s'obre sol a pantalla completa (com el de la IC2). `titol` i `video`.
- `popup`: avís a pantalla completa. `app`, `icona`, `titol`, `text`, `imatge`.

`espera` són els segons abans que arribi l'element (per defecte, 3 dins d'un mateix xat i 5 en els altres casos).

## Fotos i vídeos
Pugeu-los a aquesta carpeta i poseu-ne el nom exacte al guió. Per canviar un vídeo provisional (per exemple `video_ic2.mp4`), pugeu el vostre amb el mateix nom. Millor en MP4 i de menys de 50 MB.

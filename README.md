# **Lentunes** 
## Pourquoi ce projet ?

Pour faire court, je suis allé en Allemagne, mais pas de connexion Internet. Donc pas de Spotify. Et évidemment, je n'avais pas de lecteur MP3 sur moi. Première urgence : installer un lecteur de musique.
Sauf que je n'avais aucune musique MP3 sur mon téléphone. Rebelote : direction Termux, installation de yt-dlp en ligne de commande et téléchargement de quelques musiques.
J'avais donc enfin de quoi écouter ma musique, même si l'application installée ne me convenait pas vraiment.

Je retourne en France et là, les publicités de Spotify sur mobile commencent sérieusement à me rendre fou (j'étais aussi particulièrement fatigué, ça n'a probablement pas aidé).
En soi, le problème était simple et aurait pu être résolu par n'importe qui en changeant simplement d'application.
Sauf que, visiblement, je suis suffisamment stupide pour préférer perdre un temps considérable à développer ma propre application de musique plutôt que d'en installer une autre.
Et c'est comme ça qu'est né **Lentune**.

Je n'ai absolument aucune idée de la direction que prendra ce projet, ni jusqu'où je vais le pousser, mais bon... maintenant qu'il existe, autant voir où ça me mène.



Tâches que je voudrais réalisé :
- [x] optimiser la bibliothèque quand il y a beaucoup de musique et donc de cover a afficher
- [x] rajouter de quoi rechercher des musique dans la bibliothèque
- [x] rajouter des musique sans devoir passer par le code et devoir ecrire dedans (déjà fait une experimentation avec ytdlp mais la version android refuse d'installer des musique youtube etc donc a voir peut etre en passant par le stockage du téléphone)
- [ ] faire une version desktop (dernier point a faire et du coup ça ne seras surement pas sur ce repo)
- [x] ajouter une option pour avoir de l'aléatoire dans les musique

il y a 2 apk disponible un apk simple il y a rien d'autre que l'application dedans et un apk "perso" c'est le meme que le simple a la differance que mes musique sont dedans
ps : toujours considérer que la version perso est la version stable 

pour lancer l'application :
* si vous prenez l'apk il suffit de l'installer puis de cliquer sur l'icone 
* si vous prenez le code bas c'est que vous êtes dev donc vous savez compiler un projet sur android studio sinon prenez l'apk

si jamais l'app ressemble a ça :

<img width="371" height="860" alt="image" src="https://github.com/user-attachments/assets/e8247e47-3994-4eb8-b60b-c41cf38a194d" />
<img width="371" height="860" alt="image" src="https://github.com/user-attachments/assets/2b53812e-72d5-41f1-9bf8-c1e4c99fbe42" />

pour comparaison avec la premierer version utilisable

<img width="384" height="865" alt="image" src="https://github.com/user-attachments/assets/205727bf-bbe0-482b-92e5-a0d29645e4ca" />

Merci claude pour l’esthétisme avant c'étais ça : 

<img width="386" height="860" alt="image" src="https://github.com/user-attachments/assets/30b74f74-090e-4694-8043-342234b755a7" />

A titre informatif ce projet **n'est pas vibe codé** mais claude m'a fait l'esthetisme parce que j'ai une âme donc je n'aime pas faire cela et il le feras bien mieux que moi de toute façon. il m'a aussi aider a debug mais c'est tout

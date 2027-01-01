# Al-Quran Home — v0.2.0

## Inclus dans cette livraison
- Catalogue local des 114 sourates (nom arabe, translittération de repérage, nombre de versets).
- Sélecteur Hafs / Warsh.
- Chargement réseau du catalogue des récitateurs via l'API MP3Quran v3.
- Sélection d'un réciteur.
- Lecture/pause d'un fichier MP3 de sourate via AndroidX Media3 ExoPlayer.
- Interface émeraude et dorée.

## Important : état réel
Cette version constitue un prototype fonctionnel de lecture en ligne sous réserve de la disponibilité et de la structure actuelle de l'API MP3Quran. Le flux MP3 est construit avec l'identifiant de sourate sur trois chiffres ; certains serveurs/reciters peuvent employer un format différent. Le code devra être adapté à la réponse réelle du serveur si nécessaire.

Ne sont PAS encore inclus :
- téléchargement hors ligne persistant (Media3 DownloadService / cache),
- lecture Cast effective (Media3 CastPlayer, CastOptionsProvider, receiver ID et configuration Google Cast),
- service de lecture en arrière-plan avec notification MediaSession,
- tests instrumentés et APK signé.

## Build
Ouvrir le dossier dans Android Studio, synchroniser Gradle et lancer sur un appareil Android avec accès Internet.

## API
Endpoint employé : `https://mp3quran.net/api/v3/reciters?language=ar&rewaya=hafs` (et `warsh`).
Vérifier le schéma API et les conditions d'utilisation des flux avant publication.

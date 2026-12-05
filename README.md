# 2027 OS

Application Android personnelle de gestion de vie — **Version 1 : Core System**.
Kotlin + Jetpack Compose + base SQLite locale (Room). Hors ligne, un seul utilisateur, aucune connexion requise.

## Contenu de la version 1
Configuration initiale · code PIN (haché PBKDF2) + biométrie + verrouillage automatique · profil · tableau de bord personnalisable ·
tâches · agenda (événements sans date possibles, ex. la rentrée à 42) · objectifs · journal · notes · projets · finances de base (MGA par défaut, export CSV) ·
documents (import local, expiration) · recherche globale · bilan statistique (données réelles uniquement) · sauvegarde/restauration vérifiée (.zip) · thèmes clair/sombre.

Les modules des versions 2 à 5 (habitudes, santé, 42 Network, carrière, rapports, rappels…) ne sont volontairement pas inclus : le cahier des charges demande de ne pas livrer de fonctions factices.

## Obtenir l'APK (GitHub Actions)
1. Créez un dépôt GitHub (privé conseillé) et envoyez-y **tout le contenu de ce dossier** (y compris `.github/workflows/build-apk.yml`).
2. Onglet **Actions** → workflow **Build APK** (il se lance à chaque push, ou via *Run workflow*).
3. Une fois terminé (vert), ouvrez l'exécution → section **Artifacts** → téléchargez `2027-OS-debug-apk`.
4. Décompressez, copiez `app-debug.apk` sur le téléphone, ouvrez-le et autorisez l'installation depuis cette source.

## Sauvegarde
Réglages → Profil → *Sauvegarde et restauration*. Le fichier .zip contient la base et les documents ; la somme de contrôle SHA-256 est vérifiée à la restauration.
Le PIN et les réglages d'affichage ne sont pas inclus dans la sauvegarde.

## Limites connues de la v1
- La base n'est pas chiffrée au repos (le PIN protège l'accès via l'application ; le stockage privé Android protège le reste).
- Sauvegardes automatiques et rappels locaux : prévus dans les versions suivantes.

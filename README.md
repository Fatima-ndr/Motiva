# Motiva - Application Android d'Apprentissage de Langues

## 🚀 Comment exécuter le projet

Ce projet est une application Android native écrite en Java. Pour l'exécuter, vous avez besoin d'Android Studio.

### Prérequis
- **Android Studio** (Dernière version recommandée)
- **JDK 11** ou supérieur (généralement inclus avec Android Studio)

### Étapes pour lancer l'application

1. **Ouvrir le projet**
   - Lancez **Android Studio**.
   - Cliquez sur **"Open"** (ou "Open an existing Android Studio project").
   - Naviguez vers le dossier où se trouve ce projet : `C:\Users\Bureau\Desktop\Motiva`.
   - Sélectionnez le dossier `Motiva` et cliquez sur **OK**.

2. **Synchronisation Gradle**
   - Android Studio va détecter les fichiers `build.gradle` et commencer la configuration.
   - Attendez que la barre de progression en bas à droite indique que la synchronisation est terminée.
   - *Note : Si Android Studio vous demande de mettre à jour le plugin Gradle, vous pouvez accepter.*

3. **Configuration de l'appareil (Émulateur ou Physique)**
   - **Émulateur** : Allez dans le "Device Manager", créez un nouvel appareil virtuel (ex: Pixel 6, API 33).
   - **Physique** : Activez le "Débogage USB" sur votre téléphone Android et connectez-le à votre PC.

4. **Lancer l'application**
   - Cliquez sur le bouton **"Run"** (le triangle vert ▶️) dans la barre d'outils en haut.
   - L'application va se compiler et s'installer sur l'appareil choisi.

## 📱 Navigation dans l'application

1. **Splash Screen** : L'application démarre avec le logo.
2. **Authentification** : Créez un compte ou connectez-vous.
3. **Onboarding** : Suivez les 5 étapes pour personnaliser votre profil (Langues, Objectifs, Temps, Compétences, Niveau).
4. **Évaluation** : Cochez les mots que vous connaissez dans la liste.
5. **Résultat** : Découvrez votre niveau calculé (A1-C2).
6. **Dashboard** : Accédez à votre tableau de bord personnalisé.

## 🛠️ Structure du code

- `app/src/main/java/com/example/motivapp/` : Code source Java.
  - `Activities/` : Écrans de l'application.
  - `Helpers/` : Gestion de la base de données et outils.
  - `Models/` : Objets de données (User, Word, etc.).
- `app/src/main/res/layout/` : Fichiers XML pour l'interface utilisateur.

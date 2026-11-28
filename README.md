# Mélisse - Suivi quotidien SMOP / SOPK (Android)

Application Android native (Kotlin / Jetpack Compose / Material 3) conçue pour le suivi quotidien du **SMOP / SOPK** (syndrome des ovaires polykystiques), avec stockage 100 % local sur le téléphone et aucune collecte de données.

## Télécharger et installer l'APK (v1.0.0)

1. Rendez-vous dans la section **Releases** du dépôt : `https://github.com/thibaut-a11y/melisse-smop/releases`
2. Téléchargez le fichier `melisse-smop-v1.0.0-android.apk` depuis votre téléphone Android (Android 8.0 / API 26 minimum).
3. Ouvrez le fichier téléchargé et autorisez l'installation depuis cette source si Android le demande.

## Fonctionnalités de la V1

1. **Suivi du cycle menstruel (`Cycle`)**
   - Enregistrement des dates de début et de fin des règles, intensité du flux et notes.
   - Calcul automatique de la durée des cycles, moyenne, min/max, variabilité et détection des cycles **trop courts (< 21 jours)** ou **trop longs (> 35 jours)**, sans imposer de prédiction rigide sur 28 jours.
   - Graphique comparatif visuel par rapport à la plage 21-35 jours et calendrier mensuel interactif.
   - Export texte récapitulatif pour préparer un rendez-vous médical.

2. **Tableau bien-être & suivi des symptômes (`Journal`)**
   - Check-in quotidien rapide (notes de 1 à 5) : **stress, humeur, énergie, sommeil**.
   - Sélection multi-niveaux (Léger 1, Modéré 2, Fort 3) parmi 17 symptômes courants liés au SMOP (fatigue, fringales, ballonnements, douleurs, acné, chute de cheveux, etc.) + ajout de symptômes personnalisés.
   - Vue **Tableau** sur 7, 14 ou 30 jours avec moyennes, matrice quotidienne et symptômes les plus fréquents.

3. **Scanner code-barres façon Yuka (`Scanner`)**
   - Lecture en direct par caméra (CameraX + ML Kit intégré hors-ligne pour EAN-13, EAN-8, UPC, Code-128, QR) ou saisie manuelle.
   - Interrogation de l'API **Open Food Facts** (`fr.openfoodfacts.org`) avec calcul local d'un **score SMOP sur 100** tenant compte des sucres, fibres, protéines, graisses saturées, Nutri-Score, degré de transformation **NOVA (1-4)**, additifs et sucres/farines raffinées cachés dans la liste d'ingrédients.
   - Historique local des produits scannés et conseils concrets pour équilibrer le repas.

4. **Bibliothèque d'aliments repères (`Aliments`)**
   - Catalogue embarqué de **100 aliments courants en français** (valeurs inspirées de la table Ciqual / ANSES et index/charge glycémique de référence), notés pour le SMOP avec explications, conseils d'association et alternatives mieux notées.
   - Recherche instantanée insensible aux accents et passerelle vers la recherche en ligne **Open Food Facts** pour les produits du commerce.

5. **Suggestions de plats adaptés (`Plats`)**
   - **24 recettes françaises à index glycémique bas** (petit-déjeuner, déjeuner, collation, dîner) avec ingrédients, étapes, temps de préparation, macros estimées, intérêt SMOP et conseil sur l'ordre des aliments dans l'assiette.
   - Suggestion du moment adaptée à l'heure et aux symptômes saisis dans le journal du jour, plus gestion des favoris.

## Confidentialité et stockage

- Toutes vos données personnelles (cycles, notes, bien-être, symptômes, favoris, historique de scans) sont stockées **uniquement en local sur votre téléphone** dans une base SQLite (`melisse_smop.db`).
- Aucun compte, aucune télémétrie, aucune publicité.
- Une connexion Internet est utilisée uniquement lorsque vous scannez un code-barres ou lancez une recherche produit sur Open Food Facts.

## Compiler depuis les sources

Prérequis : JDK 17 et Android SDK (API 36).

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

L'APK généré se trouve dans `app/build/outputs/apk/debug/app-debug.apk`.

## Feuille de route (V2 envisagée)

- Analyse de photos de plats entiers via un modèle Vision local auto-hébergé (Ollama sur PC personnel via Tailscale) pour estimer la composition de l'assiette sans dépendre d'API payantes.

## Avertissement médical

Mélisse est un outil personnel d'observation et d'information nutritionnelle. Elle ne constitue ni un dispositif médical, ni un outil de diagnostic, ni une méthode contraceptive, et ne remplace pas l'avis d'un médecin, gynécologue ou diététicien-nutritionniste.

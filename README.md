# Mélisse — Suivi du cycle et nutrition SOPK / SMOP

Application Android native (Kotlin, Jetpack Compose, Material 3) conçue pour l'observation du cycle irrégulier, le journal bien-être quotidien, le scan de produits alimentaires et la découverte d'aliments et de plats adaptés au syndrome des ovaires micropolykystiques (SOPK / SMOP).

Dernière version : **v1.2.0** — [Télécharger l'APK Android (v1.2.0)](https://github.com/thibaut-a11y/melisse-smop/releases/latest/download/melisse-smop-v1.2.0-android.apk)

## Fonctionnalités principales

1. **Suivi du cycle**
   - Héro atmosphérique avec ruban de la semaine courante, cadran circulaire du cycle en cours et bouton d'action « Enregistrer mes règles ».
   - Cartes pastel de synthèse (moyenne, min/max, écart d'amplitude) et comparatif animé des cycles passés (court, normal, long).
   - Calendrier mensuel interactif et partage direct du récapitulatif au format texte.

2. **Journal bien-être et symptômes visuels**
   - Saisie du ressenti (`Stress`, `Humeur`, `Énergie`, `Sommeil` de 1 à 5) sur une gamme apaisée à 5 nuances sans rouge (vert clair, vert pâle, jaune, orange clair, orange foncé) avec animation à la sélection.
   - Grille visuelle 3 colonnes des symptômes classés par catégorie (`Cycle`, `Digestion`, `Peau & moral`) avec icônes vectorielles et récapitulatif des symptômes actifs du jour.
   - Tableau de synthèse sur 7, 14 ou 30 jours avec courbe multipiste tactile (`Canvas`) et inspection jour par jour.

3. **Scanner code-barres (Open Food Facts)**
   - Activation manuelle de la caméra (`Lancer le scanner`, CameraX + ML Kit Barcode) sans ouverture automatique au chargement de l'onglet.
   - Saisie manuelle du code-barres EAN et historique local illustré.
   - Analyse nutritionnelle orientée SMOP : score 0-100, Nutri-Score, groupe NOVA, sucres ajoutés, additifs et alternatives favorables.

4. **Bibliothèque d'aliments (280 fiches)**
   - Recherche rapide, panneau de filtres dépliable et pilules illustrées pour les 11 catégories.
   - Cartes illustrées avec barre d'index glycémique (`≤ 55` / `≥ 70`), charge glycémique et fiche nutritionnelle détaillée.

5. **Idées de plats (60 recettes intégrées + Mes plats)**
   - Suggestion du moment et cartes nuancées par moment de repas avec illustrations culinaires vectorielles dédiées.
   - Création, édition et suppression de recettes personnelles (`Mes plats`) enregistrées localement en SQLite.

6. **Paramètres et personnalisation (8 palettes)**
   - Galerie 2 colonnes de **8 palettes** (`Rose Poudré`, `Botanique`, `Corail et Sauge`, `Brume Lavande`, `Océan Minéral`, `Pêche et Miel`, `Cerise et Lin`, `Forêt Nordique`) et mode d'affichage (`Système`, `Clair`, `Sombre`).
   - Réglage des seuils de cycle court et long (21 à 35 jours par défaut), stockage 100 % local sans compte ni télémétrie et cadre d'usage médical.

## Architecture technique

- Langage : Kotlin (`2.3.20`) avec Jetpack Compose (`Compose BOM 2026.03.01`) et Material 3.
- Persistance locale : SQLite (`SQLiteOpenHelper`, schéma v2 avec cycles, journal, scans, favoris et recettes personnelles) et `SharedPreferences` pour les réglages visuels et seuils de cycle.
- Caméra et réseau : CameraX (`1.4.2`), Google ML Kit Barcode Scanning (`17.3.0`), clients REST Open Food Facts v2.
- Catalogue embarqué : `app/src/main/assets/foods_smop_fr.json` (280 aliments) et `app/src/main/assets/recipes_smop_fr.json` (60 recettes).

## Compilation et tests locaux

Prérequis : JDK 17 et Android SDK (compileSdk / targetSdk 36, minSdk 26).

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
```

L'APK debug généré se trouve dans `app/build/outputs/apk/debug/app-debug.apk`.

# Mélisse — Suivi du cycle et nutrition SOPK / SMOP

Application Android native (Kotlin, Jetpack Compose, Material 3) conçue pour l'observation du cycle irrégulier, le journal bien-être quotidien, le scan de produits alimentaires et la découverte d'aliments et de plats adaptés au syndrome des ovaires micropolykystiques (SOPK / SMOP).

Dernière version : **v1.1.0** — [Télécharger l'APK Android (v1.1.0)](https://github.com/thibaut-a11y/melisse-smop/releases/latest/download/melisse-smop-v1.1.0-android.apk)

## Fonctionnalités principales

1. **Suivi du cycle**
   - Cadran circulaire du cycle en cours (jour actuel, règles enregistrées, plage de référence personnalisable).
   - Enregistrement et modification des dates de règles sur le calendrier mensuel.
   - Comparatif visuel des durées de cycles passés (court, normal, long) et calcul de moyenne, min/max et écart d'amplitude.
   - Partage direct du bilan au format texte vers le médecin ou la sage-femme.

2. **Journal quotidien et tableau interactif**
   - Ruban hebdomadaire interactif pour naviguer entre les journées et repérer les jours renseignés.
   - Saisie du ressenti (`Stress`, `Humeur`, `Énergie`, `Sommeil` de 1 à 5) et des symptômes courants ou personnalisés avec niveau d'intensité (1 à 3).
   - Tableau de synthèse sur 7, 14 ou 30 jours avec courbe multipiste tactile (`Canvas`) et inspection détaillée d'un jour au toucher.

3. **Scanner code-barres (Open Food Facts)**
   - Activation manuelle de la caméra (`Lancer le scanner`, CameraX + ML Kit Barcode) sans ouverture automatique au chargement de l'onglet.
   - Saisie manuelle possible du code-barres EAN et consultation de l'historique local.
   - Analyse nutritionnelle orientée SMOP : score 0-100, Nutri-Score, groupe NOVA, sucres ajoutés, additifs et alternatives plus favorables.

4. **Bibliothèque d'aliments (280 fiches)**
   - Recherche rapide et panneau de filtres dépliable (repère SMOP, tri, catégorie).
   - Détail par aliment : index glycémique (IG), charge glycémique (CG), glucides, fibres, protéines, portion de référence et explication pratique.

5. **Idées de plats (60 recettes intégrées + Mes plats)**
   - Suggestion du moment, filtrage par moment de journée (`Petit-déjeuner`, `Déjeuner`, `Collation`, `Dîner`), temps, objectif nutritionnel et favoris.
   - Création, édition et suppression de recettes personnelles (`Mes plats`) enregistrées localement en SQLite.

6. **Paramètres et confidentialité**
   - Choix de 4 palettes de couleurs (`Botanique`, `Corail et Sauge`, `Brume Lavande`, `Océan Minéral`) et du mode d'affichage (`Système`, `Clair`, `Sombre`).
   - Réglage des seuils de cycle court et cycle long (par défaut 21 à 35 jours).
   - Stockage 100 % local sans compte ni télémétrie, et mention médicale informative dédiée.

## Architecture technique

- Langage : Kotlin (`2.3.20`) avec Jetpack Compose (`Compose BOM 2026.03.01`) et Material 3.
- Persistance locale : SQLite (`SQLiteOpenHelper`, schéma v2 avec cycles, journal, scans, favoris et recettes personnelles) et `SharedPreferences` pour les réglages visuels et seuils de cycle.
- Caméra et réseau : CameraX (`1.4.2`), Google ML Kit Barcode Scanning (`17.3.0`), clients REST Open Food Facts v2 (aucune image envoyée).
- Catalogue embarqué : `app/src/main/assets/foods_smop_fr.json` (280 aliments) et `app/src/main/assets/recipes_smop_fr.json` (60 recettes).

## Compilation et tests locaux

Prérequis : JDK 17 et Android SDK (compileSdk / targetSdk 36, minSdk 26).

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
```

L'APK debug généré se trouve dans `app/build/outputs/apk/debug/app-debug.apk`.

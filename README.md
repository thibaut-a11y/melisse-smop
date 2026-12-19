# Mélisse — Suivi du cycle et nutrition SOPK / SMOP

Application Android native (Kotlin, Jetpack Compose, Material 3) conçue pour l'observation du cycle irrégulier, le journal bien-être quotidien, le scan de produits alimentaires et la découverte d'aliments et de plats adaptés au syndrome des ovaires micropolykystiques (SOPK / SMOP).

Dernière version : **v1.4.0** — [Télécharger l'APK Android (v1.4.0)](https://github.com/thibaut-a11y/melisse-smop/releases/latest/download/melisse-smop-v1.4.0-android.apk)

## Fonctionnalités principales

1. **Suivi du cycle par flux quotidien (`CycleAnalyzer`)**
   - Plus de boutons « début » ou « fin » des règles : saisissez simplement votre flux chaque jour (`Léger`, `Normal`, `Abondant`, `Très abondant` ou `Aucun`) directement depuis l'onglet **Cycle**, depuis l'onglet **Journal**, ou en cliquant sur une date du calendrier.
   - L'application considère automatiquement que vous avez vos règles les jours où un flux est renseigné, et que les règles se terminent dès que vous ne saisissez plus de flux (regroupement automatique des épisodes avec tolérance d'un jour sans saisie entre deux flux rapprochés).
   - Calculs robustes basés sur la **médiane** et l'écart type corrigé (jusqu'aux 6 derniers cycles valides), filtrage des valeurs aberrantes (`< 10` j ou `> 99` j), bascule manuelle `Exclu stats` / `Inclus stats` par épisode, estimation prudente de la prochaine fenêtre (`≥ 3` cycles valides et écart type `≤ 10` j) et repères cliniques **ESHRE 2023** (`> 90` j et `< 8` cycles sur 12 mois).
   - Héro atmosphérique avec ruban de la semaine courante, cadran circulaire, historique détaillé (durée en jours, flux maximal) et calendrier mensuel nuancé selon l'intensité du flux.

2. **Notifications quotidiennes**
   - Rappel quotidien natif Android (`AlarmManager` + `BroadcastReceiver` avec reprogrammation automatique après redémarrage ou changement d'heure/fuseau).
   - Configurable dans **Paramètres** : activation/désactivation, choix libre de l'heure (sélecteur 24h), raccourcis rapides (`09:00`, `12:30`, `20:00`, `21:30`), autorisation `POST_NOTIFICATIONS` (Android 13+) et bouton `Tester la notification`.
   - Cliquer sur la notification ouvre directement l'onglet **Journal** pour noter le flux, le ressenti et les symptômes du jour.

3. **Journal bien-être et symptômes visuels**
   - Saisie du flux des règles du jour et du ressenti (`Stress`, `Humeur`, `Énergie`, `Sommeil` de 1 à 5) sur une gamme apaisée à 5 nuances sans rouge (`Vert clair`, `Vert pâle`, `Jaune`, `Orange clair`, `Orange foncé`) avec remplissage uniforme `1..niveau`.
   - Grille visuelle 3 colonnes des symptômes classés par catégorie (`Cycle`, `Digestion`, `Peau & moral`) avec icônes vectorielles et récapitulatif des symptômes actifs du jour.
   - Tableau de synthèse sur 7, 14 ou 30 jours avec courbe multipiste tactile (`Canvas`) et inspection jour par jour.

4. **Scanner code-barres (Open Food Facts)**
   - Activation manuelle de la caméra (`Lancer le scanner`, CameraX + ML Kit Barcode) sans ouverture automatique au chargement de l'onglet.
   - Saisie manuelle du code-barres EAN et historique local illustré.
   - Analyse nutritionnelle orientée SMOP : score 0-100, Nutri-Score, groupe NOVA, sucres ajoutés, additifs et alternatives favorables.

5. **Bibliothèque d'aliments (280 fiches)**
   - Raccourcis visuels pastel en tête d'écran (`IG bas (≤ 55)`, `Anti-inflam.`, `Top SMOP`), recherche rapide, panneau de filtres dépliable et pilules illustrées pour les 11 catégories.
   - Cartes nuancées par catégorie avec médaillon vectoriel, pilule `Anti-inf.`, barre d'index glycémique (`≤ 55` / `≥ 70`), charge glycémique et fiche nutritionnelle détaillée.

6. **Idées de plats (60 recettes intégrées + Mes plats)**
   - Suggestion du moment et cartes pastel harmonisées sans tons bruns/orangés, avec illustrations culinaires vectorielles dédiées.
   - Création, édition et suppression de recettes personnelles (`Mes plats`) enregistrées localement en SQLite.

7. **Paramètres et créateur de palette personnalisée**
   - Galerie 2 colonnes de **8 palettes** (`Rose Poudré`, `Botanique`, `Corail et Sauge`, `Brume Lavande`, `Océan Minéral`, `Pêche et Miel`, `Cerise et Lin`, `Forêt Nordique`) plus **Ma palette** (12 nuances recommandées ou curseur de teinte libre 0–360° avec contraste WCAG AA garanti en modes `Système`, `Clair` et `Sombre`).
   - Réglage des seuils de cycle court et long (21 à 35 jours par défaut), stockage 100 % local sans compte ni télémétrie et cadre d'usage médical.

## Architecture technique

- Langage : Kotlin (`2.3.20`) avec Jetpack Compose (`Compose BOM 2026.03.01`) et Material 3.
- Persistance locale : SQLite (`SQLiteOpenHelper`, schéma v4 avec tables `daily_flows` et `cycle_exclusions` + migration automatique des anciens `cycles`, journal, scans, favoris et recettes personnelles) et `SharedPreferences` pour les réglages visuels, seuils de cycle et rappels quotidiens.
- Notifications : `AlarmManager`, `NotificationCompat`, `DailyReminderReceiver` et `ReminderBootReceiver` (`ic_notification_melisse.xml`).
- Caméra et réseau : CameraX (`1.4.2`), Google ML Kit Barcode Scanning (`17.3.0`), clients REST Open Food Facts v2.
- Catalogue embarqué : `app/src/main/assets/foods_smop_fr.json` (280 aliments) et `app/src/main/assets/recipes_smop_fr.json` (60 recettes).

## Compilation et tests locaux

Prérequis : JDK 17 et Android SDK (compileSdk / targetSdk 36, minSdk 26).

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
```

L'APK debug généré se trouve dans `app/build/outputs/apk/debug/app-debug.apk`.

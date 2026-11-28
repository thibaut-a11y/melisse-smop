# Mélisse — Direction Artistique et Design System (v1.3.0)

## Positionnement et principes visuels

Mélisse est une application Android native de suivi quotidien dédiée au Syndrome des Ovaires Micropolykystiques (SOPK / SMOP). La v1.3.0 approfondit l'identité éditoriale botanique et harmonise l'ensemble des surfaces pastel :

- **Typographie hybride à caractère éditorial** : titres principaux et affichage du jour en `FontFamily.Serif` (`displaySmall`, `headlineMedium`, `headlineSmall`) couplés à `FontFamily.SansSerif` avec chiffres tabulaires (`fontFeatureSettings = "tnum"`) pour les métriques, tableaux, durées de cycle et scores.
- **Zéro emoji Unicode** : toute l'iconographie (illustrations culinaires, emblèmes alimentaires, pictogrammes de symptômes, glyphes de ressenti, scanner, cadran circulaire) est dessinée vectoriellement via Compose `Canvas` (traits arrondis duotone) ou Material Icons Outlined.
- **Harmonie pastel sans tons bruns** : remplacement des anciens tons bruns et orangés sur les cartes Plats et Aliments par une teinte champagne pétale (`#F8F2EB` en mode clair, `#2E2724` en mode sombre) et un ensemble cohérent de surfaces rose poudré, sauge, ciel et lilas, vérifié au contraste WCAG AA (`≥ 4,5:1`) en mode clair comme en mode sombre.

## 8 palettes sélectionnées et créateur « Ma palette »

Dans **Paramètres**, une galerie visuelle à 2 colonnes permet de choisir parmi **8 palettes harmonisées** (`Rose Poudré` par défaut, `Botanique`, `Corail et Sauge`, `Brume Lavande`, `Océan Minéral`, `Pêche et Miel`, `Cerise et Lin`, `Forêt Nordique`) ainsi qu'une 9e option **Ma palette** (`PERSONNALISEE`), en mode **Système**, **Clair** ou **Sombre** :

- **Créateur de palette à partir d'une couleur de base (`CustomPaletteCreatorCard`)** : sélection parmi 12 nuances recommandées ou réglage libre sur un curseur de teinte continu (0° à 360°), avec aperçu instantané des cartes et des métriques.
- **Moteur HSL avec contrainte WCAG AA (`buildCustomColorScheme`, `buildCustomHeroAtmosphere`)** : génération automatique des rôles Material 3, des fonds pastel doux et des dégradés du héro Cycle tout en garantissant un ratio de contraste minimal de `4,5:1` entre texte et fond (`ensureMinContrast`).

## Gamme apaisée et composants sur mesure

- **Ressenti du jour à remplissage uniforme (`InteractiveWellnessMeter`)** : gamme apaisée à 5 nuances sans rouge (`Vert clair`, `Vert pâle`, `Jaune`, `Orange clair`, `Orange foncé`). Lorsqu'un niveau `value` est choisi, l'ensemble des chiffres sélectionnés (`1..value`) prend la couleur exacte du niveau choisi, tandis que les niveaux supérieurs (`> value`) restent sur un fond neutre calme (`surfaceContainerLow`), avec transition de couleur et rebond élastique (`spring`).
- **Cycle (`CycleHeroSection`, `CycleInsightsSmopCard`)** : héro atmosphérique à dégradé doux, cadran circulaire central, bouton pilule « Enregistrer mes règles » avec icône agenda, synthèse statistique basée sur la **médiane**, min/max et variabilité (`±` jours), ainsi qu'une carte dédiée à la fenêtre estimée prudente et aux repères cliniques ESHRE 2023.
- **Symptômes ressentis (`SymptomsVisualCard`)** : bandeau récapitulatif des actifs du jour, onglets catégories colorés (`Cycle`, `Digestion`, `Peau & moral`) et grille visuelle 3 colonnes à icônes vectorielles dédiées.
- **Aliments (`FoodLibraryScreen`)** : trio de raccourcis pastel (`IG bas (≤ 55)`, `Anti-inflam.`, `Top SMOP`), cartes teintées selon la catégorie alimentaire (`lerp(surface, cardBg, 0.42f)`), médaillons vectoriels pour les 11 catégories, pilule `Anti-inf.` et barre d'index glycémique compacte (`CompactGlycemicMeter`).
- **Plats (`MealsScreen`) et Scanner (`ScannerScreen`)** : cartes repas pastel sans marron, illustrations culinaires dédiées (`DishIllustrationEmblem`), notation mathématique soignée (`≤`, `≥`), et scanner à activation manuelle avec faisceau laser animé.

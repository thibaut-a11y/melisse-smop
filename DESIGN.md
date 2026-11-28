# Mélisse — Direction Artistique et Design System (v1.1.0)

## Positionnement et principes visuels

Mélisse est une application Android native de suivi quotidien dédiée au Syndrome des Ovaires Micropolykystiques (SOPK / SMOP). L'interface adopte une esthétique éditoriale et botanique chaleureuse, sans icône emoji ni surcharge visuelle :

- Typographie lisible à fort contraste (`>= 4,5:1`) avec chiffres tabulaires (`fontFeatureSettings = "tnum"`) sur l'ensemble des durées de cycle, notes de bien-être, scores nutritionnels et index glycémiques.
- Zéro emoji Unicode dans l'interface, les catalogues et les graphiques : tous les repères visuels s'appuient sur des tracés vectoriels géométriques (`Canvas`) et des icônes Material Outlined.
- Navigation directe à 5 onglets (`Cycle`, `Journal`, `Scanner`, `Aliments`, `Plats`) complétée par un écran dédié `Paramètres` accessible depuis chaque en-tête.

## Palettes configurables et modes d'affichage

L'utilisatrice peut personnaliser l'apparence dans **Paramètres**, en mode **Système**, **Clair** ou **Sombre** :

1. **Botanique** (par défaut) : eucalyptus (`#1B5E48`) et prune minérale (`#6E486E`) sur pierre chaude (`#F6F4EF`).
2. **Corail et Sauge** : corail doux (`#B65448`) et sauge fraîche (`#2A614A`).
3. **Brume Lavande** : lavande profonde (`#5E4B8B`) et sarcelle (`#2B6A73`).
4. **Océan Minéral** : bleu pétrole (`#1B5E7A`) et framboise douce (`#9E425D`).

Les jetons sémantiques (`SmopSemanticColors`) distinguent de manière cohérente les phases de cycle (court, normal, long, règles) et les repères nutritionnels (`Favoriser`, `Modérer`, `Occasionnel`).

## Graphiques vectoriels et animations mesurées

- **Cycle (`CycleDialCanvas`, `CycleLengthComparisonCard`)** : cadran circulaire du jour en cours avec arc des règles et zone de référence configurable (`21-35 j` par défaut), accompagné d'un comparatif animé des cycles passés.
- **Journal (`WeekDayStripCard`, `InteractiveWellnessMeter`, `WellnessTrendChart`)** : ruban hebdomadaire avec pastilles de présence, jauges tactiles à glyphes géométriques (`Stress`, `Humeur`, `Énergie`, `Sommeil`), puces de symptômes sans texte didactique superflu et courbe multipiste tactile inspectable jour par jour.
- **Scanner** : écran d'accueil inactif avec illustration vectorielle et bouton `Lancer le scanner` ; la caméra CameraX + ML Kit ne s'ouvre qu'à la demande et se ferme automatiquement après détection.
- **Aliments et Plats** : barre de recherche compacte sur une ligne associée à un panneau de filtres dépliable (`AnimatedVisibility`), cartes épurées et fiche de détail en feuille modale (`ModalBottomSheet`).
- **Transitions** : durées contenues (`150 ms` à `550 ms`) avec courbes `FastOutSlowInEasing` pour le changement d'onglet, la sélection de semaine et le déploiement des filtres.

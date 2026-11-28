# Design System - Mélisse (Android)

## Direction et mode
- **Mode** : `Operate` (outil quotidien de suivi santé et de vérification en magasin, lisibilité immédiate et prévisibilité native Material 3).
- **Univers visuel** : *Carnet Botanique & Clinique Française* (`concept-seed: 0806f2cd`). Palette minérale sobre, zéro cliché femtech rose pastel, zéro emoji dans l'interface (icônes vectorielles Material Outlined et tracés Canvas dédiés).
- **Plateforme** : Android natif (Jetpack Compose, Material Design 3, edge-to-edge avec `WindowInsets.safeDrawing`, navigation adaptative `NavigationBar` < 600 dp et `NavigationRail` >= 600 dp, geste Retour système pris en charge via `BackHandler`).

## Palette de couleurs

### Thème clair (par défaut, lisible sous éclairage de magasin)
- `background` : `#F5F7F5` (fond minéral neutre teinté sauge)
- `surface` : `#FFFFFF`
- `surfaceContainerLow` : `#EFF3F0`
- `surfaceContainerHigh` : `#DDE6E0`
- `outlineVariant` : `#CED8D3` (bordures 1 dp subtiles des cartes, sans ombres lourdes)
- `primary` / `primaryContainer` / `onPrimaryContainer` : `#1F5E4B` / `#CFE8DE` / `#0B382B` (vert eucalyptus apothicaire : actions principales, sélections actives, repères positifs)
- `secondary` / `secondaryContainer` / `onSecondaryContainer` : `#6B4E71` / `#EFE4F1` / `#3D2343` (prune feutrée réservée au suivi menstruel et aux favoris)
- `tertiary` / `tertiaryContainer` / `onTertiaryContainer` : `#2B5D7C` / `#DCEBF5` / `#12364D` (bleu ardoise pour indicateurs de bien-être neutres)
- `onSurface` / `onSurfaceVariant` : `#16201C` / `#495852`

### Thème sombre (première classe)
- `background` : `#101614`
- `surface` : `#161E1B`
- `surfaceContainerLow` : `#141B18`
- `surfaceContainerHigh` : `#232E29`
- `outlineVariant` : `#2C3833`
- `primary` / `primaryContainer` / `onPrimaryContainer` : `#7DCFB6` / `#154A3A` / `#CFE8DE`
- `secondary` / `secondaryContainer` / `onSecondaryContainer` : `#CFAEE0` / `#4E3356` / `#F1E3F6`
- `tertiary` / `tertiaryContainer` / `onTertiaryContainer` : `#8AC1E4` / `#1D4660` / `#DCEBF5`

### Sémantique SMOP (`SmopSemanticColors`)
- **Très adapté (75-100)** : `#1A6B49` sur `#D9F0E5` (sombre : `#6ED4A6` sur `#154732`)
- **Adapté (55-74)** : `#3B7A47` sur `#E3F2DE` (sombre : `#8CD192` sur `#204726`)
- **À équilibrer (35-54)** : `#B36B14` sur `#FBECD5` (sombre : `#F0B363` sur `#54350C`)
- **À limiter (0-34)** : `#B33A3A` sur `#FBE6E6` (sombre : `#F08A8A` sur `#592020`)
- Le Dynamic Color (Material You) est volontairement désactivé afin de préserver la signification stable des couleurs cliniques et glycémiques.

## Typographie et mesures
- Famille unique `FontFamily.SansSerif` (Roboto / police système Android) en unités `sp` afin de respecter l'échelle d'accessibilité système.
- Chiffres tabulaires (`fontFeatureSettings = "tnum"`) appliqués aux scores, jours de cycle, durées, dates et valeurs nutritionnelles pour garder les colonnes alignées.
- Cibles tactiles minimales de `48 x 48 dp` sur les boutons d'action, flèches de calendrier/date, sélecteurs de notation et boutons de fermeture.

## Composants signature et géométrie
- **Rayons** : cartes `16.dp`, tuiles métriques et champs `12.dp`–`14.dp`, badges et puces `999.dp` (pilule).
- **`CycleLengthComparisonCard`** (`Canvas`) : barres horizontales comparant la durée de chaque cycle aux repères verticaux pointillés `21 j` et `35 j` sur une zone verte de référence.
- **`WellnessMatrixTableCard`** : matrice journalière `Date | Str. | Hum. | Én. | Som. | Sympt.` à pastilles colorées cliquables.
- **`SmopScoreBadge` & `GlycemicIndexBar`** : score SMOP `XX/100` lisible instantanément et jauge d'index glycémique marquée à `55` et `70`.

# Mélisse — Direction Artistique et Design System (v1.2.0)

## Positionnement et principes visuels

Mélisse est une application Android native de suivi quotidien dédiée au Syndrome des Ovaires Micropolykystiques (SOPK / SMOP). La v1.2.0 affirme une identité éditoriale douce et botanique :

- **Typographie hybride à caractère éditorial** : titres principaux et affichage du jour en `FontFamily.Serif` (`displaySmall`, `headlineMedium`, `headlineSmall`) couplés à `FontFamily.SansSerif` avec chiffres tabulaires (`fontFeatureSettings = "tnum"`) pour les métriques, tableaux, durées de cycle et scores.
- **Zéro emoji Unicode** : toute l'iconographie (illustrations culinaires, emblèmes alimentaires, pictogrammes de symptômes, glyphes de ressenti, scanner, cadran circulaire) est dessinée vectoriellement via Compose `Canvas` (traits arrondis duotone) ou Material Icons Outlined.
- **Surfaces pastel sans monotonie** : cartes sans bordure grise systématique (`RoundedCornerShape(20..28.dp)`), nuancées en rose poudré, sauge, ciel, lilas et abricot doux selon le contexte et le moment du repas, avec contraste WCAG AA (`≥ 4,5:1`) en mode clair comme en mode sombre.

## 8 palettes configurables et modes d'affichage

Dans **Paramètres**, une galerie visuelle à 2 colonnes permet de choisir parmi **8 palettes** en mode **Système**, **Clair** ou **Sombre** :

1. **Rose Poudré** (par défaut) : pétale doux et sauge fraîche sur fond nacré.
2. **Botanique** : eucalyptus et prune minérale.
3. **Corail et Sauge** : terracotta douce et sauge.
4. **Brume Lavande** : lavande velours et sarcelle.
5. **Océan Minéral** : bleu pétrole et framboise.
6. **Pêche et Miel** : abricot doux et feuille d'olive.
7. **Cerise et Lin** : bordeaux doux et lin chaud.
8. **Forêt Nordique** : pin profond et cuivre doux.

## Gamme apaisée et composants sur mesure

- **Gamme Ressenti à 5 nuances sans rouge** : de **Vert clair** (niveau favorable) à **Vert pâle**, **Jaune**, **Orange clair** et **Orange foncé** (niveau difficile), avec transitions de couleur et léger rebond élastique (`spring`) lors de la sélection.
- **Cycle (`CycleHeroSection`, `CycleDialCanvas`)** : héro atmosphérique à dégradé doux et halos organiques, ruban hebdomadaire courant, cadran circulaire central et bouton pilule « Enregistrer mes règles » avec icône agenda.
- **Symptômes ressentis (`SymptomsVisualCard`)** : bandeau récapitulatif des actifs du jour, onglets catégories colorés (`Cycle`, `Digestion`, `Peau & moral`) et grille visuelle 3 colonnes à icônes vectorielles dédiées.
- **Aliments et Plats (`FoodLibraryScreen`, `MealsScreen`)** : médaillons vectoriels par catégorie alimentaire (11 catégories) et illustrations culinaires par plat (`DishIllustrationEmblem`), barre IG compacte (`CompactGlycemicMeter`), cartes nuancées par moment de la journée et notation mathématique soignée (`≤`, `≥`).
- **Scanner** : écran d'accueil à dégradé doux conservant l'animation du faisceau laser et n'ouvrant la caméra CameraX + ML Kit qu'à la demande.

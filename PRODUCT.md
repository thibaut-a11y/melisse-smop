# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Stack

delegated: Kotlin, Jetpack Compose, Material 3, SQLite local, CameraX, ML Kit Barcode Scanning, OkHttp, Coil, Open Food Facts API v2

## Users

Utilisatrice principale atteinte du SMOP / SOPK (syndrome des ovaires polykystiques) souhaitant suivre son cycle souvent irregulier, son ressenti quotidien et ses choix alimentaires sans abonnement ni collecte publicitaire de ses donnees.

## Product Purpose

Reunir en une application Android autonome, locale et gratuite les cinq outils quotidiens du suivi SMOP :
1. Suivi des cycles menstruels avec detection claire des cycles courts (< 21 j) ou longs (> 35 j).
2. Tableau quotidien de bien-etre (stress, humeur, energie, sommeil) sur le temps.
3. Journalisation rapide des symptomes ressentis et leur intensite.
4. Suggestions de plats et collations adaptes a l'index glycemique bas et a la reduction des pics insuliniques.
5. Bibliotheque d'aliments notee selon l'IG, la charge glycemique et les criteres SMOP, completee par un scanner de codes-barres connecte a Open Food Facts (Nutri-Score, groupe NOVA, additifs, sucres caches, conseils d'association).

## Positioning

Application de terrain 100 % privee (donnees de sante stockees uniquement dans SQLite sur le telephone, aucun compte, aucune publicite), adaptee aux cycles irreguliers (pas de prediction rigide sur 28 jours) et dotee d'un score nutritionnel oriente SMOP (indice glycemique, fibres, proteines, degre de transformation NOVA) plutot que d'un simple compteur calorique.

## Operating Context

- Utilisation quotidienne rapide le matin ou le soir (check-in en moins de 30 secondes) et en magasin devant les rayons alimentaires (scan code-barres + verification rapide).
- Langue francaise integrale, ton neutre, pedagogique et non culpabilisant.
- Mode clair par defaut lisible en magasin, avec theme sombre complet de premiere classe.

## Capabilities and Constraints

- Stockage 100 % local sur l'appareil (SQLite) avec export texte clair pour consultation medicale.
- Fonctionnement hors-ligne complet pour les 4 premiers modules et la bibliotheque de ~100 aliments + 24 recettes embarquees ; connexion Internet uniquement pour interroger Open Food Facts lors d'un scan ou d'une recherche de produit industriel.
- Regle utilisateur stricte : aucun emoji, pictogramme unicode ou emoticone dans l'interface ou les contenus.
- Outil d'observation et d'information uniquement (pas de diagnostic medical ni d'usage contraceptif).

## Product Principles

1. Lisibilite clinique chaleureuse : clarte des chiffres tabulaires et des couleurs d'etat, sans cliches femtech rose pastel.
2. Nuance plutot qu'interdit : accompagner chaque produit moyen ou eleve d'un conseil concret d'equilibre (fibres, proteines, ordre dans l'assiette).
3. Adaptation a l'irregularite : comparer les cycles a la plage 21-35 jours et a l'historique personnel sans imposer une norme rigide.
4. Saisie sans friction : check-in quotidien rapide, recherche sans sensibilité aux accents, historique des scans conserve localement.

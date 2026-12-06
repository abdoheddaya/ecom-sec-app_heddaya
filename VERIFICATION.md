# Vérifications après corrections

Vérifications exécutées le 6 décembre 2026 avec Java 21, Node.js 22 et Docker Desktop démarré.

## Corrections

Tests Angular réécrits pour le garde réel et le rendu anonyme/administrateur ; refus de navigation après redirection de connexion ; profil utilisateur réactif (signal). Test Java des commandes avec inventaire contrôlé et assertions sur les commandes/lignes créées. URL inventaire configurable. Compose Keycloak et realm de démonstration ajoutés.

## Tests Maven

Commande : `mvnw.cmd -B -ntp test`, exécutée dans chaque module.

| Module | Résultat | Tests |
|---|---|---|
| inventory-service | Succès | 1, Failures: 0, Errors: 0, Skipped: 0 |
| order-service | Succès | 1, Failures: 0, Errors: 0, Skipped: 0 |
| root | Succès | 1, Failures: 0, Errors: 0, Skipped: 0 |

## Frontend

- `npm test -- --watch=false` : 6 tests réussis, aucun échec.
- `npm run build` : succès ; avertissement de budget initial (627,78 kB pour un seuil de 500 kB). Aucun seuil n’a été relevé pour masquer cet avertissement.

## Vérifications avec services réels

- Keycloak: real JWT login; anonymous orders request rejected (401); authenticated orders and inventory product enrichment verified

Les conteneurs de vérification sont isolés des projets existants. Ports utilisés : PostgreSQL 15432, MySQL 13306, Axon 18124/18024, Kafka 19092, Keycloak 18080. Les applications sont lancées avec des surcharges locales de ports et de connexions ; les bases existantes ne sont pas modifiées.

## Portée et limites

Les tests autonomes ne remplacent pas les scénarios avec services réels. Les scénarios ci-dessus sont des tests de bon fonctionnement ciblés, pas une validation exhaustive de tous les cas métier, de la charge ni du déploiement en production. Aucun test navigateur de bout en bout n’a été exécuté.

Historique d’origine conservé sur la branche d’archive ; avis tiers conservés. Aucune licence nouvelle ajoutée. Les identifiants du realm Keycloak importé sont des données publiques de démonstration locale, jamais à réutiliser en production. Les anciennes captures restent dans l’historique ; révoquer tout secret réel qui y aurait figuré.

## Publication dans ecom-sec-app_heddaya

Cette version importe l'instantané validé du commit `121a213225d75cf92f092dee02aed9cb9c45f313` de [abdoheddaya/ecom-sec-app](https://github.com/abdoheddaya/ecom-sec-app), avec un historique neuf. Les résultats de tests ci-dessus concernent cet instantané ; le code applicatif et les tests sont inchangés. Les liens, coordonnées de dépôt et l'URL Git de configuration sont adaptés au nouveau dépôt. La cohérence des POM, des liens locaux et du nouvel historique est vérifiée avant publication. Aucun ancien commit ni auteur n'est réattribué.

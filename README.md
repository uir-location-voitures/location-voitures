# Gestion d’une agence de location de voitures

**UIR · ESIN · Advanced Web Development · 2026–2027**

L’application suit une location depuis la recherche d’un véhicule jusqu’à la facture de retour. Elle contrôle les disponibilités au moment de la réservation et estime deux risques pour aider les agents à organiser leurs relances.

[Rapport technique (PDF)](docs/Rapport-technique.pdf) · [Présentation (PowerPoint)](docs/Presentation.pptx) · [Schéma SQL](db/schema.sql) · [Données de démonstration](db/seed.sql) · [Module Spring Boot](spring-boot-flotte/README.md)

## Équipe

| Membre | Contribution principale |
| --- | --- |
| Nada Ezzouine | Schéma relationnel, entités Hibernate et DAO |
| Israe Boukri | Architecture, services métier et portage Spring Boot |
| Saad Darkaoui | Interfaces JSP, actions Struts et parcours utilisateurs |
| Mohammed El Ghali Cherkaoui Meknassi | Génération des données, apprentissage et évaluation des modèles |

## Démarrage local

Prérequis : JDK 17, Maven, Apache Tomcat 9 et une instance SQL dédiée (MySQL 8 ou MariaDB sous XAMPP). Exécuter les commandes depuis la racine du projet.

### 1. Préparer les données

> **Attention — installation neuve uniquement.** Le schéma supprime les tables existantes et les scripts sélectionnent explicitement `location_voitures`. Utiliser une instance vide et isolée. Si la base existe déjà et contient des données à conserver, ne pas importer ces scripts.

Dans le client SQL de cette instance, exécuter les fichiers dans l’ordre suivant.

1. [schema.sql](db/schema.sql) crée les 14 tables, les contraintes et le compte administrateur.
2. [seed.sql](db/seed.sql) charge le jeu synthétique, dont 1 500 clients, 8 agents, 45 véhicules et 4 039 locations.
3. [verifications.sql](db/verifications.sql) permet de contrôler les données importées.

Le [générateur Python](db/generer_donnees.py) est fourni pour reproduire les données. Il est inutile de le lancer pour utiliser le fichier SQL fourni. Voir la [notice de la base](db/README.md).

### 2. Configurer et lancer le site JEE

Vérifier localement l’URL JDBC et le compte SQL avant de compiler. Les deux modules doivent viser la même instance de démonstration. Leurs ports SQL par défaut diffèrent.

| Module | Configuration | Port SQL dans le dépôt |
| --- | --- | --- |
| JEE | `src/main/resources/hibernate.cfg.xml` | 3306 |
| Spring Boot | `spring-boot-flotte/src/main/resources/application.properties` | 3307 |

Réserver les comptes de démonstration à un usage local. Utiliser un compte SQL dédié et garder les secrets personnels hors du dépôt.

```sh
mvn -DskipTests package
```

Copier `target/location-voitures.war` dans le dossier `webapps` de Tomcat 9, démarrer Tomcat puis ouvrir [l’application JEE](http://localhost:8080/location-voitures/). Cette compilation saute les tests.

### 3. Parcourir l’application

Les mots de passe de test sont indiqués dans la [notice SQL](db/README.md). Utiliser des sessions séparées pour passer d’un rôle à l’autre.

| Rôle et compte de démonstration | Parcours |
| --- | --- |
| Client · `mustapha.fassi@exemple.ma` | Filtrer par dates, catégorie, carburant, boîte ou tarif. Ajouter des équipements, réserver, annuler ou consulter ses factures. |
| Agent · `mohammed.yacoubi@exemple.ma` | Accepter ou refuser une demande, enregistrer le départ puis le retour, consulter factures et historique, gérer la flotte et les maintenances. |
| Administrateur · `admin@agence.ma` | Suivre les recettes par mois et catégorie, filtrer les locations, gérer comptes et catégories, régler TVA et pénalités, entraîner les modèles. |

Les 17 illustrations du catalogue figurent dans le WAR avec leurs [attributions](src/main/webapp/catalogue/credits.html). Les photos importées restent hors du WAR dans `~/location-voitures/photos`. Seul le nom de fichier est enregistré en base. Le chemin peut être défini par `-Dphotos.dir` ou `AWD_PHOTOS_DIR`.

### 4. Lancer le bonus Spring Boot

```sh
cd spring-boot-flotte
mvn spring-boot:run
```

Ouvrir [la flotte](http://localhost:8081/) ou [la réponse JSON](http://localhost:8081/api/vehicules). Le module réutilise les entités et le contrat `IVehiculeMetier`. Son implémentation utilise Spring Data JPA et `@Transactional`. La consultation des véhicules et des photos a été vérifiée. Les écritures REST restent à tester.

## Architecture et revue du code

Le site suit le modèle MVC. Pour comprendre une réservation, suivre une requête dans les quatre couches sous [ma.uir.awd](src/main/java/ma/uir/awd).

| Couche | Point d’entrée | Responsabilité |
| --- | --- | --- |
| Web | [ReservationAction](src/main/java/ma/uir/awd/web/ReservationAction.java) | Struts 2 reçoit le formulaire, récupère l’identité en session et choisit la vue JSP. |
| Métier | [ReservationMetierImpl](src/main/java/ma/uir/awd/metier/ReservationMetierImpl.java) | Vérifier les règles, verrouiller le véhicule et contrôler les conflits dans la même transaction. |
| DAO | [ReservationDaoImpl](src/main/java/ma/uir/awd/dao/ReservationDaoImpl.java) | Interroger les périodes occupées par requête HQL paramétrée. |
| Modèle | [Reservation](src/main/java/ma/uir/awd/model/Reservation.java) | Associer la réservation au client, au véhicule et aux équipements via Hibernate. |

Le départ convertit une réservation confirmée en location. Le retour déclenche la facture. Deux contraintes d’unicité empêchent une double conversion ou une double facturation.

BCrypt protège les mots de passe. `AuthInterceptor` contrôle le rôle et les services vérifient les droits sur les factures. Les suppressions sensibles utilisent POST et un jeton anti-CSRF. Pour supprimer un véhicule, l’agent doit confirmer son immatriculation. Le service refuse la suppression en cas de location ou d’historique.

## Apprentissage automatique

Weka entraîne deux forêts de 100 arbres (graine 42). Les variables décrivent la durée, le délai de réservation, le kilométrage estimé, les options, le véhicule, le calendrier et l’historique du client.

| Tâche | Variables | F1 de référence | F1 de la forêt | Gain absolu |
| --- | ---: | ---: | ---: | ---: |
| Annulation ou expiration | 15 | 0,354 | 0,421 | +0,067 |
| Retour tardif | 16 | 0,323 | 0,390 | +0,067 |

**Définition de la non-conversion.** Le [DAO](src/main/java/ma/uir/awd/dao/ReservationDaoImpl.java) retient trois issues pour l’entraînement. Les réservations annulées ou expirées forment la classe positive et les réservations converties la classe négative. Les refus de l’agence sont exclus.

Les observations sont triées par date. Les 64 % les plus anciennes servent à l’apprentissage initial, les 16 % suivantes au choix du seuil et les 20 % restantes au test. La forêt finale réapprend sur les premiers 80 %. La référence est le meilleur F1 entre OneR et une alerte systématique. Ces mesures initiales portent sur des données simulées et restent à confirmer en agence.

## Tests

Depuis la racine, pour exécuter uniquement les deux classes sans base SQL :

```sh
mvn "-Dtest=EvaluateurModeleTest,VehiculeActionTest" test
```

**Certains tests d’intégration suppriment des données.** Les quatre classes exigent le catalogue isolé `awd_isole_01a29434` sur `127.0.0.1:3307` et la valeur exacte de la propriété JVM `db.url` ci-dessous.

```text
jdbc:mysql://127.0.0.1:3307/awd_isole_01a29434?useSSL=false&serverTimezone=Africa/Casablanca&allowPublicKeyRetrieval=true
```

Sans cette URL, JUnit ignore 43 tests. Ne jamais modifier cette garde ni utiliser la base de démonstration pour ces tests. Préparer un catalogue neuf sur une instance isolée et vérifier la destination de chaque instruction SQL, notamment les clauses `USE`, avant tout chargement.

La campagne complète de l’équipe a validé 45 tests sur la base isolée avant les derniers ajustements visuels. Les contrôles ultérieurs dans le navigateur ont couvert les trois rôles, les photos, les filtres et deux totaux TTC.

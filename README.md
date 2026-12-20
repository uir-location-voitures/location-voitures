# Location de voitures — JEE 2026/2027

Build : `mvn package` -> `target/location-voitures.war` (Tomcat 9, JDK 17)

1. Importer `db/schema.sql` dans MySQL.
2. Adapter l'utilisateur/mot de passe dans `src/main/resources/hibernate.cfg.xml`.
3. Déployer le .war sur Tomcat 9, ouvrir `http://localhost:8080/location-voitures/`.

Architecture : `model` <- `dao` <- `metier` <- `web` (Struts 2) -> JSP (`WEB-INF/jsp`).

Les photos des véhicules sont stockées hors du .war, dans `~/location-voitures/photos`
(modifiable avec `-Dphotos.dir=...` ou la variable `AWD_PHOTOS_DIR`). Seul le nom du fichier est en base.

## Fonctions par rôle (cahier des charges)
- **Client** : inscription, recherche (catégorie, carburant, boîte, prix min/max, dates), réservation avec
  équipements, mes réservations (annulation), **mes factures**.
- **Agent** : file d'attente (risque IA « non honorée »), départs (risque IA de retard), locations en cours,
  retour + facture, flotte (ajout/modification avec **photo**, **suppression sécurisée**), maintenances,
  **mon historique** (locations gérées + factures).
- **Administrateur** : tableau de bord (CA par mois et par catégorie), **toutes les locations** + factures,
  **CRUD utilisateurs** (créer agent/admin, modifier, désactiver, supprimer si aucun historique),
  **CRUD catégories**, paramètres (TVA, pénalités), modèles IA (entraînement, métriques).

## Sécurité
Mots de passe BCrypt, session, rôle vérifié par `AuthInterceptor`, requêtes HQL paramétrées,
JSP sans scriptlet (JSTL/EL, `c:out`). Actions sensibles (suppressions, modification de comptes) :
POST obligatoire + jeton anti-CSRF (`BaseAction.verifierRequeteSecurisee`). La suppression d'un véhicule
demande de retaper son immatriculation et est refusée s'il est loué ou a un historique.

## Bonus Spring Boot
Le dossier `spring-boot-flotte/` porte le module flotte sur Spring Boot + Spring Data JPA en réutilisant
les entités et l'interface `IVehiculeMetier` (voir `spring-boot-flotte/README.md`).

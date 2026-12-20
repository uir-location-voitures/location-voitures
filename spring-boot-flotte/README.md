# Bonus : module « gestion de la flotte » en Spring Boot

Ce module porte la gestion de la flotte sur **Spring Boot 2.7 + Spring Data JPA**,
en **réutilisant** le code du projet principal (pas de copie) :

| Réutilisé depuis `../src/main/java` | Nouveau dans ce module |
|---|---|
| Entités `ma.uir.awd.model.*` (même mapping, même base MySQL) | `VehiculeMetierSpringImpl implements IVehiculeMetier` (@Service, @Transactional) |
| Interface métier `ma.uir.awd.metier.IVehiculeMetier` | Repositories Spring Data JPA (`VehiculeRepository`, `MaintenanceRepository`, …) |
| `MetierException`, `StockagePhotos` | API REST `/api/vehicules` + page `index.html` |

Le `pom.xml` ajoute `../src/main/java` comme dossier de sources (build-helper-maven-plugin)
et ne compile que les entités et les interfaces métier listées (maven-compiler-plugin `<includes>`).

## Lancer
1. Démarrer MySQL (XAMPP). Vérifier le port dans `src/main/resources/application.properties` (3307 ou 3306).
2. Dans ce dossier : `mvn spring-boot:run`
3. Ouvrir http://localhost:8081 (page de démo) ou http://localhost:8081/api/vehicules (JSON).

L'application Struts (Tomcat, port 8080) et ce module (port 8081) peuvent tourner en même temps
sur la même base.

## API
| Méthode | URL | Rôle |
|---|---|---|
| GET | `/api/vehicules?categorieId=&carburant=&boite=&prixMin=&prixMax=&debut=&fin=` | catalogue filtré (disponibles sur la période) |
| GET | `/api/vehicules/{id}` | détail |
| POST | `/api/vehicules` | ajouter (JSON) |
| PUT | `/api/vehicules/{id}` | modifier (JSON) |
| DELETE | `/api/vehicules/{id}?confirmation=IMMATRICULATION` | suppression sécurisée (mêmes règles que Struts) |
| GET | `/api/vehicules/{id}/maintenances` | carnet de maintenance |
| GET | `/api/vehicules/{id}/disponibilite?debut=&fin=` | disponibilité sur une période |
| GET | `/api/vehicules/{id}/photo` | photo du véhicule |

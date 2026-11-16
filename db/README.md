# Base de données — Location de voitures

Ordre d'import (MySQL 8, base de développement uniquement : schema.sql supprime les tables existantes) :

    mysql -u root -p < schema.sql
    mysql -u root -p location_voitures < seed.sql
    mysql -u root -p location_voitures < verifications.sql

Sous Windows avec MySQL Workbench : File > Run SQL Script, dans le même ordre.

Contenu de seed.sql (graine 42, reproductible) :
- 1 500 clients, 8 agents, 1 administrateur (créé par schema.sql)
- 45 véhicules, ~330 maintenances
- ~4 900 réservations de novembre 2024 à fin décembre 2026, dont ~4 100 locations terminées
- factures calculées comme FacturationMetierImpl (TVA 20 %, pénalité +50 % par jour de retard)

Comptes de test : clients et agents = leur email (table utilisateur) avec
client123 / agent123 ; administrateur = admin@agence.ma / admin123.

Pour régénérer les données (Python 3) :

    pip install bcrypt
    python generer_donnees.py

Les colonnes risque_non_honoree (reservation) et risque_retard (location)
restent NULL : l'application les remplit après le premier entraînement des modèles.

-- =====================================================================
--  Vérifications après import de schema.sql puis seed.sql
--  mysql -u root -p location_voitures < verifications.sql
--  Chaque requête « problème » doit renvoyer 0.
-- =====================================================================
USE location_voitures;

-- 1. Volumes
SELECT 'clients' AS element, COUNT(*) AS total FROM client
UNION ALL SELECT 'agents', COUNT(*) FROM agent
UNION ALL SELECT 'administrateurs', COUNT(*) FROM administrateur
UNION ALL SELECT 'vehicules', COUNT(*) FROM vehicule
UNION ALL SELECT 'maintenances', COUNT(*) FROM maintenance
UNION ALL SELECT 'reservations', COUNT(*) FROM reservation
UNION ALL SELECT 'locations terminees', COUNT(*) FROM location WHERE statut = 'TERMINEE'
UNION ALL SELECT 'locations en cours', COUNT(*) FROM location WHERE statut = 'EN_COURS'
UNION ALL SELECT 'factures', COUNT(*) FROM facture;

-- 2. Période couverte (au moins deux ans)
SELECT MIN(date_debut) AS premiere_reservation, MAX(date_debut) AS derniere_reservation,
       DATEDIFF(MAX(date_debut), MIN(date_debut)) AS jours_couverts
FROM reservation;

-- 3. Répartition des statuts de réservation
SELECT statut, COUNT(*) AS nb FROM reservation GROUP BY statut ORDER BY nb DESC;

-- 4. Problème : chevauchement de réservations actives sur un même véhicule (doit être 0)
SELECT COUNT(*) AS chevauchements
FROM reservation a
JOIN reservation b ON a.vehicule_id = b.vehicule_id AND a.id < b.id
WHERE a.statut IN ('EN_ATTENTE', 'CONFIRMEE', 'CONVERTIE')
  AND b.statut IN ('EN_ATTENTE', 'CONFIRMEE', 'CONVERTIE')
  AND a.date_debut < b.date_fin AND a.date_fin > b.date_debut;

-- 5. Problème : client au-delà de la limite de réservations en cours (doit être 0)
SELECT COUNT(*) AS clients_au_dela_limite FROM (
  SELECT client_id FROM reservation
  WHERE statut IN ('EN_ATTENTE', 'CONFIRMEE')
  GROUP BY client_id
  HAVING COUNT(*) > (SELECT max_reservations_en_cours FROM parametres LIMIT 1)
) t;

-- 6. Problème : facture dont le TTC ne correspond pas au calcul (doit être 0)
SELECT COUNT(*) AS factures_incoherentes
FROM facture f
JOIN location l ON l.id = f.location_id
JOIN reservation r ON r.id = l.reservation_id
JOIN vehicule v ON v.id = r.vehicule_id
WHERE f.montant_location <> f.nb_jours * v.tarif_journalier
   OR f.montant_ht <> f.montant_location + f.montant_equipements + f.penalites_retard
   OR f.montant_ttc <> f.montant_ht + f.montant_tva;

-- 7. Problème : statut du véhicule incohérent avec une location en cours (doit être 0)
SELECT COUNT(*) AS vehicules_incoherents
FROM location l
JOIN reservation r ON r.id = l.reservation_id
JOIN vehicule v ON v.id = r.vehicule_id
WHERE l.statut = 'EN_COURS' AND v.statut <> 'LOUE';

-- 8. Problème : réservation créée avant l'inscription du client (doit être 0)
SELECT COUNT(*) AS reservations_avant_inscription
FROM reservation r JOIN utilisateur u ON u.id = r.client_id
WHERE r.date_creation < u.date_creation;

-- 9. Données pour les modèles IA
SELECT ROUND(100 * AVG(statut IN ('ANNULEE', 'EXPIREE')), 1) AS pct_non_honorees
FROM reservation WHERE statut IN ('CONVERTIE', 'ANNULEE', 'EXPIREE');
SELECT ROUND(100 * AVG(jours_retard > 0), 1) AS pct_retards FROM facture;

-- 10. Locations en retard aujourd'hui (signal rouge de l'interface)
SELECT l.id, v.immatriculation, l.date_retour_prevue, DATEDIFF(CURRENT_DATE, l.date_retour_prevue) AS jours_de_retard
FROM location l JOIN reservation r ON r.id = l.reservation_id JOIN vehicule v ON v.id = r.vehicule_id
WHERE l.statut = 'EN_COURS' AND l.date_retour_prevue < CURRENT_DATE;

-- 11. Chiffre d'affaires TTC par mois (tableau de bord)
SELECT DATE_FORMAT(date_emission, '%Y-%m') AS mois, SUM(montant_ttc) AS ca_ttc
FROM facture GROUP BY mois ORDER BY mois;

#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Projet JEE 2026/2027 — Agence de location de voitures
Générateur de données de peuplement (seed.sql)

Produit un historique réaliste de deux ans pour MySQL :
  - 1 500 clients, 8 agents (l'administrateur est créé par schema.sql)
  - 45 véhicules répartis dans les 5 catégories de schema.sql
  - environ 3 000 réservations, dont plus de 1 000 locations terminées
  - maintenances, équipements, factures calculées comme FacturationMetierImpl

Les données contiennent des tendances que les deux modèles IA peuvent apprendre :
  - FIABILITE : les clients « risqués », les réservations faites longtemps à
    l'avance et les clients sans historique sont plus souvent annulés,
    expirés ou refusés ;
  - RETARD : les clients risqués, les jeunes conducteurs, les longues
    locations et l'été donnent plus de retours en retard ;
  - KILOMETRAGE : les clients risqués sous-estiment leur kilométrage.

Utilisation :
    python3 generer_donnees.py            -> écrit seed.sql à côté du script
    mysql -u root -p location_voitures < schema.sql
    mysql -u root -p location_voitures < seed.sql

Le script est reproductible (graine fixe) et vérifie lui-même les contraintes
du schéma avant d'écrire le fichier.
"""

import os
import random
import unicodedata
from datetime import date, datetime, timedelta
from decimal import Decimal, ROUND_HALF_UP

import bcrypt

# ---------------------------------------------------------------------------
# Paramètres de génération
# ---------------------------------------------------------------------------
GRAINE = 42
DEBUT = date(2024, 11, 1)          # début de l'historique (2 ans)
AUJOURDHUI = date(2026, 11, 16)    # date de référence de la base
HORIZON = AUJOURDHUI + timedelta(days=40)   # réservations futures jusqu'à J+40

NB_CLIENTS = 1500
NB_AGENTS = 8
MAX_LOCATIONS_EN_RETARD_ACTUELLES = 2   # pour démontrer le signal rouge
MAX_MAINTENANCES_EN_COURS = 2

TAUX_TVA = Decimal("0.20")             # identiques à la ligne de parametres
TAUX_PENALITE = Decimal("0.50")
MAX_RESERVATIONS_EN_COURS = 2

MDP_CLIENT = "client123"
MDP_AGENT = "agent123"

random.seed(GRAINE)


def hacher(mdp):
    """Hash BCrypt avec le préfixe $2a$ (compatible jBCrypt 0.4)."""
    h = bcrypt.hashpw(mdp.encode(), bcrypt.gensalt(10)).decode()
    return "$2a$" + h[4:]


HASH_CLIENT = hacher(MDP_CLIENT)
HASH_AGENT = hacher(MDP_AGENT)

# ---------------------------------------------------------------------------
# Référentiels
# ---------------------------------------------------------------------------
PRENOMS_H = ["Mohammed", "Youssef", "Ahmed", "Omar", "Hamza", "Mehdi", "Anas", "Ayoub",
             "Karim", "Rachid", "Hicham", "Amine", "Ilyas", "Othmane", "Zakaria", "Adil",
             "Said", "Khalid", "Nabil", "Reda", "Ismail", "Soufiane", "Yassine", "Badr",
             "Tarik", "Walid", "Hassan", "Mustapha", "Driss", "Abdelali"]
PRENOMS_F = ["Fatima", "Khadija", "Salma", "Meryem", "Imane", "Hajar", "Sara", "Nora",
             "Zineb", "Asmae", "Houda", "Loubna", "Ghita", "Kenza", "Yasmine", "Amal",
             "Siham", "Nadia", "Rim", "Dounia", "Chaimae", "Oumaima", "Hiba", "Malak",
             "Laila", "Soukaina", "Hanane", "Samira", "Btissam", "Ikram"]
NOMS = ["Alaoui", "Bennani", "Idrissi", "El Amrani", "Tazi", "Berrada", "Chraibi", "Fassi",
        "Benjelloun", "Lahlou", "Kettani", "Sqalli", "Benkirane", "El Mansouri", "Ouazzani",
        "Belhaj", "Ziani", "Rami", "Naciri", "Cherkaoui", "Bouzidi", "El Khatib", "Haddad",
        "Mouline", "Saidi", "Tahiri", "Hajji", "Lamrani", "Benali", "Essafi", "Kabbaj",
        "Amrani", "Filali", "Jabri", "Rachidi", "Skalli", "Zouhair", "Bakkali", "Daoudi",
        "Ghazali", "Hamdaoui", "Jaidi", "Marzouk", "Nejjar", "Ouali", "Slaoui", "Tounsi",
        "Yacoubi", "Zemmouri", "Bouchta"]
VILLES = ["Rabat", "Salé", "Témara", "Casablanca", "Kénitra", "Tanger", "Fès", "Meknès",
          "Marrakech", "Agadir", "Oujda", "Tétouan", "El Jadida", "Mohammedia"]
QUARTIERS = ["Agdal", "Hay Riad", "Hassan", "Souissi", "Océan", "Maârif", "Gauthier",
             "Hay Salam", "Centre-ville", "Bettana", "Les Orangers", "Hay Nahda"]

# Catégories créées par schema.sql (ids 1 à 5, dans l'ordre d'insertion)
CAT_ECO, CAT_COMPACTE, CAT_BERLINE, CAT_SUV, CAT_UTILITAIRE = 1, 2, 3, 4, 5

# (marque, modèle, carburant, boîte, places, tarif MAD/jour, catégorie, nombre)
MODELES = [
    ("Dacia", "Sandero", "ESSENCE", "MANUELLE", 5, 230, CAT_ECO, 4),
    ("Hyundai", "i10", "ESSENCE", "MANUELLE", 5, 210, CAT_ECO, 3),
    ("Kia", "Picanto", "ESSENCE", "AUTOMATIQUE", 5, 250, CAT_ECO, 3),
    ("Renault", "Clio 5", "DIESEL", "MANUELLE", 5, 300, CAT_COMPACTE, 4),
    ("Peugeot", "208", "DIESEL", "MANUELLE", 5, 320, CAT_COMPACTE, 3),
    ("Dacia", "Logan", "DIESEL", "MANUELLE", 5, 280, CAT_COMPACTE, 3),
    ("Toyota", "Yaris Hybrid", "HYBRIDE", "AUTOMATIQUE", 5, 380, CAT_COMPACTE, 2),
    ("Skoda", "Octavia", "DIESEL", "AUTOMATIQUE", 5, 520, CAT_BERLINE, 3),
    ("Toyota", "Corolla", "HYBRIDE", "AUTOMATIQUE", 5, 560, CAT_BERLINE, 2),
    ("Peugeot", "508", "DIESEL", "AUTOMATIQUE", 5, 600, CAT_BERLINE, 2),
    ("Dacia", "Duster", "DIESEL", "MANUELLE", 5, 480, CAT_SUV, 4),
    ("Hyundai", "Tucson", "DIESEL", "AUTOMATIQUE", 5, 700, CAT_SUV, 2),
    ("Kia", "Sportage", "HYBRIDE", "AUTOMATIQUE", 5, 750, CAT_SUV, 2),
    ("Tesla", "Model 3", "ELECTRIQUE", "AUTOMATIQUE", 5, 900, CAT_BERLINE, 1),
    ("Renault", "Kangoo", "DIESEL", "MANUELLE", 2, 420, CAT_UTILITAIRE, 3),
    ("Peugeot", "Partner", "DIESEL", "MANUELLE", 3, 450, CAT_UTILITAIRE, 2),
    ("Fiat", "Doblo", "DIESEL", "MANUELLE", 5, 400, CAT_UTILITAIRE, 2),
]
KM_PAR_JOUR = {CAT_ECO: 110, CAT_COMPACTE: 140, CAT_BERLINE: 190, CAT_SUV: 170, CAT_UTILITAIRE: 130}

# Équipements créés par schema.sql : 1 GPS 30, 2 Siège enfant 25, 3 Conducteur suppl. 50, 4 Chaînes 20
PRIX_EQUIPEMENT = {1: Decimal("30.00"), 2: Decimal("25.00"), 3: Decimal("50.00"), 4: Decimal("20.00")}

COUT_MAINTENANCE = {"VIDANGE": (350, 700), "PNEUS": (1600, 3600), "FREINS": (800, 1800),
                    "REVISION": (1200, 2800), "CARROSSERIE": (900, 5000), "AUTRE": (300, 1500)}

# ---------------------------------------------------------------------------
# Outils
# ---------------------------------------------------------------------------


def ascii_minuscule(txt):
    t = unicodedata.normalize("NFKD", txt).encode("ascii", "ignore").decode()
    return t.lower().replace(" ", "")


def date_aleatoire(a, b):
    return a + timedelta(days=random.randint(0, (b - a).days))


def a_heure(d, h_min, h_max):
    return datetime(d.year, d.month, d.day, random.randint(h_min, h_max), random.choice([0, 15, 30, 45]))


def sql(v):
    if v is None:
        return "NULL"
    if isinstance(v, bool):
        return "TRUE" if v else "FALSE"
    if isinstance(v, (int, Decimal)):
        return str(v)
    if isinstance(v, float):
        return repr(v)
    if isinstance(v, datetime):
        return "'" + v.strftime("%Y-%m-%d %H:%M:%S") + "'"
    if isinstance(v, date):
        return "'" + v.isoformat() + "'"
    return "'" + str(v).replace("\\", "\\\\").replace("'", "''") + "'"


def arrondi(x):
    return Decimal(x).quantize(Decimal("0.01"), rounding=ROUND_HALF_UP)


def saison(d):
    """Intervalle moyen (jours) entre deux locations d'un véhicule selon la période."""
    if d.month in (7, 8) or (d.month == 12 and d.day >= 15) or (d.month == 1 and d.day <= 5):
        return 1.0          # haute saison : été, fêtes de fin d'année
    if d.month in (4, 5, 6, 9, 10):
        return 2.5          # saison moyenne
    return 4.5              # basse saison


# ---------------------------------------------------------------------------
# 1. Utilisateurs
# ---------------------------------------------------------------------------
utilisateurs, clients, agents = [], [], []
prochain_id_utilisateur = 2          # l'administrateur (id 1) vient de schema.sql
emails, permis = set(), set()


def nouvel_email(prenom, nom):
    base = f"{ascii_minuscule(prenom)}.{ascii_minuscule(nom)}"
    n = 0
    while True:
        e = f"{base}{n if n else ''}@exemple.ma"
        if e not in emails:
            emails.add(e)
            return e
        n += 1


def telephone():
    return random.choice(["06", "07"]) + "".join(random.choice("0123456789") for _ in range(8))


for i in range(NB_AGENTS):
    femme = random.random() < 0.5
    prenom = random.choice(PRENOMS_F if femme else PRENOMS_H)
    nom = random.choice(NOMS)
    uid = prochain_id_utilisateur
    prochain_id_utilisateur += 1
    utilisateurs.append(dict(id=uid, nom=nom, prenom=prenom, email=nouvel_email(prenom, nom),
                             mdp=HASH_AGENT, tel=telephone(), actif=True,
                             creation=a_heure(date(2024, 6, 1) + timedelta(days=i * 7), 9, 12)))
    agents.append(dict(id=uid, matricule=f"AGT-{i + 1:03d}"))

SEGMENTS = [("FIABLE", 0.70), ("MOYEN", 0.20), ("RISQUE", 0.10)]
for i in range(NB_CLIENTS):
    femme = random.random() < 0.45
    prenom = random.choice(PRENOMS_F if femme else PRENOMS_H)
    nom = random.choice(NOMS)
    uid = prochain_id_utilisateur
    prochain_id_utilisateur += 1
    naissance = date_aleatoire(date(1962, 1, 1), date(2004, 12, 31))
    date_permis = naissance.replace(year=naissance.year + random.randint(18, 26))
    if date_permis > date(2024, 6, 1):
        date_permis = date_aleatoire(date(2022, 6, 1), date(2024, 6, 1))
    while True:
        numero = f"{random.randint(1, 99):02d}/{random.randint(100000, 999999)}"
        if numero not in permis:
            permis.add(numero)
            break
    # Inscriptions réparties sur l'historique (un peu avant le début pour les anciens clients)
    inscription = date_aleatoire(date(2024, 5, 1), AUJOURDHUI - timedelta(days=5))
    segment = random.choices([s for s, _ in SEGMENTS], [p for _, p in SEGMENTS])[0]
    utilisateurs.append(dict(id=uid, nom=nom, prenom=prenom, email=nouvel_email(prenom, nom),
                             mdp=HASH_CLIENT, tel=telephone(), actif=True,
                             creation=a_heure(inscription, 8, 22)))
    clients.append(dict(id=uid, permis=numero, date_permis=date_permis, naissance=naissance,
                        adresse=f"{random.randint(1, 250)} rue {random.choice(QUARTIERS)}, {random.choice(VILLES)}",
                        inscription=inscription, segment=segment,
                        # activité : quelques clients fidèles, beaucoup d'occasionnels
                        poids=random.lognormvariate(0, 1.4)))

# ---------------------------------------------------------------------------
# 2. Véhicules
# ---------------------------------------------------------------------------
vehicules = []
immatriculations = set()
vid = 1
for marque, modele, carb, boite, places, tarif, cat, nb in MODELES:
    for _ in range(nb):
        while True:
            imm = f"{random.randint(10000, 99999)}-{random.choice('ABDHW')}-{random.choice([1, 6, 8, 23, 33, 40])}"
            if imm not in immatriculations:
                immatriculations.add(imm)
                break
        vehicules.append(dict(id=vid, imm=imm, cat=cat, marque=marque, modele=modele, carb=carb, boite=boite,
                              places=places, tarif=Decimal(tarif), km=random.randint(4000, 60000),
                              km_derniere_maint=0, photo=f"vehicules/{vid}.jpg",
                              statut="DISPONIBLE", bloque=False))
        vehicules[-1]["km_derniere_maint"] = vehicules[-1]["km"]
        vid += 1

# ---------------------------------------------------------------------------
# 3. Simulation de l'historique, véhicule par véhicule
# ---------------------------------------------------------------------------
reservations, res_equip, locations, factures, maintenances = [], [], [], [], []
en_cours_par_client = {}        # réservations EN_ATTENTE/CONFIRMEE actuelles par client
historique_client = {}          # nb de locations terminées (pour la tendance « sans historique »)
nb_retards_actuels = 0
nb_maint_en_cours = 0


def choisir_client(date_creation, futur):
    eligibles = [c for c in clients if c["inscription"] <= date_creation]
    if futur:
        eligibles = [c for c in eligibles if en_cours_par_client.get(c["id"], 0) < MAX_RESERVATIONS_EN_COURS]
    return random.choices(eligibles, [c["poids"] for c in eligibles])[0]


def age(c, d):
    return d.year - c["naissance"].year - ((d.month, d.day) < (c["naissance"].month, c["naissance"].day))


def duree_location():
    r = random.random()
    if r < 0.40:
        return random.randint(1, 3)
    if r < 0.80:
        return random.randint(4, 7)
    if r < 0.97:
        return random.randint(8, 14)
    return random.randint(15, 21)


def equipements(d_debut):
    if random.random() > 0.30:
        return []
    choix = [1, 2, 3] + ([4] if d_debut.month in (12, 1, 2) else [])
    poids = [0.5, 0.25, 0.2] + ([0.15] if d_debut.month in (12, 1, 2) else [])
    k = 1 if random.random() < 0.75 else 2
    out = set()
    while len(out) < k:
        out.add(random.choices(choix, poids)[0])
    return sorted(out)


rid = 1
for v in vehicules:
    t = DEBUT + timedelta(days=random.randint(0, 6))
    while t < HORIZON and not v["bloque"]:
        # --- Maintenance tous les ~10 000 km (ou rarement, carrosserie) ---
        if (v["km"] - v["km_derniere_maint"] > 10000 or random.random() < 0.02) and t <= AUJOURDHUI:
            type_m = random.choices(list(COUT_MAINTENANCE), [0.45, 0.12, 0.13, 0.15, 0.08, 0.07])[0]
            duree_m = random.randint(1, 4)
            fin_m = t + timedelta(days=duree_m)
            cout = arrondi(random.randint(*COUT_MAINTENANCE[type_m]))
            if fin_m > AUJOURDHUI and nb_maint_en_cours < MAX_MAINTENANCES_EN_COURS:
                maintenances.append(dict(v=v["id"], debut=t, fin=None, type=type_m, cout=cout,
                                         km=v["km"], desc=f"{type_m.capitalize()} en cours"))
                v["statut"], v["bloque"] = "EN_MAINTENANCE", True
                nb_maint_en_cours += 1
                break
            if fin_m > AUJOURDHUI:
                fin_m = AUJOURDHUI
                if fin_m <= t:
                    t = AUJOURDHUI + timedelta(days=1)
                    continue
            maintenances.append(dict(v=v["id"], debut=t, fin=fin_m, type=type_m, cout=cout,
                                     km=v["km"], desc=f"{type_m.capitalize()} périodique"))
            v["km_derniere_maint"] = v["km"]
            t = fin_m
            continue

        debut = t + timedelta(days=int(random.expovariate(1 / saison(t))))
        duree = duree_location()
        fin = debut + timedelta(days=duree)
        if debut >= HORIZON:
            break

        delai = int(random.expovariate(1 / 8))           # réservation faite 0 à ~40 j avant
        creation_j = min(debut - timedelta(days=delai), AUJOURDHUI)
        futur = debut > AUJOURDHUI
        c = choisir_client(creation_j, futur)
        if creation_j < c["inscription"]:
            creation_j = c["inscription"]
        creation = a_heure(creation_j, 8, 22)
        compte = next(u for u in utilisateurs if u["id"] == c["id"])["creation"]
        if creation <= compte:                           # réservation après l'inscription
            creation = compte + timedelta(minutes=random.randint(5, 90))
        if creation.date() > debut:                      # sécurité
            creation = a_heure(debut, 8, 9)

        km_estime = max(50, int(round(KM_PAR_JOUR[v["cat"]] * duree * random.uniform(0.6, 1.4), -1)))
        equips = equipements(debut)
        r = dict(id=rid, client=c["id"], v=v["id"], creation=creation, debut=debut, fin=fin,
                 km_estime=km_estime, statut=None, agent=None, traitement=None, motif=None)
        rid += 1

        if futur:
            # Réservations à venir : en attente si récentes, sinon déjà confirmées
            if creation_j >= AUJOURDHUI - timedelta(days=3) and random.random() < 0.6:
                r["statut"] = "EN_ATTENTE"
            else:
                r["statut"] = "CONFIRMEE"
                r["agent"] = random.choice(agents)["id"]
                r["traitement"] = min(creation + timedelta(hours=random.randint(1, 20)),
                                      datetime(AUJOURDHUI.year, AUJOURDHUI.month, AUJOURDHUI.day, 8, 0))
            en_cours_par_client[c["id"]] = en_cours_par_client.get(c["id"], 0) + 1
            reservations.append(r)
            res_equip += [(r["id"], e) for e in equips]
            t = fin
            continue

        # --- Réservation passée : honorée ou non ? (cible du modèle FIABILITE) ---
        delai_reel = max(0, (debut - creation.date()).days)
        p_non = {"FIABLE": 0.02, "MOYEN": 0.07, "RISQUE": 0.18}[c["segment"]]
        p_non += 0.012 * min(delai_reel, 30)              # plus on réserve tôt, plus on renonce
        if historique_client.get(c["id"], 0) == 0:
            p_non += 0.10                                  # client sans historique
        if km_estime / duree > 170:
            p_non += 0.10                                  # kilométrage déclaré élevé
        if age(c, debut) < 30:
            p_non += 0.08
        if v["tarif"] >= 500:
            p_non += 0.08                                  # véhicules chers
        if debut.weekday() >= 4:
            p_non += 0.06                                  # départs vendredi-dimanche
        p_non = min(p_non, 0.90)

        traitement = creation + timedelta(hours=random.randint(1, 30))
        if traitement.date() >= debut:
            traitement = creation + timedelta(minutes=random.randint(10, 120))

        if random.random() < p_non:
            issue = random.choices(["REFUSEE", "ANNULEE", "EXPIREE"],
                                   [0.45 if c["segment"] == "RISQUE" else 0.15, 0.55, 0.30])[0]
            r["statut"] = issue
            if issue == "REFUSEE":
                r["agent"], r["traitement"] = random.choice(agents)["id"], traitement
                r["motif"] = random.choice(["Réservations multiples suspectes", "Client injoignable",
                                            "Kilométrage estimé incohérent", "Historique d'annulations"])
            elif issue == "EXPIREE" or random.random() < 0.5:
                r["agent"], r["traitement"] = random.choice(agents)["id"], traitement
            reservations.append(r)
            res_equip += [(r["id"], e) for e in equips]
            continue                         # la période est libérée : t ne bouge pas

        # --- Réservation honorée : location ---
        r["statut"] = "CONVERTIE"
        r["agent"], r["traitement"] = random.choice(agents)["id"], traitement
        reservations.append(r)
        res_equip += [(r["id"], e) for e in equips]

        depart = a_heure(debut, 8, 12)
        if depart < r["traitement"]:
            depart = r["traitement"] + timedelta(hours=1)
        km_depart = v["km"]
        l = dict(id=len(locations) + 1, res=r["id"], agent=random.choice(agents)["id"], depart=depart,
                 km_depart=km_depart, carb_depart=random.choice([100, 100, 100, 90, 75]),
                 prevue=fin, retour=None, km_retour=None, carb_retour=None, statut="EN_COURS")

        # Retard ? (cible du modèle RETARD)
        p_retard = {"FIABLE": 0.04, "MOYEN": 0.14, "RISQUE": 0.32}[c["segment"]]
        if duree >= 8:
            p_retard += 0.15
        if debut.month in (7, 8):
            p_retard += 0.12
        if age(c, debut) < 25:
            p_retard += 0.12
        if fin.weekday() == 6:
            p_retard += 0.10
        if age(c, debut) < 25 and duree >= 8:
            p_retard += 0.10
        jours_retard = 0
        if random.random() < p_retard:
            jours_retard = random.choices([1, 2, 3, 4, 5], [0.55, 0.25, 0.1, 0.06, 0.04])[0]
        date_retour = fin + timedelta(days=jours_retard)

        if fin > AUJOURDHUI or (date_retour > AUJOURDHUI and nb_retards_actuels < MAX_LOCATIONS_EN_RETARD_ACTUELLES
                                and fin < AUJOURDHUI):
            # Location toujours en cours aujourd'hui (normale ou en retard)
            if fin <= AUJOURDHUI:
                nb_retards_actuels += 1
                v["bloque"] = True       # règle : pas de nouvelle réservation tant qu'elle n'est pas rendue
            locations.append(l)
            v["statut"] = "LOUE"
            t = fin
            if v["bloque"]:
                break
            continue

        if date_retour > AUJOURDHUI:     # retard qui dépasserait aujourd'hui : on le ramène
            jours_retard = max(0, (AUJOURDHUI - fin).days)
            date_retour = fin + timedelta(days=jours_retard)

        facteur = {"FIABLE": (0.75, 1.15), "MOYEN": (0.85, 1.35), "RISQUE": (1.10, 1.90)}[c["segment"]]
        km_parcourus = max(10, int(km_estime * random.uniform(*facteur)))
        l["retour"] = a_heure(date_retour, 8, 18)
        if l["retour"] <= l["depart"]:
            l["retour"] = l["depart"] + timedelta(hours=random.randint(2, 8))
        l["km_retour"] = km_depart + km_parcourus
        l["carb_retour"] = random.randint(15, 100)
        l["statut"] = "TERMINEE"
        locations.append(l)
        v["km"] = l["km_retour"]
        historique_client[c["id"]] = historique_client.get(c["id"], 0) + 1

        # Facture (même calcul que FacturationMetierImpl)
        nb_jours = duree
        montant_loc = arrondi(nb_jours * v["tarif"])
        montant_eq = arrondi(nb_jours * sum(PRIX_EQUIPEMENT[e] for e in equips))
        penalites = arrondi(jours_retard * v["tarif"] * (1 + TAUX_PENALITE))
        ht = arrondi(montant_loc + montant_eq + penalites)
        tva = arrondi(ht * TAUX_TVA)
        factures.append(dict(loc=l["id"], emission=l["retour"] + timedelta(minutes=random.randint(5, 40)),
                             nb_jours=nb_jours, m_loc=montant_loc, m_eq=montant_eq, retard=jours_retard,
                             penalites=penalites, tva_taux=TAUX_TVA, ht=ht, tva=tva, ttc=arrondi(ht + tva)))
        t = l["retour"].date()

for v in vehicules:
    if v["statut"] == "DISPONIBLE" and any(l["statut"] == "EN_COURS" and
                                           next(r for r in reservations if r["id"] == l["res"])["v"] == v["id"]
                                           for l in locations):
        v["statut"] = "LOUE"

# Numéros de facture dans l'ordre chronologique d'émission
factures.sort(key=lambda f: f["emission"])
compteur = {}
for i, f in enumerate(factures, 1):
    f["id"] = i
    a = f["emission"].year
    compteur[a] = compteur.get(a, 0) + 1
    f["numero"] = f"FAC-{a}-{compteur[a]:06d}"

# ---------------------------------------------------------------------------
# 4. Vérifications (mêmes règles que schema.sql et la couche métier)
# ---------------------------------------------------------------------------
res_par_id = {r["id"]: r for r in reservations}
assert 1000 <= NB_CLIENTS <= 2000
assert all(r["debut"] < r["fin"] and r["km_estime"] > 0 for r in reservations)
assert all(r["creation"].date() <= r["debut"] or r["statut"] in ("EN_ATTENTE",) for r in reservations)
assert all((r["agent"] is None) == (r["traitement"] is None) for r in reservations)
comptes = {u["id"]: u["creation"] for u in utilisateurs}
assert all(r["creation"] > comptes[r["client"]] for r in reservations)
assert len({v["imm"] for v in vehicules}) == len(vehicules)
assert all(r["agent"] is not None for r in reservations if r["statut"] in ("CONFIRMEE", "REFUSEE", "CONVERTIE", "EXPIREE"))
assert all(r["agent"] is None for r in reservations if r["statut"] == "EN_ATTENTE")
for v in vehicules:
    actives = sorted([r for r in reservations if r["v"] == v["id"] and r["statut"] in ("EN_ATTENTE", "CONFIRMEE", "CONVERTIE")],
                     key=lambda r: r["debut"])
    for a, b in zip(actives, actives[1:]):
        assert a["fin"] <= b["debut"], f"chevauchement véhicule {v['id']}"
for l in locations:
    r = res_par_id[l["res"]]
    assert r["statut"] == "CONVERTIE"
    assert 0 <= l["carb_depart"] <= 100
    if l["statut"] == "TERMINEE":
        assert l["retour"] is not None and l["km_retour"] >= l["km_depart"] and 0 <= l["carb_retour"] <= 100
        assert l["retour"] > l["depart"]
    else:
        assert l["retour"] is None and l["km_retour"] is None
assert len({l["res"] for l in locations}) == len(locations)
for c_id, n in en_cours_par_client.items():
    assert n <= MAX_RESERVATIONS_EN_COURS
assert all(m["fin"] is None or m["fin"] > m["debut"] for m in maintenances)
assert all(f["ttc"] == f["ht"] + f["tva"] and f["nb_jours"] >= 1 for f in factures)
nb_terminees = sum(1 for l in locations if l["statut"] == "TERMINEE")
assert nb_terminees >= 1000, nb_terminees
assert min(r["debut"] for r in reservations) <= DEBUT + timedelta(days=15)

# ---------------------------------------------------------------------------
# 5. Écriture de seed.sql
# ---------------------------------------------------------------------------


def inserts(table, colonnes, lignes, taille=400):
    out = []
    for i in range(0, len(lignes), taille):
        bloc = lignes[i:i + taille]
        valeurs = ",\n".join("(" + ", ".join(sql(x) for x in ligne) + ")" for ligne in bloc)
        out.append(f"INSERT INTO {table} ({', '.join(colonnes)}) VALUES\n{valeurs};\n")
    return "".join(out)


fichier = os.path.join(os.path.dirname(os.path.abspath(__file__)), "seed.sql")
with open(fichier, "w", encoding="utf-8") as f:
    f.write(f"""-- =====================================================================
--  Données de peuplement — généré par generer_donnees.py (graine {GRAINE})
--  À importer APRÈS schema.sql :
--      mysql -u root -p location_voitures < seed.sql
--  Période : {DEBUT} -> {AUJOURDHUI} (+ réservations futures jusqu'au {HORIZON})
--  Comptes de test : clients  = <email>  / {MDP_CLIENT}
--                    agents   = <email>  / {MDP_AGENT}   (voir table utilisateur)
--                    admin    = admin@agence.ma / admin123
--  Les colonnes risque_non_honoree et risque_retard restent NULL :
--  elles seront remplies par l'application après le premier entraînement.
-- =====================================================================

USE location_voitures;
SET NAMES utf8mb4;
START TRANSACTION;

""")
    f.write(inserts("utilisateur", ["id", "nom", "prenom", "email", "mot_de_passe_hache", "telephone", "actif", "date_creation"],
                    [(u["id"], u["nom"], u["prenom"], u["email"], u["mdp"], u["tel"], u["actif"], u["creation"]) for u in utilisateurs]))
    f.write(inserts("agent", ["id", "matricule"], [(a["id"], a["matricule"]) for a in agents]))
    f.write(inserts("client", ["id", "numero_permis", "date_permis", "date_naissance", "adresse"],
                    [(c["id"], c["permis"], c["date_permis"], c["naissance"], c["adresse"]) for c in clients]))
    f.write(inserts("vehicule", ["id", "categorie_id", "marque", "modele", "immatriculation", "carburant", "boite_vitesse",
                                 "nb_places", "tarif_journalier", "kilometrage", "photo", "statut"],
                    [(v["id"], v["cat"], v["marque"], v["modele"], v["imm"], v["carb"], v["boite"], v["places"],
                      arrondi(v["tarif"]), v["km"], v["photo"], v["statut"]) for v in vehicules]))
    f.write(inserts("maintenance", ["vehicule_id", "date_debut", "date_fin", "type_maintenance", "cout", "kilometrage", "description"],
                    [(m["v"], m["debut"], m["fin"], m["type"], m["cout"], m["km"], m["desc"]) for m in maintenances]))
    f.write(inserts("reservation", ["id", "client_id", "vehicule_id", "date_creation", "date_debut", "date_fin", "km_estime",
                                    "risque_non_honoree", "statut", "agent_id", "date_traitement", "motif_refus"],
                    [(r["id"], r["client"], r["v"], r["creation"], r["debut"], r["fin"], r["km_estime"], None,
                      r["statut"], r["agent"], r["traitement"], r["motif"]) for r in reservations]))
    f.write(inserts("reservation_equipement", ["reservation_id", "equipement_id"], res_equip))
    f.write(inserts("location", ["id", "reservation_id", "agent_id", "date_depart", "km_depart", "carburant_depart",
                                 "date_retour_prevue", "date_retour_effective", "km_retour", "carburant_retour",
                                 "risque_retard", "statut"],
                    [(l["id"], l["res"], l["agent"], l["depart"], l["km_depart"], l["carb_depart"], l["prevue"],
                      l["retour"], l["km_retour"], l["carb_retour"], None, l["statut"]) for l in locations]))
    f.write(inserts("facture", ["id", "location_id", "numero", "date_emission", "nb_jours", "montant_location",
                                "montant_equipements", "jours_retard", "penalites_retard", "taux_tva",
                                "montant_ht", "montant_tva", "montant_ttc"],
                    [(x["id"], x["loc"], x["numero"], x["emission"], x["nb_jours"], x["m_loc"], x["m_eq"], x["retard"],
                      x["penalites"], Decimal("0.2000"), x["ht"], x["tva"], x["ttc"]) for x in factures]))
    f.write("\nCOMMIT;\n")

# ---------------------------------------------------------------------------
# 6. Résumé
# ---------------------------------------------------------------------------
from collections import Counter

statuts = Counter(r["statut"] for r in reservations)
passees = [r for r in reservations if r["statut"] in ("CONVERTIE", "ANNULEE", "EXPIREE")]
non_honorees = sum(1 for r in passees if r["statut"] in ("ANNULEE", "EXPIREE"))
terminees = [l for l in locations if l["statut"] == "TERMINEE"]
en_retard = sum(1 for x in factures if x["retard"] > 0)
print(f"seed.sql écrit : {fichier}")
print(f"  clients {len(clients)}, agents {len(agents)}, véhicules {len(vehicules)}, maintenances {len(maintenances)}")
print(f"  réservations {len(reservations)} : {dict(statuts)}")
print(f"  locations {len(locations)} (terminées {len(terminees)}, en cours {len(locations) - len(terminees)}, "
      f"dont en retard aujourd'hui {nb_retards_actuels})")
print(f"  factures {len(factures)}, CA TTC {sum(x['ttc'] for x in factures):,.2f} MAD")
print(f"  cible FIABILITE : {non_honorees / len(passees):.1%} de réservations non honorées")
print(f"  cible RETARD    : {en_retard / len(factures):.1%} de retours en retard")
for seg in ("FIABLE", "MOYEN", "RISQUE"):
    ids = {c["id"] for c in clients if c["segment"] == seg}
    p = [r for r in passees if r["client"] in ids]
    fr = [x for x in factures if res_par_id[next(l for l in terminees if l["id"] == x["loc"])["res"]]["client"] in ids]
    print(f"    {seg:7s} non honorées {sum(r['statut'] != 'CONVERTIE' for r in p) / max(1, len(p)):.0%}, "
          f"retards {sum(x['retard'] > 0 for x in fr) / max(1, len(fr)):.0%}")
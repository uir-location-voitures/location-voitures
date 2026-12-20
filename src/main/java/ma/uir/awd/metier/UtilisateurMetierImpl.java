package ma.uir.awd.metier;

import ma.uir.awd.dao.IUtilisateurDao;
import ma.uir.awd.dao.UtilisateurDaoImpl;
import ma.uir.awd.model.Administrateur;
import ma.uir.awd.model.Agent;
import ma.uir.awd.model.Utilisateur;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class UtilisateurMetierImpl implements IUtilisateurMetier {

    private final IUtilisateurDao utilisateurDao;

    public UtilisateurMetierImpl() {
        this(new UtilisateurDaoImpl());
    }

    public UtilisateurMetierImpl(IUtilisateurDao utilisateurDao) {
        this.utilisateurDao = utilisateurDao;
    }

    @Override
    public Utilisateur creer(Utilisateur u, String motDePasse) {
        if (u == null || estVide(u.getNom()) || estVide(u.getPrenom()) || estVide(u.getEmail())) {
            throw new MetierException("Nom, prénom et email sont obligatoires.");
        }
        if (motDePasse == null || motDePasse.length() < AuthMetierImpl.LONGUEUR_MOT_DE_PASSE_MINIMUM) {
            throw new MetierException("Le mot de passe doit contenir au moins "
                    + AuthMetierImpl.LONGUEUR_MOT_DE_PASSE_MINIMUM + " caractères.");
        }
        String email = u.getEmail().trim().toLowerCase();
        if (utilisateurDao.findByEmail(email) != null) {
            throw new MetierException("Un compte existe déjà avec cet email.");
        }
        u.setEmail(email);
        u.definirMotDePasse(motDePasse);
        u.setActif(Boolean.TRUE);
        u.setDateCreation(LocalDateTime.now());
        return TransactionMetier.executer(() -> utilisateurDao.save(u));
    }

    @Override
    public Utilisateur modifier(Utilisateur u) {
        if (u == null || u.getId() == null) {
            throw new MetierException("Utilisateur à modifier introuvable.");
        }
        if (estVide(u.getNom()) || estVide(u.getPrenom()) || estVide(u.getEmail())) {
            throw new MetierException("Nom, prénom et email sont obligatoires.");
        }
        String email = u.getEmail().trim().toLowerCase();
        Utilisateur memeEmail = utilisateurDao.findByEmail(email);
        if (memeEmail != null && !memeEmail.getId().equals(u.getId())) {
            throw new MetierException("Cet email est déjà utilisé par un autre compte.");
        }
        return TransactionMetier.executer(() -> {
            Utilisateur existant = chargerOuErreur(u.getId());
            existant.setNom(u.getNom().trim());
            existant.setPrenom(u.getPrenom().trim());
            existant.setEmail(email);
            existant.setTelephone(u.getTelephone());
            if (existant instanceof Agent && u instanceof Agent) {
                String matricule = ((Agent) u).getMatricule();
                if (matricule != null && !matricule.isBlank()) {
                    ((Agent) existant).setMatricule(matricule.trim().toUpperCase());
                }
            }
            if (u.getActif() != null) {
                existant.setActif(u.getActif());
            }
            return existant;
        });
    }

    @Override
    public void changerMotDePasse(Long idUtilisateur, String nouveauMotDePasse) {
        if (nouveauMotDePasse == null || nouveauMotDePasse.length() < AuthMetierImpl.LONGUEUR_MOT_DE_PASSE_MINIMUM) {
            throw new MetierException("Le mot de passe doit contenir au moins "
                    + AuthMetierImpl.LONGUEUR_MOT_DE_PASSE_MINIMUM + " caractères.");
        }
        TransactionMetier.executer(() -> chargerOuErreur(idUtilisateur).definirMotDePasse(nouveauMotDePasse));
    }

    @Override
    public void supprimer(Long idUtilisateur) {
        TransactionMetier.executer(() -> chargerOuErreur(idUtilisateur).setActif(Boolean.FALSE));
    }

    @Override
    public void supprimerDefinitivement(Long idUtilisateur, Long idDemandeur) {
        Utilisateur u = trouver(idUtilisateur);
        if (idUtilisateur.equals(idDemandeur)) {
            throw new MetierException("Vous ne pouvez pas supprimer votre propre compte.");
        }
        if (u instanceof Administrateur && Boolean.TRUE.equals(u.getActif())
                && utilisateurDao.compterAdministrateursActifs() <= 1) {
            throw new MetierException("Impossible de supprimer le dernier administrateur actif.");
        }
        long lignes = utilisateurDao.compterHistorique(idUtilisateur);
        if (lignes > 0) {
            throw new MetierException("Ce compte a un historique (" + lignes + " réservation(s), location(s) "
                    + "ou modèle(s) IA) : il ne peut pas être supprimé définitivement. Désactivez-le.");
        }
        TransactionMetier.executer(() -> utilisateurDao.delete(idUtilisateur));
    }

    @Override
    public long historique(Long idUtilisateur) {
        return utilisateurDao.compterHistorique(idUtilisateur);
    }

    @Override
    public Utilisateur trouver(Long idUtilisateur) {
        Utilisateur u = utilisateurDao.findById(idUtilisateur);
        if (u == null) {
            throw new MetierException("Utilisateur introuvable.");
        }
        return u;
    }

    @Override
    public List<Utilisateur> lister() {
        List<Utilisateur> liste = utilisateurDao.findAll();
        liste.sort(Comparator.comparing(Utilisateur::getNom, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Utilisateur::getPrenom, String.CASE_INSENSITIVE_ORDER));
        return liste;
    }

    /** À appeler dans une transaction : l'entité renvoyée est suivie par Hibernate. */
    private Utilisateur chargerOuErreur(Long id) {
        Utilisateur u = id == null ? null : utilisateurDao.findById(id);
        if (u == null) {
            throw new MetierException("Utilisateur introuvable.");
        }
        return u;
    }

    private static boolean estVide(String s) {
        return s == null || s.isBlank();
    }
}

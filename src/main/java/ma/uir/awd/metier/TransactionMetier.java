package ma.uir.awd.metier;

import ma.uir.awd.dao.HibernateUtil;

import java.util.function.Supplier;

/**
 * Exécute une opération métier dans UNE transaction Hibernate
 * (HibernateUtil.beginTransaction -> DAO -> commitTransaction).
 * Toutes les vérifications et toutes les écritures d'une méthode
 * métier se font donc dans la même transaction : si une règle échoue,
 * rien n'est enregistré (rollbackTransaction).
 */
public final class TransactionMetier {

    private TransactionMetier() {
    }

    public static <T> T executer(Supplier<T> operation) {
        HibernateUtil.beginTransaction();
        T resultat;
        try {
            resultat = operation.get();
        } catch (RuntimeException e) {
            HibernateUtil.rollbackTransaction();
            throw e;
        }
        try {
            HibernateUtil.commitTransaction();
        } catch (RuntimeException e) {
            // Contrainte SQL violée au moment du commit (doublon, clé étrangère...)
            throw new MetierException("L'opération n'a pas pu être enregistrée : "
                    + causeRacine(e), e);
        }
        return resultat;
    }

    public static void executer(Runnable operation) {
        executer(() -> {
            operation.run();
            return null;
        });
    }

    private static String causeRacine(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null && t.getCause() != t) {
            t = t.getCause();
        }
        return t.getMessage();
    }
}

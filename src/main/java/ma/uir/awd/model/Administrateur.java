package ma.uir.awd.model;

import javax.persistence.Entity;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Table;

/** Administrateur du diagramme 04 : super-utilisateur, aucun attribut propre. */
@Entity
@Table(name = "administrateur")
@PrimaryKeyJoinColumn(name = "id")
public class Administrateur extends Utilisateur {


    public Administrateur() {
    }
}

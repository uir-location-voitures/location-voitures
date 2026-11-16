package ma.uir.awd.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Table;

/** Agent du diagramme 04 (hérite d'Utilisateur, table agent). */
@Entity
@Table(name = "agent")
@PrimaryKeyJoinColumn(name = "id")
public class Agent extends Utilisateur {

    @Column(name = "matricule", nullable = false, unique = true, length = 20)
    private String matricule;

    public Agent() {
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }
}

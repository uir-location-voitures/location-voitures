package ma.uir.awd.web;

import ma.uir.awd.metier.VehiculeMetierImpl;
import ma.uir.awd.model.Vehicule;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class VehiculeActionTest {
    @Test
    void distingueAjoutEtModificationApresAttributionId() throws ReflectiveOperationException {
        VehiculeAction action = new VehiculeAction() {
            private final Map<String, Object> sessionTest = new HashMap<>();

            @Override
            protected Map<String, Object> session() {
                return sessionTest;
            }
        };

        // Remplace le service privé uniquement dans cette instance de test.
        Field service = VehiculeAction.class.getDeclaredField("vehiculeMetier");
        service.setAccessible(true);
        service.set(action, new VehiculeMetierImpl() {
            @Override
            public Vehicule ajouter(Vehicule v) {
                assertNull(v.getId());
                v.setId(42L); // Hibernate renseigne le même objet.
                return v;
            }

            @Override
            public Vehicule modifier(Vehicule v) {
                assertEquals(42L, v.getId());
                return v;
            }
        });

        action.setMarque("Dacia");
        action.setModele("Logan");
        action.setNbPlaces("5");
        action.setKilometrage("0");
        action.setTarifJournalier("300");
        assertEquals("success", action.enregistrer());
        assertEquals(42L, action.getId());
        assertEquals("Véhicule ajouté : Dacia Logan.", action.getFlash());

        action.setModele("Sandero");
        assertEquals("success", action.enregistrer());
        assertEquals("Véhicule modifié : Dacia Sandero.", action.getFlash());
    }
}

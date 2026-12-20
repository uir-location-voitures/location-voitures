package ma.uir.awd.metier;

import ma.uir.awd.metier.ml.EvaluateurModele;
import ma.uir.awd.metier.ml.EvaluateurModele.Exemple;
import ma.uir.awd.metier.ml.MetriquesModele;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvaluateurModeleTest {

    @Test
    void laForetBatLaBaselineSurUnMotifConnu() {
        Random rnd = new Random(1);
        List<Exemple> exemples = new ArrayList<>();
        LocalDateTime t = LocalDateTime.of(2025, 1, 1, 0, 0);
        for (int i = 0; i < 1500; i++) {
            double a = rnd.nextDouble() * 10;
            double b = rnd.nextDouble();
            boolean positif = ((a > 5) ^ (b > 0.5))
                    ? rnd.nextDouble() < 0.90
                    : rnd.nextDouble() < 0.05;
            exemples.add(new Exemple(t.plusHours(i), new double[]{a, b}, positif));
        }
        MetriquesModele m = EvaluateurModele.evaluer(exemples, new String[]{"a", "b"}).getMetriques();
        System.out.println(m);
        assertEquals(1200, m.getTailleTrain());
        assertEquals(300, m.getTailleTest());
        assertTrue(m.battBaseline(), "F1 " + m.getF1() + " <= baseline " + m.getF1Baseline());
    }
}
package models;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OptimiserKTest {
    private static final Distance EUCLIDIENNE = new DistanceEuclidienne();

    
    private static Dataframe deuxGroupes() {
        Dataframe df = Outils.dataframe("x");
        for (double v : new double[]{0, 1, 2}) {
            Outils.ref(df, "a", v);
        }
        for (double v : new double[]{10, 11, 12}) {
            Outils.ref(df, "b", v);
        }
        return df;
    }

    @Test
    void trouveLeMeilleurKEtSaPrecision() {
        OptimiserK.Resultat r = OptimiserK.meilleurK(deuxGroupes(), EUCLIDIENNE, false, 1, 5);

        
        assertEquals(1, r.getK());
        assertEquals(1.0, r.getPrecision(), 1e-12);
    }

    @Test
    void precisionsParKDonneLaRobustesseDeChaqueK() {
        // k = 5 : chaque point a 2 voisins de son groupe pour 3 de l'autre, il est toujours mal classé
        double[] p = OptimiserK.precisionsParK(deuxGroupes(), EUCLIDIENNE, false, 1, 5);

        assertEquals(6, p.length);
        assertEquals(1.0, p[1], 1e-12);
        assertEquals(1.0, p[4], 1e-12);
        assertEquals(0.0, p[5], 1e-12);
    }

    @Test
    void aPrecisionEgaleLePlusPetitKGagne() {
        OptimiserK.Resultat r = OptimiserK.meilleurK(deuxGroupes(), EUCLIDIENNE, false, 2, 4);

        assertEquals(2, r.getK());
    }

    @Test
    void unKQuiFaitChuterLaPrecisionEstEvite() {
        OptimiserK.Resultat seulementK5 = OptimiserK.meilleurK(deuxGroupes(), EUCLIDIENNE, false, 5, 5);

        assertEquals(5, seulementK5.getK());
        assertEquals(0.0, seulementK5.getPrecision(), 1e-12);
    }

    @Test
    void lePointEvalueNEstJamaisSonPropreVoisin() {
       
        Dataframe df = Outils.dataframe("x");
        Outils.ref(df, "a", 0);
        Outils.ref(df, "a", 100);
        Outils.ref(df, "b", 10);
        Outils.ref(df, "b", 11);
        Outils.ref(df, "b", 12);

        OptimiserK.Resultat r = OptimiserK.meilleurK(df, EUCLIDIENNE, false, 1, 1);

        assertEquals(0.6, r.getPrecision(), 1e-12);
    }

    @Test
    void lesPointsAjoutesNeSontPasEvalues() {
        Dataframe df = deuxGroupes();
        df.ajouterPoint(Outils.point(df.getOrCreateCategory("b"), 1)); 

        OptimiserK.Resultat r = OptimiserK.meilleurK(df, EUCLIDIENNE, false, 1, 1);

        assertEquals(1.0, r.getPrecision(), 1e-12);
    }

    @Test
    void kMaxEstBorneAuNombreDePointsMoinsUn() {
        OptimiserK.Resultat r = OptimiserK.meilleurK(deuxGroupes(), EUCLIDIENNE, false, 1, 10_000);

        assertTrue(r.getK() >= 1 && r.getK() <= 5);
    }

    @Test
    void laPrecisionEstToujoursEntreZeroEtUn() {
        Random random = new Random(7);
        Dataframe df = Outils.dataframe("a", "b");
        for (int i = 0; i < 30; i++) {
            Outils.ref(df, "c" + random.nextInt(3), random.nextDouble(), random.nextDouble());
        }

        OptimiserK.Resultat r = OptimiserK.meilleurK(df, new DistanceManhattan(), true, 1, 10);

        assertTrue(r.getPrecision() >= 0 && r.getPrecision() <= 1);
    }

    @Test
    void laNormalisationChangeLaPrecisionQuandLesEchellesDifferent() {
        
        Dataframe df = Outils.dataframe("separateur", "bruit");
        Random random = new Random(3);
        for (int i = 0; i < 20; i++) {
            Outils.ref(df, "a", 0, random.nextDouble() * 1000);
            Outils.ref(df, "b", 1, random.nextDouble() * 1000);
        }

        double brut = OptimiserK.meilleurK(df, EUCLIDIENNE, false, 1, 5).getPrecision();
        double normalise = OptimiserK.meilleurK(df, EUCLIDIENNE, true, 1, 5).getPrecision();

        assertEquals(1.0, normalise, 1e-12); 
        assertTrue(brut < normalise);
    }

    // ---------- cohérence avec KnnClassifier ----------

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void identiqueAUnLeaveOneOutRecalculeAvecKnnClassifier(boolean euclidienne, boolean normaliser) {
        Random r = new Random(11);
        int n = 40;
        List<double[]> x = new ArrayList<>();
        List<String> y = new ArrayList<>();
        Dataframe df = Outils.dataframe("a", "b");
        for (int i = 0; i < n; i++) {
            int c = r.nextInt(3);
            double[] v = {c * 25 + r.nextDouble() * 50, c * 250 + r.nextDouble() * 600};
            Outils.ref(df, "c" + c, v);
        }
        for (Point p : df.getPoints()) { 
            x.add(p.getValues());
            y.add(p.getCategory().getNom());
        }
        Distance d = euclidienne ? EUCLIDIENNE : new DistanceManhattan();
        int kMax = 12;

        int[] corrects = new int[kMax + 1];
        for (int i = 0; i < n; i++) {
            Dataframe sans = Outils.dataframe("a", "b");
            for (int j = 0; j < n; j++) {
                if (j != i) {
                    Outils.ref(sans, y.get(j), x.get(j));
                }
            }
            for (int k = 1; k <= kMax; k++) {
                String predit = new KnnClassifier(k, d, normaliser).classify(new RawPoint(x.get(i)), sans).getNom();
                if (predit.equals(y.get(i))) {
                    corrects[k]++;
                }
            }
        }
        int meilleur = 1;
        for (int k = 2; k <= kMax; k++) {
            if (corrects[k] > corrects[meilleur]) {
                meilleur = k;
            }
        }

        OptimiserK.Resultat resultat = OptimiserK.meilleurK(df, d, normaliser, 1, kMax);

        assertEquals(meilleur, resultat.getK());
        assertEquals((double) corrects[meilleur] / n, resultat.getPrecision(), 1e-12);
    }

    // ---------- erreurs ----------

    @Test
    void unIntervalleInvalideEstRefuse() {
        Dataframe df = deuxGroupes();

        assertThrows(IllegalArgumentException.class, () -> OptimiserK.meilleurK(df, EUCLIDIENNE, false, 0, 3));
        assertThrows(IllegalArgumentException.class, () -> OptimiserK.meilleurK(df, EUCLIDIENNE, false, 5, 3));
        assertThrows(IllegalArgumentException.class, () -> OptimiserK.meilleurK(df, EUCLIDIENNE, false, 6, 10)); 
    }

    @Test
    void ilFautAuMoinsDeuxPointsDeReference() {
        Dataframe vide = Outils.dataframe("x");
        Dataframe unSeul = Outils.dataframe("x");
        Outils.ref(unSeul, "a", 1);

        assertThrows(IllegalStateException.class, () -> OptimiserK.meilleurK(vide, EUCLIDIENNE, false, 1, 3));
        assertThrows(IllegalStateException.class, () -> OptimiserK.meilleurK(unSeul, EUCLIDIENNE, false, 1, 3));
    }
}

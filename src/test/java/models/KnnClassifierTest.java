package models;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class KnnClassifierTest {
    private static final Distance EUCLIDIENNE = new DistanceEuclidienne();
    private static final Distance MANHATTAN = new DistanceManhattan();

    private static String classer(Dataframe df, int k, Distance d, boolean normaliser, double... point) {
        return new KnnClassifier(k, d, normaliser).classify(new RawPoint(point), df).getNom();
    }

    
    private static Dataframe droite() {
        Dataframe df = Outils.dataframe("x");
        Outils.ref(df, "a", 0);
        Outils.ref(df, "a", 1);
        Outils.ref(df, "b", 4);
        return df;
    }

    // ---------- comportement de base ----------

    @Test
    void avecK1OnPrendLaCategorieDuPlusProche() {
        Dataframe df = Outils.dataframe("x");
        Outils.ref(df, "a", 0);
        Outils.ref(df, "b", 10);

        assertEquals("a", classer(df, 1, EUCLIDIENNE, false, 2));
        assertEquals("b", classer(df, 1, EUCLIDIENNE, false, 8));
    }

    @Test
    void unPointSurUnPointDeReferencePrendSaCategorie() {
        Dataframe df = Outils.dataframe("x", "y");
        Outils.ref(df, "a", 1, 1);
        Outils.ref(df, "b", 5, 5);

        assertEquals("b", classer(df, 1, EUCLIDIENNE, false, 5, 5));
        assertEquals("b", classer(df, 1, EUCLIDIENNE, true, 5, 5));
    }

    @Test
    void laMajoriteDesKVoisinsBatLePlusProche() {
        Dataframe df = droite(); 

        assertEquals("b", classer(df, 1, EUCLIDIENNE, false, 3));
        assertEquals("a", classer(df, 3, EUCLIDIENNE, false, 3));
    }

    @Test
    void enCasDEgaliteLeVoisinLePlusProcheTranche() {
        Dataframe df = Outils.dataframe("x");
        Outils.ref(df, "a", 0);
        Outils.ref(df, "b", 10);

        assertEquals("a", classer(df, 2, EUCLIDIENNE, false, 3));
        assertEquals("b", classer(df, 2, EUCLIDIENNE, false, 7));
    }

    @Test
    void unKTropGrandEstBorneAuNombreDePoints() {
        Dataframe df = droite();

        assertEquals("a", classer(df, 1000, EUCLIDIENNE, false, 3.9));
    }

    @Test
    void leResultatEstUneInstanceDuDataframe() {
        Dataframe df = droite();

        Category resultat = new KnnClassifier(1, EUCLIDIENNE, false).classify(new RawPoint(new double[]{0.2}), df);

        assertSame(df.getCategories().get(0), resultat);
    }

    @Test
    void lesPointsAjoutesNeSontJamaisDesVoisins() {
        Dataframe df = Outils.dataframe("x");
        Outils.ref(df, "a", 0);
        Outils.ref(df, "b", 10);
        df.ajouterPoint(Outils.point(df.getOrCreateCategory("b"), 1));

        assertEquals("a", classer(df, 1, EUCLIDIENNE, false, 1));
    }

    @Test
    void laClassificationNeModifiePasLeDataframeEtNeNotifiePas() {
        Dataframe df = droite();
        AtomicInteger notifications = Outils.compter(df);

        classer(df, 3, EUCLIDIENNE, true, 2);

        assertEquals(0, notifications.get());
        assertEquals(3, df.size());
        assertEquals(2, df.getCategories().size());
        assertEquals(0, df.getPointsAjoutes().size());
    }

    @Test
    void lePointClassifieNEstPasModifie() {
        Dataframe df = droite();
        RawPoint p = new RawPoint(new double[]{2.5});

        new KnnClassifier(3, EUCLIDIENNE, true).classify(p, df);

        assertEquals(2.5, p.getValues()[0]);
    }

    @Test
    void lesResultatsSontReproductibles() {
        Dataframe df = droite();

        String premier = classer(df, 3, MANHATTAN, true, 2.2);

        for (int i = 0; i < 20; i++) {
            assertEquals(premier, classer(df, 3, MANHATTAN, true, 2.2));
        }
    }

    @Test
    void aDistanceEgaleLOrdreDInsertionDepartage() {
        Dataframe df = Outils.dataframe("x");
        Outils.ref(df, "premier", 0);
        Outils.ref(df, "second", 2);

        assertEquals("premier", classer(df, 1, EUCLIDIENNE, false, 1));
    }

    @Test
    void fonctionneAvecPlusieursAttributs() {
        Dataframe df = Outils.dataframe("a", "b", "c");
        Outils.ref(df, "proche", 1, 1, 1);
        Outils.ref(df, "loin", 9, 9, 9);

        assertEquals("proche", classer(df, 1, EUCLIDIENNE, false, 2, 2, 2));
        assertEquals("loin", classer(df, 1, MANHATTAN, true, 8, 7, 9));
    }

    // ---------- le choix de la distance compte ----------

    @Test
    void manhattanEtEuclidienneNeDonnentPasToujoursLeMemeResultat() {
        Dataframe df = Outils.dataframe("x", "y");
        Outils.ref(df, "a", 3, 3); 
        Outils.ref(df, "b", 5, 0); 

        assertEquals("a", classer(df, 1, EUCLIDIENNE, false, 0, 0));
        assertEquals("b", classer(df, 1, MANHATTAN, false, 0, 0));
    }

    // ---------- le choix de la normalisation compte ----------

    @Test
    void laNormalisationPeutChangerLeResultat() {
        Dataframe df = Outils.dataframe("petit", "grand");
        Outils.ref(df, "a", 0, 100);
        Outils.ref(df, "b", 1, 900);

        assertEquals("a", classer(df, 1, EUCLIDIENNE, false, 1, 400));
        assertEquals("b", classer(df, 1, EUCLIDIENNE, true, 1, 400));
        assertEquals("a", classer(df, 1, MANHATTAN, false, 1, 400));
        assertEquals("b", classer(df, 1, MANHATTAN, true, 1, 400));
    }

    @Test
    void unAttributConstantNeCasseNiLaNormalisationNiLeResultat() {
        Dataframe df = Outils.dataframe("x", "constant");
        Outils.ref(df, "a", 0, 7);
        Outils.ref(df, "b", 10, 7);

        assertEquals("a", classer(df, 1, EUCLIDIENNE, true, 2, 7));
        assertEquals("b", classer(df, 1, MANHATTAN, true, 9, 7));
    }

    @Test
    void unPointHorsDeLEchelleDuJeuEstClasseSansErreur() {
        Dataframe df = Outils.dataframe("x");
        Outils.ref(df, "a", 0);
        Outils.ref(df, "b", 10);

        assertEquals("b", classer(df, 1, EUCLIDIENNE, true, 1000));
        assertEquals("a", classer(df, 1, EUCLIDIENNE, true, -1000));
    }

    // ---------- vérification croisée avec une implémentation naïve ----------

    @ParameterizedTest
    @ValueSource(longs = {1, 2, 3})
    void k1EquivautAuPlusProcheVoisinCalculeAvecUneBoucleNaive(long graine) {
        Random r = new Random(graine);
        int n = 50;
        double[][] x = new double[n][2];
        String[] y = new String[n];
        Dataframe df = Outils.dataframe("a", "b");
        for (int i = 0; i < n; i++) {
            int c = r.nextInt(3);
            x[i][0] = c * 30 + r.nextDouble() * 40;
            x[i][1] = c * 300 + r.nextDouble() * 500;
            y[i] = "c" + c;
            Outils.ref(df, y[i], x[i]);
        }
        
        double minA = Double.MAX_VALUE, maxA = -Double.MAX_VALUE, minB = Double.MAX_VALUE, maxB = -Double.MAX_VALUE;
        for (double[] p : x) {
            minA = Math.min(minA, p[0]); maxA = Math.max(maxA, p[0]);
            minB = Math.min(minB, p[1]); maxB = Math.max(maxB, p[1]);
        }

        for (int q = 0; q < 100; q++) {
            double[] cible = {r.nextDouble() * 120, r.nextDouble() * 1100};
            for (boolean normaliser : new boolean[]{false, true}) {
                for (boolean euclidienne : new boolean[]{false, true}) {
                    int meilleur = -1;
                    double meilleureDistance = Double.MAX_VALUE;
                    for (int i = 0; i < n; i++) {
                        double da = Math.abs(x[i][0] - cible[0]);
                        double db = Math.abs(x[i][1] - cible[1]);
                        if (normaliser) {
                            da /= (maxA - minA);
                            db /= (maxB - minB);
                        }
                        double dist = euclidienne ? Math.sqrt(da * da + db * db) : da + db;
                        if (dist < meilleureDistance) {
                            meilleureDistance = dist;
                            meilleur = i;
                        }
                    }
                    Distance d = euclidienne ? EUCLIDIENNE : MANHATTAN;
                    assertEquals(y[meilleur], classer(df, 1, d, normaliser, cible),
                        "euclidienne=" + euclidienne + " normaliser=" + normaliser);
                }
            }
        }
    }

    // ---------- erreurs ----------

    @ParameterizedTest
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void kInferieurAUnEstRefuse(int k) {
        assertThrows(IllegalArgumentException.class, () -> new KnnClassifier(k, EUCLIDIENNE, false));
    }

    @Test
    void uneDistanceNulleEstRefusee() {
        assertThrows(NullPointerException.class, () -> new KnnClassifier(3, null, false));
    }

    @Test
    void unPointDeMauvaiseTailleEstRefuse() {
        Dataframe df = Outils.dataframe("x", "y");
        Outils.ref(df, "a", 1, 1);

        assertThrows(IllegalArgumentException.class, () -> classer(df, 1, EUCLIDIENNE, false, 1));
        assertThrows(IllegalArgumentException.class, () -> classer(df, 1, EUCLIDIENNE, false, 1, 2, 3));
    }

    @Test
    void sansPointDeReferenceOnNePeutPasClassifier() {
        Dataframe df = Outils.dataframe("x");
        df.ajouterPoint(Outils.point(df.getOrCreateCategory("a"), 1)); 

        assertThrows(IllegalStateException.class, () -> classer(df, 1, EUCLIDIENNE, false, 1));
    }

    @Test
    void leResultatNEstJamaisNul() {
        assertNotNull(new KnnClassifier(5, MANHATTAN, true).classify(new RawPoint(new double[]{2}), droite()));
    }
}

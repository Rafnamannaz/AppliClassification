package models;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DistanceTest {
    private final Distance euclidienne = new DistanceEuclidienne();
    private final Distance manhattan = new DistanceManhattan();

    @Test
    void euclidienneTroisQuatreCinq() {
        assertEquals(5.0, euclidienne.distance(new double[]{0, 0}, new double[]{3, 4}), 1e-12);
    }

    @Test
    void manhattanTroisQuatreSept() {
        assertEquals(7.0, manhattan.distance(new double[]{0, 0}, new double[]{3, 4}), 1e-12);
    }

    @Test
    void valeursNegativesEtDecimales() {
        double[] a = {-1.5, 2};
        double[] b = {1.5, -2};

        assertEquals(5.0, euclidienne.distance(a, b), 1e-12);   // sqrt(9 + 16)
        assertEquals(7.0, manhattan.distance(a, b), 1e-12);     // 3 + 4
    }

    @Test
    void enUneDimensionLesDeuxDistancesSontLaValeurAbsolueDeLEcart() {
        assertEquals(4.0, euclidienne.distance(new double[]{7}, new double[]{3}), 1e-12);
        assertEquals(4.0, manhattan.distance(new double[]{7}, new double[]{3}), 1e-12);
    }

    @Test
    void fonctionneEnPlusieursDimensions() {
        double[] a = {0, 0, 0, 0};
        double[] b = {1, 1, 1, 1};

        assertEquals(2.0, euclidienne.distance(a, b), 1e-12);
        assertEquals(4.0, manhattan.distance(a, b), 1e-12);
    }

    @Test
    void distanceNulleEntreDeuxVecteursIdentiques() {
        double[] a = {1.5, -2, 8};

        assertEquals(0.0, euclidienne.distance(a, a.clone()));
        assertEquals(0.0, manhattan.distance(a, a.clone()));
    }

    @Test
    void manhattanEstToujoursSuperieureOuEgaleALEuclidienne() {
        Random r = new Random(1);
        for (int i = 0; i < 200; i++) {
            double[] a = {r.nextDouble() * 10, r.nextDouble() * 10, r.nextDouble() * 10};
            double[] b = {r.nextDouble() * 10, r.nextDouble() * 10, r.nextDouble() * 10};

            assertTrue(manhattan.distance(a, b) >= euclidienne.distance(a, b) - 1e-12);
        }
    }

    @ParameterizedTest
    @ValueSource(longs = {1, 2, 3})
    void symetrieEtInegaliteTriangulaire(long graine) {
        Random r = new Random(graine);
        for (int i = 0; i < 100; i++) {
            double[] a = {r.nextDouble(), r.nextDouble(), r.nextDouble()};
            double[] b = {r.nextDouble(), r.nextDouble(), r.nextDouble()};
            double[] c = {r.nextDouble(), r.nextDouble(), r.nextDouble()};

            for (Distance d : new Distance[]{euclidienne, manhattan}) {
                assertEquals(d.distance(a, b), d.distance(b, a), 1e-12);
                assertTrue(d.distance(a, b) >= 0);
                assertTrue(d.distance(a, c) <= d.distance(a, b) + d.distance(b, c) + 1e-9);
            }
        }
    }

    @Test
    void neModifiePasSesArguments() {
        double[] a = {1, 2};
        double[] b = {3, 4};

        euclidienne.distance(a, b);
        manhattan.distance(a, b);

        assertEquals(1, a[0]);
        assertEquals(4, b[1]);
    }
}

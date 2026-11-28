package models;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RandomClassifierTest {

    private static Dataframe troisCategories() {
        Dataframe df = Outils.dataframe("a");
        Outils.ref(df, "x", 1);
        Outils.ref(df, "y", 2);
        Outils.ref(df, "z", 3);
        return df;
    }

    @Test
    void renvoieToujoursUneCategorieDuDataframe() {
        Dataframe df = troisCategories();
        RandomClassifier classifier = new RandomClassifier(new Random(1));

        for (int i = 0; i < 100; i++) {
            Category c = classifier.classify(new RawPoint(new double[]{0}), df);
            assertTrue(df.getCategories().contains(c));
        }
    }

    @Test
    void toutesLesCategoriesPeuventSortir() {
        Dataframe df = troisCategories();
        RandomClassifier classifier = new RandomClassifier(new Random(1));
        Set<Category> vues = new HashSet<>();

        for (int i = 0; i < 200; i++) {
            vues.add(classifier.classify(new RawPoint(new double[]{0}), df));
        }

        assertEquals(3, vues.size());
    }

    @Test
    void avecUneSeuleCategorieC_estToujoursElle() {
        Dataframe df = Outils.dataframe("a");
        Outils.ref(df, "seule", 1);

        assertSame(df.getCategories().get(0),
            new RandomClassifier().classify(new RawPoint(new double[]{0}), df));
    }

    @Test
    void uneGraineFixeDonneUneSuiteReproductible() {
        Dataframe df = troisCategories();
        RandomClassifier a = new RandomClassifier(new Random(42));
        RandomClassifier b = new RandomClassifier(new Random(42));

        for (int i = 0; i < 50; i++) {
            assertSame(a.classify(new RawPoint(new double[]{0}), df), b.classify(new RawPoint(new double[]{0}), df));
        }
    }

    @Test
    void sansCategorieOnNePeutPasClassifier() {
        assertThrows(IllegalStateException.class,
            () -> new RandomClassifier().classify(new RawPoint(new double[]{0}), Outils.dataframe("a")));
    }
}

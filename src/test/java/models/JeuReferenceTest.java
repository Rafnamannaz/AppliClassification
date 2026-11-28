package models;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


class JeuReferenceTest {
    private final Distance d = new DistanceEuclidienne();

    private static Dataframe troisPoints() {
        Dataframe df = Outils.dataframe("a", "b");
        Outils.ref(df, "x", 10, 1000);
        Outils.ref(df, "x", 20, 2000);
        Outils.ref(df, "y", 40, 4000);
        return df;
    }

    // ---------- construction ----------

    @Test
    void jeuVideRefuse() {
        assertThrows(IllegalStateException.class, () -> new JeuReference(Outils.dataframe("a"), false));
        assertThrows(IllegalStateException.class, () -> new JeuReference(Outils.dataframe("a"), true));
    }

    @Test
    void tailleEtCategoriesSuiventLOrdreDuDataframe() {
        Dataframe df = troisPoints();

        JeuReference jeu = new JeuReference(df, false);

        assertEquals(3, jeu.taille());
        assertSame(df.getPoints().get(2).getCategory(), jeu.categorie(2));
    }

    @Test
    void ignoreLesPointsAjoutes() {
        Dataframe df = troisPoints();
        df.ajouterPoint(Outils.point(df.getCategories().get(0), 1_000_000, 1_000_000));

        JeuReference jeu = new JeuReference(df, true);

        assertEquals(3, jeu.taille());
        assertArrayEquals(new double[]{1, 1}, jeu.vecteur(2), 1e-12); 
    }

    // ---------- sans normalisation ----------

    @Test
    void sansNormalisationLesVecteursSontLesValeursBrutes() {
        JeuReference jeu = new JeuReference(troisPoints(), false);

        assertArrayEquals(new double[]{10, 1000}, jeu.vecteur(0));
        assertArrayEquals(new double[]{40, 4000}, jeu.vecteur(2));
        assertArrayEquals(new double[]{5, 5}, jeu.convertir(new double[]{5, 5}));
    }

    // ---------- normalisation ----------

    @Test
    void laNormalisationRamenePourChaqueAttributLeMinA0EtLeMaxA1() {
        JeuReference jeu = new JeuReference(troisPoints(), true);

        assertArrayEquals(new double[]{0, 0}, jeu.vecteur(0), 1e-12);
        assertArrayEquals(new double[]{1.0 / 3, 1.0 / 3}, jeu.vecteur(1), 1e-12);
        assertArrayEquals(new double[]{1, 1}, jeu.vecteur(2), 1e-12);
    }

    @Test
    void chaqueAttributEstNormaliseIndependamment() {
        Dataframe df = Outils.dataframe("petit", "grand");
        Outils.ref(df, "x", 0, 0);
        Outils.ref(df, "x", 1, 1000);
        Outils.ref(df, "x", 2, 500);

        JeuReference jeu = new JeuReference(df, true);

        assertArrayEquals(new double[]{1.0, 0.5}, jeu.vecteur(2), 1e-12);
    }

    @Test
    void tousLesVecteursNormalisesSontDansZeroUn() {
        JeuReference jeu = new JeuReference(troisPoints(), true);

        for (int i = 0; i < jeu.taille(); i++) {
            for (double v : jeu.vecteur(i)) {
                assertTrue(v >= 0 && v <= 1, "hors de [0, 1] : " + v);
            }
        }
    }

    @Test
    void unAttributConstantVautZeroPartoutSansNaN() {
        Dataframe df = Outils.dataframe("a", "constant");
        Outils.ref(df, "x", 1, 7);
        Outils.ref(df, "y", 3, 7);

        JeuReference jeu = new JeuReference(df, true);

        assertArrayEquals(new double[]{0, 0}, jeu.vecteur(0), 1e-12);
        assertArrayEquals(new double[]{1, 0}, jeu.vecteur(1), 1e-12);
        // l'attribut constant vaut 0 quelle que soit la valeur du point converti
        assertArrayEquals(new double[]{0.5, 0}, jeu.convertir(new double[]{2, 7}), 1e-12);
        assertArrayEquals(new double[]{0.5, 0}, jeu.convertir(new double[]{2, 99}), 1e-12);
    }

    @Test
    void unSeulPointDonneDesVecteursNuls() {
        Dataframe df = Outils.dataframe("a", "b");
        Outils.ref(df, "x", 5, 9);

        JeuReference jeu = new JeuReference(df, true);

        assertArrayEquals(new double[]{0, 0}, jeu.vecteur(0), 1e-12);
    }

    @Test
    void convertirAppliqueLEchelleDuJeuAUnPointExterne() {
        JeuReference jeu = new JeuReference(troisPoints(), true);

        assertArrayEquals(new double[]{0.5, 0.5}, jeu.convertir(new double[]{25, 2500}), 1e-12);
    }

    @Test
    void convertirNeCoupePasLesValeursHorsDeLEchelle() {
        JeuReference jeu = new JeuReference(troisPoints(), true);

        double[] v = jeu.convertir(new double[]{70, -2000});

        assertEquals(2.0, v[0], 1e-12);
        assertEquals(-1.0, v[1], 1e-12);
    }

    @Test
    void convertirNeModifiePasLeTableauRecuQuandOnNormalise() {
        JeuReference jeu = new JeuReference(troisPoints(), true);
        double[] brut = {25, 2500};

        double[] converti = jeu.convertir(brut);

        assertNotSame(brut, converti);
        assertArrayEquals(new double[]{25, 2500}, brut);
    }

    @Test
    void lesValeursDesPointsNeSontJamaisModifieesParLaNormalisation() {
        Dataframe df = troisPoints();

        new JeuReference(df, true);

        assertArrayEquals(new double[]{10, 1000}, df.getPoints().get(0).getValues());
        assertArrayEquals(new double[]{40, 4000}, df.getPoints().get(2).getValues());
    }

    // ---------- voisins ----------

    @Test
    void lesVoisinsSontTriesParDistanceCroissante() {
        Dataframe df = Outils.dataframe("a");
        Outils.ref(df, "A", 0);
        Outils.ref(df, "B", 10);
        Outils.ref(df, "A", 3);
        JeuReference jeu = new JeuReference(df, false);

        List<JeuReference.Voisin> tries = jeu.voisinsTries(new double[]{4}, d, -1);

        assertEquals(3.0, tries.get(0).point.getValues()[0]);
        assertEquals(0.0, tries.get(1).point.getValues()[0]);
        assertEquals(10.0, tries.get(2).point.getValues()[0]);
        assertEquals(1.0, tries.get(0).distance, 1e-12);
        assertEquals(6.0, tries.get(2).distance, 1e-12);
    }

    @Test
    void lePointExcluEstIgnore() {
        Dataframe df = troisPoints();
        JeuReference jeu = new JeuReference(df, false);

        List<JeuReference.Voisin> tries = jeu.voisinsTries(jeu.vecteur(0), d, 0);

        assertEquals(2, tries.size());
        for (JeuReference.Voisin v : tries) {
            assertNotSame(df.getPoints().get(0), v.point);
        }
    }

    @Test
    void sansExclusionTousLesPointsSontRetournes() {
        JeuReference jeu = new JeuReference(troisPoints(), false);

        assertEquals(3, jeu.voisinsTries(new double[]{0, 0}, d, -1).size());
    }

    @Test
    void aDistanceEgaleLOrdreDuDataframeDepartage() {
        Dataframe df = Outils.dataframe("a");
        Outils.ref(df, "premier", 1);
        Outils.ref(df, "second", 3);
        JeuReference jeu = new JeuReference(df, false);

        List<JeuReference.Voisin> tries = jeu.voisinsTries(new double[]{2}, d, -1);

        assertEquals("premier", tries.get(0).point.getCategory().getNom());
    }

    // ---------- vote ----------

    private static List<JeuReference.Voisin> voisins(Category... categories) {
        java.util.ArrayList<JeuReference.Voisin> liste = new java.util.ArrayList<>();
        for (int i = 0; i < categories.length; i++) {
            liste.add(new JeuReference.Voisin(Outils.point(categories[i], i), i + 1.0));
        }
        return liste;
    }

    @Test
    void laMajoriteGagne() {
        Category a = new Category("a", null);
        Category b = new Category("b", null);

        assertSame(b, JeuReference.voter(voisins(a, b, b), 3));
        assertSame(a, JeuReference.voter(voisins(a, b, b, a, a), 5));
    }

    @Test
    void avecK1OnPrendLePlusProche() {
        Category a = new Category("a", null);
        Category b = new Category("b", null);

        assertSame(b, JeuReference.voter(voisins(b, a, a, a), 1));
    }

    @Test
    void sCommeKLimiteLesVoisinsConsideres() {
        Category a = new Category("a", null);
        Category b = new Category("b", null);

        // sur 5 voisins a l'emporte, sur les 2 premiers a et b sont à égalité : le plus proche (a) gagne
        assertSame(a, JeuReference.voter(voisins(a, b, b, b, a), 2));
        assertSame(b, JeuReference.voter(voisins(a, b, b, b, a), 4));
    }

    @Test
    void enCasDEgaliteLeVoisinLePlusProcheTranche() {
        Category a = new Category("a", null);
        Category b = new Category("b", null);

        assertSame(a, JeuReference.voter(voisins(a, b), 2));
        assertSame(b, JeuReference.voter(voisins(b, a, a, b), 4));
    }

    @Test
    void egaliteATroisCategoriesLePlusProcheTranche() {
        Category a = new Category("a", null);
        Category b = new Category("b", null);
        Category c = new Category("c", null);

        assertSame(c, JeuReference.voter(voisins(c, a, b), 3));
    }
}

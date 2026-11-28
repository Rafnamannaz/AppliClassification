package models;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataframeTest {

    // ---------- construction ----------

    @Test
    void leConstructeurCopieLaListeDesNoms() {
        List<String> noms = new ArrayList<>(List.of("a", "b"));
        Dataframe df = new Dataframe(noms);

        noms.add("c");

        assertEquals(2, df.nbAttributs());
        assertEquals(List.of("a", "b"), df.getNomsAttributs());
    }

    @Test
    void etatInitialVide() {
        Dataframe df = Outils.dataframe("a", "b");

        assertEquals(0, df.size());
        assertTrue(df.getPoints().isEmpty());
        assertTrue(df.getPointsAjoutes().isEmpty());
        assertTrue(df.getCategories().isEmpty());
    }

    // ---------- jeu de référence ----------

    @Test
    void createSameCatPointsAjouteAuJeuDeReference() {
        Dataframe df = Outils.dataframe("a", "b");

        df.createSameCatPoints(List.of(new double[]{1, 2}, new double[]{3, 4}), "x");

        assertEquals(2, df.getPoints().size());
        assertTrue(df.getPointsAjoutes().isEmpty());
        assertEquals("x", df.getPoints().get(1).getCategory().getNom());
    }

    @Test
    void createSameCatPointsReutiliseLaCategorieExistante() {
        Dataframe df = Outils.dataframe("a");

        Outils.ref(df, "x", 1);
        Outils.ref(df, "y", 2);
        Outils.ref(df, "x", 3);

        assertEquals(2, df.getCategories().size());
        assertSame(df.getPoints().get(0).getCategory(), df.getPoints().get(2).getCategory());
    }

    @Test
    void createSameCatPointsAvecUneMauvaiseTailleNeModifieRien() {
        Dataframe df = Outils.dataframe("a", "b");

        assertThrows(IllegalArgumentException.class,
            () -> df.createSameCatPoints(List.of(new double[]{1, 2}, new double[]{1}), "x"));

        assertTrue(df.getPoints().isEmpty());
        assertTrue(df.getCategories().isEmpty()); 
    }

    // ---------- catégories ----------

    @Test
    void getOrCreateCategoryEstIdempotente() {
        Dataframe df = Outils.dataframe("a");

        Category premiere = df.getOrCreateCategory("x");

        assertSame(premiere, df.getOrCreateCategory("x"));
        assertEquals("x", premiere.getNom());
        assertEquals(1, df.getCategories().size());
    }

    @Test
    void desNomsDifferentsDonnentDesInstancesDifferentes() {
        Dataframe df = Outils.dataframe("a");

        assertNotSame(df.getOrCreateCategory("x"), df.getOrCreateCategory("y"));
    }

    @Test
    void lesNomsDeCategorieSontSensiblesALaCasse() {
        Dataframe df = Outils.dataframe("a");

        assertNotSame(df.getOrCreateCategory("oui"), df.getOrCreateCategory("Oui"));
    }

    @Test
    void lesDixPremieresCategoriesOntDesCouleursDistinctes() {
        Dataframe df = Outils.dataframe("a");
        Set<Object> couleurs = new HashSet<>();

        for (int i = 0; i < 10; i++) {
            couleurs.add(df.getOrCreateCategory("c" + i).getCouleur());
        }

        assertEquals(10, couleurs.size());
    }

    @Test
    void auDelaDeDixCategoriesLesCouleursSeRepetentSansErreur() {
        Dataframe df = Outils.dataframe("a");
        Category premiere = df.getOrCreateCategory("c0");
        for (int i = 1; i < 10; i++) {
            df.getOrCreateCategory("c" + i);
        }

        Category onzieme = df.getOrCreateCategory("c10");

        assertEquals(premiere.getCouleur(), onzieme.getCouleur());
        assertEquals(11, df.getCategories().size());
    }

    // ---------- points ajoutés par l'utilisateur ----------

    @Test
    void ajouterPointVaDansLesPointsAjoutesEtPasDansLaReference() {
        Dataframe df = Outils.dataframe("a");
        Outils.ref(df, "x", 1);
        Point ajoute = Outils.point(df.getCategories().get(0), 5);

        df.ajouterPoint(ajoute);

        assertEquals(1, df.getPoints().size());
        assertEquals(List.of(ajoute), df.getPointsAjoutes());
    }

    @Test
    void sizeCompteLaReferenceEtLesPointsAjoutes() {
        Dataframe df = Outils.dataframe("a");
        Outils.ref(df, "x", 1);
        Outils.ref(df, "x", 2);

        df.ajouterPoint(Outils.point(df.getCategories().get(0), 5));

        assertEquals(3, df.size());
    }

    @Test
    void ajouterPointRefuseUneMauvaiseTaille() {
        Dataframe df = Outils.dataframe("a", "b");
        Category c = df.getOrCreateCategory("x");

        assertThrows(IllegalArgumentException.class, () -> df.ajouterPoint(Outils.point(c, 1)));
        assertThrows(IllegalArgumentException.class, () -> df.ajouterPoint(Outils.point(c, 1, 2, 3)));

        assertTrue(df.getPointsAjoutes().isEmpty());
    }

    @Test
    void ajouterPointEnregistreUneCategorieInconnue() {
        Dataframe df = Outils.dataframe("a");
        Category etrangere = new Category("nouvelle", null);

        df.ajouterPoint(Outils.point(etrangere, 1));

        assertEquals(List.of(etrangere), df.getCategories());
    }

    @Test
    void ajouterPointsValideToutAvantDAjouter() {
        Dataframe df = Outils.dataframe("a");
        Category c = df.getOrCreateCategory("x");

        assertThrows(IllegalArgumentException.class, () -> df.ajouterPoints(
            List.of(Outils.point(c, 1), Outils.point(c, 1, 2))));

        assertTrue(df.getPointsAjoutes().isEmpty());
    }

    // ---------- suppression ----------

    @Test
    void enleverPointRetireUnPointDeReference() {
        Dataframe df = Outils.dataframe("a");
        Outils.ref(df, "x", 1);
        Point p = df.getPoints().get(0);

        df.enleverPoint(p);

        assertTrue(df.getPoints().isEmpty());
    }

    @Test
    void enleverPointRetireUnPointAjoute() {
        Dataframe df = Outils.dataframe("a");
        Point p = Outils.point(df.getOrCreateCategory("x"), 1);
        df.ajouterPoint(p);

        df.enleverPoint(p);

        assertTrue(df.getPointsAjoutes().isEmpty());
    }

    @Test
    void enleverUnPointAbsentNeFaitRien() {
        Dataframe df = Outils.dataframe("a");
        Outils.ref(df, "x", 1);

        df.enleverPoint(Outils.point(df.getCategories().get(0), 1)); // autre instance

        assertEquals(1, df.size());
    }

    // ---------- encapsulation ----------

    @Test
    void lesAccesseursRenvoientDesVuesNonModifiables() {
        Dataframe df = Outils.dataframe("a");
        Outils.ref(df, "x", 1);
        Point p = df.getPoints().get(0);

        assertThrows(UnsupportedOperationException.class, () -> df.getPoints().clear());
        assertThrows(UnsupportedOperationException.class, () -> df.getPointsAjoutes().add(p));
        assertThrows(UnsupportedOperationException.class, () -> df.getCategories().clear());
        assertThrows(UnsupportedOperationException.class, () -> df.getNomsAttributs().add("z"));
    }

    // ---------- notifications ----------

    @Test
    void chaqueMutationNotifieUneSeuleFois() {
        Dataframe df = Outils.dataframe("a");
        AtomicInteger n = Outils.compter(df);

        Outils.ref(df, "x", 1);
        assertEquals(1, n.get());

        Point p = Outils.point(df.getCategories().get(0), 2);
        df.ajouterPoint(p);
        assertEquals(2, n.get());

        df.enleverPoint(p);
        assertEquals(3, n.get());
    }

    @Test
    void ajouterPlusieursPointsNotifieUneSeuleFois() {
        Dataframe df = Outils.dataframe("a");
        Category c = df.getOrCreateCategory("x");
        AtomicInteger n = Outils.compter(df);

        df.ajouterPoints(List.of(Outils.point(c, 1), Outils.point(c, 2), Outils.point(c, 3)));

        assertEquals(1, n.get());
        assertEquals(3, df.getPointsAjoutes().size());
    }

    @Test
    void uneMutationRefuseeNeNotifiePas() {
        Dataframe df = Outils.dataframe("a");
        Category c = df.getOrCreateCategory("x");
        AtomicInteger n = Outils.compter(df);

        assertThrows(IllegalArgumentException.class, () -> df.ajouterPoint(Outils.point(c, 1, 2)));
        df.enleverPoint(Outils.point(c, 1));

        assertEquals(0, n.get());
    }

    @Test
    void lesCouleursDeDeuxCategoriesConsecutivesDifferent() {
        Dataframe df = Outils.dataframe("a");

        assertNotEquals(df.getOrCreateCategory("x").getCouleur(), df.getOrCreateCategory("y").getCouleur());
    }

    @Test
    void reclassifierChangeLesPointsAjoutesSeulementEtNotifie() {
        Dataframe df = Outils.dataframe("a");
        Outils.ref(df, "ref", 1);
        Category autre = df.getOrCreateCategory("autre");
        Point ajoute = Outils.point(df.getOrCreateCategory("ref"), 2);
        df.ajouterPoint(ajoute);
        AtomicInteger n = Outils.compter(df);

        df.reclassifierPointsAjoutes((p, d) -> autre);

        assertSame(autre, ajoute.getCategory());
        assertEquals("ref", df.getPoints().get(0).getCategory().getNom());
        assertEquals(1, n.get());
    }
}

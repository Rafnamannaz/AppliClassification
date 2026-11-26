package models;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class SelectionTest {
    private final Dataframe df = Outils.dataframe("a");
    private final Point p1 = Outils.point(df.getOrCreateCategory("x"), 1);
    private final Point p2 = Outils.point(df.getOrCreateCategory("x"), 2);

    @Test
    void aucunPointSelectionneAuDepart() {
        assertNull(new Selection().getPoint());
    }

    @Test
    void selectionnerMemoriseLePointEtNotifie() {
        Selection selection = new Selection();
        AtomicInteger n = Outils.compter(selection);

        selection.selectionner(p1);

        assertSame(p1, selection.getPoint());
        assertEquals(1, n.get());
    }

    @Test
    void selectionnerLeMemePointDeuxFoisNeNotifiePasLaSecondeFois() {
        Selection selection = new Selection();
        AtomicInteger n = Outils.compter(selection);

        selection.selectionner(p1);
        selection.selectionner(p1);

        assertEquals(1, n.get());
    }

    @Test
    void selectionnerUnAutrePointRemplaceEtNotifie() {
        Selection selection = new Selection();
        selection.selectionner(p1);
        AtomicInteger n = Outils.compter(selection);

        selection.selectionner(p2);

        assertSame(p2, selection.getPoint());
        assertEquals(1, n.get());
    }

    @Test
    void effacerVideLaSelectionEtNotifie() {
        Selection selection = new Selection();
        selection.selectionner(p1);
        AtomicInteger n = Outils.compter(selection);

        selection.effacer();

        assertNull(selection.getPoint());
        assertEquals(1, n.get());
    }

    @Test
    void effacerUneSelectionVideNeNotifiePas() {
        Selection selection = new Selection();
        AtomicInteger n = Outils.compter(selection);

        selection.effacer();
        selection.effacer();

        assertEquals(0, n.get());
    }
}

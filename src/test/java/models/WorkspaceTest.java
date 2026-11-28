package models;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkspaceTest {

    @Test
    void etatInitialVide() {
        Workspace ws = new Workspace();

        assertNull(ws.getDataframe());
        assertTrue(ws.getPlots().isEmpty());
        assertNull(ws.getSelection().getPoint());
    }

    @Test
    void ajouterUnPlotSansJeuDeDonneesEstRefuse() {
        assertThrows(IllegalStateException.class, () -> new Workspace().ajouterPlot());
    }

    @Test
    void remplacerLeDataframeCreeUnSeulPlotAuxAxesParDefaut() {
        Workspace ws = new Workspace();
        Dataframe df = Outils.dataframe("a", "b", "c");

        ws.remplacerDataframe(df);

        assertSame(df, ws.getDataframe());
        assertEquals(1, ws.getPlots().size());
        assertSame(df, ws.getPlots().get(0).getDataframe());
        assertEquals(0, ws.getPlots().get(0).getXIndex());
        assertEquals(1, ws.getPlots().get(0).getYIndex());
    }

    @Test
    void ajouterPlotAjouteUneVueSurLeMemeDataframe() {
        Workspace ws = new Workspace();
        Dataframe df = Outils.dataframe("a", "b");
        ws.remplacerDataframe(df);

        Plot nouveau = ws.ajouterPlot();

        assertEquals(2, ws.getPlots().size());
        assertSame(nouveau, ws.getPlots().get(1));
        assertSame(df, nouveau.getDataframe());
    }

    @Test
    void chargerUnNouveauJeuRemplaceToutesLesVuesEtEffaceLaSelection() {
        Workspace ws = new Workspace();
        Dataframe premier = Outils.dataframe("a", "b");
        Outils.ref(premier, "x", 1, 2);
        ws.remplacerDataframe(premier);
        ws.ajouterPlot();
        ws.getPlots().get(0).setAxes(1, 0);
        ws.getSelection().selectionner(premier.getPoints().get(0));

        Dataframe second = Outils.dataframe("p", "q", "r");
        ws.remplacerDataframe(second);

        assertSame(second, ws.getDataframe());
        assertEquals(1, ws.getPlots().size());
        assertSame(second, ws.getPlots().get(0).getDataframe());
        assertEquals(0, ws.getPlots().get(0).getXIndex());
        assertEquals(1, ws.getPlots().get(0).getYIndex());
        assertNull(ws.getSelection().getPoint());
    }

    @Test
    void lesPointsAjoutesAuPremierJeuNeSuiventPasDansLeSecond() {
        Workspace ws = new Workspace();
        Dataframe premier = Outils.dataframe("a", "b");
        ws.remplacerDataframe(premier);
        premier.ajouterPoint(Outils.point(premier.getOrCreateCategory("x"), 1, 2));

        Dataframe second = Outils.dataframe("a", "b");
        ws.remplacerDataframe(second);

        assertTrue(ws.getDataframe().getPointsAjoutes().isEmpty());
    }

    @Test
    void chaqueChangementDeStructureNotifieUneSeuleFois() {
        Workspace ws = new Workspace();
        AtomicInteger n = Outils.compter(ws);

        ws.remplacerDataframe(Outils.dataframe("a", "b"));
        assertEquals(1, n.get());

        ws.ajouterPlot();
        assertEquals(2, n.get());

        ws.remplacerDataframe(Outils.dataframe("a", "b"));
        assertEquals(3, n.get());
    }

    @Test
    void unJeuInutilisableEstRefuseSansRienModifierNiNotifier() {
        Workspace ws = new Workspace();
        Dataframe bon = Outils.dataframe("a", "b");
        ws.remplacerDataframe(bon);
        AtomicInteger n = Outils.compter(ws);

        assertThrows(IllegalArgumentException.class, () -> ws.remplacerDataframe(Outils.dataframe("seul")));
        assertThrows(NullPointerException.class, () -> ws.remplacerDataframe(null));

        assertSame(bon, ws.getDataframe());
        assertEquals(1, ws.getPlots().size());
        assertEquals(0, n.get());
    }

    @Test
    void lesVuesNePeuventPasEtreModifieesDeLExterieur() {
        Workspace ws = new Workspace();
        Dataframe df = Outils.dataframe("a", "b");
        ws.remplacerDataframe(df);

        assertThrows(UnsupportedOperationException.class, () -> ws.getPlots().add(new Plot(df)));
        assertThrows(UnsupportedOperationException.class, () -> ws.getPlots().clear());
    }

    @Test
    void laSelectionEstToujoursLaMemeInstance() {
        Workspace ws = new Workspace();
        Selection avant = ws.getSelection();

        ws.remplacerDataframe(Outils.dataframe("a", "b"));

        assertSame(avant, ws.getSelection());
    }
}

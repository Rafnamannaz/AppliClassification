package models;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlotTest {

    @Test
    void lesAxesInitiauxSontLesDeuxPremieresColonnes() {
        Plot plot = new Plot(Outils.dataframe("a", "b", "c"));

        assertEquals(0, plot.getXIndex());
        assertEquals(1, plot.getYIndex());
    }

    @Test
    void unPlotMemoriseSonDataframe() {
        Dataframe df = Outils.dataframe("a", "b");

        assertSame(df, new Plot(df).getDataframe());
    }

    @Test
    void ilFautAuMoinsDeuxAttributsPourProjeter() {
        assertThrows(IllegalArgumentException.class, () -> new Plot(Outils.dataframe("seul")));
        assertThrows(IllegalArgumentException.class, () -> new Plot(Outils.dataframe()));
    }

    @Test
    void deuxAttributsSuffisent() {
        Plot plot = new Plot(Outils.dataframe("a", "b"));

        assertEquals(1, plot.getYIndex());
    }

    @Test
    void setAxesChangeLesIndicesEtNotifieUneFois() {
        Plot plot = new Plot(Outils.dataframe("a", "b", "c"));
        AtomicInteger n = Outils.compter(plot);

        plot.setAxes(2, 0);

        assertEquals(2, plot.getXIndex());
        assertEquals(0, plot.getYIndex());
        assertEquals(1, n.get());
    }

    @Test
    void setAxesIdentiqueNeNotifiePas() {
        Plot plot = new Plot(Outils.dataframe("a", "b", "c"));
        AtomicInteger n = Outils.compter(plot);

        plot.setAxes(0, 1);

        assertEquals(0, n.get());
    }

    @Test
    void onPeutProjeterDeuxFoisLeMemeAttribut() {
        Plot plot = new Plot(Outils.dataframe("a", "b"));

        plot.setAxes(1, 1);

        assertEquals(1, plot.getXIndex());
        assertEquals(1, plot.getYIndex());
    }

    @Test
    void desIndicesHorsBornesSontRefusesSansRienModifier() {
        Plot plot = new Plot(Outils.dataframe("a", "b", "c"));
        AtomicInteger n = Outils.compter(plot);

        assertThrows(IllegalArgumentException.class, () -> plot.setAxes(-1, 1));
        assertThrows(IllegalArgumentException.class, () -> plot.setAxes(0, 3));
        assertThrows(IllegalArgumentException.class, () -> plot.setAxes(3, 0));

        assertEquals(0, plot.getXIndex());
        assertEquals(1, plot.getYIndex());
        assertEquals(0, n.get());
    }

    @Test
    void lesAxesDeDeuxPlotsSontIndependants() {
        Dataframe df = Outils.dataframe("a", "b", "c");
        Plot un = new Plot(df);
        Plot deux = new Plot(df);

        un.setAxes(2, 2);

        assertEquals(0, deux.getXIndex());
        assertEquals(1, deux.getYIndex());
    }
}

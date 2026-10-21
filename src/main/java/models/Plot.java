package models;

/** Modèle d'une vue : quels attributs (indices de colonnes) sont projetés sur x et y. */
public class Plot extends AbstractObservable {
    private int xIndex;
    private int yIndex;
    private Dataframe dataframe;

    /** Axes initiaux : les deux premières colonnes (0 et 1). */
    public Plot(Dataframe dataframe) {
        // TODO
    }

    public void setAxes(int x, int y) {
        // TODO
    }

    public int getXIndex() {
        throw new UnsupportedOperationException("TODO");
    }

    public int getYIndex() {
        throw new UnsupportedOperationException("TODO");
    }

    public Dataframe getDataframe() {
        throw new UnsupportedOperationException("TODO");
    }
}

package models;


public class Plot extends AbstractObservable {
    private int xIndex;
    private int yIndex;
    private final Dataframe dataframe;

    public Plot(Dataframe dataframe) {
        if (dataframe.nbAttributs() < 2) {
            throw new IllegalArgumentException(
                "Au moins 2 attributs sont nécessaires pour un nuage de points");
        }
        this.dataframe = dataframe;
        this.xIndex = 0;
        this.yIndex = 1;
    }

    /** 
     * @param x
     * @param y
     */
    public void setAxes(int x, int y) {
        verifierIndice(x);
        verifierIndice(y);
        if (x == xIndex && y == yIndex) {
            return;
        }
        xIndex = x;
        yIndex = y;
        notifierObservateurs();
    }

    /** 
     * @return int
     */
    public int getXIndex() {
        return xIndex;
    }

    /** 
     * @return int
     */
    public int getYIndex() {
        return yIndex;
    }

    /** 
     * @return Dataframe
     */
    public Dataframe getDataframe() {
        return dataframe;
    }

    /** 
     * @param i
     */
    private void verifierIndice(int i) {
        if (i < 0 || i >= dataframe.nbAttributs()) {
            throw new IllegalArgumentException("Attribut inexistant : " + i);
        }
    }
}
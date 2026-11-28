package models;

public class RawPoint {
    private double[] values;
    private final String[] valeursReelles; // valeurs lues ou saisies, une par colonne ; null si inconnues

    public RawPoint(double[] values) {
        this(values, null);
    }

    public RawPoint(double[] values, String[] valeursReelles) {
        this.values = values;
        this.valeursReelles = valeursReelles;
    }

    /**
     * @return String[]
     */
    public String[] getValeursReelles() {
        return valeursReelles;
    }

    /** 
     * @return double[]
     */
    public double[] getValues() {
        return this.values;
    }

    /** 
     * @param values
     */
    public void setValues(double[] values) {
        this.values = values;
    }

    /** 
     * @param col
     * @param newValue
     */
    public void updateValue(int col, double newValue) {
        this.values[col] = newValue;
    }
}

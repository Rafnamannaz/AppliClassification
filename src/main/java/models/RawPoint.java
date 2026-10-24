package models;

public class RawPoint {
    private double[] values;

    public RawPoint(double[] values) {
        this.values = values;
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

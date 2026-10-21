package models;

public class RawPoint {
    private double[] values;

    public RawPoint(double[] values) {
        this.values = values;
    }

    public double[] getValues() {
        return this.values;
    }

    public void setValues(double[] values) {
        this.values = values;
    }

    public void updateValue(int col, double newValue) {
        this.values[col] = newValue;
    }
}

package models;

import java.util.List;

public class RawPoint {
    private double[] values;

    public RawPoint(double[] values) {
        this.values = values;
    }

    public double[] getValues() {
        return values;
    }

    public void replaceValues(double[] values) {
        this.values = values;
    }

    public void updateValue(int col, double newValue) {
        this.values[col] = newValue;
    }
}

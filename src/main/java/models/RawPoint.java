package models;

public class RawPoint {
    private Double[] values;

    public RawPoint(Double[] values) {
        this.values = values;
    }

    public Double[] getValues() {
        return values;
    }

    public void replaceValues(Double[] values) {
        this.values = values;
    }

    public void updateValue(int col, Double newValue) {
        this.values[col] = newValue;
    }
}

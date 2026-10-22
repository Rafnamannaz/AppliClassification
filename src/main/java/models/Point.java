package models;

public class Point extends RawPoint {
    private Category category;

    public Point(Category cat, double[] values) {
        super(values);
        this.category = cat;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Category getCategory() {
        return this.category;
    }

    public static Point fromEmptyPoint(Category cat, RawPoint rawPoint) {
        return new Point(cat, rawPoint.getValues());
    }
}

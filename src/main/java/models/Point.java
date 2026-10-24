package models;

public class Point extends RawPoint {
    private Category category;

    public Point(Category cat, double[] values) {
        super(values);
        this.category = cat;
    }

    /** 
     * @param category
     */
    public void setCategory(Category category) {
        this.category = category;
    }

    /** 
     * @return Category
     */
    public Category getCategory() {
        return this.category;
    }

    /** 
     * @param cat
     * @param rawPoint
     * @return Point
     */
    public static Point fromEmptyPoint(Category cat, RawPoint rawPoint) {
        return new Point(cat, rawPoint.getValues());
    }
}

package models;

public class Point extends RawPoint {
    private Category category;

    public Point(Category cat, double[] values) {
        this(cat, values, null);
    }

    public Point(Category cat, double[] values, String[] valeursReelles) {
        super(values, valeursReelles);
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
        return new Point(cat, rawPoint.getValues(), rawPoint.getValeursReelles());
    }
}

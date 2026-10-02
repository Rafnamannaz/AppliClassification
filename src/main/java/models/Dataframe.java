package models;

import java.util.ArrayList;
import java.util.List;

public class Dataframe {
    private List<String> noms_attributs = new ArrayList<>();
    private final List<Point> points = new ArrayList<>();

    public Dataframe(List<String> attr_names) {
        this.noms_attributs = attr_names;
    }

    public void ajouterPoint(Point point) {
        this.points.add(point);
    }

    public void ajouterPoints(List<Point> points) {
        this.points.addAll(points);
    }

    /**
     * Ajouter des points qui appartiennent à la même catégorie
     */
    public void createSameCatPoints(List<Double[]> rawPoints, Category cat) {
        for (Double[] pos : rawPoints) {
            this.points.add(new Point(cat, pos[0], pos[1]));
        }
    }

    public void enleverPoint(Point point) {
        this.points.remove(point);
    }

    public Point getPoint(Double x, Double y) {
        for (Point p : this.points) {
            Double[] v = p.getValues();
            if (v[0].equals(y) && v[1].equals(y)) {
                return p;
            }
        }
        return null;
    }

    public int size() {
        return this.points.size();
    }

    public int nbAttributs() {
        return this.noms_attributs.size();
    }

    public void addNomAttr(String name) {
        this.noms_attributs.add(name);
    }
}

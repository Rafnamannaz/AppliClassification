package models;

import java.util.ArrayList;
import java.util.List;

public class Dataframe {
    private final List<String> noms_attributs;
    private final List<Category> list_cat;
    private final List<Point> points = new ArrayList<>();
    private final List<Point> points_ajouter = new ArrayList<>();
    

    public Dataframe(List<String> attr_names) {
        this.noms_attributs = attr_names;
        this.list_cat = null;
    }

    public void ajouterPoint(Point point) {
        this.points.add(point);
        this.points_ajouter.add(point);
    }

    public void ajouterPoints(List<Point> points) {
        this.points.addAll(points);
        this.points_ajouter.addAll(points);
    }

    /**
     * Ajouter des points qui appartiennent à la même catégorie
     */
    public void createSameCatPoints(List<double[]> datas, String cat) {
        Category c_cat = new Category(); // TODO: terminer ctor Category
        for (double[] data : datas) {
            this.points.add(new Point(c_cat, data));
        }
    }

    public void enleverPoint(Point point) {
        this.points.remove(point);
        this.points_ajouter.remove(point);
    }

    public int size() {
        return this.points.size() + this.points_ajouter.size();
    }

    public int nbAttributs() {
        return this.noms_attributs.size();
    }

    public void addNomAttr(String name) {
        this.noms_attributs.add(name);
    }

    public List<Point> getPoint_ajouter(){
        return this.points_ajouter; 
    }
}

package models;

import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// TODO faire le MVC notify machin ect 
public class Dataframe {
    private static final Color[] COULEURS = {
        Color.RED, Color.BLUE, Color.GREEN, Color.ORANGE,
        Color.PURPLE, Color.BROWN, Color.DEEPPINK, Color.TEAL
    };
    private static final Forme[] FORMES = Forme.values();

    private final List<String> nomsAttributs;
    private final List<Category> listCat = new ArrayList<>();
    private final List<Point> points = new ArrayList<>();         // point de bases dans csv
    private final List<Point> pointsAjoutes = new ArrayList<>();  // ajouts utilisateur

    public Dataframe(List<String> attrNames) {
        this.nomsAttributs = new ArrayList<>(attrNames);
    }

    /** ajouter point connu (pour dataloader) */
    public void ajouterPoint(Point point) {
        verifierLongueur(point.getValues().length);
        enregistrerCategorie(point.getCategory());
        pointsAjoutes.add(point);
    }

    public void ajouterPoints(List<Point> pts) {
        pts.forEach(p -> verifierLongueur(p.getValues().length)); 
        pts.forEach(this::ajouterPoint);
    }

    /** Ajoute points de même catégorie. */
    public void createSameCatPoints(List<double[]> datas, String nomCat) {
        for (double[] d : datas) {
            verifierLongueur(d.length);
        }
        Category cat = getOrCreateCategory(nomCat);
        for (double[] d : datas) {
            points.add(new Point(cat, d));
        }
    }

    public void enleverPoint(Point point) {
        if (!points.remove(point)) {
            pointsAjoutes.remove(point);
        }
    }

    /** Nombre total de points */
    public int size() {
        return points.size() + pointsAjoutes.size();
    }

    public int nbAttributs() {
        return nomsAttributs.size();
    }

    public List<String> getNomsAttributs() {
        return Collections.unmodifiableList(nomsAttributs);
    }

    public List<Category> getCategories() {
        return Collections.unmodifiableList(listCat);
    }

    public List<Point> getPoints() {
        return Collections.unmodifiableList(points);
    }

    public List<Point> getPointsAjoutes() {
        return Collections.unmodifiableList(pointsAjoutes);
    }

    
    public Category getOrCreateCategory(String nom) {
        for (Category c : listCat) {
            if (c.getNom().equals(nom)) {
                return c;
            }
        }
        int i = listCat.size();
        Category c = new Category(nom,
                COULEURS[i % COULEURS.length],
                FORMES[(i / COULEURS.length) % FORMES.length]);
        listCat.add(c);
        return c;
    }

    private void enregistrerCategorie(Category cat) {
        if (cat != null && !listCat.contains(cat)) {
            listCat.add(cat);
        }
    }

    private void verifierLongueur(int n) {
        if (n != nbAttributs()) {
            throw new IllegalArgumentException(
                "Point à " + n + " valeurs, attendu : " + nbAttributs());
        }
    }
}
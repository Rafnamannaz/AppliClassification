package models;

import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Dataframe extends AbstractObservable {
    private static final Color[] COULEURS = {
        Color.RED, Color.BLUE, Color.GREEN, Color.ORANGE, Color.PURPLE,
        Color.BROWN, Color.DEEPPINK, Color.TEAL, Color.GOLDENROD, Color.DARKGRAY
    };

    private final List<String> nomsAttributs;
    private final List<Category> listCat = new ArrayList<>();
    private final List<Point> points = new ArrayList<>();         // jeu de référence dans un fichié
    private final List<Point> pointsAjoutes = new ArrayList<>();  // ajouts utilisateur

    public Dataframe(List<String> attrNames) {
        this.nomsAttributs = new ArrayList<>(attrNames);
    }

    
    public void ajouterPoint(Point point) {
        ajouterSansNotifier(point);
        notifierObservateurs();
    }

    public void ajouterPoints(List<Point> pts) {
        pts.forEach(p -> verifierLongueur(p.getValues().length)); 
        pts.forEach(this::ajouterSansNotifier);
        notifierObservateurs();
    }

    //pour data loader
    public void createSameCatPoints(List<double[]> datas, String nomCat) {
        for (double[] d : datas) {
            verifierLongueur(d.length);
        }
        Category cat = getOrCreateCategory(nomCat);
        for (double[] d : datas) {
            points.add(new Point(cat, d));
        }
        notifierObservateurs();
    }

    public void enleverPoint(Point point) {
        boolean enleve = points.remove(point) || pointsAjoutes.remove(point);
        if (enleve) {
            notifierObservateurs();
        }
    }

    /** Nombre total de points (référence + ajoutés) */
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
        Category c = new Category(nom, COULEURS[listCat.size() % COULEURS.length]);
        listCat.add(c);
        return c;
    }

    private void ajouterSansNotifier(Point point) {
        verifierLongueur(point.getValues().length);
        enregistrerCategorie(point.getCategory());
        pointsAjoutes.add(point);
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
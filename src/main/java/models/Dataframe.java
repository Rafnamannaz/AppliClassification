package models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javafx.scene.paint.Color;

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

    
    /** 
     * @param point
     */
    public void ajouterPoint(Point point) {
        ajouterSansNotifier(point);
        notifierObservateurs();
    }

    /** 
     * @param pts
     */
    public void ajouterPoints(List<Point> pts) {
        pts.forEach(p -> verifierValeurs(p.getValues()));
        pts.forEach(this::ajouterSansNotifier);
        notifierObservateurs();
    }

    /**
     * Reclassifie tous les points ajoutés, pas toucher au points d'origien
     * @param classifier
     */
    public void reclassifierPointsAjoutes(Classifier classifier) {
        for (Point p : pointsAjoutes) {
            p.setCategory(classifier.classify(p, this));
            enregistrerCategorie(p.getCategory());
        }
        notifierObservateurs();
    }

    /**
     * @param datas
     * @param nomCat
     */
    //pour data loader
    public void createSameCatPoints(List<double[]> datas, String nomCat) {
        for (double[] d : datas) {
            verifierValeurs(d);
        }
        Category cat = getOrCreateCategory(nomCat);
        for (double[] d : datas) {
            points.add(new Point(cat, d));
        }
        notifierObservateurs();
    }

    /** 
     * @param point
     */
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

    /** 
     * @return int
     */
    public int nbAttributs() {
        return nomsAttributs.size();
    }

    /** 
     * @return List<String>
     */
    public List<String> getNomsAttributs() {
        return Collections.unmodifiableList(nomsAttributs);
    }

    /** 
     * @return List<Category>
     */
    public List<Category> getCategories() {
        return Collections.unmodifiableList(listCat);
    }

    /** 
     * @return List<Point>
     */
    public List<Point> getPoints() {
        return Collections.unmodifiableList(points);
    }

    /** 
     * @return List<Point>
     */
    public List<Point> getPointsAjoutes() {
        return Collections.unmodifiableList(pointsAjoutes);
    }

    /** 
     * @param nom
     * @return Category
     */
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

    /** 
     * @param point
     */
    private void ajouterSansNotifier(Point point) {
        verifierValeurs(point.getValues());
        enregistrerCategorie(point.getCategory());
        pointsAjoutes.add(point);
    }

    /** 
     * @param cat
     */
    private void enregistrerCategorie(Category cat) {
        if (cat != null && !listCat.contains(cat)) {
            listCat.add(cat);
        }
    }

    /**
     * @param values
     */
    private void verifierValeurs(double[] values) {
        verifierLongueur(values.length);
        for (double v : values) {
            // un NaN ou  valeur infinie pourrait casser l'échelle du nuage de points
            if (!Double.isFinite(v)) {
                throw new IllegalArgumentException("Valeur non finie : " + v);
            }
        }
    }

    /**
     * @param n
     */
    private void verifierLongueur(int n) {
        if (n != nbAttributs()) {
            throw new IllegalArgumentException(
                "Point à " + n + " valeurs, attendu : " + nbAttributs());
        }
    }
}
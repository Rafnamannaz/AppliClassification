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

    private final List<String> nomsColonnes;          // toutes les colonnes sauf la catégorie, ignorées comprises
    private final List<DescripteurColonne> types;     // un type par colonne
    private final List<String> nomsAttributs;         // colonnes non ignorées : distances et axes
    private final List<Category> listCat = new ArrayList<>();
    private final List<Point> points = new ArrayList<>();         // jeu de référence dans un fichié
    private final List<Point> pointsAjoutes = new ArrayList<>();  // ajouts utilisateur

    /** Toutes les colonnes numériques (fichier sans descripteur) */
    public Dataframe(List<String> attrNames) {
        this(attrNames, Collections.nCopies(attrNames.size(), DescripteurColonne.NUMERIQUE));
    }

    public Dataframe(List<String> nomsColonnes, List<DescripteurColonne> types) {
        if (nomsColonnes.size() != types.size()) {
            throw new IllegalArgumentException("Un type est attendu par colonne");
        }
        this.nomsColonnes = new ArrayList<>(nomsColonnes);
        this.types = new ArrayList<>(types);
        this.nomsAttributs = new ArrayList<>();
        for (int i = 0; i < nomsColonnes.size(); i++) {
            if (!types.get(i).estIgnore()) {
                nomsAttributs.add(nomsColonnes.get(i));
            }
        }
    }

    /**
     * Convertit les valeurs réelles d'une ligne (une par colonne) en valeurs pour les distances
     * @param valeursReelles
     * @return double[]
     */
    public double[] numeriser(String[] valeursReelles) {
        if (valeursReelles.length != nomsColonnes.size()) {
            throw new IllegalArgumentException(
                valeursReelles.length + " valeurs, attendu : " + nomsColonnes.size());
        }
        double[] valeurs = new double[nbAttributs()];
        int j = 0;
        for (int i = 0; i < valeursReelles.length; i++) {
            if (types.get(i).estIgnore()) {
                continue;
            }
            try {
                valeurs[j++] = types.get(i).numeriser(valeursReelles[i]);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                    "colonne " + nomsColonnes.get(i) + " : " + e.getMessage(), e);
            }
        }
        return valeurs;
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
     * Reclassifie tous les points ajoutés, pas toucher au points d'origine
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
        ajouterReferences(datas.stream().map(RawPoint::new).toList(), nomCat);
    }

    /**
     * Ajoute au jeu de référence des points d'une même catégorie, en gardant leurs valeurs réelles
     * @param bruts
     * @param nomCat
     */
    public void ajouterReferences(List<RawPoint> bruts, String nomCat) {
        for (RawPoint b : bruts) {
            verifierValeurs(b.getValues());
        }
        Category cat = getOrCreateCategory(nomCat);
        for (RawPoint b : bruts) {
            points.add(Point.fromEmptyPoint(cat, b));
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
     * @return List<String>
     */
    public List<String> getNomsColonnes() {
        return Collections.unmodifiableList(nomsColonnes);
    }

    /**
     * @return List<DescripteurColonne>
     */
    public List<DescripteurColonne> getTypes() {
        return Collections.unmodifiableList(types);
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
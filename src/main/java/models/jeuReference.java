package models;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


final class JeuReference {

    static final class Voisin {
        final Point point;
        final double distance;

        Voisin(Point point, double distance) {
            this.point = point;
            this.distance = distance;
        }
    }

    private final List<Point> points;
    private final double[][] vecteurs;
    private final double[] min;       
    private final double[] etendue;   

    JeuReference(Dataframe df, boolean normaliser) {
        this.points = new ArrayList<>(df.getPoints());
        if (points.isEmpty()) {
            throw new IllegalStateException("Aucun point de référence");
        }
        int nb = df.nbAttributs();

        if (normaliser) {
            this.min = new double[nb];
            double[] max = new double[nb];
            Arrays.fill(min, Double.POSITIVE_INFINITY);
            Arrays.fill(max, Double.NEGATIVE_INFINITY);
            for (Point p : points) {
                double[] v = p.getValues();
                for (int i = 0; i < nb; i++) {
                    min[i] = Math.min(min[i], v[i]);
                    max[i] = Math.max(max[i], v[i]);
                }
            }
            this.etendue = new double[nb];
            for (int i = 0; i < nb; i++) {
                etendue[i] = max[i] - min[i];
            }
        } else {
            this.min = null;
            this.etendue = null;
        }

        this.vecteurs = new double[points.size()][];
        for (int i = 0; i < points.size(); i++) {
            vecteurs[i] = convertir(points.get(i).getValues());
        }
    }

    //normalise les valeurs si nécessaire 
    double[] convertir(double[] valeurs) {
        if (etendue == null) {
            return valeurs;
        }
        double[] resultat = new double[valeurs.length];
        for (int i = 0; i < valeurs.length; i++) {
            resultat[i] = etendue[i] == 0 ? 0 : (valeurs[i] - min[i]) / etendue[i];
        }
        return resultat;
    }

    int taille() {
        return points.size();
    }

    double[] vecteur(int i) {
        return vecteurs[i];
    }

    Category categorie(int i) {
        return points.get(i).getCategory();
    }

   
    List<Voisin> voisinsTries(double[] cible, Distance distance, int exclu) {
        List<Voisin> liste = new ArrayList<>(points.size());
        for (int i = 0; i < points.size(); i++) {
            if (i != exclu) {
                liste.add(new Voisin(points.get(i), distance.distance(cible, vecteurs[i])));
            }
        }
        liste.sort(Comparator.comparingDouble(v -> v.distance)); 
        return liste;
    }

    /** Catégorie majoritaire parmi les k premiers voisins  */
    static Category voter(List<Voisin> tries, int k) {
        Map<Category, Integer> votes = new LinkedHashMap<>(); 
        for (int i = 0; i < k; i++) {
            votes.merge(tries.get(i).point.getCategory(), 1, Integer::sum);
        }
        Category gagnante = null;
        int meilleur = 0;
        for (Map.Entry<Category, Integer> e : votes.entrySet()) {
            if (e.getValue() > meilleur) { 
                meilleur = e.getValue();
                gagnante = e.getKey();
            }
        }
        return gagnante;
    }
}
package models;

/** d(a, b) = racine de la somme des (a_i - b_i)² */
public class DistanceEuclidienne implements Distance {

    @Override
    public double distance(double[] a, double[] b) {
        double somme = 0;
        for (int i = 0; i < a.length; i++) {
            double ecart = a[i] - b[i];
            somme += ecart * ecart;
        }
        return Math.sqrt(somme);
    }

    @Override
    public String toString() {
        return "Euclidienne";
    }
}
package models;

/** d(a, b) = somme des |a_i - b_i| */
public class DistanceManhattan implements Distance {

    @Override
    public double distance(double[] a, double[] b) {
        double somme = 0;
        for (int i = 0; i < a.length; i++) {
            somme += Math.abs(a[i] - b[i]);
        }
        return somme;
    }

    @Override
    public String toString() {
        return "Manhattan";
    }
}
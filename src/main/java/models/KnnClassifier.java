package models;

import java.util.List;
import java.util.Objects;


public class KnnClassifier implements Classifier {
    private final int k;
    private final Distance distance;
    private final boolean normaliser;

    public KnnClassifier(int k, Distance distance, boolean normaliser) {
        if (k < 1) {
            throw new IllegalArgumentException("k doit être supérieur ou égal à 1");
        }
        this.k = k;
        this.distance = Objects.requireNonNull(distance);
        this.normaliser = normaliser;
    }

    public int getK() {
        return k;
    }

    /** Même classifieur (distance, normalisation) avec un autre k */
    public KnnClassifier avecK(int nouveauK) {
        return new KnnClassifier(nouveauK, distance, normaliser);
    }

    @Override
    public Category classify(RawPoint point, Dataframe dataframe) {
        if (point.getValues().length != dataframe.nbAttributs()) {
            throw new IllegalArgumentException("Point à " + point.getValues().length
                + " valeurs, attendu : " + dataframe.nbAttributs());
        }
        JeuReference jeu = new JeuReference(dataframe, normaliser);
        List<JeuReference.Voisin> tries =
            jeu.voisinsTries(jeu.convertir(point.getValues()), distance, -1);
        return JeuReference.voter(tries, Math.min(k, tries.size())); 
    }
}
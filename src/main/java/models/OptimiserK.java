package models;

import java.util.List;

/**
 * Cherche le meilleur k 
 */
public final class OptimiserK {

    public static final class Resultat {
        private final int k;
        private final double precision;

        private Resultat(int k, double precision) {
            this.k = k;
            this.precision = precision;
        }

        public int getK() {
            return k;
        }

       
        public double getPrecision() {
            return precision;
        }
    }

    private OptimiserK() {
    }

    
    public static Resultat meilleurK(Dataframe df, Distance distance, boolean normaliser,
                                     int kMin, int kMax) {
        JeuReference jeu = new JeuReference(df, normaliser);
        int n = jeu.taille();
        if (n < 2) {
            throw new IllegalStateException("Il faut au moins 2 points de référence");
        }
        int kMaxEffectif = Math.min(kMax, n - 1);
        if (kMin < 1 || kMin > kMaxEffectif) {
            throw new IllegalArgumentException("Intervalle de k invalide : [" + kMin + ", " + kMax + "]");
        }

        int[] corrects = new int[kMaxEffectif + 1];
        for (int i = 0; i < n; i++) {
            List<JeuReference.Voisin> tries = jeu.voisinsTries(jeu.vecteur(i), distance, i);
            Category vraie = jeu.categorie(i);
            for (int k = kMin; k <= kMaxEffectif; k++) {
                if (JeuReference.voter(tries, k) == vraie) {
                    corrects[k]++;
                }
            }
        }

        int meilleur = kMin;
        for (int k = kMin + 1; k <= kMaxEffectif; k++) {
            if (corrects[k] > corrects[meilleur]) {
                meilleur = k;
            }
        }
        return new Resultat(meilleur, (double) corrects[meilleur] / n);
    }
}
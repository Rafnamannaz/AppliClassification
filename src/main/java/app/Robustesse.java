package app;

import models.Dataframe;
import models.Dataloader;
import models.Distance;
import models.DistanceEuclidienne;
import models.DistanceManhattan;
import models.OptimiserK;

import java.io.File;
import java.io.IOException;

/**
 * sécnario de console qui charge les jeux de data/ et donne robustesse du k-NN
 * pour plusieurs k, les deux distances et avec et sans normalisation (cf tableaux du README)
 * 
 * pour lancer : mvn -q javafx:run@robustesse
 */
public final class Robustesse {
    private static final String[] FICHIERS = {"data/jalon1.csv", "data/resultat.csv", "data/jalon2-example.csv"};
    private static final int[] K = {1, 3, 5, 7, 9, 11, 15};
    private static final int K_MAX = 30;

    private Robustesse() {
    }

    public static void main(String[] args) throws IOException {
        Distance[] distances = {new DistanceEuclidienne(), new DistanceManhattan()};
        for (String chemin : FICHIERS) {
            Dataframe df = new Dataloader().loadFile(new File(chemin), ",");
            System.out.println("#### " + chemin + " (" + df.size() + " points)");
            System.out.println();
            StringBuilder entete = new StringBuilder("| Distance | Normalisée |");
            StringBuilder ligne = new StringBuilder("|---|---|");
            for (int k : K) {
                entete.append(" k=").append(k).append(" |");
                ligne.append("---|");
            }
            System.out.println(entete + " Meilleur k (1 à " + K_MAX + ") |");
            System.out.println(ligne + "---|");
            for (Distance d : distances) {
                for (boolean normaliser : new boolean[]{false, true}) {
                    double[] precisions = OptimiserK.precisionsParK(df, d, normaliser, 1, K_MAX);
                    OptimiserK.Resultat meilleur = OptimiserK.meilleurK(df, d, normaliser, 1, K_MAX);
                    StringBuilder resultat = new StringBuilder("| " + d + " | " + (normaliser ? "oui" : "non") + " |");
                    for (int k : K) {
                        resultat.append(' ').append(pourcent(precisions[k])).append(" |");
                    }
                    System.out.println(resultat + " k=" + meilleur.getK() + " : " + pourcent(meilleur.getPrecision()) + " |");
                }
            }
            System.out.println();
        }
    }

    private static String pourcent(double precision) {
        return String.format("%.1f %%", precision * 100);
    }
}

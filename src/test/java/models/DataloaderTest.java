package app;

import models.Category;
import models.Dataframe;
import models.Dataloader;

import java.io.File;
import java.io.IOException;

import java.util.Arrays;



public class DataloaderTest {
    // réecire le test propre avec Junit
    public static void main(String[] args) throws IOException {
        File f = new File(args.length > 0 ? args[0] : "data/jalon1.csv");
        String sep = args.length > 1 ? args[1] : ",";

        Dataframe df = new Dataloader().loadFile(f, sep);

        System.out.println("Attributs (" + df.nbAttributs() + ") : " + df.getNomsAttributs());
        System.out.println("Points de référence : " + df.getPoints().size());
        for (Category c : df.getCategories()) {
            long n = df.getPoints().stream().filter(p -> p.getCategory() == c).count();
            System.out.println("  catégorie  " + c.getNom() + "  : " + n + " points, " + c.getCouleur());
        }
        System.out.println("Cinq premiers points :");
        df.getPoints().stream().limit(5).forEach(
                p -> System.out.println("  " + Arrays.toString(p.getValues()) + " -> " + p.getCategory().getNom()));

        System.out.println("####################################");
       
    }

}
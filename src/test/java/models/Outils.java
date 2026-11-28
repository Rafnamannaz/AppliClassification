package models;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Fabriques partagées par les tests. */
public final class Outils {
    private Outils() {
    }

    public static Dataframe dataframe(String... nomsAttributs) {
        return new Dataframe(Arrays.asList(nomsAttributs));
    }

    /** Ajoute un point au jeu de référence, comme le ferait une ligne de fichier. */
    public static void ref(Dataframe df, String categorie, double... valeurs) {
        df.createSameCatPoints(List.<double[]>of(valeurs), categorie);
    }

    public static Point point(Category categorie, double... valeurs) {
        return new Point(categorie, valeurs);
    }

    public static Path fichier(Path dossier, String nom, String contenu) throws IOException {
        return Files.writeString(dossier.resolve(nom), contenu, StandardCharsets.UTF_8);
    }

    /** Compte les notifications reçues d'un observable. */
    public static AtomicInteger compter(Observable observable) {
        AtomicInteger n = new AtomicInteger();
        observable.ajouterObservateur(source -> n.incrementAndGet());
        return n;
    }
}

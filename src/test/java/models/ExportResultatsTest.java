package models;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ExportResultatsTest {

    @TempDir
    Path dossier;

    @Test
    void exporteLesValeursReellesEtLaCategorieDesPointsAjoutes() throws IOException {
        Dataframe df = new Dataframe(List.of("Taille", "Vaccin", "Prenom"), List.of(
            DescripteurColonne.NUMERIQUE, DescripteurColonne.lire("ordinal(non;oui)"), DescripteurColonne.IGNORE));
        Outils.ref(df, "x", 1, 0);
        String[] reelles = {"8", "oui", "Zoe"};
        df.ajouterPoint(new Point(df.getOrCreateCategory("y"), df.numeriser(reelles), reelles));
        File f = dossier.resolve("export.csv").toFile();

        ExportResultats.exporterPointsAjoutes(df, f, ";");

        // seuls les points ajoutés sont exportés, pas le jeu de référence
        assertEquals(List.of("Taille;Vaccin;Prenom;Categorie", "8;oui;Zoe;y"),
            Files.readAllLines(f.toPath(), StandardCharsets.UTF_8));
    }

    @Test
    void leFichierExporteSeRecharge() throws IOException {
        Dataframe df = Outils.dataframe("A", "B");
        Outils.ref(df, "x", 1, 2);
        String[] reelles = {"3.5", "4"};
        df.ajouterPoint(new Point(df.getOrCreateCategory("x"), df.numeriser(reelles), reelles));
        File f = dossier.resolve("export.csv").toFile();

        ExportResultats.exporterPointsAjoutes(df, f, ",");
        Dataframe recharge = new Dataloader().loadFile(f, ",");

        assertEquals(1, recharge.size());
        assertArrayEquals(new double[]{3.5, 4}, recharge.getPoints().get(0).getValues());
        assertEquals("x", recharge.getPoints().get(0).getCategory().getNom());
    }
}

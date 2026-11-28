package models;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Exporte les points ajoutés et leur catégorie estimée dans un CSV, au même format que les fichiers chargés */
public final class ExportResultats {

    private ExportResultats() {
    }

    // shortcut: une valeur qui contient le séparateur casse la ligne, à échapper si ça arrive
    public static void exporterPointsAjoutes(Dataframe df, File f, String sep) throws IOException {
        List<String> lignes = new ArrayList<>();
        List<String> entete = new ArrayList<>(df.getNomsColonnes());
        entete.add("Categorie");
        lignes.add(String.join(sep, entete));

        for (Point p : df.getPointsAjoutes()) {
            List<String> valeurs = new ArrayList<>();
            if (p.getValeursReelles() != null) {
                valeurs.addAll(Arrays.asList(p.getValeursReelles()));
            } else {
                // point sans valeurs réelles : ses valeurs numériques
                for (double v : p.getValues()) {
                    valeurs.add(String.valueOf(v));
                }
            }
            valeurs.add(p.getCategory() != null ? p.getCategory().getNom() : "");
            lignes.add(String.join(sep, valeurs));
        }
        Files.write(f.toPath(), lignes, StandardCharsets.UTF_8);
    }
}

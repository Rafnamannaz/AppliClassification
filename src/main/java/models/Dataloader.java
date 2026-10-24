package models;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class Dataloader {

    /**
     * Charge un CSV : dernière colonne = catégorie, les autres = attributs
     */
    public Dataframe loadFile(File f, String sep) throws IOException {
        if (sep == null || sep.isEmpty()) {
            throw new IllegalArgumentException("Séparateur vide");
        }

        Map<String, List<double[]>> parCategorie = new LinkedHashMap<>();
        List<String> nomsAttributs = null;
        int nbColonnes = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(f, StandardCharsets.UTF_8))) {
            String line;
            int numLigne = 0;
            while ((line = br.readLine()) != null) {
                numLigne++;
                // retire le BOM UTF-8 seulement s'il est présent
                if (numLigne == 1 && !line.isEmpty() && line.charAt(0) == 0xFEFF) {
                    line = line.substring(1);
                }
                if (line.isBlank()) {
                    continue;
                }

                String[] cells = line.split(sep, -1);

                if (nomsAttributs == null) { // première ligne -> en-tête
                    if (cells.length < 2) {
                        throw new IllegalArgumentException(
                            "En-tête : au moins 2 colonnes attendues avec le séparateur  " + sep);
                    }
                    nbColonnes = cells.length;
                    nomsAttributs = new ArrayList<>();
                    for (int i = 0; i < nbColonnes - 1; i++) {
                        nomsAttributs.add(cells[i].trim());
                    }
                    continue;
                }

                if (cells.length != nbColonnes) {
                    throw new IllegalArgumentException("Ligne " + numLigne + " : "
                        + cells.length + " colonnes, attendu : " + nbColonnes);
                }

                double[] values = new double[nbColonnes - 1];
                for (int i = 0; i < values.length; i++) {
                    try {
                        // Si chiffre a virgule pour changer les , -> . pour pouvoir les lires sans pb si sep = , 
                        values[i] = Double.parseDouble(cells[i].trim().replace(',', '.')); 
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Ligne " + numLigne + ", colonne "
                            + nomsAttributs.get(i) + " : valeur non numérique  " + cells[i] + " ", e);
                    }
                }

                String cat = cells[nbColonnes - 1].trim();
                if (cat.isEmpty()) {
                    throw new IllegalArgumentException("Ligne " + numLigne + " : catégorie vide");
                }
                parCategorie.computeIfAbsent(cat, k -> new ArrayList<>()).add(values);
            }
        }

        if (nomsAttributs == null || parCategorie.isEmpty()) {
            throw new IllegalArgumentException("Fichier sans données");
        }

        Dataframe df = new Dataframe(nomsAttributs);
        for (Map.Entry<String, List<double[]>> e : parCategorie.entrySet()) {
            df.createSameCatPoints(e.getValue(), e.getKey());
        }
        return df;
    }
}

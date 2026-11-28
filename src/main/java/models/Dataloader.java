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
     * Charge un CSV : dernière colonne = catégorie, les autres = attributs.
     * Si un fichier <nom>-desc.csv existe à côté, il donne le type de chaque colonne,
     * sinon toutes les colonnes sont numériques.
     */
    public Dataframe loadFile(File f, String sep) throws IOException {
        if (sep == null || sep.isEmpty()) {
            throw new IllegalArgumentException("Séparateur vide");
        }
        Map<String, DescripteurColonne> descripteur = lireDescripteur(fichierDescripteur(f));

        Map<String, List<double[]>> parCategorie = new LinkedHashMap<>();
        List<String> entete = null;
        List<DescripteurColonne> types = new ArrayList<>();
        List<String> nomsAttributs = new ArrayList<>();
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

                if (entete == null) { // première ligne -> en-tête
                    if (cells.length < 2) {
                        throw new IllegalArgumentException(
                            "En-tête : au moins 2 colonnes attendues avec le séparateur  " + sep);
                    }
                    nbColonnes = cells.length;
                    entete = new ArrayList<>();
                    for (String cell : cells) {
                        entete.add(cell.trim());
                    }
                    for (String nomDecrit : descripteur.keySet()) {
                        if (!entete.contains(nomDecrit)) {
                            throw new IllegalArgumentException(
                                "Descripteur : colonne " + nomDecrit + " absente du fichier");
                        }
                    }
                    for (int i = 0; i < nbColonnes - 1; i++) {
                        // une colonne non décrite est ignorée, sauf s'il n'y a pas de descripteur
                        DescripteurColonne type = descripteur.isEmpty()
                            ? DescripteurColonne.NUMERIQUE
                            : descripteur.getOrDefault(entete.get(i), DescripteurColonne.IGNORE);
                        types.add(type);
                        if (!type.estIgnore()) {
                            nomsAttributs.add(entete.get(i));
                        }
                    }
                    continue;
                }

                if (cells.length != nbColonnes) {
                    throw new IllegalArgumentException("Ligne " + numLigne + " : "
                        + cells.length + " colonnes, attendu : " + nbColonnes);
                }

                double[] values = new double[nomsAttributs.size()];
                int j = 0;
                for (int i = 0; i < nbColonnes - 1; i++) {
                    if (types.get(i).estIgnore()) {
                        continue;
                    }
                    try {
                        values[j++] = types.get(i).numeriser(cells[i]);
                    } catch (IllegalArgumentException e) {
                        throw new IllegalArgumentException("Ligne " + numLigne + ", colonne "
                            + entete.get(i) + " : " + e.getMessage(), e);
                    }
                }

                String cat = cells[nbColonnes - 1].trim();
                if (cat.isEmpty()) {
                    throw new IllegalArgumentException("Ligne " + numLigne + " : catégorie vide");
                }
                parCategorie.computeIfAbsent(cat, k -> new ArrayList<>()).add(values);
            }
        }

        if (entete == null || parCategorie.isEmpty()) {
            throw new IllegalArgumentException("Fichier sans données");
        }

        Dataframe df = new Dataframe(nomsAttributs);
        for (Map.Entry<String, List<double[]>> e : parCategorie.entrySet()) {
            df.createSameCatPoints(e.getValue(), e.getKey());
        }
        return df;
    }

    /** donnees.csv -> donnees-desc.csv, dans le même dossier */
    static File fichierDescripteur(File f) {
        String nom = f.getName();
        int point = nom.lastIndexOf('.');
        String base = point > 0 ? nom.substring(0, point) : nom;
        String extension = point > 0 ? nom.substring(point) : "";
        return new File(f.getParentFile(), base + "-desc" + extension);
    }

    /** Lit les lignes <nomColonne>,<type> ; renvoie une map vide s'il n'y a pas de descripteur */
    private static Map<String, DescripteurColonne> lireDescripteur(File desc) throws IOException {
        Map<String, DescripteurColonne> types = new LinkedHashMap<>();
        if (!desc.isFile()) {
            return types;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(desc, StandardCharsets.UTF_8))) {
            String line;
            int numLigne = 0;
            while ((line = br.readLine()) != null) {
                numLigne++;
                if (numLigne == 1 && !line.isEmpty() && line.charAt(0) == 0xFEFF) {
                    line = line.substring(1);
                }
                if (line.isBlank()) {
                    continue;
                }
                // limite 2 : les valeurs ordinales peuvent contenir d'autres séparateurs
                String[] parties = line.split(",", 2);
                try {
                    if (parties.length != 2) {
                        throw new IllegalArgumentException("format attendu <nomColonne>,<type>");
                    }
                    types.put(parties[0].trim(), DescripteurColonne.lire(parties[1]));
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                        desc.getName() + ", ligne " + numLigne + " : " + e.getMessage(), e);
                }
            }
        }
        return types;
    }
}

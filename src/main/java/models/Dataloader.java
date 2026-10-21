package models;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class Dataloader {

    public Dataframe loadFile(File f, String sep) {
        if (sep == null || sep.isEmpty()) {
            throw new IllegalArgumentException("Séparateur vide");
        }
        
        List<String> lst_attr_n = new ArrayList<>();
        // hashmap {cat: [[1.0, 20.2, 344.24...]...]}
        Map<String, List<double[]>> dataValues = new HashMap<>();


        try (BufferedReader br = new BufferedReader(new FileReader(f.getAbsolutePath()))) {
            String line;
            int l_n = -1; // line number, -1 = start

            while ((line = br.readLine()) != null) {
                l_n++;
                if (l_n == 0) {
                    lst_attr_n.addAll(Arrays.asList(line.split(sep)));
                    continue;
                }

                // values of the line
                String[] lVals = line.split(sep);
                double[] getted_values = new double[lVals.length-1];
                String category = lVals[lVals.length-1];

                // TODO: vérif que ça marche
                for (int i = 0; i < lVals.length-1; i++) {
                    getted_values[i] = Double.parseDouble(lVals[i]);
                }

                if (dataValues.containsKey(category)) {
                    dataValues.get(category).add(getted_values);
                } else {
                    dataValues.put(category, new ArrayList<>(Collections.singleton(getted_values)));
                }

            }
        } catch (IOException e) {
            System.err.println("Error reading file.");
            e.printStackTrace();
            System.exit(1);
        }

        Dataframe df = new Dataframe(lst_attr_n);
        for (String key : dataValues.keySet()) {
            df.createSameCatPoints(dataValues.get(key), key);
        }

        return df;
    }
}

package models;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class Dataloader {

    public Dataframe loadFile(File f) {
        List<String> lst_attr_n = new ArrayList<>();

        String sep = ";";

        try (BufferedReader br = new BufferedReader(new FileReader(f.getAbsolutePath()))) {
            String line;
            int l_n = -1; // line number, -1 = start

            // hashmap {cat: [...values]}
            Map<String, List<Double[]>> values = new HashMap<>();

            while ((line = br.readLine()) != null) {
                l_n++;
                if (l_n == 0) {
                    lst_attr_n.addAll(Arrays.asList(line.split(sep)));
                    continue;
                }

                // values of the line
                String[] lVals = line.split(sep);
                for (String v : lVals) {
                    // TODO: vérif que ça marche
                    List<Double[]> hash_lst = values.get(lVals[lVals.length-1]);
                    Double[] getted_values = new Double[];
                    for (String str_v : lVals) {
                        hash_lst.add(Double.parseDouble(str_v));
                    }

                    // TODO : transformer le String[] en Double[]
                }

            }
        } catch (IOException e) {
            System.err.println("Error reading file.");
            System.exit(1);
        }



        Dataframe df = new Dataframe()
    }
}

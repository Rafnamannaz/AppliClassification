package models;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

/** Type d'une colonne, lu dans le fichier descripteur (-desc.csv) */
public final class DescripteurColonne {

    public enum Type { NUMERIQUE, ORDINAL, IGNORE }

    public static final DescripteurColonne NUMERIQUE = new DescripteurColonne(Type.NUMERIQUE, List.of());
    public static final DescripteurColonne IGNORE = new DescripteurColonne(Type.IGNORE, List.of());

    private final Type type;
    private final List<String> valeursOrdinales;

    private DescripteurColonne(Type type, List<String> valeursOrdinales) {
        this.type = type;
        this.valeursOrdinales = valeursOrdinales;
    }

    /** Lit "numérique", "ignoré" ou "ordinal(a;b;c)" */
    public static DescripteurColonne lire(String texte) {
        String t = texte.trim();
        String bas = t.toLowerCase(Locale.ROOT);
        if (bas.equals("numérique") || bas.equals("numerique")) {
            return NUMERIQUE;
        }
        if (bas.equals("ignoré") || bas.equals("ignore")) {
            return IGNORE;
        }
        if (t.regionMatches(true, 0, "ordinal(", 0, 8) && t.endsWith(")")) {
            List<String> valeurs = Arrays.stream(t.substring(8, t.length() - 1).split(";", -1))
                .map(String::trim)
                .toList();
            if (valeurs.contains("") || new HashSet<>(valeurs).size() != valeurs.size()) {
                throw new IllegalArgumentException("Valeurs ordinales vides ou en double : " + t);
            }
            return new DescripteurColonne(Type.ORDINAL, valeurs);
        }
        throw new IllegalArgumentException("Type de colonne inconnu : " + t);
    }

    public Type getType() {
        return type;
    }

    public boolean estIgnore() {
        return type == Type.IGNORE;
    }

    public List<String> getValeursOrdinales() {
        return valeursOrdinales;
    }

    /** Valeur utilisée pour les distances : le nombre lu, ou le rang de la valeur ordinale (0, 1, 2...) */
    public double numeriser(String valeur) {
        String v = valeur.trim();
        switch (type) {
            case ORDINAL:
                int rang = valeursOrdinales.indexOf(v);
                if (rang < 0) {
                    throw new IllegalArgumentException("valeur " + v + " absente de " + valeursOrdinales);
                }
                return rang;
            case NUMERIQUE:
                try {
                    // virgule décimale acceptée
                    return Double.parseDouble(v.replace(',', '.'));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("valeur non numérique " + v, e);
                }
            default:
                throw new IllegalStateException("Une colonne ignorée n'a pas de valeur numérique");
        }
    }
}

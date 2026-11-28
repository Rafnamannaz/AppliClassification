package models;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataloaderTest {
    private final Dataloader loader = new Dataloader();

    @TempDir
    Path dossier;

    private Dataframe charger(String contenu, String sep) throws IOException {
        File f = Outils.fichier(dossier, "donnees.csv", contenu).toFile();
        return loader.loadFile(f, sep);
    }

    private static double[] valeurs(Dataframe df, int i) {
        return df.getPoints().get(i).getValues();
    }

    private static List<String> nomsCategories(Dataframe df) {
        return df.getCategories().stream().map(Category::getNom).collect(Collectors.toList());
    }

    // ---------- cas nominaux ----------

    @Test
    void chargeUnFichierSepareParDesVirgules() throws IOException {
        Dataframe df = charger("A,B,Cat\n1,2,x\n3,4,y\n", ",");

        assertEquals(List.of("A", "B"), df.getNomsAttributs());
        assertEquals(2, df.getPoints().size());
        assertArrayEquals(new double[]{1, 2}, valeurs(df, 0));
        assertEquals("x", df.getPoints().get(0).getCategory().getNom());
        assertEquals("y", df.getPoints().get(1).getCategory().getNom());
    }

    @Test
    void lEnTeteNeContientPasLaColonneCategorie() throws IOException {
        Dataframe df = charger("ID,NOTE 1,NOTE 2,Reussite\n1,12,14,oui\n", ",");

        assertEquals(List.of("ID", "NOTE 1", "NOTE 2"), df.getNomsAttributs());
        assertEquals(3, df.nbAttributs());
    }

    @ParameterizedTest
    @ValueSource(strings = {",", ";", "\t", "|", ".", "#", "::"})
    void accepteTousLesSeparateurs(String sep) throws IOException {
        String contenu = String.join(sep, "A", "B", "Cat") + "\n" + String.join(sep, "1", "2", "x") + "\n";

        Dataframe df = charger(contenu, sep);

        assertEquals(List.of("A", "B"), df.getNomsAttributs());
        assertArrayEquals(new double[]{1, 2}, valeurs(df, 0));
        assertEquals("x", df.getPoints().get(0).getCategory().getNom());
    }

    @Test
    void accepteLaVirguleDecimaleAvecUnPointVirgule() throws IOException {
        Dataframe df = charger("A;B;Cat\n1,5;2,25;x\n", ";");

        assertArrayEquals(new double[]{1.5, 2.25}, valeurs(df, 0));
    }

    @Test
    void accepteLePointDecimal() throws IOException {
        Dataframe df = charger("A,B,Cat\n1.5,2.25,x\n", ",");

        assertArrayEquals(new double[]{1.5, 2.25}, valeurs(df, 0));
    }

    @Test
    void accepteLesNegatifsEtLaNotationScientifique() throws IOException {
        Dataframe df = charger("A,B,Cat\n-3,1e2,x\n", ",");

        assertArrayEquals(new double[]{-3, 100}, valeurs(df, 0));
    }

    @Test
    void ignoreLeBomUtf8DesExportsExcel() throws IOException {
        Dataframe df = charger("\uFEFFA,B,Cat\n1,2,x\n", ",");

        assertEquals(List.of("A", "B"), df.getNomsAttributs());
    }

    @Test
    void ignoreLesLignesVides() throws IOException {
        Dataframe df = charger("A,Cat\n\n1,x\n\n\n2,y\n\n", ",");

        assertEquals(2, df.getPoints().size());
    }

    @Test
    void accepteLesFinsDeLigneWindows() throws IOException {
        Dataframe df = charger("A,Cat\r\n1,x\r\n2,y\r\n", ",");

        assertEquals(List.of("x", "y"), nomsCategories(df));
    }

    @Test
    void accepteUnFichierSansRetourALaLigneFinal() throws IOException {
        Dataframe df = charger("A,Cat\n1,x\n2,y", ",");

        assertEquals(2, df.getPoints().size());
    }

    @Test
    void retireLesEspacesAutourDesNomsDesValeursEtDesCategories() throws IOException {
        Dataframe df = charger("A , B ,Cat\n 1 , 2 , x \n", ",");

        assertEquals(List.of("A", "B"), df.getNomsAttributs());
        assertArrayEquals(new double[]{1, 2}, valeurs(df, 0));
        assertEquals("x", df.getPoints().get(0).getCategory().getNom());
    }

    @Test
    void conserveLesAccentsDesNomsEtDesCategories() throws IOException {
        Dataframe df = charger("Âge,Réussite\n20,Très-Bien\n", ",");

        assertEquals(List.of("Âge"), df.getNomsAttributs());
        assertEquals("Très-Bien", df.getPoints().get(0).getCategory().getNom());
    }

    @Test
    void unSeulAttributPlusLaCategorieSuffit() throws IOException {
        Dataframe df = charger("A,Cat\n1,x\n", ",");

        assertEquals(1, df.nbAttributs());
    }

    @Test
    void autantDePointsQueDeLignesDeDonneesDoublonsCompris() throws IOException {
        Dataframe df = charger("A,Cat\n1,x\n1,x\n1,x\n2,y\n", ",");

        assertEquals(4, df.getPoints().size());
    }

    // ---------- catégories ----------

    @Test
    void lesCategoriesSontDansLOrdreDApparitionDansLeFichier() throws IOException {
        Dataframe df = charger("A,Cat\n1,y\n2,x\n3,y\n4,z\n", ",");

        assertEquals(List.of("y", "x", "z"), nomsCategories(df));
    }

    @Test
    void uneSeuleInstanceDeCategoryParNom() throws IOException {
        Dataframe df = charger("A,Cat\n1,x\n2,y\n3,x\n", ",");

        List<Category> pourX = df.getPoints().stream()
            .filter(p -> p.getCategory().getNom().equals("x"))
            .map(Point::getCategory)
            .collect(Collectors.toList());

        assertEquals(2, pourX.size());
        assertSame(pourX.get(0), pourX.get(1));
        assertEquals(2, df.getCategories().size());
    }

    @Test
    void lesPointsDUneMemeCategorieGardentLOrdreDuFichier() throws IOException {
        Dataframe df = charger("A,Cat\n1,x\n2,y\n3,x\n4,x\n", ",");

        List<Double> x = df.getPoints().stream()
            .filter(p -> p.getCategory().getNom().equals("x"))
            .map(p -> p.getValues()[0])
            .collect(Collectors.toList());

        assertEquals(List.of(1.0, 3.0, 4.0), x);
    }

    // ---------- indépendance des chargements ----------

    @Test
    void unNouveauChargementNeReprendPasLesPointsAjoutes() throws IOException {
        Dataframe premier = charger("A,Cat\n1,x\n", ",");
        premier.ajouterPoint(Outils.point(premier.getCategories().get(0), 9));

        Dataframe second = charger("A,Cat\n1,x\n", ",");

        assertNotSame(premier, second);
        assertEquals(1, premier.getPointsAjoutes().size());
        assertTrue(second.getPointsAjoutes().isEmpty());
    }

    @Test
    void aucunPointAjouteApresChargement() throws IOException {
        Dataframe df = charger("A,Cat\n1,x\n", ",");

        assertTrue(df.getPointsAjoutes().isEmpty());
    }

    // ---------- fichiers invalides ----------

    @Test
    void valeurNonNumeriqueIndiqueLaLigneEtLaColonne() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
            () -> charger("A,B,Cat\n1,2,x\n3,oops,y\n", ","));

        assertTrue(e.getMessage().contains("Ligne 3"), e.getMessage());
        assertTrue(e.getMessage().contains("B"), e.getMessage());
        assertTrue(e.getMessage().contains("oops"), e.getMessage());
    }

    @Test
    void nombreDeColonnesIncorrectIndiqueLaLigne() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
            () -> charger("A,B,Cat\n1,2,x\n3,y\n", ","));

        assertTrue(e.getMessage().contains("Ligne 3"), e.getMessage());
    }

    @Test
    void ligneAvecTropDeColonnesEstRefusee() {
        assertThrows(IllegalArgumentException.class, () -> charger("A,Cat\n1,2,x\n", ","));
    }

    @Test
    void categorieVideEnFinDeLigneEstRefusee() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
            () -> charger("A,B,Cat\n1,2,\n", ","));

        assertTrue(e.getMessage().contains("Ligne 2"), e.getMessage());
        assertTrue(e.getMessage().contains("catégorie vide"), e.getMessage());
    }

    @Test
    void categorieFaiteDEspacesEstRefusee() {
        assertThrows(IllegalArgumentException.class, () -> charger("A,Cat\n1,   \n", ","));
    }

    @Test
    void fichierVideEstRefuse() {
        assertThrows(IllegalArgumentException.class, () -> charger("", ","));
    }

    @Test
    void fichierSansAucuneLigneDeDonneesEstRefuse() {
        assertThrows(IllegalArgumentException.class, () -> charger("A,B,Cat\n", ","));
    }

    @Test
    void fichierDeLignesVidesEstRefuse() {
        assertThrows(IllegalArgumentException.class, () -> charger("\n\n\n", ","));
    }

    @Test
    void mauvaisSeparateurEstRefuse() {
        assertThrows(IllegalArgumentException.class, () -> charger("A,B,Cat\n1,2,x\n", ";"));
    }

    @Test
    void separateurVideOuNulEstRefuse() {
        assertThrows(IllegalArgumentException.class, () -> charger("A,Cat\n1,x\n", ""));
        assertThrows(IllegalArgumentException.class, () -> charger("A,Cat\n1,x\n", null));
    }

    @Test
    void fichierInexistantLeveUneIOException() {
        File absent = dossier.resolve("absent.csv").toFile();

        assertThrows(IOException.class, () -> loader.loadFile(absent, ","));
    }

    @ParameterizedTest
    @ValueSource(strings = {"NaN", "Infinity", "-Infinity", "1e999"})
    void valeursNonFiniesSontRefusees(String valeur) {
        assertThrows(IllegalArgumentException.class, () -> charger("A,Cat\n" + valeur + ",x\n", ","));
    }

    // ---------- descripteur (jalon 2) ----------

    private Dataframe chargerAvecDescripteur(String contenu, String descripteur) throws IOException {
        Outils.fichier(dossier, "donnees-desc.csv", descripteur);
        return charger(contenu, ",");
    }

    @Test
    void leDescripteurConvertitLesOrdinauxEnRangEtRetireLesColonnesIgnorees() throws IOException {
        Dataframe df = chargerAvecDescripteur("Taille,Vaccin,Prenom,Cat\n1.5,oui,Ana,x\n2,non,Bob,y\n",
            "Taille,numérique\nVaccin,ordinal(non;oui)\nPrenom,ignoré\n");

        assertEquals(List.of("Taille", "Vaccin"), df.getNomsAttributs());
        assertArrayEquals(new double[]{1.5, 1}, valeurs(df, 0));
        assertArrayEquals(new double[]{2, 0}, valeurs(df, 1));
    }

    @Test
    void uneColonneNonDecriteEstIgnoree() throws IOException {
        Dataframe df = chargerAvecDescripteur("A,B,Open,Cat\n1,2,true,x\n", "A,numérique\nB,numérique\n");

        assertEquals(List.of("A", "B"), df.getNomsAttributs());
    }

    @Test
    void uneValeurOrdinaleInconnueEstRefusee() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
            () -> chargerAvecDescripteur("A,Size,Cat\n1,XXXL,x\n", "A,numérique\nSize,ordinal(S;M;L)\n"));

        assertTrue(e.getMessage().contains("Ligne 2"), e.getMessage());
        assertTrue(e.getMessage().contains("Size"), e.getMessage());
    }

    @Test
    void unTypeInconnuDansLeDescripteurEstRefuse() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
            () -> chargerAvecDescripteur("A,B,Cat\n1,2,x\n", "A,numérique\nB,texte\n"));

        assertTrue(e.getMessage().contains("donnees-desc.csv, ligne 2"), e.getMessage());
    }

    @Test
    void uneColonneDecriteAbsenteDuFichierEstRefusee() {
        assertThrows(IllegalArgumentException.class,
            () -> chargerAvecDescripteur("A,B,Cat\n1,2,x\n", "A,numérique\nZ,numérique\n"));
    }

    @Test
    void chargeLExempleDuJalon2() throws IOException {
        Dataframe df = loader.loadFile(new File("data/jalon2-example.csv"), ",");

        // Color est ignorée, Size et Open sont ordinales
        assertEquals(List.of("A", "B", "C", "Size", "Open"), df.getNomsAttributs());
        assertEquals(150, df.size());
        assertArrayEquals(new double[]{5, 3.6, 1.4, 0, 1}, valeurs(df, 0));
        // les valeurs réelles gardent aussi la colonne ignorée
        assertEquals(List.of("A", "B", "C", "Size", "Color", "Open"), df.getNomsColonnes());
        assertArrayEquals(new String[]{"5", "3.6", "1.4", "XS", "yellow", "false"},
            df.getPoints().get(0).getValeursReelles());
    }
}

package controllers;

import models.Category;
import models.Classifier;
import models.DistanceEuclidienne;
import models.DistanceManhattan;
import models.Dataframe;
import models.Dataloader;
import models.KnnClassifier;
import models.Outils;
import models.Plot;
import models.Point;
import models.RawPoint;
import models.Workspace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ControleurTest {
    private static final String DEUX_GROUPES = "A,B,Cat\n0,0,x\n1,1,x\n10,10,y\n11,11,y\n";

    @TempDir
    Path dossier;

    private Workspace workspace;
    private final List<RawPoint> pointsClasses = new ArrayList<>();
    private Controleur controleur;

    @BeforeEach
    void preparer() {
        workspace = new Workspace();
        Classifier premiere = (point, df) -> {
            pointsClasses.add(point);
            return df.getCategories().get(0);
        };
        controleur = new Controleur(workspace, premiere, new Dataloader());
    }

    private File fichier(String nom, String contenu) throws IOException {
        return Outils.fichier(dossier, nom, contenu).toFile();
    }

    // ---------- chargement ----------

    @Test
    void chargerUnFichierRemplaceLeDataframeDuWorkspace() throws IOException {
        controleur.chargerFichier(fichier("d.csv", DEUX_GROUPES), ",");

        assertEquals(4, workspace.getDataframe().getPoints().size());
        assertEquals(1, workspace.getPlots().size());
    }

    @Test
    void leSeparateurChoisiEstUtilise() throws IOException {
        controleur.chargerFichier(fichier("d.csv", "A;B;Cat\n1,5;2;x\n"), ";");

        assertArrayEquals(new double[]{1.5, 2}, workspace.getDataframe().getPoints().get(0).getValues());
    }

    @Test
    void unFichierInvalideLaisseLeWorkspaceIntact() throws IOException {
        controleur.chargerFichier(fichier("bon.csv", DEUX_GROUPES), ",");
        Dataframe avant = workspace.getDataframe();
        controleur.ajouterVue();

        assertThrows(IllegalArgumentException.class,
            () -> controleur.chargerFichier(fichier("mauvais.csv", "A,B,Cat\n1,oops,x\n"), ","));

        assertSame(avant, workspace.getDataframe());
        assertEquals(2, workspace.getPlots().size());
    }

    @Test
    void unFichierInexistantLeveUneIOExceptionEtLaisseLeWorkspaceIntact() throws IOException {
        controleur.chargerFichier(fichier("bon.csv", DEUX_GROUPES), ",");
        Dataframe avant = workspace.getDataframe();

        assertThrows(IOException.class,
            () -> controleur.chargerFichier(dossier.resolve("absent.csv").toFile(), ","));

        assertSame(avant, workspace.getDataframe());
    }

    @Test
    void rechargerUnFichierEffaceLesPointsAjoutes() throws IOException {
        File f = fichier("d.csv", DEUX_GROUPES);
        controleur.chargerFichier(f, ",");
        controleur.ajouterPoint(new double[]{5, 5});

        controleur.chargerFichier(f, ",");

        assertTrue(workspace.getDataframe().getPointsAjoutes().isEmpty());
    }

    // ---------- vues ----------

    @Test
    void ajouterVueAjouteUnPlot() throws IOException {
        controleur.chargerFichier(fichier("d.csv", DEUX_GROUPES), ",");

        controleur.ajouterVue();

        assertEquals(2, workspace.getPlots().size());
    }

    @Test
    void changerAxesAgitSurLePlotDemande() throws IOException {
        controleur.chargerFichier(fichier("d.csv", "A,B,C,Cat\n1,2,3,x\n"), ",");
        controleur.ajouterVue();
        Plot premier = workspace.getPlots().get(0);
        Plot second = workspace.getPlots().get(1);

        controleur.changerAxes(second, 2, 1);

        assertEquals(0, premier.getXIndex());
        assertEquals(2, second.getXIndex());
        assertEquals(1, second.getYIndex());
    }

    @Test
    void sansFichierAjouterUneVueEstRefuse() {
        assertThrows(IllegalStateException.class, () -> controleur.ajouterVue());
    }

    // ---------- ajout et classification d'un point ----------

    @Test
    void ajouterPointClassifieEtLePlaceDansLesPointsAjoutes() throws IOException {
        controleur.chargerFichier(fichier("d.csv", DEUX_GROUPES), ",");
        Dataframe df = workspace.getDataframe();

        controleur.ajouterPoint(new double[]{5, 6});

        assertEquals(4, df.getPoints().size());
        assertEquals(1, df.getPointsAjoutes().size());
        Point ajoute = df.getPointsAjoutes().get(0);
        assertArrayEquals(new double[]{5, 6}, ajoute.getValues());
        assertSame(df.getCategories().get(0), ajoute.getCategory());
        assertEquals(1, pointsClasses.size());
        assertArrayEquals(new double[]{5, 6}, pointsClasses.get(0).getValues());
    }

    @Test
    void ajouterPointAvecUneMauvaiseTailleEstRefuse() throws IOException {
        controleur.chargerFichier(fichier("d.csv", DEUX_GROUPES), ",");

        assertThrows(IllegalArgumentException.class, () -> controleur.ajouterPoint(new double[]{1}));

        assertTrue(workspace.getDataframe().getPointsAjoutes().isEmpty());
    }

    @Test
    void sansFichierAjouterUnPointEstRefuse() {
        assertThrows(IllegalStateException.class, () -> controleur.ajouterPoint(new double[]{1, 2}));
        assertTrue(pointsClasses.isEmpty());
    }

    @Test
    void avecKnnLePointAjouteRejointLeBonGroupe() throws IOException {
        Controleur avecKnn = new Controleur(workspace, new KnnClassifier(3, new DistanceEuclidienne(), false), new Dataloader());
        avecKnn.chargerFichier(fichier("d.csv", DEUX_GROUPES), ",");

        avecKnn.ajouterPoint(new double[]{0.4, 0.6});
        avecKnn.ajouterPoint(new double[]{10.5, 10.2});

        List<Point> ajoutes = workspace.getDataframe().getPointsAjoutes();
        assertEquals("x", ajoutes.get(0).getCategory().getNom());
        assertEquals("y", ajoutes.get(1).getCategory().getNom());
    }

    @Test
    void lesPointsAjoutesNInfluencentPasLesClassificationsSuivantes() throws IOException {
        Controleur avecKnn = new Controleur(workspace, new KnnClassifier(1, new DistanceEuclidienne(), false), new Dataloader());
        avecKnn.chargerFichier(fichier("d.csv", DEUX_GROUPES), ","); 
        Category y = workspace.getDataframe().getOrCreateCategory("y");
        workspace.getDataframe().ajouterPoint(Outils.point(y, 0.1, 0.1)); 

        avecKnn.ajouterPoint(new double[]{0.1, 0.1});

        assertEquals("x", workspace.getDataframe().getPointsAjoutes().get(1).getCategory().getNom());
    }

    @Test
    void changerKReclassifieLesPointsAjoutes() throws IOException {
        Controleur avecKnn = new Controleur(workspace, new KnnClassifier(1, new DistanceEuclidienne(), false), new Dataloader());
        avecKnn.chargerFichier(fichier("d.csv", "A,B,Cat\n0,0,x\n5,5,y\n6,6,y\n"), ",");
        avecKnn.ajouterPoint(new double[]{1, 1});
        Point ajoute = workspace.getDataframe().getPointsAjoutes().get(0);
        assertEquals("x", ajoute.getCategory().getNom());

        avecKnn.changerKnn(3, new DistanceEuclidienne(), false);

        assertEquals(3, avecKnn.getKnn().getK());
        assertEquals("y", ajoute.getCategory().getNom());
    }

    @Test
    void activerLaNormalisationReclassifieLesPointsAjoutes() throws IOException {
        Controleur avecKnn = new Controleur(workspace, new KnnClassifier(1, new DistanceEuclidienne(), false), new Dataloader());
        avecKnn.chargerFichier(fichier("d.csv", "A,B,Cat\n0,0,x\n100,1,y\n"), ",");
        avecKnn.ajouterPoint(new double[]{60, 0});
        Point ajoute = workspace.getDataframe().getPointsAjoutes().get(0);
        // sans normalisation A domine : (60, 0) est plus près de (100, 1)
        assertEquals("y", ajoute.getCategory().getNom());

        avecKnn.changerKnn(1, new DistanceManhattan(), true);

        assertTrue(avecKnn.getKnn().isNormaliser());
        assertEquals("x", ajoute.getCategory().getNom());
    }

    @Test
    void robustesseUtiliseLesReglagesActuels() throws IOException {
        Controleur avecKnn = new Controleur(workspace, new KnnClassifier(1, new DistanceEuclidienne(), false), new Dataloader());
        avecKnn.chargerFichier(fichier("d.csv", DEUX_GROUPES), ",");

        assertEquals(1.0, avecKnn.robustesse(), 1e-12);
        avecKnn.changerKnn(3, new DistanceEuclidienne(), false);
        // k = 3 sur 4 points : 1 voisin du groupe pour 2 de l'autre
        assertEquals(0.0, avecKnn.robustesse(), 1e-12);
        assertEquals(1, avecKnn.meilleurK(100).getK());
    }

    @Test
    void changerKnnSansKnnEstRefuse() {
        assertThrows(IllegalStateException.class, () -> controleur.changerKnn(3, new DistanceEuclidienne(), false));
    }

    @Test
    void ajouterPointAvecSesValeursReellesUtiliseLeDescripteur() throws IOException {
        Controleur avecKnn = new Controleur(workspace, new KnnClassifier(1, new DistanceEuclidienne(), false), new Dataloader());
        fichier("d-desc.csv", "Taille,numérique\nVaccin,ordinal(non;oui)\nPrenom,ignoré\n");
        avecKnn.chargerFichier(fichier("d.csv", "Taille,Vaccin,Prenom,Cat\n1,non,Ana,x\n9,oui,Bob,y\n"), ",");

        avecKnn.ajouterPoint(new String[]{"8", "oui", "Zoe"});

        Point ajoute = workspace.getDataframe().getPointsAjoutes().get(0);
        assertEquals("y", ajoute.getCategory().getNom());
        assertArrayEquals(new double[]{8, 1}, ajoute.getValues());
        assertArrayEquals(new String[]{"8", "oui", "Zoe"}, ajoute.getValeursReelles());
    }

    @Test
    void ajouterPointAvecUneValeurOrdinaleInconnueEstRefuse() throws IOException {
        fichier("d-desc.csv", "Taille,numérique\nVaccin,ordinal(non;oui)\n");
        controleur.chargerFichier(fichier("d.csv", "Taille,Vaccin,Cat\n1,non,x\n"), ",");

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
            () -> controleur.ajouterPoint(new String[]{"2", "peut-être"}));

        assertTrue(e.getMessage().contains("Vaccin"), e.getMessage());
        assertTrue(workspace.getDataframe().getPointsAjoutes().isEmpty());
    }

    // ---------- sélection ----------

    @Test
    void selectionnerPointMetAJourLaSelection() throws IOException {
        controleur.chargerFichier(fichier("d.csv", DEUX_GROUPES), ",");
        Point p = workspace.getDataframe().getPoints().get(2);

        controleur.selectionnerPoint(p);

        assertSame(p, workspace.getSelection().getPoint());
    }

    @Test
    void selectionnerNulEffaceLaSelection() throws IOException {
        controleur.chargerFichier(fichier("d.csv", DEUX_GROUPES), ",");
        controleur.selectionnerPoint(workspace.getDataframe().getPoints().get(0));

        controleur.selectionnerPoint(null);

        assertNull(workspace.getSelection().getPoint());
    }
}

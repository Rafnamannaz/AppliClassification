package controllers;

import models.*;

import java.io.File;
import java.io.IOException;

public class Controleur {
    private Workspace workspace;
    private Classifier classifier;
    private Dataloader loader;

    public Controleur(Workspace workspace, Classifier classifier, Dataloader loader) {
        this.workspace = workspace;
        this.classifier = classifier;
        this.loader = loader;
    }


    public void chargerFichier(File f, String sep) throws IOException {
        Dataframe df = loader.loadFile(f, sep);
        workspace.remplacerDataframe(df);
    }

    //pour check si df n'est pas vide plusieur fois 
    private Dataframe currDataframe(){
        Dataframe df = workspace.getDataframe();
        if (df == null) {
            throw new IllegalStateException("Aucun jeu de données chargé");
        }
        return df;
    }

    public void ajouterVue() {  
        currDataframe(); 
        workspace.ajouterPlot();
    }

    public void changerAxes(Plot plot, int x, int y) {
        plot.setAxes(x, y);
    }

    public void ajouterPoint(double[] values) {
        ajouterBrut(currDataframe(), new RawPoint(values));
    }

    /** Ajoute un point saisi avec ses valeurs réelles, une par colonne (ordinales en texte) */
    public void ajouterPoint(String[] valeursReelles) {
        Dataframe df = currDataframe();
        ajouterBrut(df, new RawPoint(df.numeriser(valeursReelles), valeursReelles));
    }

    private void ajouterBrut(Dataframe df, RawPoint brut) {
        Category cat = classifier.classify(brut, df);
        df.ajouterPoint(Point.fromEmptyPoint(cat, brut));
    }

    public void exporterPointsAjoutes(File f, String sep) throws IOException {
        ExportResultats.exporterPointsAjoutes(currDataframe(), f, sep);
    }

    public void reclassifierPointsAjoutes() {
        currDataframe().reclassifierPointsAjoutes(classifier);
    }

    // remplace les paramètres du k-NN puis reclassifie les points ajoutés s'il y a un jeu chargé
    public void changerKnn(int k, Distance distance, boolean normaliser) {
        getKnn(); // refuse si le classifieur actuel n'est pas un k-NN
        classifier = new KnnClassifier(k, distance, normaliser);
        if (workspace.getDataframe() != null) {
            reclassifierPointsAjoutes();
        }
    }

    /** Robustesse du k-NN actuel sur le jeu chargé (part des points bien classés, entre 0 et 1) */
    public double robustesse() {
        KnnClassifier knn = getKnn();
        int k = knn.getK();
        return OptimiserK.precisionsParK(currDataframe(), knn.getDistance(), knn.isNormaliser(), k, k)[k];
    }

    /** Meilleur k entre 1 et kMax pour la distance et la normalisation actuelles */
    public OptimiserK.Resultat meilleurK(int kMax) {
        KnnClassifier knn = getKnn();
        return OptimiserK.meilleurK(currDataframe(), knn.getDistance(), knn.isNormaliser(), 1, kMax);
    }

    public KnnClassifier getKnn() {
        if (!(classifier instanceof KnnClassifier knn)) {
            throw new IllegalStateException("Le classifieur actuel n'est pas un k-NN");
        }
        return knn;
    }

    public void selectionnerPoint(Point point) {
        if (point == null) {
            workspace.getSelection().effacer();
        } else {
            workspace.getSelection().selectionner(point);
        }
    }
}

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
        Dataframe df = currDataframe();
        RawPoint brut = new RawPoint(values);
        Category cat = classifier.classify(brut, df);
        df.ajouterPoint(Point.fromEmptyPoint(cat, brut));
    }

    public void reclassifierPointsAjoutes() {
        currDataframe().reclassifierPointsAjoutes(classifier);
    }

    public int getK() {
        return knn().getK();
    }

    // change k puis reclassifie les points ajoutés s'il y a un jeu chargé
    public void changerK(int k) {
        classifier = knn().avecK(k);
        if (workspace.getDataframe() != null) {
            reclassifierPointsAjoutes();
        }
    }

    private KnnClassifier knn() {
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

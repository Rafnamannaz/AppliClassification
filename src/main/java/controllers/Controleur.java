package controllers;

import models.Classifier;
import models.Dataloader;
import models.Plot;
import models.Point;
import models.Workspace;

import java.io.File;
import java.io.IOException;

public class Controleur {
    private Workspace workspace;
    private Classifier classifier;
    private Dataloader loader;

    public Controleur(Workspace workspace, Classifier classifier, Dataloader loader) {
        // TODO
    }

    public void chargerFichier(File f, String sep) throws IOException {
        // TODO
    }

    public void ajouterVue() {
        // TODO
    }

    public void changerAxes(Plot plot, int x, int y) {
        // TODO
    }

    public void ajouterPoint(double[] values) {
        // TODO
    }

    public void selectionnerPoint(Point point) {
        // TODO
    }
}

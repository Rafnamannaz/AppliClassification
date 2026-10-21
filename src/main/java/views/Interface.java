package views;

import controllers.Controleur;
import javafx.scene.layout.BorderPane;
import models.Observable;
import models.Observateur;
import models.Workspace;

import java.util.ArrayList;
import java.util.List;

/** interface principale dfe l'appli , check IHM de thomas (jsp ou elle est) */
public class Interface extends BorderPane implements Observateur {
    private Workspace workspace;
    private Controleur controleur;
    private List<PlotView> plotViews = new ArrayList<>();
    private DetailPoint panneauDetail;
    private AjoutPoint formulaire;

    public Interface(Workspace workspace, Controleur controleur) {
        // TODO
    }

    @Override
    public void actualiser(Observable source) {
        // TODO
    }


    private void reconstruireVues() {
        // TODO
    }

    private void choisirEtChargerFichier() {
        // TODO
    }
}

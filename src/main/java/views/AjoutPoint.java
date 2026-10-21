package views;

import controllers.Controleur;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import models.Observable;
import models.Observateur;
import models.Workspace;

import java.util.ArrayList;
import java.util.List;

/** fenetre pour ajouter un point a la mano */
public class AjoutPoint extends VBox implements Observateur {
    private Workspace workspace;
    private Controleur controleur;
    private List<TextField> champs = new ArrayList<>();

    public AjoutPoint(Workspace workspace, Controleur controleur) {
        // TODO
    }

    @Override
    public void actualiser(Observable source) {
        // TODO
    }

    private void soumettre() {
        // TODO
    }
}

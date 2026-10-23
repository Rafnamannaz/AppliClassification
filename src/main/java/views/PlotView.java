package views;

import controllers.Controleur;
import javafx.scene.layout.BorderPane;
import models.Observable;
import models.Observateur;
import models.Plot;
import models.Selection;

/** partie vue (IHM) d'un plot */
public class PlotView extends BorderPane implements Observateur {
    private Plot plot;
    private Controleur controleur;

    public PlotView(Plot plot, Selection selection, Controleur controleur) {
        // TODO
    }

    @Override
    public void actualiser(Observable source) {
        // TODO
    }
 
    /** enlever plot de l'interface quand chegement , genre différent axe ou data */
    public void detacher() {
        // TODO
    }

    /** les formes servent a différencier les point ajouté a la mano des points du csv
     * (rond = issue du CSV, triangle = point ajouté a la mano)?
     * chaque catégorie = couleur diff
     */
    private void dessiner() {
        // TODO
    }
}

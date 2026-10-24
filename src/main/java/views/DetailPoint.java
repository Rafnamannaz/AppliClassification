package views;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import models.Category;
import models.Dataframe;
import models.Observable;
import models.Observateur;
import models.Point;
import models.Workspace;

import java.util.List;

/** Affiche tous les attributs et la catégorie du point sélectionné. */
public class DetailPoint extends VBox implements Observateur {
    private final Workspace workspace;

    public DetailPoint(Workspace workspace) {
        super(4);
        this.workspace = workspace;
        setPadding(new Insets(8));
        workspace.getSelection().ajouterObservateur(this);
        actualiser(workspace.getSelection());
    }

    @Override
    public void actualiser(Observable source) {
        getChildren().clear();

        Label titre = new Label("Point sélectionné");
        titre.setStyle("-fx-font-weight: bold;");
        getChildren().add(titre);

        Point point = workspace.getSelection().getPoint();
        Dataframe df = workspace.getDataframe();
        if (point == null || df == null) {
            getChildren().add(new Label("Aucun point sélectionné"));
            return;
        }

        List<String> noms = df.getNomsAttributs();
        double[] valeurs = point.getValues();
        for (int i = 0; i < noms.size(); i++) {
            getChildren().add(new Label(noms.get(i) + " : " + valeurs[i]));
        }

        Category cat = point.getCategory();
        Label labelCat = new Label("Catégorie : " + (cat != null ? cat.getNom() : "?"));
        if (cat != null) {
            labelCat.setTextFill(cat.getCouleur());
        }
        getChildren().add(labelCat);

        if (df.getPointsAjoutes().contains(point)) {
            getChildren().add(new Label("Point ajouté (catégorie estimée)"));
        }
    }
}
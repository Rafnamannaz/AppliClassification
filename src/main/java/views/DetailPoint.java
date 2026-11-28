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
    private Dataframe dataframeObserve;

    public DetailPoint(Workspace workspace) {
        super(4);
        this.workspace = workspace;
        setPadding(new Insets(8));
        workspace.ajouterObservateur(this);
        workspace.getSelection().ajouterObservateur(this);
        actualiser(workspace);
    }

    @Override
    public void actualiser(Observable source) {
        suivreDataframe();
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

        // valeurs réelles si connues (XS, yellow...), sinon valeurs numériques
        String[] reelles = point.getValeursReelles();
        List<String> noms = reelles != null ? df.getNomsColonnes() : df.getNomsAttributs();
        double[] valeurs = point.getValues();
        for (int i = 0; i < noms.size(); i++) {
            String valeur = reelles != null ? reelles[i] : String.valueOf(valeurs[i]);
            getChildren().add(new Label(noms.get(i) + " : " + valeur));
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

    // observe le Dataframe courant pour voir les reclassifications, change au chargement d'un fichier
    private void suivreDataframe() {
        Dataframe df = workspace.getDataframe();
        if (df == dataframeObserve) {
            return;
        }
        if (dataframeObserve != null) {
            dataframeObserve.retirerObservateur(this);
        }
        dataframeObserve = df;
        if (df != null) {
            df.ajouterObservateur(this);
        }
    }
}
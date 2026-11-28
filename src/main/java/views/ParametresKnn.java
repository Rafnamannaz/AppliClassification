package views;

import controllers.Controleur;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import models.Distance;
import models.DistanceEuclidienne;
import models.DistanceManhattan;
import models.KnnClassifier;
import models.Observable;
import models.Observateur;
import models.OptimiserK;
import models.Workspace;

/** Réglages du k-NN (k, distance, normalisation) (chaque changement reclassifie les points ajoutés) */
public class ParametresKnn extends VBox implements Observateur {
    private final Label resultat = new Label();

    public ParametresKnn(Workspace workspace, Controleur controleur) {
        super(8);
        KnnClassifier knn = controleur.getKnn();

        Label titre = new Label("Classification k-NN");
        titre.setStyle("-fx-font-weight: bold;");

        Spinner<Integer> choixK = new Spinner<>(1, 100, knn.getK());
        choixK.setPrefWidth(80);

        ComboBox<Distance> choixDistance = new ComboBox<>();
        choixDistance.getItems().addAll(new DistanceEuclidienne(), new DistanceManhattan());
        // instances différentes de celle du classifieur : on compare la classe
        choixDistance.setValue(choixDistance.getItems().stream()
            .filter(d -> d.getClass() == knn.getDistance().getClass())
            .findFirst()
            .orElse(choixDistance.getItems().get(0)));

        CheckBox normaliser = new CheckBox("Normaliser (valeurs entre 0 et 1)");
        normaliser.setSelected(knn.isNormaliser());

        Runnable appliquer = () -> {
            controleur.changerKnn(choixK.getValue(), choixDistance.getValue(), normaliser.isSelected());
            resultat.setText(""); // l'ancien résultat ne correspond plus aux réglages
        };
        choixK.valueProperty().addListener((obs, ancien, k) -> appliquer.run());
        choixDistance.setOnAction(e -> appliquer.run());
        normaliser.setOnAction(e -> appliquer.run());

        GridPane grille = new GridPane();
        grille.setHgap(6);
        grille.setVgap(6);
        grille.addRow(0, new Label("k"), choixK);
        grille.addRow(1, new Label("Distance"), choixDistance);
        grille.add(normaliser, 0, 2, 2, 1);

        Button boutonRobustesse = new Button("Calculer la robustesse");
        boutonRobustesse.setOnAction(e -> calculerRobustesse(controleur, choixK.getValue()));
        resultat.setWrapText(true);
        resultat.setMaxWidth(250);

        setPadding(new Insets(8));
        getChildren().addAll(titre, grille, boutonRobustesse, resultat);
        workspace.ajouterObservateur(this);
    }

    // nouveau fichier chargé : l'ancien résultat ne vaut plus
    @Override
    public void actualiser(Observable source) {
        resultat.setText("");
    }

    private void calculerRobustesse(Controleur controleur, int k) {
        try {
            OptimiserK.Resultat meilleur = controleur.meilleurK(100);
            resultat.setStyle("");
            resultat.setText("Robustesse avec k = " + k + " : " + pourcent(controleur.robustesse())
                + "\nMeilleur k : " + meilleur.getK() + " (" + pourcent(meilleur.getPrecision()) + ")");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            resultat.setStyle("-fx-text-fill: red;");
            resultat.setText(ex.getMessage());
        }
    }

    private static String pourcent(double precision) {
        return String.format("%.1f %%", precision * 100);
    }
}

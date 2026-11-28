package views;

import controllers.Controleur;
import javafx.geometry.Insets;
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

/** Réglages du k-NN (k, distance, normalisation) ; chaque changement reclassifie les points ajoutés */
public class ParametresKnn extends VBox {

    public ParametresKnn(Controleur controleur) {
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

        Runnable appliquer = () -> controleur.changerKnn(
            choixK.getValue(), choixDistance.getValue(), normaliser.isSelected());
        choixK.valueProperty().addListener((obs, ancien, k) -> appliquer.run());
        choixDistance.setOnAction(e -> appliquer.run());
        normaliser.setOnAction(e -> appliquer.run());

        GridPane grille = new GridPane();
        grille.setHgap(6);
        grille.setVgap(6);
        grille.addRow(0, new Label("k"), choixK);
        grille.addRow(1, new Label("Distance"), choixDistance);
        grille.add(normaliser, 0, 2, 2, 1);

        setPadding(new Insets(8));
        getChildren().addAll(titre, grille);
    }
}

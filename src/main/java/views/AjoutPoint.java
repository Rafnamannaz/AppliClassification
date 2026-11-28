package views;

import controllers.Controleur;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import models.Dataframe;
import models.DescripteurColonne;
import models.Observable;
import models.Observateur;
import models.Workspace;

import java.util.ArrayList;
import java.util.List;

public class AjoutPoint extends VBox implements Observateur {
    private final Workspace workspace;
    private final Controleur controleur;
    private final List<TextField> champs = new ArrayList<>();
    private final GridPane grille = new GridPane();
    private final Label messageErreur = new Label();

    public AjoutPoint(Workspace workspace, Controleur controleur) {
        super(8);
        this.workspace = workspace;
        this.controleur = controleur;

        Label titre = new Label("Ajouter un point");
        titre.setStyle("-fx-font-weight: bold;");

        grille.setHgap(6);
        grille.setVgap(6);

        Button boutonAjouter = new Button("Ajouter et classifier");
        boutonAjouter.setOnAction(e -> soumettre());

        messageErreur.setStyle("-fx-text-fill: red;");
        messageErreur.setWrapText(true);
        messageErreur.setMaxWidth(250);

        setPadding(new Insets(8));
        getChildren().addAll(titre, grille, boutonAjouter, messageErreur);

        workspace.ajouterObservateur(this);
        actualiser(workspace);
    }

    @Override
    public void actualiser(Observable source) {
        champs.clear();
        grille.getChildren().clear();
        messageErreur.setText("");

        Dataframe df = workspace.getDataframe();
        if (df == null) {
            return;
        }
        // un champ par colonne, ignorées comprises : le point est saisi avec ses valeurs réelles
        List<String> noms = df.getNomsColonnes();
        for (int i = 0; i < noms.size(); i++) {
            TextField champ = new TextField();
            DescripteurColonne type = df.getTypes().get(i);
            if (type.getType() == DescripteurColonne.Type.ORDINAL) {
                champ.setPromptText(String.join(", ", type.getValeursOrdinales()));
            } else if (type.estIgnore()) {
                champ.setPromptText("facultatif");
            }
            champ.setOnAction(e -> soumettre());
            champs.add(champ);
            grille.add(new Label(noms.get(i)), 0, i);
            grille.add(champ, 1, i);
        }
    }

    private void soumettre() {
        String[] valeurs = new String[champs.size()];
        for (int i = 0; i < valeurs.length; i++) {
            valeurs[i] = champs.get(i).getText().trim();
        }
        try {
            controleur.ajouterPoint(valeurs);
        } catch (IllegalArgumentException | IllegalStateException e) {
            messageErreur.setText(e.getMessage());
            return;
        }
        messageErreur.setText("");
        champs.forEach(TextField::clear);
    }
}
package views;

import controllers.Controleur;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import models.Observable;
import models.Observateur;
import models.Plot;
import models.Workspace;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class FenetrePrincipale extends BorderPane implements Observateur {

    private enum Separateur {
        VIRGULE(",", "Virgule ( , )"),
        POINT_VIRGULE(";", "Point-virgule ( ; )"),
        TABULATION("\t", "Tabulation");

        private final String valeur;
        private final String libelle;

        Separateur(String valeur, String libelle) {
            this.valeur = valeur;
            this.libelle = libelle;
        }

        @Override
        public String toString() {
            return libelle;
        }
    }

    private final Workspace workspace;
    private final Controleur controleur;
    private final List<PlotView> plotViews = new ArrayList<>();

    private final FlowPane zoneVues = new FlowPane(12, 12);
    private final ComboBox<Separateur> choixSeparateur = new ComboBox<>();
    private final Button boutonAjouterVue = new Button("Ajouter une vue");
    private final Button boutonReclassifier = new Button("Reclassifier les points ajoutés");
    private final Button boutonExporter = new Button("Exporter les points ajoutés...");
    private final DetailPoint panneauDetail;
    private final AjoutPoint formulaire;

    public FenetrePrincipale(Workspace workspace, Controleur controleur) {
        this.workspace = workspace;
        this.controleur = controleur;
        this.panneauDetail = new DetailPoint(workspace);
        this.formulaire = new AjoutPoint(workspace, controleur);

        construireInterface();
        workspace.ajouterObservateur(this);
        actualiser(workspace);
    }

    @Override
    public void actualiser(Observable source) {
        reconstruireVues();
        boolean charge = workspace.getDataframe() != null;
        boutonAjouterVue.setDisable(!charge);
        boutonReclassifier.setDisable(!charge);
        boutonExporter.setDisable(!charge);
        formulaire.setDisable(!charge);
    }

    private void construireInterface() {
        Button boutonOuvrir = new Button("Ouvrir un fichier...");
        boutonOuvrir.setOnAction(e -> choisirEtChargerFichier());

        choixSeparateur.getItems().addAll(Separateur.values());
        choixSeparateur.setValue(Separateur.VIRGULE);

        boutonAjouterVue.setOnAction(e -> controleur.ajouterVue());
        boutonReclassifier.setOnAction(e -> controleur.reclassifierPointsAjoutes());
        boutonExporter.setOnAction(e -> choisirEtExporter());

        HBox barre = new HBox(12, boutonOuvrir, new Label("Séparateur :"),
                choixSeparateur, boutonAjouterVue, boutonReclassifier, boutonExporter);
        barre.setPadding(new Insets(12));
        barre.setAlignment(Pos.CENTER_LEFT);

        zoneVues.setPadding(new Insets(12));
        ScrollPane defilement = new ScrollPane(zoneVues);
        defilement.setFitToWidth(true);

        VBox colonneDroite = new VBox(12, new ParametresKnn(workspace, controleur), formulaire, panneauDetail);
        colonneDroite.setPadding(new Insets(12));

        setTop(barre);
        setCenter(defilement);
        setRight(colonneDroite);
    }

    private void reconstruireVues() {
        for (PlotView vue : plotViews) {
            vue.detacher();
        }
        plotViews.clear();
        zoneVues.getChildren().clear();

        for (Plot plot : workspace.getPlots()) {
            PlotView vue = new PlotView(plot, workspace.getSelection(), controleur);
            plotViews.add(vue);
            zoneVues.getChildren().add(vue);
        }
    }

    private void choisirEtChargerFichier() {
        FileChooser fileChooser = new FileChooser();
        configureFileChooser(fileChooser);
        File file = fileChooser.showOpenDialog(getScene().getWindow());
        if (file == null) {
            return;
        }
        try {
            controleur.chargerFichier(file, choixSeparateur.getValue().valeur);
        } catch (IOException | IllegalArgumentException e) {
            String detail = e.getMessage() != null ? e.getMessage() : e.toString();
            afficherErreur("Impossible de charger « " + file.getName() + " »", detail);
        }
    }

    private void choisirEtExporter() {
        FileChooser fileChooser = new FileChooser();
        configureFileChooser(fileChooser);
        fileChooser.setTitle("Exporter les points ajoutés");
        fileChooser.setInitialFileName("points-ajoutes.csv");
        File file = fileChooser.showSaveDialog(getScene().getWindow());
        if (file == null) {
            return;
        }
        try {
            // même séparateur que celui choisi pour charger, pour pouvoir recharger le fichier
            controleur.exporterPointsAjoutes(file, choixSeparateur.getValue().valeur);
        } catch (IOException | IllegalStateException e) {
            afficherErreur("Impossible d'exporter vers « " + file.getName() + " »", e.getMessage());
        }
    }

    private static void configureFileChooser(final FileChooser fileChooser) {
        fileChooser.setTitle("Ouvrir un fichier de données");

        File data = new File("data").getAbsoluteFile();
        File depart = data.isDirectory() ? data : new File(System.getProperty("user.home"));
        fileChooser.setInitialDirectory(depart);

        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("CSV", "*.csv"));
    }

    private void afficherErreur(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(titre);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
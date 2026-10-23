package app;

import controllers.Controleur;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import models.Dataloader;
import models.RandomClassifier;
import models.Workspace;
import views.FenetrePrincipale;


public class Main extends Application {

    @Override
    public void start(Stage stage) {
        Workspace workspace = new Workspace();
        Controleur controleur = new Controleur(workspace, new RandomClassifier(), new Dataloader());
        FenetrePrincipale racine = new FenetrePrincipale(workspace, controleur);

        stage.setTitle("SAÉ 3.02 Classification");
        stage.setScene(new Scene(racine, 1000, 700));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

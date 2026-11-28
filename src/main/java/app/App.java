package app;

import controllers.Controleur;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import models.Dataloader;
import models.DistanceEuclidienne;
import models.KnnClassifier;
// import models.RandomClassifier;
import models.Workspace;
import views.FenetrePrincipale;


public class App extends Application {
    //TODO : ajouter un argument pour choisir le classifieur (KNN, Random, etc.) et le nombre de voisins k, ainsi que la distance (euclidienne, manhattan, etc.)

    @Override
    public void start(Stage stage) {
        Workspace workspace = new Workspace();
        Controleur controleur = new Controleur(workspace, new KnnClassifier(3, new DistanceEuclidienne(), false), new Dataloader());
        FenetrePrincipale racine = new FenetrePrincipale(workspace, controleur);

        stage.setTitle("SAÉ 3.02 Classification");
        stage.setScene(new Scene(racine, 1000, 700));
        stage.show();
    }
}

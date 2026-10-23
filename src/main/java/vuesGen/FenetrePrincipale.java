package vuesGen;
import javafx.stage.Stage;
import java.io.File;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

    public final class FenetrePrincipale extends Application{

        @Override
        public void start(final Stage stage) {
            stage.setTitle("Fenetre Principale");

            final FileChooser fileChooser = new FileChooser();
            final Button openButton = new Button("Open a file...");
            openButton.setOnAction(
                    new EventHandler<ActionEvent>() {
                        @Override
                        public void handle(final ActionEvent e) {
                            configureFileChooser(fileChooser);
                            File file = fileChooser.showOpenDialog(stage);
                            if (file != null) {
                                openFile(file);
                            }
                        }
                    });

            final GridPane inputGridPane = new GridPane();
            GridPane.setConstraints(openButton, 0, 0);
            inputGridPane.setHgap(6);
            inputGridPane.setVgap(6);
            inputGridPane.getChildren().addAll(openButton);
            final Pane rootGroup = new VBox(12);
            rootGroup.getChildren().addAll(inputGridPane);
            rootGroup.setPadding(new Insets(12, 12, 12, 12));

            stage.setScene(new Scene(rootGroup));
            stage.show();
        }

        private static void configureFileChooser(final FileChooser fileChooser){
            fileChooser.setTitle("View Files");
            fileChooser.setInitialDirectory(
                    new File(System.getProperty("user.home"))
            );
            fileChooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("CSV", "*.csv")
            );
        }
        public static void main(String[] args) {
            Application.launch(args);
        }

        private void openFile(File file) {
                System.out.println(file.toString());
        }
    }


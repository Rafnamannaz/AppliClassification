package app;

import javafx.application.Application;


// cest l'entrée hors de la sous-classe d'Application, c'est pour que JavaFX démarre depuis le classpath
public class Main {

    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}

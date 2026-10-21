package models;

public interface Observable {
    void ajouterObservateur(Observateur o);

    void retirerObservateur(Observateur o);

    void notifierObservateurs();
}

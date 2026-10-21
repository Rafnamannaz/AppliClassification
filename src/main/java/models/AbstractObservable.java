package models;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractObservable implements Observable {
    private final List<Observateur> observateurs = new ArrayList<>();

    @Override
    public void ajouterObservateur(Observateur o) {
        // TODO
    }

    @Override
    public void retirerObservateur(Observateur o) {
        // TODO
    }

    @Override
    public void notifierObservateurs() {
        // TODO
    }
}

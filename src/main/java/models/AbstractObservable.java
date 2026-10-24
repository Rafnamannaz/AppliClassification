package models;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractObservable implements Observable {
    private final List<Observateur> observateurs = new ArrayList<>();

    /**
     * @param o
     */
    @Override
    public void ajouterObservateur(Observateur o) {
        if (o != null) {
            if(!observateurs.contains(o)){
                observateurs.add(o);
            }
        }
    }

    /** 
     * @param o
     */
    @Override
    public void retirerObservateur(Observateur o) {
        observateurs.remove(o);
    }

    @Override
    public void notifierObservateurs() {
        for (Observateur o : observateurs) {
            o.actualiser(this);
        }
    }
}

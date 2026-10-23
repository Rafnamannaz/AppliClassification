package models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Workspace extends AbstractObservable {
    private Dataframe dataframe;  
    private final List<Plot> plots = new ArrayList<>();
    private final Selection selection = new Selection();

   
    public void remplacerDataframe(Dataframe df) {
        Objects.requireNonNull(df);
        Plot premier = new Plot(df);   
        dataframe = df;
        plots.clear();
        plots.add(premier);
        selection.effacer();
        notifierObservateurs();       
    }

    public Plot ajouterPlot() {
        if (dataframe == null) {
            throw new IllegalStateException("Aucun jeu de données chargé");
        }
        Plot plot = new Plot(dataframe);
        plots.add(plot);
        notifierObservateurs();
        return plot;
    }


    public Dataframe getDataframe() {
        return dataframe;
    }

    public List<Plot> getPlots() {
        return Collections.unmodifiableList(plots);
    }

    public Selection getSelection() {
        return selection;
    }
}
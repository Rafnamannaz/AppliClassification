package models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Workspace extends AbstractObservable {
    private Dataframe dataframe;  
    private final List<Plot> plots = new ArrayList<>();
    private final Selection selection = new Selection();

   
    /** 
     * @param df
     */
    public void remplacerDataframe(Dataframe df) {
        Objects.requireNonNull(df);
        Plot premier = new Plot(df);   
        dataframe = df;
        plots.clear();
        plots.add(premier);
        selection.effacer();
        notifierObservateurs();       
    }

    /** 
     * @return Plot
     */
    public Plot ajouterPlot() {
        if (dataframe == null) {
            throw new IllegalStateException("Aucun jeu de données chargé");
        }
        Plot plot = new Plot(dataframe);
        plots.add(plot);
        notifierObservateurs();
        return plot;
    }


    /** 
     * @return Dataframe
     */
    public Dataframe getDataframe() {
        return dataframe;
    }

    /** 
     * @return List<Plot>
     */
    public List<Plot> getPlots() {
        return Collections.unmodifiableList(plots);
    }

    /** 
     * @return Selection
     */
    public Selection getSelection() {
        return selection;
    }
}
package models;

import java.util.ArrayList;
import java.util.List;


public class Workspace extends AbstractObservable {
    private Dataframe dataframe;
    private List<Plot> plots = new ArrayList<>();
    private Selection selection = new Selection();

    public Workspace() {
        // TODO
    }

    
    public void remplacerDataframe(Dataframe df) {
        // TODO
    }

    public Plot ajouterPlot() {
        throw new UnsupportedOperationException("TODO");
    }

    public Dataframe getDataframe() {
        throw new UnsupportedOperationException("TODO");
    }

    public List<Plot> getPlots() {
        throw new UnsupportedOperationException("TODO");
    }

    public Selection getSelection() {
        throw new UnsupportedOperationException("TODO");
    }
}

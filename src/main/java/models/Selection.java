package models;

/** Point actuellement sélectionné (null si aucun). */
public class Selection extends AbstractObservable {
    private Point point;

    public void selectionner(Point p) {
        if (p == point) {
            return;
        }
        point = p;
        notifierObservateurs();
    }

    public void effacer() {
        selectionner(null);
    }

    public Point getPoint() {
        return point;
    }
}
package models;

/** Point actuellement sélectionné (null si aucun). */
public class Selection extends AbstractObservable {
    private Point point;

    /** 
     * @param p
     */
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

    /** 
     * @return Point
     */
    public Point getPoint() {
        return point;
    }
}
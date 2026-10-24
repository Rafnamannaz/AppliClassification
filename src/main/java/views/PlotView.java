package views;

import controllers.Controleur;
import javafx.geometry.Insets;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import models.Category;
import models.Dataframe;
import models.Observable;
import models.Observateur;
import models.Plot;
import models.Point;
import models.Selection;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;


public class PlotView extends BorderPane implements Observateur {
    private static final double LARGEUR = 450;
    private static final double HAUTEUR = 380;
    private static final double MARGE = 40;
    private static final double RAYON = 5;
    private static final double RAYON_CLIC = 9;
    private static final DecimalFormat FORMAT = new DecimalFormat("0.##");

    private final Plot plot;
    private final Selection selection;
    private final Controleur controleur;

    private final Canvas canvas = new Canvas(LARGEUR, HAUTEUR);
    private final ComboBox<String> comboX = new ComboBox<>();
    private final ComboBox<String> comboY = new ComboBox<>();
    private final FlowPane legende = new FlowPane(12, 4);
    private boolean synchronisation = false;


    private double minX, maxX, minY, maxY, etendueX, etendueY;

    public PlotView(Plot plot, Selection selection, Controleur controleur) {
        this.plot = plot;
        this.selection = selection;
        this.controleur = controleur;

        List<String> noms = plot.getDataframe().getNomsAttributs();
        comboX.getItems().addAll(noms);
        comboY.getItems().addAll(noms);
        comboX.setOnAction(e -> axesChoisis());
        comboY.setOnAction(e -> axesChoisis());

        canvas.setOnMouseClicked(e -> cliquer(e.getX(), e.getY()));

        HBox choixAxes = new HBox(8, new Label("X :"), comboX, new Label("Y :"), comboY);
        choixAxes.setPadding(new Insets(8));
        legende.setPadding(new Insets(8));
        legende.setPrefWrapLength(LARGEUR);

        setTop(choixAxes);
        setCenter(canvas);
        setBottom(legende);

        plot.ajouterObservateur(this);
        plot.getDataframe().ajouterObservateur(this);
        selection.ajouterObservateur(this);
        actualiser(plot);
    }

    @Override
    public void actualiser(Observable source) {
        synchronisation = true; 
        comboX.getSelectionModel().select(plot.getXIndex());
        comboY.getSelectionModel().select(plot.getYIndex());
        synchronisation = false;
        reconstruireLegende();
        dessiner();
    }


    public void detacher() {
        plot.retirerObservateur(this);
        plot.getDataframe().retirerObservateur(this);
        selection.retirerObservateur(this);
    }

    private void axesChoisis() {
        if (synchronisation) {
            return;
        }
        int x = comboX.getSelectionModel().getSelectedIndex();
        int y = comboY.getSelectionModel().getSelectedIndex();
        if (x >= 0 && y >= 0) {
            controleur.changerAxes(plot, x, y);
        }
    }

    private void reconstruireLegende() {
        legende.getChildren().clear();
        for (Category c : plot.getDataframe().getCategories()) {
            Label label = new Label("● " + c.getNom());
            label.setTextFill(c.getCouleur());
            legende.getChildren().add(label);
        }
        legende.getChildren().add(new Label("(● fichier   ◆ point ajouté)"));
    }

    private void dessiner() {
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.WHITE);
        g.fillRect(0, 0, LARGEUR, HAUTEUR);

        Dataframe df = plot.getDataframe();
        if (df.getPoints().isEmpty() && df.getPointsAjoutes().isEmpty()) {
            return;
        }
        calculerEchelle();
        dessinerAxes(g, df);
        for (Point p : df.getPoints()) {
            dessinerPoint(g, p, false);
        }
        for (Point p : df.getPointsAjoutes()) {
            dessinerPoint(g, p, true);
        }
        Point selectionne = selection.getPoint();
        if (selectionne != null) {
            entourer(g, selectionne);
        }
    }

    private void dessinerAxes(GraphicsContext g, Dataframe df) {
        g.setStroke(Color.GRAY);
        g.setLineWidth(1);
        g.strokeLine(MARGE, HAUTEUR - MARGE, LARGEUR - MARGE, HAUTEUR - MARGE);
        g.strokeLine(MARGE, MARGE, MARGE, HAUTEUR - MARGE);

        g.setFill(Color.BLACK);
        List<String> noms = df.getNomsAttributs();
        g.fillText(noms.get(plot.getXIndex()), LARGEUR / 2, HAUTEUR - 8);
        g.fillText(noms.get(plot.getYIndex()), 4, MARGE - 12);
        g.fillText(FORMAT.format(minX), MARGE, HAUTEUR - MARGE + 14);
        g.fillText(FORMAT.format(maxX), LARGEUR - MARGE - 30, HAUTEUR - MARGE + 14);
        g.fillText(FORMAT.format(minY), 4, HAUTEUR - MARGE);
        g.fillText(FORMAT.format(maxY), 4, MARGE);
    }

    private void dessinerPoint(GraphicsContext g, Point p, boolean ajoute) {
        double x = px(p.getValues()[plot.getXIndex()]);
        double y = py(p.getValues()[plot.getYIndex()]);
        g.setFill(couleur(p));
        if (ajoute) {
            double r = RAYON + 2;
            double[] xs = {x, x + r, x, x - r};
            double[] ys = {y - r, y, y + r, y};
            g.fillPolygon(xs, ys, 4);
            g.setStroke(Color.BLACK);
            g.setLineWidth(1.5);
            g.strokePolygon(xs, ys, 4);
        } else {
            g.fillOval(x - RAYON, y - RAYON, 2 * RAYON, 2 * RAYON);
        }
    }

    private void entourer(GraphicsContext g, Point p) {
        double x = px(p.getValues()[plot.getXIndex()]);
        double y = py(p.getValues()[plot.getYIndex()]);
        double r = RAYON + 5;
        g.setStroke(Color.BLACK);
        g.setLineWidth(2.5);
        g.strokeOval(x - r, y - r, 2 * r, 2 * r);
    }

    private void cliquer(double sourisX, double sourisY) {
        Dataframe df = plot.getDataframe();
        if (df.getPoints().isEmpty() && df.getPointsAjoutes().isEmpty()) {
            return;
        }
        calculerEchelle();

   
        List<Point> tous = new ArrayList<>(df.getPointsAjoutes());
        tous.addAll(df.getPoints());

        Point plusProche = null;
        double meilleureDistance = RAYON_CLIC;
        for (Point p : tous) {
            double dx = px(p.getValues()[plot.getXIndex()]) - sourisX;
            double dy = py(p.getValues()[plot.getYIndex()]) - sourisY;
            double distance = Math.hypot(dx, dy);
            if (distance < meilleureDistance) {
                meilleureDistance = distance;
                plusProche = p;
            }
        }
        controleur.selectionnerPoint(plusProche); 
    }

    private void calculerEchelle() {
        Dataframe df = plot.getDataframe();
        int xi = plot.getXIndex();
        int yi = plot.getYIndex();
        minX = Double.POSITIVE_INFINITY;
        minY = Double.POSITIVE_INFINITY;
        maxX = Double.NEGATIVE_INFINITY;
        maxY = Double.NEGATIVE_INFINITY;
        for (List<Point> liste : List.of(df.getPoints(), df.getPointsAjoutes())) {
            for (Point p : liste) {
                double x = p.getValues()[xi];
                double y = p.getValues()[yi];
                minX = Math.min(minX, x);
                maxX = Math.max(maxX, x);
                minY = Math.min(minY, y);
                maxY = Math.max(maxY, y);
            }
        }
        etendueX = maxX > minX ? maxX - minX : 1; 
        etendueY = maxY > minY ? maxY - minY : 1;
    }

    private double px(double x) {
        return MARGE + (x - minX) / etendueX * (LARGEUR - 2 * MARGE);
    }

    private double py(double y) {
        return HAUTEUR - MARGE - (y - minY) / etendueY * (HAUTEUR - 2 * MARGE);
    }

    private Color couleur(Point p) {
        Category c = p.getCategory();
        return c != null ? c.getCouleur() : Color.BLACK;
    }
}
package InterfaceGraphique;

/**
 *
 * @author hueta
 */

import Jeu.Joueur;
import Jeu.Partie;
import Jeu.Plateau;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

// Interface d'une partie locale (la logique de la partie est gérée par Partie)
public class FenetreJeu extends Application {

    private Partie partie;
    private GridPane grille;
    private Stage stage;

    private static final int COLS = Plateau.NB_COLONNES;
    private static final int ROWS = Plateau.NB_LIGNES;
    private static final double CELL_SIZE = 120;

    private Rectangle surbrillance;
    private Text noms;
    private Text tour;

    // Constructeurs
    public FenetreJeu(Partie partie) {
        this.partie = partie;
        partie.setFenetre(this);
    }

    public FenetreJeu() {}

    public void setPartie(Partie partie) {
        this.partie = partie;
        partie.setFenetre(this);
    }

    @Override
    public void start(Stage stage) {
        if (partie == null) {
            System.err.println("Partie non fournie");
            return;
        }

        this.stage = stage;
        stage.setTitle("Puissance 4");
        stage.setFullScreen(true);

        // Conteneur principal
        BorderPane root = new BorderPane();

        // Top bar
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(10));
        topBar.setSpacing(40);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setBackground(new Background(
                new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY)
        ));
        
        // Bouton Quitter
        Button btnQuitter = new Button("Quitter");
        btnQuitter.setPadding(new Insets(10));
        btnQuitter.setOnAction(e -> {
            Joueur j1 = partie.getJoueurs()[0];
            MenuPrincipal.ouvrir(j1);
            stage.close();
        });

        String nom1 = partie.getJoueurs()[0].getNom();
        String nom2 = partie.getJoueurs()[1].getNom();

        noms = new Text(nom1 + "    —    " + nom2);
        noms.setFont(Font.font(22));
        noms.setFill(Color.BLACK);

        tour = new Text();
        tour.setFont(Font.font(22));
        tour.setFill(Color.BLACK);

        topBar.getChildren().addAll(btnQuitter, noms, tour);
        root.setTop(topBar);

        // Plateau
        StackPane plateauContainer = new StackPane();

        grille = new GridPane();
        grille.setAlignment(Pos.CENTER);
        grille.setStyle("-fx-background-color: navy;");

        surbrillance = new Rectangle(CELL_SIZE, ROWS * CELL_SIZE);
        surbrillance.setFill(Color.rgb(255, 255, 255, 0.18));
        surbrillance.setVisible(false);

        plateauContainer.getChildren().addAll(grille, surbrillance);

        plateauContainer.addEventHandler(MouseEvent.MOUSE_MOVED, this::gererSurbrillance);
        plateauContainer.addEventHandler(MouseEvent.MOUSE_CLICKED, this::gererClic);

        root.setCenter(plateauContainer);

        // Scène
        Scene scene = new Scene(
                root,
                COLS * CELL_SIZE,
                ROWS * CELL_SIZE + 60
        );

        stage.setScene(scene);
        stage.show();

        dessinerPlateau();
        partie.demarrer();
    }

    private void gererSurbrillance(MouseEvent e) {
        double offsetX = (stage.getWidth() - COLS * CELL_SIZE) / 2;
        int col = (int) ((e.getX() - offsetX) / CELL_SIZE);

        if (col >= 0 && col < COLS) {
            surbrillance.setVisible(true);
            surbrillance.setTranslateX(
                    col * CELL_SIZE + CELL_SIZE / 2 - (COLS * CELL_SIZE) / 2
            );
        } else {
            surbrillance.setVisible(false);
        }
    }

    private void gererClic(MouseEvent e) {
        double offsetX = (stage.getWidth() - COLS * CELL_SIZE) / 2;
        int col = (int) ((e.getX() - offsetX) / CELL_SIZE);

        if (col >= 0 && col < COLS) {
            partie.jouerColonne(col);
        }
    }

    public void dessinerPlateau() {
        grille.getChildren().clear();
        int[][] p = partie.getPlateau().getPlateau();

        for (int c = 0; c < COLS; c++) {
            for (int r = 0; r < ROWS; r++) {
                StackPane cell = new StackPane();
                cell.setPrefSize(CELL_SIZE, CELL_SIZE);

                Circle pion = new Circle(CELL_SIZE / 2.5);
                pion.setFill(switch (p[c][r]) {
                    case 1 -> Color.RED;
                    case 2 -> Color.YELLOW;
                    default -> Color.WHITE;
                });

                cell.getChildren().add(pion);
                grille.add(cell, c, r);
            }
        }
    }

    public void actualiserTopBar() {
        if (tour == null || partie.getJoueurCourant() == null) return;
        
        Joueur courant = partie.getJoueurCourant();
        String nomCourant = courant.getNom();
        String couleurCourante = courant.getCouleur() == 1 ? "Rouge" : "Jaune";
        
        tour.setText("Tour de " + nomCourant + " (" + couleurCourante + ")");
    }

    public void afficherMessage(String msg) {
        System.out.println(msg);
    }

    public Stage getStage() {
        return stage;
    }
}
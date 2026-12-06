package InterfaceGraphique;

/**
 *
 * @author hueta
 */


import Jeu.PartieReseau;
import Jeu.Plateau;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

// Interface d'une partie en réseau (la logique de la partie est gérée par PartieReseau)
public class FenetreJeuReseau {

    private final PartieReseau partieReseau;
    private GridPane grille;
    private Stage stage;

    private static final int COLS = Plateau.NB_COLONNES;
    private static final int ROWS = Plateau.NB_LIGNES;
    private static final double CELL_SIZE = 120;

    private Rectangle surbrillance;
    private Text tour;

    
    // Constructeurs
    public FenetreJeuReseau(PartieReseau partieReseau) {
        this.partieReseau = partieReseau;
        partieReseau.setFenetre(this);
    }

    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Puissance 4 Réseau");
        stage.setFullScreen(true);

        // Conteneur principal
        BorderPane root = new BorderPane();

        // Top bar
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(10));
        topBar.setSpacing(40);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setBackground(
                new Background(new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY))
        );

        Text noms = new Text(
                partieReseau.getJoueurs()[0].getNom() +
                "    —    " + partieReseau.getJoueurs()[1].getNom()
        );
        noms.setFont(Font.font(22));

        tour = new Text();
        tour.setFont(Font.font(22));

        topBar.getChildren().addAll(noms, tour);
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

        // Surbrillance colonne
        plateauContainer.addEventHandler(MouseEvent.MOUSE_MOVED, e -> {
            if (partieReseau.estTerminee()) {
                surbrillance.setVisible(false);
                return;
            }
            
            if (partieReseau.getJoueurCourant() == null) {
                surbrillance.setVisible(false);
                return;
            }
            
            //  Affichage de la surbrillance uniquement si c'est au joueur de jouer
            if (!partieReseau.estMonTour()) {
                surbrillance.setVisible(false);
                return;
            }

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
        });

        plateauContainer.addEventHandler(MouseEvent.MOUSE_EXITED, e -> {
            surbrillance.setVisible(false);
        });

        // Clic joueur
        plateauContainer.addEventHandler(MouseEvent.MOUSE_CLICKED, e -> {
            if (partieReseau.estTerminee()) {
                System.out.println("Partie terminee, clic ignore");
                return;
            }

            if (partieReseau.getJoueurCourant() == null) {
                System.out.println("Attente du serveur pour définir le joueur courant");
                return;
            }

            if (!partieReseau.estMonTour()) {
                System.out.println("Ce n'est pas votre tour");
                return;
            }

            double offsetX = (stage.getWidth() - COLS * CELL_SIZE) / 2;
            int col = (int) ((e.getX() - offsetX) / CELL_SIZE);

            if (col < 0 || col >= COLS) return;

            if (partieReseau.getPlateau().colonnePleine(col)) {
                System.out.println("Colonne pleine");
                return;
            }

            System.out.println("Clic sur colonne: " + col);
            partieReseau.jouerTour(col);
        });
    }

    public void dessinerPlateau() {
        Platform.runLater(() -> {
            grille.getChildren().clear();
            int[][] p = partieReseau.getPlateau().getPlateau();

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

            if (partieReseau.getJoueurCourant() == null) {
                tour.setText("En attente du serveur...");
                return;
            }

            boolean monTour = partieReseau.estMonTour();

            String nomCourant = partieReseau.getJoueurCourant().getNom();
            String couleurCourante = partieReseau.getJoueurCourant().getCouleur() == 1 ? "Rouge" : "Jaune";

            tour.setText(
                    "Tour de " + nomCourant + " (" + couleurCourante + ")" +
                    (monTour ? " — À vous de jouer" : " — Tour de l'adversaire")
            );
        });
    }

    public Stage getStage() {
        return stage;
    }

    public static void ouvrir(PartieReseau partie) {
        FenetreJeuReseau fen = new FenetreJeuReseau(partie);
        Stage stage = new Stage();
        fen.start(stage);
    }
}
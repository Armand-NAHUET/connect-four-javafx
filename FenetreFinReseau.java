package InterfaceGraphique;

/**
 *
 * @author hueta
 */

import Jeu.Joueur;
import Jeu.PartieReseau;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;


// Fenêtre affichée à la fin d'une partie en réseau (la partie est gérée par PartieReseau)
public class FenetreFinReseau {

    private final Stage parentStage;
    private final PartieReseau partie;
    private final Joueur gagnant;
    private final Connexion connexion;

    private Stage stage;

    private boolean jRejouer;
    private boolean advRejouer;
    private boolean fermee;

    private Text messageStatut;

    // Constructeur
    public FenetreFinReseau(
            Stage parentStage,
            PartieReseau partie,
            Joueur gagnant,
            Connexion connexion
    ) {
        this.parentStage = parentStage;
        this.partie = partie;
        this.gagnant = gagnant;
        this.connexion = connexion;
        this.jRejouer = false;
        this.advRejouer = false;
    }

    // Création et affichage de la fentre de fin
    public void ouvrir() {
        Platform.runLater(() -> {
            stage = new Stage();
            stage.initOwner(parentStage);                       // Fenêtre par-dessus le plateau
            stage.initModality(Modality.WINDOW_MODAL);          // Bloque interaction avec le plateau
            stage.setTitle("Fin de la partie");

            VBox root = new VBox(20);
            root.setPadding(new Insets(20));
            root.setAlignment(Pos.CENTER);
            root.setStyle(
                    "-fx-background-color: #f0f0f0;" +
                            "-fx-border-color: black;" +
                            "-fx-border-width: 2;"
            );

             // Message de fin
            Text messageFin = new Text(
                    gagnant != null
                            ? "🎉 " + gagnant.getNom() + " a gagné !"
                            : "Match nul !"
            );
            messageFin.setFont(new Font(24));

            messageStatut = new Text();
            messageStatut.setFont(new Font(18));
            messageStatut.setFill(Color.BLUE);

            HBox boutons = new HBox(40);
            boutons.setAlignment(Pos.CENTER);

            // Bouton rejouer
            Button btnRejouer = new Button("Rejouer");
            btnRejouer.setFont(new Font(18));
            btnRejouer.setOnAction(e -> {
                btnRejouer.setDisable(true); // un seul envoi de la demande
                jRejouer = true;
                // Pour rejouer il faut verifier que les deux joueurs veulent rejouer, donc on envoi l'information
                connexion.emettre("REJOUER");
                majStatut();
                if (advRejouer) {
                    relancer();
                }
            });
            
            // Bouton quitter
            Button btnQuitter = new Button("Quitter");
            btnQuitter.setFont(new Font(18));
            btnQuitter.setOnAction(e -> {
                // Si un des deux joueurs quitte, il devient impossible de rejouer, donc on doit éjécter automatiquement les deux joueurs, donc on envoi l'information
                connexion.emettre("QUITTER");
                fermerTout();
            });

            boutons.getChildren().addAll(btnRejouer, btnQuitter);
            root.getChildren().addAll(messageFin, messageStatut, boutons);

            stage.setScene(new Scene(root, 400, 250));
            stage.show();
        });
    }

    public void afficherAdversaireVeutRejouer() {
        advRejouer = true;
        majStatut();
        if (jRejouer) {
            relancer();
        }
    }

    public void afficherAdversaireQuitte() {
        Platform.runLater(this::fermerTout);
    }

    private void majStatut() {
        Platform.runLater(() -> {
            if (jRejouer && advRejouer)
                messageStatut.setText("Les deux joueurs veulent rejouer !");
            else if (jRejouer)
                messageStatut.setText("En attente de l'adversaire...");
            else if (advRejouer)
                messageStatut.setText("L'adversaire veut rejouer");
            else
                messageStatut.setText("");
        });
    }

    /**
     * Lance une nouvelle partie avec les mêmes joueurs.
     * Exécuté immédiatement (on est déjà sur le thread JavaFX) afin que la nouvelle partie
     * soit en place avant le traitement des messages suivants de l'adversaire.
     */
    private void relancer() {
        PartieReseau nouvelle = new PartieReseau(
                partie.getJoueurs()[0],  // jClient
                partie.getJoueurs()[1],  // jServeur
                partie.estClient(),
                connexion
        );

        connexion.setPartieReseau(nouvelle);
        nouvelle.initialiserPartie();

        if (stage != null) stage.close();
        if (parentStage != null) parentStage.close();

        FenetreJeuReseau.ouvrir(nouvelle);
    }

    /** Ferme les fenêtres, libère le réseau et revient au menu (une seule fois). */
    private void fermerTout() {
        if (fermee) {
            return;
        }
        fermee = true;

        if (stage != null) stage.close();
        if (parentStage != null) parentStage.close();

        connexion.fermerConnexion();
        MenuPrincipal.ouvrir(partie.getJoueurLocal());
    }
}
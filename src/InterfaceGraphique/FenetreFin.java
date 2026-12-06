package InterfaceGraphique;

/**
 *
 * @author hueta
 */

import Jeu.Joueur;
import Jeu.Partie;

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


// Fenêtre affichée à la fin d'une partie locale (la partie est gérée par Partie)
public class FenetreFin {

    private Stage parentStage;
    private Partie partie;
    private Joueur gagnant;

    private Stage stage;

    // Constructeur
    public FenetreFin(Stage parentStage, Partie partie, Joueur gagnant) {
        this.parentStage = parentStage;
        this.partie = partie;
        this.gagnant = gagnant;
    }

    
    // Création et affichage de la fenêtre de fin
    public void ouvrir() {
        stage = new Stage();
        stage.initOwner(parentStage);                   // Fenêtre par-dessus le plateau
        stage.initModality(Modality.WINDOW_MODAL);      // Bloque interaction avec le plateau
        stage.setTitle("Fin de la partie");

        VBox root = new VBox();
        root.setSpacing(20);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: black; -fx-border-width: 2;");

        // Message de fin
        Text message = new Text();
        message.setFont(new Font(24));
        message.setFill(Color.BLACK);

        // Test si il y a un gagnant, affichage de son nom, ou égalité
        if (gagnant != null) {
            message.setText("🎉 " + gagnant.getNom() + " a gagné !");
        } else {
            message.setText("Match nul !");
        }


        HBox boutons = new HBox();
        boutons.setSpacing(40);
        boutons.setAlignment(Pos.CENTER);

        // Bouton rejouer
        Button btnRejouer = new Button("Rejouer");
        btnRejouer.setFont(new Font(18));
        btnRejouer.setOnAction(e -> {
            
            // Nouvelle partie avec mêmes joueurs
            parentStage.close();
            Partie nouvellePartie = new Partie(partie.getJoueurs()[0],partie.getJoueurs()[1]);
            FenetreJeu nouvellefenetrejeu = new FenetreJeu(nouvellePartie);
            nouvellefenetrejeu.start(new Stage());
            stage.close(); 
        });

        // Bouton quitter
        Button btnQuitter = new Button("Quitter");
        btnQuitter.setFont(new Font(18));
        btnQuitter.setOnAction(e -> {
            //Retour au menu principal
            Joueur j1 = partie.getJoueurs()[0];
            MenuPrincipal.ouvrir(j1);
            stage.close();                          //Fermeture de la fenêtre de fin
            parentStage.close();                    //Fermeture la fenêtre de jeu
        });

        boutons.getChildren().addAll(btnRejouer, btnQuitter);
        root.getChildren().addAll(message, boutons);

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
}

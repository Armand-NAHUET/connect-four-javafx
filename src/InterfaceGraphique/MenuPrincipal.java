package InterfaceGraphique;

import Jeu.Confirme;
import Jeu.Debutant;
import Jeu.Expert;
import Jeu.Humain;
import Jeu.Joueur;
import Jeu.Ordinateur;
import Jeu.Partie;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import reseau.Reseau;

/**
 * Menu principal : choix du mode de jeu.
 *
 * @author hueta
 */
public class MenuPrincipal extends Application {

    private static final int PORT_RESEAU = 2000;

    private final Joueur j1; // joueur humain créé dans la fenêtre de lancement

    public MenuPrincipal(Joueur j) {
        this.j1 = j;
    }

    @Override
    public void start(Stage stage) {

        stage.setTitle("Puissance4");

        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.setSpacing(20);
        root.setPadding(new Insets(50));

        stage.setScene(new Scene(root, 800, 600));

        // Fenêtre non redimensionnable
        stage.setResizable(false);
        stage.setWidth(800);
        stage.setHeight(600);

        // Jeu en réseau
        Button btnConnexion = creerBouton("Connexion", 200);
        btnConnexion.setOnAction(e -> {
            Reseau reseau = new Reseau(PORT_RESEAU);
            Connexion connexion = new Connexion();
            connexion.setReseau(reseau);
            FenetreConnexion.ouvrir(connexion, j1);
            stage.close();
        });

        // Jeu en local
        Button btnLocal = creerBouton("Jouer en local", 300);
        btnLocal.setOnAction(e -> lancerPartie(stage, new Humain("Joueur 2", 2)));

        // Jeu contre l'ordinateur, selon le niveau
        Button btnDebutant = creerBouton("Jouer contre l'ordinateur : Debutant", 300);
        btnDebutant.setOnAction(e -> lancerPartie(stage, new Ordinateur(2, new Debutant())));

        Button btnConfirme = creerBouton("Jouer contre l'ordinateur : Confirme", 300);
        btnConfirme.setOnAction(e -> lancerPartie(stage, new Ordinateur(2, new Confirme())));

        Button btnExpert = creerBouton("Jouer contre l'ordinateur : Expert", 300);
        btnExpert.setOnAction(e -> lancerPartie(stage, new Ordinateur(2, new Expert())));

        root.getChildren().addAll(btnConnexion, btnLocal, btnDebutant, btnConfirme, btnExpert);

        stage.show();
    }

    private Button creerBouton(String texte, double largeur) {
        Button bouton = new Button(texte);
        bouton.setPrefWidth(largeur);
        return bouton;
    }

    /** Crée une partie locale contre l'adversaire donné, ouvre la fenêtre de jeu et ferme le menu. */
    private void lancerPartie(Stage menu, Joueur adversaire) {
        // Le joueur local est toujours rouge : sa couleur a pu changer lors d'une partie en réseau
        j1.setCouleur(1);

        Partie partie = new Partie(j1, adversaire);
        new FenetreJeu(partie).start(new Stage());
        menu.close();
    }

    /** Ouvre le menu principal pour le joueur donné. */
    public static void ouvrir(Joueur j) {
        new MenuPrincipal(j).start(new Stage());
    }
}

package InterfaceGraphique;

import javafx.application.Application;
import javafx.stage.Stage;
import reseau.Reseau;

/**
 * Point d'entrée de l'application.
 * Reprend le projet fourni comme base pour l'interface graphique et la partie réseau.
 *
 * @author olivier
 */
public class Main extends Application {

    static Reseau reseau;

    public static void main(String[] args) {
        // Création du réseau sous le thread principal
        reseau = new Reseau(2000);
        launch(args);
    }

    @Override
    public void start(Stage st) {
        Connexion jeu = new Connexion();
        jeu.setReseau(reseau);
        new FenetreLancement(st, jeu);
    }
}

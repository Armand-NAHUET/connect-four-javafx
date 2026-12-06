package InterfaceGraphique;

/**
 *
 * @author hueta
 */

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import Jeu.Joueur;

// Cette fenetre est la première à s'ouvrir, elle crée un joueur 
public class FenetreLancement {

    private Stage st;

    private TextField tfnom;
    private Label lmess;

    // Constructeur
    public FenetreLancement(Stage st, Connexion jeu) {
        this.st = st;

        // Titre
        st.setTitle("Fenetre de lancement");
        st.setOnCloseRequest(eh -> Platform.exit());

        VBox root = new VBox();
        root.setSpacing(20);
        root.setPadding(new Insets(20));

        // Fenêtre plus large
        Scene scene = new Scene(root, 450, 220);
        st.setScene(scene);

        // Zone pseudo
        GridPane gp = new GridPane();
        gp.setHgap(10);
        gp.setVgap(15);

        gp.add(new Label("Pseudo :"), 0, 0);

        tfnom = new TextField();
        tfnom.setPrefWidth(250);   // Champ plus large
        gp.add(tfnom, 1, 0);

        // Bouton valider
        Button bvalider = new Button("Valider");
        bvalider.setPrefWidth(120);
        gp.add(bvalider, 1, 1);

        // Entrée = cliquer sur Valider
        tfnom.setOnAction(eh -> bvalider.fire());

        // Verification de la validité du pseudo
        bvalider.setOnAction(eh -> {
            lmess.setText("");

            String ps = tfnom.getText().trim();

            // Si aucun pseudo n'a été entré
            if (ps.isEmpty()) {
                lmess.setText("Définissez votre pseudo");
                return;
            }
            
            // Si l'utilisateur a choisit "ordi"(réservé aux ordinateurs) ou si des caractères ne sont pas autorisés 
            if (!pseudoValide(ps)) {
                if (ps.equalsIgnoreCase(Joueur.NOM_ORDINATEUR))
                    lmess.setText("Merci de choisir un autre pseudo");
                else
                    lmess.setText("Seuls les caractères alphanumériques sans accent et '_' sont autorisés.");
                return;
            }

            // Création du joueur
            Joueur j1 = new Joueur(ps,1);
            
            // Ouvre le menu principal
            MenuPrincipal.ouvrir(j1);

            // Fermeture de la fentre
            st.close();
            
        });

        // Message d’erreur
        lmess = new Label();
        lmess.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        lmess.setWrapText(true);

        root.getChildren().addAll(gp, lmess);

        st.show();  // On affiche la fentre
    }
    
    // Test de verification de la validité
    private boolean pseudoValide(String txt) {
        // Si l'utilisateur a choisit "ordi"(réservé aux ordinateurs)
        if (txt.equalsIgnoreCase(Joueur.NOM_ORDINATEUR)) return false;
        
        // Certains caractères sont interdits
        for (char c : txt.toCharArray()) {
            if (!((c >= 'A' && c <= 'Z')
                    || (c >= 'a' && c <= 'z')
                    || (c >= '0' && c <= '9')
                    || c == '_')) {
                return false;
            }
        }
        return true;
    }
}

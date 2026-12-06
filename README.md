# Puissance 4 — Projet APO (JavaFX)

> 🇫🇷 \*\*Projet francophone.\*\* L'interface, les messages affichés, les commentaires du code, les noms de classes/méthodes, le rapport et cette documentation sont rédigés \*\*en français\*\*.

## Fonctionnalités

* **Jouer en local** à deux sur le même ordinateur.
* **Jouer contre l'ordinateur** avec trois niveaux : *Débutant*, *Confirmé* et *Expert*.
* **Jouer en réseau** à deux, sur le même réseau local (un joueur héberge, l'autre se connecte).
* Option **Rejouer** à la fin de chaque partie, retour au menu principal avec **Quitter**.

## Prérequis

* **JDK 21** (le projet est configuré avec `javac.source=21`).
* **JavaFX 21** (SDK à télécharger sur [https://gluonhq.com/products/javafx/](https://gluonhq.com/products/javafx/) si votre JDK ne l'inclut pas).

## Compilation et lancement

### Avec NetBeans

Ouvrir le dossier `Puissance4\_FX` comme projet NetBeans, ajouter la bibliothèque JavaFX au projet, puis lancer la classe principale `InterfaceGraphique.Main`.

### En ligne de commande

Depuis le dossier `Puissance4\_FX`, en remplaçant `/chemin/vers/javafx-sdk/lib` par le dossier `lib` de votre SDK JavaFX :

```bash
# Linux / macOS
javac --module-path /chemin/vers/javafx-sdk/lib --add-modules javafx.controls \\
      -d build/classes $(find src -name "\*.java")

java  --module-path /chemin/vers/javafx-sdk/lib --add-modules javafx.controls \\
      -cp build/classes InterfaceGraphique.Main
```

```bat
:: Windows (PowerShell / cmd)
dir /s /b src\\\*.java > sources.txt
javac --module-path "C:\\javafx-sdk\\lib" --add-modules javafx.controls -d build\\classes @sources.txt
java  --module-path "C:\\javafx-sdk\\lib" --add-modules javafx.controls -cp build\\classes InterfaceGraphique.Main
```

## Mode d'emploi

1. **Fenêtre de lancement** : saisissez un pseudo (lettres sans accent, chiffres et `\_` uniquement ; le pseudo `ordi` est réservé à l'ordinateur), puis cliquez sur *Valider* ou appuyez sur Entrée.
2. **Menu principal** : choisissez un mode de jeu.
3. **Contre l'ordinateur** : vous jouez les pions rouges et commencez toujours. Cliquez sur une colonne pour y déposer un pion.
4. **En local** : le joueur indiqué dans la barre supérieure clique sur la colonne de son choix.
5. **En réseau** : les deux joueurs doivent être sur le même réseau.

   * Le premier clique sur *Mode serveur* : son adresse IP s'affiche, il la communique à son adversaire.
   * Le second saisit cette adresse dans le champ *IP serveur distant* puis clique sur *Connexion*.
   * Le serveur tire au sort la couleur de chaque joueur ; le port utilisé est le **2000**.
6. **Fin de partie** : *Rejouer* relance une partie (en réseau, les deux joueurs doivent accepter) ; *Quitter* revient au menu principal.

## Structure du projet

```
Puissance4\_FX/src
├── Jeu/                  Logique du jeu (sans dépendance à l'interface, hors Partie\*)
│   ├── Plateau           Grille 7×6, règles, détection de victoire
│   ├── Joueur, Humain, Ordinateur
│   ├── Partie            Déroulement d'une partie locale
│   ├── PartieReseau      Déroulement d'une partie en réseau (serveur autoritaire)
│   └── Heuristique, Debutant, Confirme, Expert, ValeursAppr   Intelligence artificielle
├── InterfaceGraphique/   Fenêtres JavaFX (Main, menus, jeu, fin de partie, connexion)
└── reseau/               Communications TCP (Reseau, Serveur, Client, Recepteur, IAppli)
```

## Intelligence artificielle

L'ordinateur utilise l'algorithme **Minimax** (profondeur 5). Le niveau dépend de l'heuristique qui évalue les positions :

|Niveau|Heuristique|Principe|
|-|-|-|
|Débutant|`Debutant`|Récompense les alignements de 2, 3 et 4 pions de sa couleur|
|Confirmé|`Confirme`|Matrice de poids positionnels (les cases au centre valent plus)|
|Expert|`Expert`|Alterne entre attaque (`Debutant`) et défense (`Confirme`) selon des coefficients ajustés après chaque partie ; ils sont mémorisés entre les sessions (`java.util.prefs`)|

## Réseau

Le jeu en réseau repose sur un **serveur autoritaire** : seul le serveur applique les coups, détecte la victoire ou l'égalité et diffuse le plateau. Le client se contente d'envoyer la colonne choisie. Un seul adversaire peut se connecter à la fois. Le package `reseau` est adapté du code fourni *JeuReseauSimple*.

## Limites connues

* Le calcul du coup de l'ordinateur s'exécute sur le thread de l'interface : l'écran peut se figer brièvement à haut niveau.
* Le jeu en réseau suppose un réseau local (pas de traversée de NAT) et que le port 2000 est autorisé par le pare-feu.
* Le plateau est affiché en plein écran ; il est conçu pour un écran d'au moins 780 pixels de hauteur.

## Pistes d'amélioration

Base de données de joueurs et classement, niveaux de difficulté supplémentaires (profondeur de Minimax variable), animations et habillage graphique — voir la section *Améliorations possibles* du rapport.


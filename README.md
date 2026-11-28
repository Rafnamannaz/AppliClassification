# Groupe J5

## Membres

- BLANC Thomas : base du projet, modèle de données (Dataframe, Point, RawPoint, Category), chargement des données (Dataloader), lancement, reclassification des points ajoutés
- DENUT Alexis : modèle MVC, vues (nuage de points, ajout et détail d'un point), classifieur k-NN, distances, OptimiserK, tests
- CAPPELLE Antoine : sélection du fichier, fenêtre principale, Javadoc, README

## Evaluation UE1 

### Fonctionnalités

Jalon 1 :

- Sélection du fichier CSV - implémenté - Antoine
- Chargement des données (Data Loader) - implémenté - Thomas. Dernière colonne = catégorie, les autres colonnes doivent être numériques. Le BOM UTF-8 et les lignes vides sont ignorés, une virgule décimale est acceptée.
- Catégories - implémenté - Alexis. Une couleur par catégorie, parmi 10 couleurs qui tournent.
- Choix du séparateur (virgule, point-virgule, tabulation) - implémenté - Alexis
- Choix des axes d'un nuage de points - implémenté - Alexis
- Sélection d'un point et affichage de son détail - implémenté - Alexis
- Ajout d'un point (classifié à l'ajout) - implémenté - Alexis
- Ajout de plusieurs vues sur le même jeu de données - implémenté - Alexis
- Gestion des erreurs (fichier invalide, valeur incorrecte) - implémenté - Alexis. Un fichier invalide laisse le jeu de données courant intact.

Jalon 2 :

- Classifieur k-NN (distance euclidienne ou de Manhattan, normalisée ou non) - implémenté - Alexis
- Recherche du meilleur k par validation croisée (OptimiserK) - implémenté - Alexis
- Reclassification de tous les points ajoutés (bouton "Reclassifier les points ajoutés") - implémenté - Thomas
- Choix de k (1 à 100, 3 par défaut), de la distance et de la normalisation dans l'IHM (panneau "Classification k-NN", classe ParametresKnn) - implémenté - Thomas. Chaque changement reclassifie automatiquement les points ajoutés. Par défaut : distance euclidienne, sans normalisation.
- Lecture du fichier descripteur `-desc` (colonnes numériques, ordinales, ignorées) - implémenté - Thomas. Une colonne absente du descripteur est ignorée, un fichier sans descripteur est entièrement numérique.
- Numérisation des données : une valeur ordinale devient son rang, les colonnes ignorées sont exclues des distances - implémenté - Thomas
- Affichage des valeurs réelles d'un point (XS, yellow... et colonnes ignorées comprises) - implémenté - Thomas
- Ajout d'un point avec ses valeurs réelles (une valeur ordinale se saisit en texte, la liste des valeurs possibles est rappelée dans le champ ; les colonnes ignorées sont facultatives) - implémenté - Thomas
- Calcul et affichage de la robustesse (bouton "Calculer la robustesse" du panneau k-NN : pourcentage pour les réglages choisis et meilleur k entre 1 et 100) - implémenté - Thomas
- Scénario console de robustesse (classe Robustesse) - implémenté - Thomas

### UML Jalon 1 

L'application suit le design pattern MVC (modèle vue contrôleur) imposé par la SAE.

- Le package `views` contient FenetrePrincipale (la fenêtre principale), PlotView (un nuage de points), AjoutPoint (formulaire d'ajout de points) et DetailPoint (détail du point sélectionné).
- Le package `models` contient l'interface Observable, l'interface Observateur et la classe abstraite AbstractObservable, qui factorise la liste des observateurs et la notification. Les classes du modèle qui doivent prévenir les vues en héritent : Workspace, Dataframe, Plot et Selection.
- Les autres classes du modèle : Dataloader (lecture du CSV), Dataframe (attributs, catégories, points de référence et points ajoutés), Category (nom et couleur), RawPoint (valeurs sans catégorie) et Point (RawPoint avec une catégorie), Plot (axes choisis pour une vue), Selection (point sélectionné), Workspace (jeu de données courant, ses vues et la sélection).
- Le package `controllers` contient Controleur, le seul point d'entrée des vues pour modifier le modèle.

Les vues observent le modèle (Observateur) et se redessinent à chaque notification, elles ne modifient jamais le modèle directement.

### UML Jalon 2

Ajouts du jalon 2 dans `models` :

- Interface Classifier (`classify(RawPoint, Dataframe)`), implémentée par RandomClassifier (classifieur du jalon 1) et KnnClassifier. Le contrôleur reçoit un Classifier à sa construction : on change d'algorithme sans toucher au contrôleur (design pattern Stratégie).
- Interface Distance, implémentée par DistanceEuclidienne et DistanceManhattan, sur le même principe (Stratégie).
- JeuReference (package-private) : copie des points de référence, normalisation éventuelle, tri des voisins et vote majoritaire. Il est partagé par KnnClassifier et OptimiserK pour ne pas dupliquer le calcul.
- OptimiserK : calcule la robustesse de chaque k d'un intervalle (`precisionsParK`) et en déduit le meilleur k (`meilleurK`).
- DescripteurColonne : type d'une colonne (numérique, ordinal, ignoré) lu dans le fichier descripteur, et conversion d'une valeur réelle en nombre.
- Vue ParametresKnn : réglages du k-NN et calcul de la robustesse. Elle observe le Workspace pour effacer le résultat quand un autre fichier est chargé.

Refactoring par rapport au jalon 1 :

- Dataframe sépare maintenant les points de référence (lus dans le fichier) des points ajoutés par l'utilisateur : seuls les points de référence servent au k-NN, donc un point ajouté n'influence pas les classifications suivantes.
- Le classifieur aléatoire passe derrière l'interface Classifier pour pouvoir être remplacé par le k-NN.
- Dataframe propose `reclassifierPointsAjoutes(Classifier)` pour reclassifier tous les points ajoutés d'un coup, avec une seule notification des vues.

## Evaluation UE2 

### Analyse des données

Le fichier CSV est choisi par le File Select de FenetrePrincipale, qui le passe à `Controleur.chargerFichier`. Le contrôleur appelle `Dataloader.loadFile`, qui renvoie un Dataframe, puis le place dans le Workspace, ce qui crée un premier nuage de points.

Format lu par Dataloader :

- la première ligne est l'en-tête (au moins 2 colonnes) ;
- la dernière colonne est la catégorie, sous forme de texte non vide ;
- toutes les autres colonnes sont converties en `double` selon leur type ; une valeur incorrecte ou une ligne avec un mauvais nombre de colonnes déclenche un message d'erreur qui donne la ligne ; une valeur NaN ou infinie est refusée par Dataframe.

Types de colonnes (classe DescripteurColonne), lus dans le fichier `<nom>-desc.csv` placé à côté du CSV, une ligne `<nomColonne>,<type>` par colonne :

- `numérique` : nombre entier ou décimal (virgule décimale acceptée) ;
- `ordinal(v1;v2;...)` : la valeur est remplacée par son rang dans la liste (v1 = 0, v2 = 1...), ce qui garde l'ordre pour les distances. Une valeur hors de la liste est refusée ;
- `ignoré` : la colonne est gardée en texte pour l'affichage, mais elle ne compte ni dans les distances ni dans les axes du nuage.

La catégorie (dernière colonne) n'a pas besoin d'être décrite. Une colonne non décrite est ignorée, et une colonne décrite mais absente du CSV ou un type inconnu déclenche une erreur. Sans fichier descripteur, toutes les colonnes sont numériques, comme au jalon 1. La normalisation entre 0 et 1 est faite ensuite par le k-NN (voir plus bas).

Les points sont stockés en `double[]` (classes RawPoint et Point). Les catégories sont des objets Category, créés une seule fois par nom (`Dataframe.getOrCreateCategory`).

Chaque point garde ses valeurs réelles en texte (RawPoint.getValeursReelles), une par colonne, colonnes ignorées comprises : c'est ce qu'affiche DetailPoint. Les calculs utilisent seulement les valeurs numérisées. Pour ajouter un point (AjoutPoint), l'utilisateur saisit les valeurs réelles, qui passent par la même conversion que le fichier (Dataframe.numeriser) ; une valeur incompatible affiche un message d'erreur qui nomme la colonne.

Jeux fournis dans `data/` : `jalon1.csv` (4 attributs numériques, 150 points), `resultat.csv` (identifiant et 5 notes, catégorie OUI/NON) et `jalon2-example.csv` avec son descripteur `jalon2-example-desc.csv` (3 colonnes numériques, Size et Open ordinales, Color ignorée, 150 points).

### Implémentation de k-NN

Classes : KnnClassifier, JeuReference, Distance, DistanceEuclidienne, DistanceManhattan.

- Distances : euclidienne, racine de la somme des (a_i - b_i)², et Manhattan, somme des |a_i - b_i|, calculées sur toutes les colonnes sauf la catégorie.
- Normalisation (optionnelle) : JeuReference calcule le minimum et l'étendue de chaque colonne sur les points de référence, puis ramène chaque valeur dans [0, 1] avec (v - min) / (max - min). Une colonne constante vaut 0.
- Classification : on calcule la distance du point à chaque point de référence, on trie les voisins par distance croissante et la catégorie la plus présente parmi les k premiers l'emporte. En cas d'égalité, la catégorie rencontrée en premier (donc la plus proche) gagne. Si k dépasse le nombre de points, on prend tous les points.
- Optimisation : les vecteurs de référence sont normalisés une seule fois à la construction de JeuReference. Dans OptimiserK, les voisins de chaque point sont triés une seule fois, puis on vote pour chaque k de l'intervalle sur cette même liste.

### Robustesse de vos modèles

Classes : OptimiserK (calcul), Robustesse (scénario console), ParametresKnn (bouton dans l'IHM).

Protocole : validation croisée "leave-one-out". Chaque point de référence est classifié avec tous les autres points comme référence (il est exclu de ses propres voisins), puis on compare la catégorie obtenue à sa vraie catégorie. La robustesse est le pourcentage de points bien classifiés. On répète le calcul pour chaque k (jusqu'à n - 1), pour les deux distances, avec et sans normalisation. Les points ajoutés par l'utilisateur ne comptent pas.

Scénario d'exécution : `mvn -q javafx:run@robustesse` charge les trois jeux de `data/` (séparateur virgule) et affiche dans la console les tableaux ci-dessous.

#### data/jalon1.csv (150 points)

| Distance | Normalisée | k=1 | k=3 | k=5 | k=7 | k=9 | k=11 | k=15 | Meilleur k (1 à 30) |
|---|---|---|---|---|---|---|---|---|---|
| Euclidienne | non | 96,0 % | 96,0 % | 96,7 % | 96,7 % | 96,0 % | 98,0 % | 97,3 % | k=11 : 98,0 % |
| Euclidienne | oui | 92,7 % | 94,0 % | 94,0 % | 93,3 % | 91,3 % | 93,3 % | 91,3 % | k=4 : 94,7 % |
| Manhattan | non | 95,3 % | 96,0 % | 96,0 % | 96,0 % | 94,7 % | 96,7 % | 96,0 % | k=23 : 98,0 % |
| Manhattan | oui | 92,7 % | 95,3 % | 95,3 % | 94,7 % | 94,7 % | 96,0 % | 93,3 % | k=11 : 96,0 % |

#### data/resultat.csv (140 points)

| Distance | Normalisée | k=1 | k=3 | k=5 | k=7 | k=9 | k=11 | k=15 | Meilleur k (1 à 30) |
|---|---|---|---|---|---|---|---|---|---|
| Euclidienne | non | 61,4 % | 65,0 % | 70,7 % | 74,3 % | 73,6 % | 72,1 % | 73,6 % | k=21 : 76,4 % |
| Euclidienne | oui | 60,0 % | 68,6 % | 71,4 % | 73,6 % | 77,9 % | 77,1 % | 77,1 % | k=9 : 77,9 % |
| Manhattan | non | 62,1 % | 67,9 % | 70,7 % | 73,6 % | 73,6 % | 75,0 % | 76,4 % | k=16 : 77,1 % |
| Manhattan | oui | 60,0 % | 67,9 % | 70,7 % | 72,9 % | 77,9 % | 77,9 % | 77,1 % | k=17 : 78,6 % |

#### data/jalon2-example.csv (150 points)

| Distance | Normalisée | k=1 | k=3 | k=5 | k=7 | k=9 | k=11 | k=15 | Meilleur k (1 à 30) |
|---|---|---|---|---|---|---|---|---|---|
| Euclidienne | non | 94,7 % | 96,7 % | 96,7 % | 96,7 % | 96,7 % | 96,7 % | 96,7 % | k=3 : 96,7 % |
| Euclidienne | oui | 95,3 % | 96,7 % | 96,7 % | 96,7 % | 96,0 % | 95,3 % | 94,0 % | k=3 : 96,7 % |
| Manhattan | non | 94,7 % | 96,7 % | 96,7 % | 96,7 % | 96,7 % | 96,7 % | 96,7 % | k=3 : 96,7 % |
| Manhattan | oui | 94,0 % | 96,0 % | 96,7 % | 96,7 % | 96,7 % | 96,7 % | 96,7 % | k=5 : 96,7 % |

Observations :

- `jalon1.csv` : les catégories sont bien séparées, la robustesse dépasse 95 % pour presque tous les réglages. La normalisation la fait baisser de 2 à 4 points. La colonne B a une petite étendue (12 à 14,4) et les mêmes valeurs dans les trois catégories : sans normalisation elle pèse peu, alors qu'une fois ramenée entre 0 et 1 elle pèse autant que C et D, qui séparent les catégories.
- `resultat.csv` : le problème est plus difficile (environ 77 % au mieux), et un petit k donne de mauvais résultats (60 % pour k = 1). Ce fichier n'a pas de descripteur, donc la colonne ID compte dans les distances alors qu'elle n'a pas de sens pour la classification.
- `jalon2-example.csv` : environ 96,7 % dès k = 3, quels que soient la distance et la normalisation.

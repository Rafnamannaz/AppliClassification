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
- Calcul et affichage de la robustesse - à implémenter dans l'IHM (le calcul existe dans OptimiserK)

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
- OptimiserK : cherche le meilleur k sur un intervalle et renvoie sa précision.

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

Jeux fournis dans `data/` : `jalon1.csv` (4 attributs numériques, 149 points), `resultat.csv` (identifiant et 5 notes, catégorie OUI/NON) et `jalon2-example.csv` avec son descripteur `jalon2-example-desc.csv` (3 colonnes numériques, Size et Open ordinales, Color ignorée, 150 points).

### Implémentation de k-NN

Classes : KnnClassifier, JeuReference, Distance, DistanceEuclidienne, DistanceManhattan.

- Distances : euclidienne, racine de la somme des (a_i - b_i)², et Manhattan, somme des |a_i - b_i|, calculées sur toutes les colonnes sauf la catégorie.
- Normalisation (optionnelle) : JeuReference calcule le minimum et l'étendue de chaque colonne sur les points de référence, puis ramène chaque valeur dans [0, 1] avec (v - min) / (max - min). Une colonne constante vaut 0.
- Classification : on calcule la distance du point à chaque point de référence, on trie les voisins par distance croissante et la catégorie la plus présente parmi les k premiers l'emporte. En cas d'égalité, la catégorie rencontrée en premier (donc la plus proche) gagne. Si k dépasse le nombre de points, on prend tous les points.
- Optimisation : les vecteurs de référence sont normalisés une seule fois à la construction de JeuReference. Dans OptimiserK, les voisins de chaque point sont triés une seule fois, puis on vote pour chaque k de l'intervalle sur cette même liste.

### Robustesse de vos modèles

Classe : OptimiserK.

Protocole : validation croisée "leave-one-out". Chaque point de référence est classifié avec tous les autres points comme référence (il est exclu de ses propres voisins), puis on compare la catégorie obtenue à sa vraie catégorie. La robustesse est le pourcentage de points bien classifiés. On répète le calcul pour chaque k de l'intervalle demandé et on garde le meilleur.

Le scénario d'exécution qui charge les données et affiche les résultats dans la console, ainsi que les tableaux par k et par distance, restent à faire.

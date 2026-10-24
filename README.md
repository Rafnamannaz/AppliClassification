# Groupe J5

## Membres de projet
- BLANC Thomas
- DENUT Alexis
- CAPPELLE Antoine

## Evaluation UE1 
### Fonctionnalités

- File Select - implémenté - Antoine
- Data Loader - implémenté - Thomas
- Categories - implémenté - Alexis
- Datapoint Selector - implémenté - Alexis
- Separator Options - implémenté - Alexis
- Add Point - implémenté - Alexis
- Add View - implémenté - Alexis
- Error Handling - implémenté - Alexis

### UML Jalon 1 

L'UML est divisé selon le design pattern MVC (modele vue controleur) imposé par la SAE.

Le package "vue" contient FenetrePrincipale(la fenetre principale), PlotView(affiche un graphe), AjoutPoint(interface d'ajout de points) et DetailPoint(description d'un point sélectionné).

Le package "modele" contient une classe abstraite observable ainsi que les classes observable et observateur pour faciliter l'implementation du MVC.
Les autres classes servent pour les catégories, charger les données, créer et modifier les graphes, et gerer la sélection des points. 

Le package "controleur" contient le controleur du MVC.

### UML Jalon 2
-jalon 2-

## Evaluation UE2 
### Analyse des données

Les données sont chargées depuis le fichier CSV sélectionné depuis le File Select qui l'envoie dans le chargerFichier du controleur qui l'envoie dans le dataloader ce qui renvoie un type dataframe qui sert en suite a créer un nuage de points avec les données.

Pour ajouter des données les valeurs autorisées sont les integers et les doubles (une valeur incompatible envoie un messgae d'erreur).
### Implémentation de k-NN

-jalon 2-

### Robustesse de vos modèles

-jalon 2-
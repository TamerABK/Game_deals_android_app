# Journal de bord

## Seance 19/11/2025

### PromoCard

J'ai fait le design de PromoCard.
Premierment une version qui utilise une bitmap pour remplir la background.
Apres la seance j'ai changer a une version qui utilise ne fait pas cela pour des raisons estetiques
(les photo fournit pas l'API change d'aspect-ratio et fait que certaine sont vertical et d'autres sont horizontal).

## Seance 26/11/2025

### Room
 J'ai commence a faire le setup du DB pour l'application.

 J'ai utilise l'AI pour m'aider a resoudre des problemes d'import de Room et ses dependences.

 Un probleme de version de dependance et de Kotlin a pris la plus grande partie de la seance a resoudre.
J'ai du supprimer .gradle et rebuilder tout pour resoudre comme le clean project n'enlever pas le cache.
 
J'ai pas pu trop avancer sur cette partie.

## Seance 03/12/2025

### Room
J'ai continue a travailler sur Room durant la semaine. 
J'ai cree une DB simple avec des requetes basiques, a chaque appelle API les donnees sont ajoutes a la DB avec une priorite au nouvelle donnees. Alors en cas de conflit, les rows sont remplacees, comme il faut toujours afficher les nouveaux deals.

Au start up de l'application, je detecte si on a access a internet, si oui je vide le tableau des deals, fetch les donnees de l'API et les stocke en DB, sinon je charge les donnees de la DB.

J'ai ajoute ajoute aussi une table FavoriteGame, qui sera utilise pour la page Favoris que je creerai plus tard.

### PromoCard

J'ai changer la facon que ces Card sont cree pour avoir une experience de scrolling plus fluide. J'ai ajoute une cache au ViewModel qui stocke les proportions, pour eviter de recalculer a chaque fois qu'on scroll, mais aussi, au lieu de reserver de la place, la card ne prend plus de la place qu'aprais avoir caclculer tout, comme ca les elements ne saute pas en changeant de taille 2 fois rapidement.

### SearchBar

J'ai commencer a travailler sur la SearchBar, j'ai cree le design de base. L'AI m'a aide a positionner l'element noir par rapport au box jaune.

## Seance 10/12/2025

### SearchBar

J'ai ajouter la fonctionaite a SearchBar en deux cas. Le premier cas est onValueChange qui filtre parmis les cached deals dans DealRepository a chaque touche du clavier, et le second quand le search icon est clicke ou si il y a une connection internet, fait un appele a l'api et cela est pour eviter de se rate limiter par l'API.
J'ai ajoute les fonction necessaire dans le viewmodel et repository, aussi qu'un nouveau appel dans ApiService.
J'ai aussi fait des ajustements esthetiques a la SearchBar.

### Theme

J'ai finalement ajoute les couleurs, typographies et background de l'application. Aussi qu'importer deux fonts.

### PromoCard + GameList

J'ai encore fait des ajustements a comment les PromoCard affichent les images car pour les Stores qui rend des images de ratio different, des problemes de cropping survenait. 
J'espere que cette fois c'est la bonne :) . Puis avec l'aide de l'AI j'ai essaye d'integrer un "tire ver le bas pour loader plus" dans GameList qui prend le over scrolling a la fin de la liste et fait un appele API quand l'utilisateur tire plus que le taux definit.
Je me suis fait blocker temporairement par l'API car j'ai oublier de limiter les appels dans mon premier test.


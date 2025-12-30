# Rapport Projet TAC : Dealo
### 28/12/2025
### Tamer Abou Karroum

#### Démo : https://drive.google.com/file/d/10PgZFsq5D1n_TW60c3cAuN4xM9_XcLS8/view?usp=sharing

## Introduction

Pour le projet d’application TAC, j’ai décidé de créer une application appelée **Dealo**, dont l’objectif est de fournir aux utilisateurs les meilleures offres sur les jeux vidéo. L’application récupère les données depuis une API externe et les affiche dans une interface conviviale, permettant aux utilisateurs de parcourir, rechercher et sauvegarder leurs offres de jeux préférées à partir des résultats de l’API CheapShark (https://apidocs.cheapshark.com/).

Tout en respectant l’architecture MVVM, j’ai divisé l’application en plusieurs composants, mais j’ai décidé, en raison de la fonctionnalité relativement simple, de n’avoir qu’un seul ViewModel et un seul Repository pour gérer le flux de données entre l’UI et les sources de données. Afin de garder une structure facile à suivre, j’expliquerai les choix effectués pour chaque composant en descendant progressivement dans l’arborescence.

## MainActivity.kt

La **MainActivity** sert de point d’entrée de l’application. Elle met en place l’UI principale à l’aide de Jetpack Compose et initialise le ViewModel et le Repository, responsables de la gestion des données de l’application. L’activité utilise un **Scaffold** afin de fournir une structure de mise en page cohérente, incluant une barre supérieure pour la navigation et une zone de contenu pour afficher les offres de jeux.

La MainActivity effectue également une vérification réseau au démarrage de l’application afin de supprimer les anciennes offres en cas d’accès à Internet. J’ai choisi cette approche afin de respecter l’exigence d’utilisation hors ligne sans compromettre l’utilité de l’application ni afficher des offres obsolètes. La vérification réseau est effectuée via **NetworkUtils.kt**, utilisé uniquement au démarrage.  
L’initialisation du Repository utilise `lateinit`, car elle nécessite un contexte pour créer l’instance de la base de données Room.

Le comportement de la barre de recherche est également modifié ici en fonction de la page ouverte : soit la page des magasins, qui recherche dans toutes les offres mises en cache et peut en récupérer de nouvelles, soit la page des favoris, qui ne recherche que dans les offres favorites mises en cache.  
**TopBar.kt** est utilisé pour créer la barre supérieure commune aux deux pages. La page des magasins ajoute **StoreSelector** et **GameList**, tandis que la page des favoris utilise uniquement le composable **FavoritesPage**.

## ViewModel

### DealViewModel.kt + DealViewModelFactory.kt

Le **DealViewModel** est responsable de la gestion des données liées à l’UI de l’application Dealo. Il interagit avec le **DealRepository** pour récupérer et stocker les offres de jeux, ainsi que pour gérer les interactions utilisateur telles que la recherche d’offres et la gestion des jeux favoris. Le ViewModel expose des propriétés **LiveData** à l’UI, lui permettant d’observer les changements de données et de se mettre à jour en conséquence.

Le **DealViewModelFactory** est utilisé pour créer des instances du DealViewModel, en lui fournissant la dépendance nécessaire vers le DealRepository et en s’assurant qu’une seule instance du ViewModel existe.

Le ViewModel stocke :
- **deals** (pour *GameList*) et **activeStores** (pour *StoreSelector*) pour la page des magasins ;
- **lastStoreIdRequested**, utilisé lors du chargement de nouvelles offres via un appel API ;
- **favoritesIds**, utilisé dans *DetailsPage* pour vérifier si le jeu courant est favori ou non, ainsi que **togglingFavorites**, qui agit comme un verrou afin d’assurer la cohérence entre la base de données et l’UI ;
- **favorite_deals**, utilisé pour afficher les offres favorites sur la page des favoris.

En plus de cela, le ViewModel possède des ressources partagées comme **isLoading**, utilisée pour afficher des messages dans l’UI et empêcher plusieurs appels API simultanés. Une autre ressource partagée est **imageSizeCache**, un dictionnaire progressivement rempli lors du chargement des images, utilisé par plusieurs composables afin de fournir des images aux dimensions cohérentes malgré des ratios et résolutions différents.

Les fonctions du DealViewModel sont les suivantes :

- **loadFavorites** : utilisée uniquement à l’initialisation du ViewModel pour charger les jeux favoris depuis la base de données locale et récupérer leurs offres via un appel API afin de remplir *favorite_deals*.
- **getSizeCache** : retourne simplement le dictionnaire.
- **addToSizeCache** : ajoute de nouvelles entrées au dictionnaire.
- **loadDeals** : utilisée pour le chargement initial des offres, soit au démarrage de l’application, soit lors d’un changement de magasin. Elle fonctionne selon deux modes : avec accès Wi-Fi (appels API) ou sans accès Wi-Fi (chargement uniquement depuis la base de données). Le flag *force* permet de forcer un rechargement depuis l’API, y compris pour les favoris, en ignorant les données déjà présentes.
- **loadStores** : utilisée au démarrage pour charger la liste des magasins actifs, avec les deux mêmes modes de fonctionnement.
- **loadMoreDeals** : prend le relais après l’appel initial à *loadDeals* lorsque l’utilisateur appuie sur le bouton pour charger plus d’offres. Elle utilise *lastStoreIdRequested* pour déterminer depuis quel magasin charger.
- **searchCachedDeals** : utilisée par la barre de recherche de la page des magasins pour filtrer les offres mises en cache. La logique de recherche est divisée en deux parties afin d’éviter des appels API inutiles et d’assurer une meilleure fluidité.
- **searchDealByTitle** : seconde partie de la logique de recherche pour la page des magasins, effectuant un appel API pour récupérer les offres correspondant au titre recherché.
- **searchFavorites** : utilisée par la barre de recherche de la page des favoris. Elle filtre d’abord l’ensemble des offres mises en cache, puis affine le résultat à l’aide de *favoritesIds*. Contrairement à la page des magasins, aucun appel API n’est effectué.
- **getStoreNameById** : fonction utilitaire permettant d’obtenir le nom du magasin à partir de son ID, puisque *GameDeal* ne stocke que l’ID du magasin.
- **handleFavorite** : gère l’ajout ou la suppression des favoris. Elle utilise le verrou *togglingFavorites* pour éviter des opérations simultanées, ce qui est nécessaire en raison de l’approche optimiste adoptée pour mettre à jour l’UI rapidement avant de synchroniser la base de données.

## Model

### GameDeal.kt

**GameDeal** est la classe de données utilisée pour alimenter la majorité des composants UI de l’application. Elle représente une offre de jeu unique récupérée depuis l’API CheapShark. La classe contient diverses propriétés telles que le titre du jeu, le prix promotionnel, le prix normal, le pourcentage de réduction, l’ID du magasin et l’URL de l’image. Cette classe est directement mappée depuis la réponse JSON de l’API et ajoutée telle quelle à la base de données.

Elle contient également la fonction utilitaire **GameDeal.savingsText()**, utilisée pour formater le pourcentage de réduction à afficher dans l’UI.

### Store.kt + StoreImages.kt

Ces classes de données sont utilisées pour **StoreSelector**. Elles sont également mappées directement depuis la réponse de l’API et ajoutées telles quelles à la base de données dans une seule table.

### FavoriteGame.kt

Contrairement aux autres classes du modèle, **FavoriteGame** n’est pas issue d’une réponse JSON et est uniquement utilisée pour stocker les jeux favoris et pour la logique interne.

### DealResponse.kt

Cette classe de données et ses objets compagnons sont utilisés uniquement pour analyser la réponse JSON unique et incohérente de la recherche par ID de l’API. Elle n’existe que dans le repository et est transformée en objets **GameDeal** pour une utilisation réelle dans l’UI.  
Alors que la réponse standard des offres est une liste propre de dictionnaires JSON, la réponse par ID contient plusieurs dictionnaires et listes imbriquées, comme illustré dans cet exemple : https://apidocs.cheapshark.com/#396fb8c3-eb0a-72ed-9255-13bd16ce5945

### DealRepository.kt

Le **DealRepository** est responsable de la gestion des opérations de données dans l’application Dealo. Il sert d’intermédiaire entre le ViewModel et les sources de données, qui incluent l’API CheapShark et la base de données locale Room. Le repository gère la récupération des offres de jeux, des magasins et des jeux favoris depuis l’API, ainsi que le stockage et la récupération des données depuis la base locale pour un accès hors ligne.

Il gère la pagination en stockant la page courante pour chaque magasin dans **currentPageMap**, ainsi que la mise en cache de toutes les offres récupérées pour chaque magasin séparément dans **cachedDealsMap**. Les deux sont des *ConcurrentHashMap* afin d’éviter les problèmes liés au multithreading, et utilisent des *AtomicInteger* et *CopyOnWriteArrayList* pour assurer la cohérence des données.

Les fonctions du DealRepository sont :

- **storeKey** : fonction utilitaire permettant de basculer entre les clés de magasins spécifiques et l’appel API général.
- **getDeals** : récupère les offres depuis l’API en fonction de la clé du magasin et du numéro de page. Elle effectue autant d’appels que spécifié lors de l’initialisation pour récupérer plusieurs pages, met à jour le numéro de page et met en cache les offres après déduplication. Le flag *reset* permet de réinitialiser la pagination et le cache avant les appels. Les offres récupérées sont automatiquement sauvegardées dans la base de données.
- **getActiveStores** : récupère la liste des magasins actifs depuis l’API et les stocke dans la base de données.
- **getCachedDealsByStore** : récupère les offres depuis la base de données pour un magasin spécifique et effectue un appel API si le résultat est vide.
- **getCachedStores** : récupère la liste des magasins actifs depuis la base de données.
- **clearCache** : vide le cache pour un magasin spécifique ou pour tous les magasins.
- **searchCachedDeals** : recherche un titre spécifique à travers toutes les offres mises en cache dans le repository.
- **searchDealByTitle** : effectue un appel API pour rechercher des offres correspondant à un titre spécifique sur tous les magasins.
- **parseGetByIdsResponse** : fonction utilitaire permettant d’analyser la réponse JSON spécifique de la recherche par ID et de la transformer en une liste d’objets *GameDeal*.
- **addOrRemoveFromFavorite** : gère l’ajout ou la suppression d’un jeu des favoris dans la base de données et effectue également un appel API pour récupérer les offres favorites.
- **getFavorites** : retourne la liste des offres favorites, utilisée au démarrage de l’application.
- **getFavoritesFromDb** : récupère la liste des jeux favoris depuis la base de données.

Il contient également plusieurs fonctions utilitaires, telles que :
- **parsePriceOrMax** : nettoie les chaînes de prix issues de l’API et les convertit en *Double*.
- **dedupeDeals** : supprime les offres en double ou celles dont les prix sont très proches, en conservant l’offre la moins chère.

## Remote

### ApiClient.kt + ApiService.kt

**ApiClient** est responsable de la configuration de l’instance Retrofit utilisée pour effectuer les appels API vers CheapShark. Il configure l’URL de base, le convertisseur JSON et crée une instance de l’interface **ApiService**.

**ApiService** définit les différents endpoints de l’API utilisés par l’application, notamment :

- **getAllDeals** : récupérer les offres (optionnellement par magasin et par page, avec le filtre *onSale* activé par défaut)
- **getStores** : récupérer les magasins disponibles
- **searchGames** : rechercher des offres par titre, utilisé par le bouton de la barre de recherche
- **getByIds** : récupérer la réponse brute de l’API pour un ensemble d’IDs, utilisée pour récupérer les offres favorites

## Base de données Room (Locale)

Cette partie correspond à une implémentation assez standard de Room avec des *Entities*, *DAOs* et une classe *Database*. La seule décision notable concerne la gestion des conflits, où j’ai choisi **onConflict = Replace**, car pour les offres, les données les plus récentes sont toujours « aussi correctes ou plus correctes » que les données stockées.

J’ai créé trois DAO, un pour chaque table : **DealDao.kt**, **StoreDao.kt** et **FavoriteGameDao.kt**.

## Composants UI

### TopBar.kt

**TopBar** est une fonction composable qui crée la barre supérieure pour les pages des magasins et des favoris. Elle inclut un bouton burger pour la navigation via le tiroir latéral et la barre de recherche comme titre. La fonctionnalité du tiroir se trouve dans la MainActivity, qui appelle la barre supérieure lorsque le bouton burger est cliqué.

![Screenshot](https://i.postimg.cc/1zw9TZbG/Top-Bar.png)

Top bar with drawer closed 

![Screenshot](https://i.postimg.cc/Fzgpn1x5/Drawer.png) 

Top bar with drawer opened

### SearchBar.kt

**SearchBar** est la fonction composable qui crée la barre de recherche. Sa fonctionnalité est divisée en deux parties : le champ de texte, qui effectue une recherche locale pendant la saisie, et le bouton de recherche, qui déclenche un appel API lors du clic avec la requête saisie. L’ombre derrière la barre est réalisée à l’aide d’un modificateur personnalisé **drawBehind**.

### StoreSelector.kt

**StoreSelector** est une fonction composable qui crée une liste horizontale des magasins parmi lesquels l’utilisateur peut choisir. Elle affiche les logos des magasins et met en évidence celui qui est sélectionné. Lorsqu’un magasin est sélectionné, un appel est effectué via le DealViewModel pour récupérer les offres correspondantes. Elle utilise **LazyRow** et les données des magasins actifs du ViewModel pour alimenter la liste.

![Screenshot](https://i.postimg.cc/YCk0H0fW/Store-Selector.png)

### GameList.kt

**GameList** est utilisée sur la page des magasins pour afficher la liste des offres de jeux. Pour des raisons esthétiques, et en raison de l’incohérence des tailles des miniatures fournies par l’API, la liste sépare les offres selon leur ratio d’aspect, avec les images paysage et portrait dans des listes distinctes. Elle conserve plusieurs états sauvegardables nécessaires à son fonctionnement en raison de la complexité liée aux tailles d’images et aux différentes mises en page.

![Screenshot](https://i.postimg.cc/DzwN4VKQ/Game-List.png)


### FavoritesPage.kt

**FavoritesPage** apparaît lorsque l’utilisateur sélectionne la page des favoris depuis le tiroir. C’est techniquement le composable le plus simple, car il se compose uniquement d’une **LazyColumn** et d’un texte, sans séparation paysage/portrait ni mise en page paysage.  
Il partage le même composable **PromoCard** que *GameList*, alimenté avec *favorite_deals*, et possède le même comportement pour l’affichage de *DetailsPage*. La page des favoris peut également utiliser la barre de recherche pour filtrer les offres favorites.

![Screenshot](https://i.postimg.cc/ZYg0Xzch/Favorites-Page.png)

### PromoCard.kt

**PromoCard** est utilisée à la fois dans *GameList* et *FavoritesPage* pour afficher une offre individuelle. Elle montre la miniature du jeu avec une bannière indiquant la réduction. Elle est cliquable et affiche une *DetailsPage* en plein écran.  
Elle utilise **imageSizeCache** et est l’élément responsable de remplir ce cache lors du chargement des images. La carte reste cachée jusqu’à ce que l’image soit chargée et correctement dimensionnée, en respectant un ratio de 24/9 (paysage) ou 12/16 (portrait).

![Screenshot](https://i.postimg.cc/WbZNqFPX/Promo-Card.png) 

Landscape Card 

![Screenshot](https://i.postimg.cc/PqQzX5xd/Portrait-Card.png) 

Portrait Card

### DetailsPage.kt

**DetailsPage** est un composable plein écran qui apparaît lorsqu’une **PromoCard** est cliquée. Il affiche des informations détaillées sur l’offre sélectionnée, notamment le titre, les prix, les économies, le nom du magasin, la note, etc.  
C’est le composable le plus complexe en termes de mise en page, divisé en plusieurs sous-composables pour gérer l’affichage paysage avec des colonnes distinctes. Il inclut un bouton favori pour ajouter ou retirer le jeu des favoris, ainsi qu’un bouton permettant d’accéder à la page du magasin via un lien externe.

![Screenshot](https://i.postimg.cc/bJ4qJb3q/Details-Page.png) 

Landscape Details Page

![Screenshot](https://i.postimg.cc/DyLpRsGR/Details-Page-Portrait.png)


Portrait Details Page


## Difficultés rencontrées

Au cours du développement de l’application, en plus du défi lié à l’utilisation d’un langage inconnu et à l’apprentissage de Jetpack Compose, la gestion des ratios et résolutions d’images incohérents fournis par l’API, combinée aux différentes tailles d’écran, s’est révélée complexe. Bien que **imageSizeCache** ait permis d’atténuer le problème, son utilisation a introduit des ralentissements lors du chargement initial des offres.

La limite de 60 éléments par appel API n’a pas posé de problème majeur grâce à la pagination intégrée. En revanche, le format de réponse incohérent de la recherche par IDs a nécessité l’implémentation d’un parseur personnalisé.

## Conclusion

Tout au long du projet, l’utilisation de l’architecture MVVM a grandement facilité la séparation des responsabilités. La structure claire entre le service API, le repository, le ViewModel et la base de données Room a rendu le développement fluide et efficace. La majorité du temps a été consacrée au design UI/UX et à la gestion des tailles d’images incohérentes fournies par l’API. L’intégration de Room avec les classes de données a considérablement réduit le temps de mise en place.

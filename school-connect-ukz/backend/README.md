# 🏫 Système de Gestion Scolaire et de Scolarité - École La Grâce

Projet universitaire de fin de cycle réalisé avec le framework **Laravel 11** pour le cycle primaire (du CP1 au CM2).

## 👥 Membres du Binôme
* **Nom Prénom 1** (Ouedraogo Zalissa)
* **Nom Prénom 2** (Nikiema Rassiratou)
* **Enseignant Référent :** M. Marcus KABORET (`marcus.kaboret@ukz.bf`)

## 🚀 Fonctionnalités Majeures du Projet
* **Authentification avec Rôles Strictes** : Comptes Enseignant et Gestionnaire distincts.
* **Panneau d'Aiguillage Sécurisé (`/portal`)** : Interface commune après connexion distribuant les accès aux modules.
* **Gestion d'Éligibilité (Erreur 403 Personnalisée)** : Blocage immédiat si l'enseignant tente de voir les paiements ou si le gestionnaire tente de modifier les notes.
* **Modules Complets** : Gestion des Classes, Inscriptions des Élèves, Saisie des Notes par trimestre, et Suivi des Paiements.

## 🔑 Identifiants de Connexion pour la Soutenance
* **Compte Enseignant** : `prof@ukz.bf` | Mot de passe : `password`
* **Compte Gestionnaire** : `gestion@ukz.bf` | Mot de passe : `password`
* **Comptes Parents (API / application mobile)** : `parent1@ukz.bf` et `parent2@ukz.bf` | Mot de passe : `password`

## 📱 Extension "Espace Parent" (API REST + application mobile)

Ce backend a été étendu avec une **API REST** (authentification par token Laravel Sanctum) dédiée à une application mobile Android permettant à un parent de suivre la scolarité de son ou ses enfants : tableau de bord (moyenne, rang), notes par trimestre, historique des paiements avec téléchargement du reçu en PDF, absences, et annonces de l'école.

Toutes les routes de cette API se trouvent dans `routes/api.php` et sont préfixées automatiquement par `/api`. Voir le **README.md à la racine du dépôt** pour :
- les instructions d'installation complètes (composer, migrations, seeders) ;
- le détail des endpoints de l'API ;
- les instructions pour lancer l'application mobile (dossier `mobile/`).


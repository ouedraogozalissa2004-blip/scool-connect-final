# 📱 SchoolConnect — Espace Parent (École La Grâce)

Application mobile Android permettant à un parent de suivre la scolarité de son ou ses enfants (moyennes, rang, notes par trimestre, paiements et reçus, absences, annonces de l'école), associée à une **API REST** ajoutée au backend Laravel du projet web **« Système de Gestion Scolaire et de Scolarité — École La Grâce »**.

Ce dépôt contient deux projets :

| Dossier | Contenu |
|---|---|
| [`backend/`](./backend) | Application Laravel 12 : back-office web (gestionnaire / enseignant, déjà existant) **+** API REST ajoutée pour l'espace parent |
| [`mobile/`](./mobile) | Application Android native (Kotlin) consommant cette API REST |

## 👥 Équipe

* Ouedraogo Zalissa
* Nikiema Rassiratou
* **Enseignant référent :** M. Marcus KABORET (`marcus.kaboret@ukz.bf`)

---

## 1. Vue d'ensemble fonctionnelle

| Module | Web (gestionnaire / enseignant) | API REST | Application mobile (parent) |
|---|---|---|---|
| Authentification | Sessions Laravel (déjà existant) | Token Laravel **Sanctum** | Connexion par e-mail / mot de passe |
| Tableau de bord élève | Moyenne, rang (déjà existant) | `GET /api/students/{id}` | Écran « Accueil » |
| Notes | Saisie par trimestre (déjà existant) | `GET /api/students/{id}/grades` | Écran « Notes » (onglets par trimestre) |
| Paiements | Saisie, impression (déjà existant) | `GET /api/students/{id}/payments` + reçu PDF | Écran « Paiements » + téléchargement du reçu |
| Absences | *(nouveau)* | `GET /api/students/{id}/absences` | Écran « Absences » |
| Annonces / notifications | *(nouveau)* | `GET /api/students/{id}/announcements` | Écran « Annonces » |
| Mot de passe | — | `PUT /api/password` | Écran « Mon profil » |

### Ce qui a été ajouté au projet web existant pour réaliser cette extension

- Un rôle **`parent`** (en plus de `gestionnaire` et `enseignant`).
- Une relation entre un compte parent et ses enfants (`students.parent_id`).
- Deux nouvelles tables : `absences` et `announcements`.
- Une colonne `reference` (numéro de reçu) sur `payments`.
- Toute la couche API (contrôleurs `app/Http/Controllers/Api/*`, resources JSON, routes `routes/api.php`), protégée par token **Sanctum**.
- La génération du reçu de paiement en **PDF téléchargeable** (`barryvdh/laravel-dompdf`).

---

## 2. Installation du backend (API + back-office)

```bash
cd backend
composer install
cp .env.example .env
php artisan key:generate
```

### Base de données

**Option SQLite (le plus simple pour tester en local) :**
```bash
touch database/database.sqlite
```
`.env` doit contenir `DB_CONNECTION=sqlite` (c'est déjà la valeur par défaut de `.env.example`).

**Option MySQL :** renseignez `DB_CONNECTION=mysql` et les variables `DB_HOST`, `DB_DATABASE`, `DB_USERNAME`, `DB_PASSWORD` dans `.env`, puis créez la base correspondante.

### Migrations et données de démonstration

```bash
php artisan migrate
php artisan db:seed
php artisan storage:link
```

Le seeder crée automatiquement :
- les comptes **gestionnaire** (`gestion@ukz.bf`) et **enseignant** (`prof@ukz.bf`) du projet web ;
- les classes, matières et élèves de démonstration, avec leurs notes et paiements ;
- **deux comptes parents** de démonstration pour l'application mobile, déjà rattachés à des élèves, avec notes sur les 3 trimestres, des absences et des annonces :

| Compte parent | Mot de passe | Enfant(s) rattaché(s) |
|---|---|---|
| `parent1@ukz.bf` | `password` | 2 enfants |
| `parent2@ukz.bf` | `password` | 1 enfant |

### Lancer le serveur

```bash
php artisan serve
```
L'API est alors disponible sur `http://127.0.0.1:8000/api/...` (et le back-office web sur `http://127.0.0.1:8000`).

> ⚠️ Pensez à relancer `php artisan serve` avec l'option `--host=0.0.0.0` si vous testez depuis un smartphone physique sur le même réseau Wi-Fi : `php artisan serve --host=0.0.0.0 --port=8000`.

---

## 3. Installation de l'application mobile

1. Ouvrez le dossier `mobile/` avec **Android Studio** (Open an existing project). Android Studio proposera de générer le wrapper Gradle manquant : acceptez (ou exécutez `gradle wrapper` si vous avez Gradle installé en local).
2. Vérifiez/ajustez l'adresse du serveur dans `mobile/app/src/main/java/com/ukz/schoolconnect/data/remote/Constants.kt` :
   - `http://10.0.2.2:8000/api/` → fonctionne directement avec l'**émulateur Android** lorsque le backend tourne en local (`php artisan serve`).
   - `http://VOTRE_IP_LOCALE:8000/api/` → à utiliser pour un **téléphone physique** connecté au même réseau Wi-Fi que votre PC.
3. Lancez l'application (▶) sur un émulateur ou un appareil physique.
4. Connectez-vous avec un compte parent de démonstration (voir tableau ci-dessus).

### Architecture de l'application mobile

```
data/
 ├── model/        → classes de données (miroir du JSON de l'API)
 ├── remote/        → Retrofit, intercepteur d'authentification (token Bearer)
 ├── local/         → SessionManager (SharedPreferences : token, profil, enfants)
 └── repository/    → SchoolRepository : point d'entrée unique vers l'API, gestion des erreurs
ui/
 ├── login/         → connexion
 ├── studentpicker/ → sélection de l'enfant (si plusieurs enfants)
 ├── main/          → écran principal (navigation par onglets)
 │    ├── dashboard/      → tableau de bord
 │    ├── grades/         → notes par trimestre
 │    ├── payments/       → paiements + téléchargement de reçu PDF
 │    ├── absences/       → absences
 │    └── announcements/  → annonces de l'école
 └── settings/      → profil, changement de mot de passe, déconnexion
```

Le modèle suivi est **MVVM** : chaque écran (`Activity`/`Fragment`) possède un `ViewModel` qui appelle le `SchoolRepository`, lequel appelle l'API via Retrofit et renvoie un résultat (`ApiResult.Success` / `ApiResult.Error`) facile à afficher.

---

## 4. Référence de l'API REST

Toutes les routes (sauf `/login`) nécessitent l'en-tête `Authorization: Bearer {token}` obtenu à la connexion.

| Méthode | Route | Description |
|---|---|---|
| POST | `/api/login` | Connexion (e-mail + mot de passe) → token + profil + liste des enfants |
| POST | `/api/logout` | Déconnexion (révoque le token) |
| GET | `/api/me` | Profil du parent connecté + ses enfants |
| PUT | `/api/password` | Changement de mot de passe |
| GET | `/api/students` | Liste des enfants du parent connecté |
| GET | `/api/students/{id}` | Tableau de bord d'un élève (moyenne, rang, dernières notes) |
| GET | `/api/students/{id}/subjects` | Matières de la classe de l'élève |
| GET | `/api/students/{id}/grades` | Notes par trimestre (+ moyenne de chaque trimestre) |
| GET | `/api/students/{id}/payments` | Historique des paiements + montants totaux |
| GET | `/api/payments/{id}/receipt` | Téléchargement du reçu de paiement (PDF) |
| GET | `/api/students/{id}/absences` | Liste des absences |
| GET | `/api/students/{id}/announcements` | Annonces générales + annonces de la classe de l'élève |

Un parent ne peut consulter que les informations de **ses propres enfants** : toute tentative d'accéder à l'identifiant d'un autre élève renvoie une erreur `403`.

### Tester l'API sans l'application mobile

```bash
curl -X POST http://127.0.0.1:8000/api/login \
  -H "Accept: application/json" -H "Content-Type: application/json" \
  -d '{"email":"parent1@ukz.bf","password":"password"}'
```
La réponse contient un `token` à réutiliser dans l'en-tête `Authorization: Bearer ...` des requêtes suivantes (ou importez la collection dans Postman/Insomnia).

---

## 5. Limites connues et pistes d'amélioration

- L'envoi de la photo de l'élève n'est pas encore géré côté back-office web (le champ existe en base, l'API est prête à le renvoyer, mais aucun formulaire d'upload n'a été branché) — l'application mobile affiche alors une icône par défaut.
- Le rattachement *parent ↔ élève* est créé via le seeder de démonstration (`MobileDemoSeeder`) : il n'existe pas encore d'écran, côté back-office, permettant au gestionnaire de créer un compte parent et de le relier à un élève. Une piste naturelle serait d'ajouter ce formulaire dans `resources/views/students/edit.blade.php`.
- Les notifications sont actuellement consultées en allant ouvrir l'onglet « Annonces » (pas de notification push). Une évolution possible serait d'intégrer Firebase Cloud Messaging pour des alertes en temps réel.

---

## 6. Pile technique

- **Backend :** Laravel 12, PHP 8.2+, Laravel Sanctum (tokens API), barryvdh/laravel-dompdf (reçus PDF), SQLite/MySQL.
- **Mobile :** Kotlin, Android Views (XML) + ViewBinding, Retrofit2 + OkHttp (+ Gson), Coroutines, ViewModel/LiveData (MVVM), Glide (images), Material Components.

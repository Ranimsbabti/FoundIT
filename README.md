# FoundIT

Plateforme universitaire de gestion des objets perdus et trouvés (projet JEE).

- `foundit/` : backend Spring Boot 4 (JDK 17, Spring Data JPA, MySQL, Spring Security)
- `frontend/` : frontend React (Vite)

## Lancer le backend

Prérequis : JDK 17 et MySQL démarré (la base `foundit` est créée automatiquement).

```
cd foundit
mvnw spring-boot:run
```

Le backend tourne sur http://localhost:8081.

Variables d'environnement facultatives :
- `DB_USERNAME` / `DB_PASSWORD` : identifiants MySQL (par défaut `root` et mot de passe vide)
- `FOUNDIT_ADMIN_PASSWORD` : si elle est définie, un compte admin `admin@foundit.tn` est créé au démarrage

## Lancer le frontend

Prérequis : Node.js 20 ou plus.

```
cd frontend
npm install
npm run dev
```

Ouvrir http://localhost:5173.

Le serveur Vite renvoie les appels `/api`, `/login`, `/logout`, `/admin/` et `/uploads` vers le backend (voir `vite.config.js`), il faut donc que le backend soit lancé.

## Pages du frontend

| Page | Accès |
|---|---|
| `/` liste des annonces + recherche multicritère | public |
| `/annonces/:id` détail, contacts, signalement, correspondances | public (actions : connecté) |
| `/connexion`, `/inscription` | public |
| `/publier`, `/annonces/:id/modifier`, `/mes-annonces`, `/profil` | connecté |
| `/administration` statistiques, signalements, annonces, utilisateurs | admin |

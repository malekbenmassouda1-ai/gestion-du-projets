# Gestion de projets – Backend Spring Boot

## Prérequis
- JDK 17 ou 21
- Maven 3.8+
- XAMPP avec MySQL démarré

## 1. Créer la base
Dans phpMyAdmin (`http://localhost/phpmyadmin`), créez une base nommée `gestionprojets` avec l'interclassement `utf8mb4_unicode_ci`. Hibernate crée/met à jour les tables au démarrage (`ddl-auto=update`).

## 2. Configurer la connexion
Le fichier `src/main/resources/application.properties` utilise par défaut :
- URL : `jdbc:mysql://localhost:3306/gestionprojets`
- utilisateur : `root`
- mot de passe : vide

Si votre MySQL utilise un autre port ou mot de passe, définissez `DB_URL`, `DB_USERNAME` et `DB_PASSWORD` dans l'environnement, ou modifiez les valeurs par défaut du fichier.

## 3. Démarrer
Depuis le dossier contenant `pom.xml` :

```bash
mvn spring-boot:run
```

API : `http://localhost:8080`

## 4. Compte administrateur initial
Au premier démarrage, `DataInitializer` crée si nécessaire :
- email : `admin@test.com`
- mot de passe : `admin123`

Changez ce mot de passe avant tout usage réel. Le mot de passe est enregistré sous forme BCrypt.

## 5. Connexion depuis Angular
Le CORS autorise `http://localhost:4200`. Pour les routes protégées, envoyer le JWT reçu au login dans l'en-tête :

```http
Authorization: Bearer VOTRE_TOKEN
```

Login : `POST /api/auth/login`

```json
{"email":"admin@test.com","motDePasse":"admin123"}
```

## Architecture
- `controller/` : reçoit les requêtes HTTP et renvoie les réponses JSON.
- `dto/request` et `dto/response` : formes des données entrantes/sortantes.
- `service/impl` : règles métier et validations.
- `repository/` : requêtes et accès aux tables via Spring Data JPA.
- `entity/` : modèle relationnel persisté dans MySQL.
- `security/` : lecture et validation du JWT et identification de l'utilisateur.
- `config/` : configuration Spring Security, CORS et création du compte admin.

## Remarque importante
Le ZIP fourni contenait les fichiers Java seulement : il ne contenait ni `pom.xml`, ni configuration `application.properties`, ni tests, ni code Angular. J'ai ajouté le minimum Maven et la configuration MySQL/CORS pour rendre le backend exécutable comme projet Spring Boot standard. Je n'ai pas pu exécuter la compilation dans cet environnement car Maven n'y est pas installé. Les autorisations métier doivent encore être vérifiées avec les règles exactes de votre application avant une mise en production.
"# gestion-du-projets" 

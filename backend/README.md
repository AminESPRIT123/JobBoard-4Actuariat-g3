# Atelier 3 — Communication synchrone avec Eureka et OpenFeign

Le microservice de candidature vérifie le candidat et le job auprès de leurs services, puis enregistre la candidature dans sa propre base. Les clients Feign découvrent `CANDIDAT` et `JOB` par leur nom dans Eureka.

## Démarrage

Prérequis **Java 17 ou supérieur**, **Maven 3.9** et **MySQL**. Les commandes sont à lancer depuis le dossier `backend`, chacune dans un terminal distinct. Dans IntelliJ, on peut aussi lancer les classes principales des modules dans le même ordre.

1. Démarrer MySQL sur le port 3306. Sur une base d'atelier neuve, ouvrir `microservices/job/database/job_db.sql` dans MySQL Workbench ou phpMyAdmin et exécuter le script. Il contient des `DROP TABLE` pour les tables de job et de catégorie. Pour une base déjà utilisée, conserver les tables et leurs données.
2. Adapter les identifiants MySQL au besoin par les variables `JOB_DB_USER`, `JOB_DB_PASSWORD`, `CANDIDATURE_DB_USER` et `CANDIDATURE_DB_PASSWORD` dans le terminal ou dans les configurations IntelliJ. Les services utilisent `root` et un mot de passe vide par défaut. Candidature utilise `candidature_db`.
3. Lancer les modules dans cet ordre.

| Module | Commande | Port |
|---|---|---|
| Eureka | `mvn -f discovery/pom.xml spring-boot:run` | 8761 |
| Candidat | `mvn -f microservices/candidat/pom.xml spring-boot:run` | 8081 |
| Job | `mvn -f microservices/job/pom.xml spring-boot:run` | 8082 |
| Candidature | `mvn -f microservices/canditature/pom.xml spring-boot:run` | 8085 |

Ouvrir [Eureka](http://localhost:8761/) et attendre que `CANDIDAT`, `JOB` et `CANDITATURE` soient `UP`. Les services fournisseurs ont des interfaces Swagger sur [8081](http://localhost:8081/swagger-ui.html) et [8082](http://localhost:8082/swagger-ui.html).

Le module `canditature` dispose aussi d'un profil H2 pour les tests. Le lancement avec `-Dspring-boot.run.profiles=h2` utilise une base de candidature en mémoire, recréée au démarrage. Sur une base MySQL de candidature déjà utilisée, traiter les éventuels doublons historiques avant le premier démarrage pour permettre l'ajout de la contrainte d'unicité.

## API de candidature

URL de base `http://localhost:8085/mic3/candidature/applications`.

| Méthode | Chemin relatif | Résultat |
|---|---|---|
| GET | `/` (utiliser l'URL de base sans barre finale) | Liste avec filtres optionnels `candidateId` et `jobId` |
| GET | `/{id}` | Détail enrichi par deux appels Feign |
| POST | URL de base | Création, `201 Created` |
| PUT | `/{id}` | Modification de la motivation et/ou de la date |
| DELETE | `/{id}` | Suppression, `204 No Content` |

La motivation est obligatoire. La date de création vaut la date du jour si elle est omise. Les dates futures donnent `400`. L'API renvoie `404` si les ressources demandées sont absentes, `409` pour un job fermé ou un doublon, `503` pour un service indisponible et `502` pour une réponse distante illisible.

Les routes de démonstration `GET /mic3/candidature/candidat/{id}` et `GET /mic3/candidature/job/{id}` permettent de vérifier Feign séparément. Les journaux de candidature affichent les appels `GET http://CANDIDAT/…` et `GET http://JOB/…`.

## Scénarios pour le rendu

Dans Swagger sur 8081, créer un candidat avec `POST /mic1/candidates` si la liste est vide. Exemple de corps.

```json
{"firstname":"Badia","lastname":"Abouhdid","email":"badia@example.com","address":{"street":"Avenue Habib Bourguiba","houseNumber":"12B","zipCode":"1001"}}
```

Dans Postman, choisir `POST`, ouvrir l'URL de base et choisir **Body → raw → JSON**. Utiliser un candidat et un job ouvert dont les identifiants ont été vérifiés.

```json
{
  "candidateId": 1,
  "jobId": 1,
  "motivation": "Je souhaite participer au développement de vos applications Java."
}
```

| Test | Action | Attendu |
|---|---|---|
| Création | Envoyer le JSON pour un couple disponible | 201 |
| Doublon | Renvoyer le JSON inchangé | 409 |
| Job fermé | Fermer un job via `PATCH /api/jobs/{id}/availability?available=false`, puis postuler avec un couple inédit | 409 |
| Candidat inconnu | Envoyer un `candidateId` inexistant | 404 |
| Date future | Ajouter une `applicationDate` postérieure à aujourd'hui | 400 |
| Candidat arrêté | Arrêter proprement Candidat, attendre la mise à jour du registre et renvoyer le POST | 503 |

Les trois captures du rendu sont dans `captures/`. Le dashboard montre les trois services en `UP`. Les deux autres captures présentent les requêtes et les réponses HTTP réellement obtenues lors de la démonstration sur MariaDB avec le connecteur MySQL.

- [Dashboard Eureka](captures/01-eureka.png)
- [Création de la candidature, HTTP 201](captures/02-post-201.png)
- [Candidature en double, HTTP 409](captures/03-post-409.png)

Les tests Maven des quatre modules de l'atelier passent. Le test de candidature simule également une erreur de décodage Feign et vérifie le statut `502`.

Publier le code, les captures et ce README sur GitHub.

Si le projet est déjà suivi par Git, recopier les fichiers de rendu dans le dossier `backend` de ce dépôt avant de créer le commit. Depuis ce dossier, vérifier la destination avec `git remote -v`, puis publier sur le dépôt du projet.

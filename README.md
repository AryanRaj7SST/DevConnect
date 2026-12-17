# DevConnect Lab 01

Group A. Based on [DevConnect-2](https://github.com/ayushsharmasst/DevConnect-2/tree/99d291afbd07871f6486acc0ba97deb3822b3d0e).

## Local setup

Use JDK 17 or later and PostgreSQL on localhost port 5432. The Maven wrapper is included.

In psql as a PostgreSQL administrator, create the role and database once. Enter the password at the prompt.

```sql
CREATE ROLE devconnect_a LOGIN;
\password devconnect_a
CREATE DATABASE devconnecta OWNER devconnect_a;
```

In PowerShell, run these commands in the project directory. DB_PASSWORD is required. DB_URL and DB_USERNAME below show their defaults.

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5432/devconnecta'
$env:DB_USERNAME = 'devconnect_a'
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Database password' -AsSecureString)).Password
.\mvnw.cmd spring-boot:run
```

Hibernate creates or updates the tables at startup. Check `GET http://localhost:8080/health`. Run `.\mvnw.cmd test` with the same environment and database.

Skills are existing records. To prepare a fresh database for the collection, connect with `psql -h localhost -U devconnect_a -d devconnecta` after startup and run this once.

```sql
INSERT INTO skills (name, category) VALUES ('Java', 'Language') RETURNING skill_id;
```

Import [the Postman collection](DevConnect.postman_collection.json). Set `skillId` to the returned number and run the requests in order. The collection saves new developer and project IDs. Each run adds records.

## Routes

The base URL is `http://localhost:8080/api/v1`. Use JSON for POST, PUT and PATCH. GET requests have no body.

| Method | Developers | Projects |
| --- | --- | --- |
| POST, GET | `/developers` | `/projects` |
| GET, PUT, PATCH | `/developers/{id}` | `/projects/{id}` |
| GET | `/developers/search?skill=Java` | `/projects/search?skill=Java` |
| GET | | `/projects/developers/{id}` |

Search matches the full skill name ignoring case. Projects by developer include owned projects and memberships, each project once.

POST returns 201. Reads and updates return 200. Empty lists return `[]`. Missing required fields on POST or PUT return 400. Unknown records or related IDs return 404. Duplicate developer email or phone and repeated project member IDs return 409.

## JSON fields

| Resource | Required for POST and PUT | Optional | Response |
| --- | --- | --- | --- |
| Developer | `name`, `email`, `phoneNumber`, `bio` | `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `skillIds` | All input fields except `phoneNumber`, plus `id`, `createdAt`, `updatedAt`, `activeProjectCount` |
| Project | `projectTitle`, `description`, `ownerId` | `githubUrl`, `skillIds`, `memberIds` | All input fields plus `projectId` and `createdAt` |

Single results and list items have the same fields. The server assigns IDs and timestamps. Phone numbers are strings. Experience is numeric. `activeProjectCount` counts owned projects.

Use numeric IDs for related records. `skillIds` and `memberIds` are arrays. The owner is a developer. New members are contributors. Retained members keep their roles and join dates.

PUT replaces all editable fields. Missing optional values become null and missing arrays become empty. PATCH ignores omitted fields and explicit nulls. A supplied array replaces the whole list. Send `[]` to clear it. Use PUT to clear an optional scalar.

## Verification

Tested over HTTP against a temporary PostgreSQL 17 instance on loopback using database `devconnecta`. Both modules passed create, get, list, PUT, PATCH, case-insensitive search, empty search, unknown ID and DTO field checks. Checked duplicate developers, repeated members, invalid related IDs, owner and member lookup, and rollback after failed updates.

Restarted the application with the same database directory. Both developer responses and the project response matched their saved JSON. Replayed all 22 collection requests with an HTTP client and checked their status codes.

The Maven context test passed. All required API operations are implemented.

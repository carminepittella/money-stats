# MoneyStats – Backend

API REST per la gestione e l'analisi dei movimenti economici personali.
Il frontend Angular è nel repository `money-stats-fe`; le modifiche alle API sono descritte in [docs/API_CHANGES.md](docs/API_CHANGES.md).

## Stack

| Ambito | Tecnologia |
|---|---|
| Runtime | Java 21+, Quarkus 4.0 |
| API | Quarkus REST + Jackson 3, Hibernate Validator |
| Persistenza | Hibernate ORM 8 con Panache, PostgreSQL, migrazioni Flyway |
| Sicurezza | JWT (SmallRye JWT), password con BCrypt; ogni utente vede solo i propri dati |
| Import | Apache POI (file `.xlsx`) |
| Utility | MapStruct, Lombok |
| Deploy | Docker su Render, PostgreSQL su Neon |

## Struttura

```
src/main/java/carmine/pittella/home
├── controller   endpoint REST
├── service      interfacce dei servizi
├── bean         implementazioni dei servizi
├── repository   accesso ai dati (Panache)
├── mapper       conversione Entity -> DTO (MapStruct)
├── model        entity, DTO, enum, righe Excel
├── security     utente corrente letto dal token
└── exception    eccezioni applicative e formato unico degli errori
src/main/resources/db/migration   migrazioni Flyway (schema del database)
docs/                             report API e guide di deploy
```

## Requisiti

- JDK 21 o superiore
- **Docker** per il PostgreSQL locale (`docker-compose.yml`)

## Comandi

```shell
docker compose up -d          # avvia PostgreSQL su localhost:5432 (db/utente/password: moneystats)
./mvnw quarkus:dev            # sviluppo con live reload (Dev UI: http://localhost:8080/q/dev/)
./mvnw clean package
java -jar target/quarkus-app/quarkus-run.jar   # avvio del pacchetto (profilo prod)
```

In sviluppo le chiavi JWT vengono generate automaticamente e lo schema viene applicato da Flyway all'avvio.

Per lavorare in locale sul database online, metti le variabili in un file `.env` nella root (ignorato da git)
e avvia con `./mvnw quarkus:dev -Dquarkus.profile=cloud`.

## Configurazione (profili `prod` e `cloud`)

| Variabile | Descrizione |
|---|---|
| `DB_URL` | URL JDBC, es. `jdbc:postgresql://<host>.neon.tech/neondb?sslmode=require` |
| `DB_USER` / `DB_PASSWORD` | credenziali del database |
| `JWT_PRIVATE_KEY` / `JWT_PUBLIC_KEY` | chiavi RSA (PEM) per firmare e verificare i token (solo `prod`; con `cloud` in dev le genera Quarkus) |
| `CORS_ORIGINS` | origini ammesse, separate da virgola (default `http://localhost:4200`) |
| `REGISTRAZIONE_ABILITATA` | `false` per impedire nuove registrazioni (default `true`) |
| `PORT` | porta HTTP (default `8080`; Render la imposta da sé) |

Generare una coppia di chiavi JWT:
```shell
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out privateKey.pem
openssl pkey -in privateKey.pem -pubout -out publicKey.pem
```

Per rendere amministratore un utente (accesso a `GET /utenti`):
```sql
UPDATE utente SET ruolo = 'ADMIN' WHERE username = '<username>';
```

## API

| Metodo e percorso | Accesso | Descrizione |
|---|---|---|
| `POST /auth/register`, `POST /auth/login` | pubblico | registrazione e login, restituiscono il token |
| `GET /utenti/me` | autenticato | utente loggato |
| `GET /utenti` | ADMIN | tutti gli utenti |
| `GET /conti`, `/categorie`, `/hashtag` | autenticato | anagrafiche dell'utente |
| `GET /movimenti` | autenticato | movimenti con filtri `dataInizio`, `dataFine`, `idConto`, `idCategoria`, `idHashtag` |
| `POST /movimenti/import` | autenticato | import da Excel (multipart, campo `file`) |
| `GET /statistiche/riepilogo` | autenticato | entrate, uscite, saldo (stessi filtri) |
| `GET /statistiche/andamento` | autenticato | somme per giorno/settimana/mese/anno (stessi filtri) |
| `GET /q/health` | pubblico | health check (`/live`, `/ready`) |

## Deploy

Il `Dockerfile` nella root compila e impacchetta l'applicazione (build multi-stage).
Le guide in `docs/` descrivono ancora il deploy con Oracle e verranno aggiornate per Render + Neon.

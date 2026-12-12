# Modifiche alle API del backend MoneyStats – istruzioni per il frontend

Documento di riferimento per adeguare il frontend Angular (`money-stats-fe`) al backend refactorizzato.
Ogni sezione dice **cosa cambia nel backend** e **cosa va modificato nel frontend**.

---

## 1. Riepilogo rapido

| Prima | Dopo | Cosa cambia per il FE |
|---|---|---|
| `POST /auth/login` | `POST /auth/login` | invariato |
| `POST /auth/register` | `POST /auth/register` | nuove regole di validazione (§4.2) |
| `GET /conti/find-all` | **`GET /conti`** | solo l'URL |
| `GET /categorie/find-all` | **`GET /categorie`** | solo l'URL |
| `GET /hashtag/find-all` | **`GET /hashtag`** | solo l'URL |
| `GET /movimenti/find-all` | **`GET /movimenti`** | URL + modello (§3.1) |
| `GET /movimenti/filtered` | **`GET /movimenti`** (stessi query param) | URL + modello (§3.1) |
| `POST /movimenti/upload` | **`POST /movimenti/import`** | URL + risposta (§4.4) |
| `GET /movimenti/dashboard-stats` | **`GET /statistiche/riepilogo`** | URL; tipi numerici (§3.2) |
| `GET /statistics` | **`GET /statistiche/andamento`** | URL + risposta (§4.6); oggi non usato dal FE |
| `GET /utenti/find-all` | **`GET /utenti`** | solo ruolo ADMIN; oggi non usato dal FE |
| — | **`GET /utenti/me`** (nuovo) | dati dell'utente loggato (§4.7) |

Cambi trasversali:
- **Ogni utente vede solo i propri dati**: movimenti, conti, categorie e hashtag ora appartengono all'utente che li ha importati.
- **Tutti gli endpoint tranne `/auth/*` richiedono il token**: prima `/conti` e `/hashtag` erano pubblici.
- **Formato degli errori unico** per tutte le risposte 4xx/5xx (§5).
- **Gli importi restano numeri JSON** con 2 decimali, ma ora sono calcolati senza errori di arrotondamento.
- **La data dei movimenti è una data senza orario**: `"2025-01-20"` invece di `"2025-01-20T00:00:00"`.

Tutti i percorsi sono relativi a `environment.backendUrl`. L'header resta `Authorization: Bearer <token>`.

---

## 2. Modifiche puntuali ai servizi Angular

### `services/conto.service.ts`, `categoria.service.ts`, `hashtag.service.ts`
```ts
// prima
this.http.get<ContoDto[]>(`${this.backendUrl}/find-all`);
// dopo
this.http.get<ContoDto[]>(this.backendUrl);
```
Stessa modifica per categorie (`/categorie`) e hashtag (`/hashtag`).

### `services/movimento.service.ts`
```ts
readonly uploadUrl = `${environment.backendUrl}/movimenti/import`;          // era /movimenti/upload

getDashboardStats(filtri?: MovimentiFilterRequest) {
  return this.http.get<DashboardStatsResponseDto>(
    `${environment.backendUrl}/statistiche/riepilogo`, { params: this.buildFilter(filtri) });  // era /movimenti/dashboard-stats
}

getMovimentiList(filtri?: MovimentiFilterRequest) {
  return this.http.get<MovimentoDto[]>(
    `${environment.backendUrl}/movimenti`, { params: this.buildFilter(filtri) });             // era /movimenti/filtered
}
```
`buildFilter` resta com'è: i nomi dei query param non cambiano.

### `services/auth.service.ts`
Nessuna modifica obbligatoria. Il token contiene ora anche il claim `sub` (id utente), ma il FE non deve leggerlo.
**Dopo il deploy i token emessi dal vecchio backend non sono più validi**: l'utente dovrà rifare il login.
Il backend risponde 401 e l'interceptor esistente gestisce già il caso.

---

## 3. Modelli TypeScript

### 3.1 `model/dto/movimento.dto.model.ts`
```ts
export interface MovimentoDto {
  id: number;
  data: string;            // ora "yyyy-MM-dd", senza orario (prima "yyyy-MM-ddTHH:mm:ss")
  tipologia: TipologiaEnum;
  titolo: string;
  importo: number;         // 2 decimali; negativo = uscita
  commento?: string;       // assente/null se vuoto
  conto: ContoDto;
  categoria?: CategoriaDto; // ⚠ può essere null: prima il tipo lo dava per sempre presente
  hashtag?: HashtagDto;
  // ricevente: RIMOSSO (era sempre null, funzionalità mai implementata)
}
```
Da fare nel FE:
- togliere `ricevente` e l'import di `UtenteDto` se non serve più;
- rendere `categoria` opzionale e verificare i template che leggono `movimento.categoria.categoria`: usare `movimento.categoria?.categoria`;
- verificare formattazione e ordinamento della colonna data. Una stringa `yyyy-MM-dd` si ordina correttamente come testo e funziona con il pipe `date`.

### 3.2 `model/response/dashboardStats-response.model.ts`
Struttura e significato invariati (`entrate`, `uscite`, `saldo`):
- `entrate` e `uscite` rispettano i filtri; `uscite` è **negativo** (somma degli importi negativi), come prima;
- `saldo` è sempre il saldo attuale: somma di tutti i movimenti dell'utente, ignorando i filtri, come prima.

### 3.3 `model/error-body.model.ts`
```ts
export interface ErrorBody {
  exceptionId: string;
  message: string;
  customCause?: string;
  violazioni?: { campo: string; messaggio: string }[];   // nuovo: solo per errori di validazione
}
```

### 3.4 Nuovi modelli
```ts
// model/response/import-result.model.ts
export interface ImportResultDto {
  file: string;        // nome del file caricato
  righeLette: number;  // righe con dati trovate nel file
  importati: number;   // movimenti salvati
  duplicati: number;   // già presenti (nel DB o ripetuti nel file), ignorati
  scartati: number;    // righe incomplete (manca conto, data, importo o titolo), ignorate
}

// model/response/statistics-response.model.ts (solo se si usa /statistiche/andamento)
export type IntervalloStats = 'GIORNO' | 'SETTIMANA' | 'MESE' | 'ANNO';
export interface StatisticsResponseDto {
  statsInterval:    Record<IntervalloStats, Record<string, number>>; // saldo; chiave = primo giorno dell'intervallo "yyyy-MM-dd"
  statsIntervalIn:  Record<IntervalloStats, Record<string, number>>; // solo entrate
  statsIntervalOut: Record<IntervalloStats, Record<string, number>>; // solo uscite (negative)
}
```

---

## 4. Dettaglio degli endpoint

### 4.1 `POST /auth/login` – pubblico
Richiesta e risposta invariate:
```json
// richiesta
{ "username": "mario", "password": "segreta123" }
// risposta 200
{ "nome": "Mario", "cognome": "Rossi", "username": "mario", "ruolo": "GENERIC", "token": "eyJ..." }
```
- Username e password vuoti o fatti di soli spazi → 400 di validazione (§5).
- Credenziali errate → 401 con `exceptionId: "LOGIN_ERROR"`.
- Il token dura 6 ore, come prima.

### 4.2 `POST /auth/register` – pubblico
Richiesta e risposta invariate (la risposta è uguale a quella del login: l'utente risulta già loggato).
**Nuove regole**, che conviene replicare nei validator del form di registrazione:

| Campo | Regola |
|---|---|
| `nome`, `cognome`, `username` | obbligatori, max 50 caratteri |
| `password` | obbligatoria, **da 8 a 72 caratteri** (prima nessun limite) |
| `confermaPassword` | obbligatoria e **uguale a `password`** (prima non veniva controllata) |

Errori:
- campi non validi → 400 `VALIDAZIONE_BAD_REQUEST` con `violazioni`;
- password diverse → 400 `REGISTRAZIONE_BAD_REQUEST`;
- username già usato → 409 `UTENTE_DUPLICATO`;
- registrazione disattivata da configurazione → 403 `REGISTRAZIONE_DISABILITATA`. Il FE può mostrare il messaggio del server.

### 4.3 `GET /movimenti` – autenticato
Unisce i vecchi `/movimenti/find-all` e `/movimenti/filtered`. Restituisce i movimenti **dell'utente loggato**, dal più recente (data decrescente, poi titolo).

Query param, tutti opzionali e con gli stessi nomi di prima:

| Param | Formato | Note |
|---|---|---|
| `dataInizio` | `yyyy-MM-dd` | incluso |
| `dataFine` | `yyyy-MM-dd` | **incluso** (comportamento ora uguale a quello della dashboard) |
| `idConto`, `idCategoria`, `idHashtag` | numero | |

Errori:
- `dataInizio` successiva a `dataFine` → 400 `FILTRO_PERIODO_BAD_REQUEST`;
- una data in formato non valido → 404. È il comportamento standard di JAX-RS, quindi va mandato sempre `yyyy-MM-dd`.

Risposta: `MovimentoDto[]` (§3.1).

### 4.4 `POST /movimenti/import` – autenticato
Era `POST /movimenti/upload`. Il form multipart resta uguale: campo **`file`**, che è il `name="file"` già usato da `p-fileupload`.

**La risposta è cambiata**: prima `{ "message": "Dati del file: X importati correttamente" }`, ora `ImportResultDto`:
```json
{ "file": "movimenti_2025.xlsx", "righeLette": 120, "importati": 115, "duplicati": 3, "scartati": 2 }
```
Comportamento nuovo:
- **I duplicati non bloccano più l'import.** Si possono ricaricare più volte file che si sovrappongono: i movimenti già presenti vengono contati in `duplicati` e ignorati.
- **Le righe incomplete non bloccano più l'import.** Prima una riga senza data o senza titolo faceva fallire tutto con un 500; ora viene contata in `scartati`.
- File mancante, non `.xlsx` o corrotto → 400 `IMPORT_MOVIMENTI_BAD_REQUEST`.
- File senza nessun movimento valido → 400 `IMPORT_MOVIMENTI_BAD_REQUEST`.

Da fare nel FE (`upload.component`):
- usare la risposta nel toast, per esempio `"115 movimenti importati, 3 già presenti, 2 righe scartate"`. Con `p-fileupload` il corpo è in `event.originalEvent.body` dell'evento `onUpload`;
- **togliere `.xls` da `accept`**: il backend legge solo `.xlsx`, ed era così anche prima;
- facoltativo: `maxFileSize` è 1 MB nel FE, mentre il backend accetta fino a 10 MB.

### 4.5 `GET /statistiche/riepilogo` – autenticato
Era `GET /movimenti/dashboard-stats`. Accetta gli stessi query param di `GET /movimenti` (§4.3).
```json
{ "entrate": 1500.00, "uscite": -55.90, "saldo": 1444.10 }
```
Vedi §3.2: i filtri si applicano a `entrate` e `uscite`, non a `saldo` (saldo attuale).

### 4.6 `GET /statistiche/andamento` – autenticato
Era `GET /statistics` (oggi non usato dal FE). Accetta gli stessi query param di `GET /movimenti`.
Restituisce le somme per intervallo: la chiave interna è il primo giorno dell'intervallo, e la settimana parte dal lunedì.
```json
{
  "statsInterval":    { "GIORNO": { "2025-01-10": 1500.00, "2025-01-12": -45.90 }, "SETTIMANA": { "...": 0 }, "MESE": { "2025-01-01": 1444.10 }, "ANNO": { "2025-01-01": 1444.10 } },
  "statsIntervalIn":  { "GIORNO": {}, "SETTIMANA": {}, "MESE": { "2025-01-01": 1500.00 }, "ANNO": {} },
  "statsIntervalOut": { "GIORNO": {}, "SETTIMANA": {}, "MESE": { "2025-01-01": -55.90 }, "ANNO": {} }
}
```
Differenze rispetto a prima:
- valori con 2 decimali esatti;
- senza movimenti le mappe sono vuote (`{}`), mentre prima l'intera risposta aveva campi `null`;
- rimossi `statsCategoria`, `statsCategoriaIn` e `statsCategoriaOut`, che erano sempre `null`.

### 4.7 Utenti – autenticati
- `GET /utenti/me` (nuovo): `{ "id": 1, "nome": "Mario", "cognome": "Rossi", "username": "mario", "ruolo": "GENERIC" }`.
  Utile per verificare che il token sia ancora valido all'avvio dell'app.
- `GET /utenti` (era `/utenti/find-all`): lista di tutti gli utenti, **solo per il ruolo `ADMIN`**; per gli altri 403.

### 4.8 `GET /conti`, `GET /categorie`, `GET /hashtag` – autenticati
Stessi oggetti di prima (`{ id, descrizione }`, `{ id, categoria }`, `{ id, hashtag }`), in ordine alfabetico.
Contengono **solo le voci dell'utente loggato**, create automaticamente durante l'import Excel.
`/conti` e `/hashtag` prima erano pubblici; ora senza token rispondono 401.

---

## 5. Errori

Tutte le risposte di errore hanno ora lo stesso corpo JSON, compresi i casi che prima restituivano testo o HTML: validazione, 401, 403, 404 ed errori imprevisti.
```json
{ "exceptionId": "VALIDAZIONE_BAD_REQUEST", "message": "Dati della richiesta non validi",
  "violazioni": [ { "campo": "password", "messaggio": "PASSWORD: da 8 a 72 caratteri" } ] }
```

| Status | `exceptionId` | Quando |
|---|---|---|
| 400 | `VALIDAZIONE_BAD_REQUEST` | campi del body non validi; vedi `violazioni` |
| 400 | `*_BAD_REQUEST` (es. `REGISTRAZIONE_…`, `IMPORT_MOVIMENTI_…`, `FILTRO_PERIODO_…`) | errori applicativi |
| 400 | `HTTP_400` | JSON malformato |
| 401 | `NON_AUTENTICATO` | token assente, scaduto o non valido |
| 401 | `TOKEN_NON_VALIDO` | token del vecchio backend, senza id utente: rifare il login |
| 401 | `LOGIN_ERROR` | credenziali errate |
| 403 | `NON_AUTORIZZATO` | ruolo insufficiente |
| 403 | `REGISTRAZIONE_DISABILITATA` | registrazione disattivata |
| 404 | `HTTP_404` | URL inesistente (es. un vecchio `/find-all`) |
| 409 | `UTENTE_DUPLICATO` | username già registrato |
| 500 | `ERRORE_INTERNO` | errore imprevisto; i dettagli sono solo nei log del server |

Il vecchio `error.interceptor.ts` legge `exceptionId` e `message`, quindi continua a funzionare.
Si può migliorare mostrando l'elenco di `violazioni` nei form, oppure associando ogni violazione al campo corrispondente.

---

## 6. Checklist per il frontend

- [ ] `conto`, `categoria`, `hashtag` service: rimuovere `/find-all` dagli URL
- [ ] `movimento.service.ts`: nuovi URL `/movimenti`, `/movimenti/import`, `/statistiche/riepilogo`
- [ ] `MovimentoDto`: rimuovere `ricevente`, `categoria` opzionale, `data` senza orario
- [ ] template della tabella movimenti: `categoria?.categoria`, controllare formattazione e ordinamento della data
- [ ] `ErrorBody`: aggiungere `violazioni?`
- [ ] nuovo `ImportResultDto` e toast di upload con i conteggi
- [ ] `p-fileupload`: `accept=".xlsx"`
- [ ] form di registrazione: password da 8 a 72 caratteri e conferma uguale
- [ ] (facoltativo) mostrare le `violazioni` nei form
- [ ] (facoltativo) usare `GET /utenti/me` all'avvio per validare la sessione

# Run Aster Bank from source

Open the folder containing `frontend` and `services` in VS Code. Use the merged team repository or the full Source folder. Leave the old Demo.java simulator off. Stop any prebuilt demo using ports 8081–8083.

## Four terminals on Windows

Install a full JDK 21 and Node.js 22.12+ or Node 24 with npm. Use `java -version`, `javac -version` and `node -v` to check. The Maven wrapper downloads Maven and dependencies on the first run. Each terminal starts at the project root.

**1. Credit score and eligibility • Member 2 • 8082**

```powershell
cd services/credit-rating
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

**2. Card and PIN • Member 3 • 8083**

```powershell
cd services/card
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

**3. Application API and routing • Member 1 • 8081**

```powershell
cd services/application
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Wait for each Java window to say Started. A 404 at the root of a development API is normal. Open http://127.0.0.1:8081/health for the application service. On macOS and Linux use `sh mvnw` in place of `.\mvnw.cmd`.

**4. React interface • 5173**

```powershell
cd frontend
npm.cmd ci
npm.cmd run build
npm.cmd run dev
```

Visit http://127.0.0.1:5173. On macOS/Linux use `npm` for `npm.cmd`. Keep the four terminals open. Press Ctrl+C in each to stop them. To run a complete API check in another terminal, use `node tools/check-flow.mjs` from the root. It writes synthetic records to the local demo database.

## What to expect

| Sample | Expected score | Expected result |
|---|---:|---|
| Platinum | 500 | $40,000 limit |
| Gold | 300 | $20,000 limit despite the high salary |
| Visa | 150 | $10,000 limit |
| Document review | 50 | More documents required, no card |
| Saved score | 300 | Seeded Gold result for PASSPORT and DEMO-ID-06 |

The saved score for a given document type and ID takes precedence. For new IDs, two or more cards override income. $50,000 and $200,000 both fall into Visa. Ask your evaluator to confirm the precedence. The problem specifies no rejection threshold. Score 50 ends at document review.

Use only fictional details, addresses ending in @example.com, and IDs beginning DEMO- followed by 2–32 uppercase letters, digits or hyphens. Each new submission creates a new application. Changing the income for an existing ID will reuse its saved score. Change the demo ID to exercise a new case.

## Source map

- The React form in `frontend/src/features/application/Apply.tsx` validates input using React Hook Form and Zod. `src/App.tsx` (under frontend) loads the other two screens and calls the shared Axios client.
- The Vite development proxy sends /api requests to 8081. The application service routes internal requests with Spring RestClient. The compiled Demo serves React directly on port 8081.
- `ApplicationService.java` writes customer and application data. `RatingService.java` applies the saved-score rule and maps scores to card decisions. `CardService.java` enforces one card per application ID. `PinService.java` overwrites the temporary PIN verifier and writes the audit record in one transaction.
- The Java source is in each service's `src/main/java/com/samplebank/` folder. The corresponding tests are under `src/test/java/`. SQL is in `src/main/resources/schema.sql`.

## API calls

The Spring API uses new IDs on every submission. Keep the session cookie between requests. Use `tools/check-flow.mjs` as the executable example. The original starter Postman collection has fixed IDs and is only for the original simulator.

| Request | Behaviour |
|---|---|
| POST /api/applications | Returns 202, applicationId and, on approval, a one-time demoCredentials object |
| GET /api/applications/{id} | Reads the decision, score, credit limit and cardId for that session |
| GET /api/cards/{id} | Returns only a masked number, ID and PIN setup flag |
| POST /api/pin/setup | Requires X-Card-Id and the five PIN form fields. A repeated successful setup returns 409. |

This milestone completes the REST calls before returning the receipt. Asynchronous delivery applies to the optional email test only. Card and PIN have separate Java service classes sharing the card process and database transaction. The generated identifiers start with DEMO- and cannot be used for payments. The one-time credentials are shown only on submission for a classroom demonstration. Records persist, while browser sessions expire on restart. Internal routes are for a trusted local development machine. Do not expose these ports publicly.

## Optional PostgreSQL

The source runs immediately with an H2 file per service. To use PostgreSQL, create an empty development database named `aster_demo` in pgAdmin with a local user that can create tables. Before starting each Java service, set the same variables in its PowerShell window.

```powershell
$env:BANK_DB_URL = 'jdbc:postgresql://127.0.0.1:5432/aster_demo'
$env:BANK_DB_USER = Read-Host 'Database username'
$env:BANK_DB_PASSWORD = [System.Net.NetworkCredential]::new('',(Read-Host 'Database password' -AsSecureString)).Password
```

Only synthetic demo data belongs in this database. Restart the services. The tables are initialized automatically. Test the whole flow, then use pgAdmin's Query Tool to view non-sensitive results.

```sql
SELECT status, score, card_type, limit_usd FROM applications ORDER BY submitted_at DESC;
SELECT action_name, recorded_at FROM pin_audits ORDER BY recorded_at DESC;
```

## Optional notification example

The source disables external calls by default. The optional `DemoMail.java` listener sends only the decision status to Resend’s simulated delivery address after a successful commit. To try it, set BANK_TEST_EMAIL to true and RESEND_API_KEY in the application service environment only. Leave both unset for offline use. No real customer message is sent. The live provider path needs your own test account and was not exercised here.

No Kafka broker, live KYC, bureau or payment issuer is required or bundled. The demo does not implement production authentication, real PIN delivery, or distributed transaction recovery. For example, a service failure after an internal write can leave a demo record in another database. For a future integration round add proper service authentication, durable events and retry reconciliation before any deployment.

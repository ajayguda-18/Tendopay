# Sample Bank • Credit card application starter

**First team milestone** — submit a sample application, see the correct decision, and complete one first-time PIN change. Then show that a customer asked for documents has no card.

This kit contains a small Java HTTP simulator, a Postman collection, test data, and a plan for three contributors. The simulator returns fixed responses for known requests. Your team will build the React UI, Spring Boot services, persistence, messaging, and provider connections in the shared repository.

## Try it in five minutes

1. Extract the ZIP. Open a terminal inside the folder containing this README. Use JDK 21.
2. Start the local simulator and keep that terminal open.

```powershell
java tools/Demo.java
```

3. Visit http://127.0.0.1:8088/health and look for `LOCAL_FIXTURES`.
4. In Postman desktop, import `api/CreditCard.postman_collection.json`. Run all 20 requests in their listed order. The collection checks each HTTP status and response fields. You can also try the two requests below in a second PowerShell window from the same folder.

```powershell
$base = "http://127.0.0.1:8088"
$app = Invoke-RestMethod -Method Post -Uri "$base/api/applications" -ContentType "application/json" -InFile "api/fixtures/platinum.json"
Invoke-RestMethod -Method Get -Uri "$base/api/applications/$($app.applicationId)"
```

Expect `APPROVED`, score 500 and a $40,000 Platinum limit. Repeat with `documents.json` and expect `DOCUMENTS_REQUIRED` with no card or limit. Press Ctrl+C to stop.

## Start work together

| Member | Main work | First branch | Reviewer |
|---|---|---|---|
| 1 | Application form, submission and gateway | `feature/application` | 2 |
| 2 | Scoring, approval and decision screen | `feature/credit-rating` | 3 |
| 3 | Card issuance, PIN setup and audit | `feature/card-pin` | 1 |

- [Team guide](docs/TEAM.md) gives Git setup commands, proposed commits, review order and the integration checklist.
- [API agreement](docs/API.md) defines who owns each request, example responses and the demo assumptions.

## Limits of the local demo

Use only the supplied synthetic data. POST requests match the exact fields, order and values in `api/fixtures`, ignoring formatting whitespace. Copy a fixture unchanged or use the collection. For React development the simulator accepts the local Vite origin on port 5173. The collection targets the local simulator and its predictable IDs.

The simulator has no real credit checks, credentials, authentication, persistent PINs, audit database or provider calls. Only the Platinum example exercises PIN setup. Resubmitting that fixture resets its demo flag for repeat runs. A real application must never reset PIN setup that way. All demo state disappears at shutdown.

The optional `.env.example` lists suggested names for later integration. The simulator does not read it. No API key is needed for these examples.

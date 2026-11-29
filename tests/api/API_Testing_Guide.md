# Task 5: API Testing Using Postman

## Included Files
* `voyara-api-tests.postman_collection.json` — Exported Postman Collection v2.1 containing **6 requests** (`GET` and `POST`), including positive price calculation, departure price override, negative `400 Bad Request` validation, XML sitemap verification with `XSRF-TOKEN` extraction, and `POST /app/newsletter`.
* `voyara-local.postman_environment.json` — Local environment file (`baseUrl = http://localhost:8080/app`).
* `api-test-results.csv` — Structured execution results and field-level assertion summary.

## How to Run
### Option A: Postman Desktop GUI
1. Open Postman -> **Import** both `voyara-api-tests.postman_collection.json` and `voyara-local.postman_environment.json`.
2. Select the **Voyara Localhost (Port 8080)** environment in the top-right dropdown.
3. Click **Run collection** on `Voyara Travel Agency - SQE Assignment 3 API Tests`.

### Option B: Command Line (Newman)
```bash
npx newman run voyara-api-tests.postman_collection.json -e voyara-local.postman_environment.json
```

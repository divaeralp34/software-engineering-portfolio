# Lab 4 — Prime Factors HTTP Service

## What it does
A Python Flask service that demonstrates HTTP methods and JSON request/response handling. In addition to the root, greeting, and submit routes, `POST /factors` accepts a JSON integer named `inINT` and returns its prime factors. For composite values the implementation prepends `1` (for example, `12` returns `[1, 2, 2, 3]`); a prime value such as `13` returns `[13]`. Inputs below 2, missing values, booleans, and non-integers are rejected with HTTP 400.

## Architecture

```mermaid
flowchart TD
  Client[HTTP client / browser] --> Flask[Flask application]
  Flask --> Root[GET /]
  Flask --> Greeting[GET /greeting]
  Flask --> Submit[POST /submit]
  Flask --> Factors[POST /factors]
  Factors --> Validate[Validate JSON and integer]
  Validate --> Algorithm[trial_division function]
  Algorithm --> JSON[JSON response]
```

Flask routes form the HTTP/controller layer. The prime-factor calculation is separated into the `trial_division` helper, which makes the core algorithm independently testable.

## Design discussion
The project uses **route-handler / functional decomposition**, not a formal GoF pattern. The HTTP endpoint validates input and delegates the mathematical work to a focused helper function.

## Requirements and setup
- Python 3.9 or newer
- Flask 3.x

```bash
python -m venv .venv
# Windows: .venv\Scripts\activate
# macOS/Linux: source .venv/bin/activate
python -m pip install -r requirements.txt
```

## Run
```bash
python app.py
```
The server listens on port 5000.

## Test
```bash
python -m unittest -v
```

Example request (PowerShell):
```powershell
curl.exe -X POST -H "Content-Type: application/json" -d '{"inINT":12}' http://localhost:5000/factors
```

## Structure
- `app.py` — Flask routes and factorization helper
- `test_app.py` — HTTP-level tests using Flask's test client
- `requirements.txt` — Python dependency
- `Description.txt` — original lab description

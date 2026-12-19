# Lab 5 — Publish/Subscribe Service

## What it does
A Python Flask publisher with REST endpoints to add a subscriber, delete a subscriber, list registered subscribers, and update a subject. Subscribers are stored in an in-memory Python dictionary. When the subject changes, the server prints a notification line for each registered subscriber. **This lab implementation simulates notification by printing to the server console; it does not make outbound HTTP requests to subscriber URLs.**

## Architecture

```mermaid
flowchart TD
  Client[HTTP client] --> API[Flask REST routes]
  API --> Registry[(In-memory subscriber dictionary)]
  Add[POST /add-subscriber] --> Registry
  Delete[DELETE /delete-subscriber] --> Registry
  List[GET /list-subscribers] --> Registry
  Update[POST /update-and-notify] --> Subject[Current subject]
  Update --> Notify[Notification loop]
  Notify --> Console[Server console output]
  API --- Add
  API --- Delete
  API --- List
  API --- Update
```

The Flask routes receive requests and coordinate operations. The subscriber registry is in-memory, so its contents reset when the server restarts. The update handler iterates through the current registry and writes notification messages to standard output.

## Design discussion
The project demonstrates the **Publish–Subscribe architectural pattern**: subscribers register interest with a publisher, and a subject update causes the publisher to notify registered subscribers. In this lab, the notification transport is intentionally represented by console output rather than real network delivery.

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
Tests use Flask's test client and do not require a running server.

## Endpoint reference
| Method | Route | Purpose |
|---|---|---|
| POST | `/add-subscriber` | Add `name` and `URI` to the registry |
| DELETE | `/delete-subscriber` | Remove a subscriber by `name` |
| GET | `/list-subscribers` | Return the registry as JSON |
| POST | `/update-and-notify` | Update `subject-update` and print notifications |

## Structure
- `app.py` — Flask app and route handlers
- `test_app.py` — unit/HTTP endpoint tests
- `requirements.txt` — Flask dependency
- `description.txt` — original lab description

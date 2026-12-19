# Lab 6 – REST Endpoint Report

The application runs on port **8080** by default.

| Method | Endpoint | Consumes | Input | Returns |
|---|---|---|---|---|
| GET | `/` | None | None | `200 OK` and `Good day!` |
| POST | `/say-hi-back` | `application/json` | `data` URL query parameter | `201 Created` and an echo message |
| POST | `/email-address-valid` | `application/json` | `email` URL query parameter | `201 Created` and an email validity message |
| POST | `/password-quality` | `application/json` | `password` URL query parameter | `201 Created` and a password quality classification |

## Endpoint details

### `GET /`
Returns the text `Good day!`. This endpoint is used to confirm that the server is running.

### `POST /say-hi-back?data=...`
Returns the supplied value prefixed with `Echo:`. If `data` is omitted, the default message is used.

### `POST /email-address-valid?email=...`
Checks the supplied address against a basic email-format pattern. The response states whether the format is valid. This check does not confirm that the mailbox exists.

### `POST /password-quality?password=...`
Classifies the password according to the rules below:
- Weak: fewer than 8 characters.
- Moderate: at least 8 characters but not all strong-password requirements are met.
- Strong: at least 12 characters, with lowercase and uppercase letters, a digit, and a special character.

## Request format
Following the lab handout, the POST endpoints declare `consumes = "application/json"` and receive their values through URL query parameters using `@RequestParam`. For example:

```powershell
curl.exe -X POST -H "Content-Type: application/json" "http://localhost:8080/email-address-valid?email=alan%40ias.edu"
```

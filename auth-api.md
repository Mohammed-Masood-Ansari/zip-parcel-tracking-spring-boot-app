# Authentication API

## Register a customer

`POST /api/auth/register` creates a customer account and returns `201 Created`.
The response contains the account email and role. Registration does not issue an
access token; sign in through the login endpoint to obtain one.

Request:

```http
POST /api/auth/register
Content-Type: application/json

{
  "email": "customer@example.com",
  "password": "<customer-password>"
}
```

Response:

```json
{
  "email": "customer@example.com",
  "role": "CUSTOMER"
}
```

## Log in

`POST /api/auth/login` returns the access token after valid credentials are
provided.

Request:

```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "customer@example.com",
  "password": "<customer-password>"
}
```

Response shape:

```json
{
  "accessToken": "<JWT>",
  "tokenType": "Bearer",
  "expiresInSeconds": 900,
  "email": "customer@example.com",
  "role": "CUSTOMER"
}
```

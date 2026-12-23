# Zip Parcel Tracking API

Spring Boot REST API for customer accounts, staff accounts, parcel tracking, and parcel status updates.

## Requirements

- Java 21
- MySQL 8 or another compatible MySQL server
- Git (optional, for cloning the repository)

The project includes the Maven Wrapper, so a separate Maven installation is not required.

## Setup

1. Create a MySQL database:

   ```sql
   CREATE DATABASE zip_parcel;
   ```

2. Configure the database connection. Defaults are `jdbc:mysql://localhost:3306/zip_parcel`, user `root`, and an empty password. Set environment variables if your local credentials differ.

   PowerShell:

   ```powershell
   $env:DB_URL = "jdbc:mysql://localhost:3306/zip_parcel"
   $env:DB_USERNAME = "root"
   $env:DB_PASSWORD = "your-mysql-password"
   ```

   The application uses JPA `ddl-auto=update` and creates or updates its tables at startup. It also initializes the `CUSTOMER`, `DELIVERY_AGENT`, and `ADMIN` roles.

3. (Optional) Configure Google GenAI if using the AI service:

   ```powershell
   $env:GOOGLE_API_KEY = "your-google-api-key"
   ```

   The model defaults to `gemini-2.5-flash`; override it with `GOOGLE_GENAI_MODEL` if needed.

## Run the application

From the project root on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS or Linux:

```bash
./mvnw spring-boot:run
```

The API listens on `http://localhost:1995`. OpenAPI documentation is available at `http://localhost:1995/swagger-ui.html`; health status is at `http://localhost:1995/actuator/health`.

To build the project:

```powershell
.\mvnw.cmd clean package
```

## Authentication and staff setup

Customer registration and role assignment are separate steps. Registration returns the customer's email and role without token fields. Login returns an access token.

### 1. Provision the first admin

There is no public endpoint for creating the first admin because staff creation requires an admin token. Register an account first:

```http
POST http://localhost:1995/api/auth/register
Content-Type: application/json

{
  "email": "admin@example.com",
  "password": "<choose-a-password>"
}
```

Then, using your MySQL client, promote that account:

```sql
UPDATE accounts
SET role = 'ADMIN'
WHERE email = 'admin@example.com';
```

The `ADMIN` role is created by the application at startup. Check that the email matches the registered account.

### 2. Log in as admin

Use the admin-only login endpoint. It returns the access token only if the credentials belong to an admin:

```http
POST http://localhost:1995/api/auth/admin/login
Content-Type: application/json

{
  "email": "admin@example.com",
  "password": "<your-admin-password>"
}
```

Copy `accessToken` from the response. The general `POST /api/auth/login` endpoint also accepts admin credentials.

### 3. Create an admin or delivery agent

Send a request to `POST /api/auth/staff-users` with the admin token in the Authorization header. To create another admin:

```http
POST http://localhost:1995/api/auth/staff-users
Authorization: Bearer <admin-access-token>
Content-Type: application/json

{
  "email": "second-admin@example.com",
  "password": "<choose-a-password>",
  "role": "ADMIN"
}
```

To create a delivery agent, use the same endpoint and set the role to `DELIVERY_AGENT`:

```http
POST http://localhost:1995/api/auth/staff-users
Authorization: Bearer <admin-access-token>
Content-Type: application/json

{
  "email": "agent@example.com",
  "password": "<choose-a-password>",
  "role": "DELIVERY_AGENT"
}
```

Staff passwords must be 8–15 characters. Staff users can then log in through `POST /api/auth/login` to obtain their own access token.

Access tokens expire after 15 minutes by default; configure `JWT_ACCESS_TOKEN_MINUTES` to change this. JWT signing keys are generated in memory at startup, so restarting the app invalidates previously issued tokens.

### Customer parcel endpoints

After logging in through `POST /api/auth/login`, pass the access token as `Authorization: Bearer <customer-access-token>`:

- `POST /api/parcels` creates a parcel and its initial `BOOKED` tracking event.
- `GET /api/parcels` lists parcels owned by the signed-in customer.
- `GET /api/parcels/{trackingNumber}` returns one of that customer's parcels and tracking events. A customer cannot use this endpoint to view another customer's parcel.

These routes require the `CUSTOMER` role. Example requests are in [test-api.http](test-api.http).

### Admin assignment and delivery-agent updates

- `PUT /api/admin/parcels/{trackingNumber}/assignment` assigns a booked parcel to the delivery agent identified by `deliveryAgentEmail`. This route requires an admin token.
- `GET /api/delivery/parcels` lists parcels assigned to the signed-in delivery agent.
- `PATCH /api/delivery/parcels/{trackingNumber}/status` updates a parcel assigned to that agent and appends a tracking event. This route requires a delivery-agent token.

Delivery status changes must follow this sequence: `BOOKED` → `PICKED_UP` → `IN_TRANSIT` → `OUT_FOR_DELIVERY` → `DELIVERED` or `DELIVERY_FAILED`. A failed delivery can be retried by changing `DELIVERY_FAILED` to `OUT_FOR_DELIVERY`. Agents cannot update parcels assigned to another agent or change a delivered parcel. The `test-api.http` file includes admin assignment and delivery-agent request examples.

See [auth-api.md](auth-api.md) for authentication request and response examples. IntelliJ HTTP Client examples are in `registerCustomer.http`, `loginAdmin.http`, and `createAdmin.http`.

## Configuration reference

| Variable | Default | Purpose |
| --- | --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/zip_parcel` | JDBC connection URL |
| `DB_USERNAME` | `root` | Database username |
| `DB_PASSWORD` | empty | Database password |
| `JWT_ISSUER` | `zip-parcel-api` | JWT issuer claim |
| `JWT_ACCESS_TOKEN_MINUTES` | `15` | Access token lifetime |
| `GOOGLE_API_KEY` | unset | Google GenAI API key |
| `GOOGLE_GENAI_MODEL` | `gemini-2.5-flash` | Google GenAI model |

Do not commit real passwords or API keys. Set secrets through environment variables.

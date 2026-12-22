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

- Register a customer with `POST /api/auth/register`. Registration returns the customer's email and role, without token fields.
- Log in with `POST /api/auth/login` to receive an access token.
- `POST /api/auth/admin/login` also logs in an admin account and rejects non-admin accounts.
- Create staff with `POST /api/auth/staff-users`, using an admin token in `Authorization: Bearer <token>`. Set `role` to `ADMIN` or `DELIVERY_AGENT`.

The first admin must be provisioned manually because creating staff accounts requires an existing admin. One way is to register an account, then promote it in the database:

```sql
UPDATE accounts
SET role = 'ADMIN'
WHERE email = 'admin@example.com';
```

Then log in using `/api/auth/admin/login`. Access tokens expire after 15 minutes by default; configure `JWT_ACCESS_TOKEN_MINUTES` to change this. JWT signing keys are generated in memory at startup, so restarting the app invalidates previously issued tokens.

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

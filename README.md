# PaySmart Java Spring Boot Backend

Spring Boot 3.4 (Java 17) backend for **PaySmart**, backed by **Supabase PostgreSQL** with **Flyway** schema migrations.

## Database Schema (DDL)
The full PostgreSQL/Supabase DDL is at:
- `src/main/resources/db/migration/V1__init_paysmart_schema.sql`

It creates:
1. `public.users`
2. `public.aa_consents`
3. `public.linked_bank_accounts`
4. `public.transactions`
5. `public.aa_webhook_events`

## Run Locally Against Supabase
1. Set environment variables (see `.env.example`):
   - `SUPABASE_DB_URL`
   - `SUPABASE_DB_USER`
   - `SUPABASE_DB_PASSWORD`
2. Run with Maven (Flyway will automatically apply `V1__init_paysmart_schema.sql` on startup):
   ```bash
   mvn spring-boot:run
   ```
   Server starts on `http://localhost:8080`.

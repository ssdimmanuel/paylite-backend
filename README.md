# PaySmart Java Spring Boot Backend

Spring Boot 3.4 (Java 17) backend for **PaySmart**, backed by **Supabase PostgreSQL**.

## Database Schema (DDL)
Deploy the standalone PostgreSQL/Supabase DDL manually (e.g., via Supabase SQL Editor):
- `sql/schema.sql`

It creates:
1. `public.users`
2. `public.aa_consents`
3. `public.linked_bank_accounts`
4. `public.transactions`
5. `public.aa_webhook_events`

## Run Locally
**With Supabase PostgreSQL:**
Set `SUPABASE_DB_URL`, `SUPABASE_DB_USER`, and `SUPABASE_DB_PASSWORD` (see `.env.example`), then run:
```bash
mvn spring-boot:run
```

**With local in-memory H2 (no Supabase needed):**
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

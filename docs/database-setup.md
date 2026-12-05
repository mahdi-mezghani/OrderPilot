# PostgreSQL Setup

1. Install and start PostgreSQL.
2. Create the project database and a dedicated local user:

```sql
CREATE USER orderpilot WITH PASSWORD 'replace-with-a-local-password';
CREATE DATABASE orderpilot OWNER orderpilot;
```

3. Configure the REST process environment before launching it:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/orderpilot"
$env:DB_USERNAME="orderpilot"
$env:DB_PASSWORD="replace-with-a-local-password"
```

4. Start `RestServer`. Hibernate `update` maintains the development schema without dropping existing data. The matching schema reference is `src/main/resources/sql/schema.sql`; sample product data is in `src/main/resources/sql/sample-data.sql`.

The app falls back to persistent H2 under `data/` only when `DB_URL` is unset. Automated tests instead use an isolated in-memory H2 database.

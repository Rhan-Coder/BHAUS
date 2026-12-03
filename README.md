# BHAUS

## Run locally

Requirements: Java 17+, Node.js 18+, and an internet connection the first time
you start the backend (the Maven Wrapper downloads Maven automatically).

1. Start the backend from a terminal:

   ```powershell
   cd backend
   .\mvnw.cmd spring-boot:run
   ```

   By default, it creates and uses a persistent local H2 database in `backend/data/`.
   The initial admin account is `admin` / `admin123`. Admins can set a room's
   capacity and toggle whether it's available for tenant registration.

2. In a second terminal, start the frontend:

   ```powershell
   cd client
   npm install
   npm run dev
   ```

3. Open <http://localhost:5173>. Sign in as the admin and add rooms before tenants
   register.

### Use Supabase

The backend reads `backend/.env` automatically. Set `DB_PASSWORD` there to your
Supabase **database** password (not your Supabase account password). This file is
git-ignored. `backend/.env.example` shows the expected values.

On startup, Hibernate creates or updates the five BHAUS tables: `users`, `rooms`,
`payments`, `maintenance_requests`, and `visitor_requests`. It does not reset or
delete existing data. The root `bhaus.sql` dump is MySQL-specific and is not
imported automatically.

To use local MySQL instead, set `DB_URL` to a `jdbc:mysql://...` URL and provide
its username and password with the same variables.

Set `BHAUS_JWT_SECRET` to a private random value when deploying outside local
development.

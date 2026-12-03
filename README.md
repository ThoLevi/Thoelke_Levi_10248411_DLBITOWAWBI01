# Projektmanager – Projekt- und Aufgabenmanagementsystem

Fallstudie DLBITOWAWBI01, Aufgabenstellung 1: Webanwendung zur Verwaltung von Projekten, Aufgaben und Mitarbeitenden
für ein IT-Dienstleistungsunternehmen.

## Technologiestack

| Schicht   | Technologie |
|-----------|-------------|
| Frontend  | React 18, TypeScript, Vite, MUI, React Router |
| Backend   | Java 21, Spring Boot 4 (Web, Data JPA, Validation, Security) |
| Datenbank | Microsoft SQL Server (Tests: H2 In-Memory) |
| Tests     | JUnit 5, Spring Security Test, MockMvc |

## Umgesetzte User Stories

| User Story | Umsetzung |
|---|---|
| Admin: Benutzerkonten anlegen, Rollen vergeben | Seite „Benutzer“, `POST /api/users`, `PUT /api/users/{id}/role` |
| Projektleiter: Projekte anlegen, bearbeiten, archivieren | Seite „Projekte“ (anlegen, archivieren), Projektseite → „Projekt bearbeiten“; `POST/PUT /api/projects`, `POST /api/projects/{id}/archive` |
| Projektleiter: Mitarbeitende zuordnen | Projektseite → „Mitarbeitende“, `PUT /api/projects/{id}/members` |
| Mitarbeitende: Aufgaben erstellen/bearbeiten | Projektseite → „Aufgaben“, `POST /api/projects/{id}/tasks`, `PUT /api/tasks/{id}` |
| Mitarbeitende: Status ändern (offen, in Bearbeitung, erledigt) | Dropdown in der Aufgabenliste |
| Projektleiter: Fortschritt anhand erledigter Aufgaben | Fortschrittsbalken in Projektliste und Projektseite |
| Benutzer: An-/Abmelden | Login-Seite (HTTP Basic, BCrypt), Button „Abmelden“ |
| Benutzer: nur berechtigte Projekte sehen | Nur Projekte, in denen man Mitglied ist (Admin: alle des Mandanten) |

**Mandantenfähigkeit (vorbereitet):** Benutzer und Projekte gehören zu einem `Mandant`; alle Zugriffe sind auf den eigenen Mandanten beschränkt.

## Starten

### Schnellstart ohne SQL Server (H2-Datei-Datenbank)

Zum Ausprobieren, ohne SQL Server einzurichten. Die Daten bleiben in `backend/data/` erhalten.
In IntelliJ in der Run-Konfiguration die Umgebungsvariable `SPRING_PROFILES_ACTIVE=h2` setzen, oder:

```bash
cd backend
SPRING_PROFILES_ACTIVE=h2 mvn spring-boot:run
```

Danach das Frontend starten (Schritt 3 unten).

### Mit SQL Server (Standard)

Voraussetzungen: JDK 21, Maven, Node.js, SQL Server.

1. Datenbank in SQL Server (z. B. über SQL Server Management Studio) anlegen:
   ```sql
   CREATE DATABASE projektmanager;
   ```
2. Backend starten (Tabellen werden automatisch angelegt, Demo-Daten beim ersten Start):
   ```bash
   cd backend
   DB_USER=sa DB_PASSWORD='<passwort>' mvn spring-boot:run
   ```
   Weitere Einstellungen über `DB_URL`, `DB_USER`, `DB_PASSWORD` (siehe `backend/src/main/resources/application.yml`).
   Voraussetzung: TCP/IP ist im SQL Server Configuration Manager aktiviert (Port 1433), und SQL-Server-Authentifizierung ist erlaubt.
   Bei einer benannten Instanz (z. B. SQLEXPRESS) `DB_URL=jdbc:sqlserver://localhost;instanceName=SQLEXPRESS;databaseName=projektmanager;encrypt=true;trustServerCertificate=true` setzen.
3. Frontend starten:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
4. `http://localhost:5173` öffnen.

### Demo-Benutzer (Passwort = Benutzername)

| Benutzer | Rolle |
|---|---|
| `admin` | Administrator |
| `leiter` | Projektleiter |
| `anna`, `ben` | Mitarbeitende |

## Tests

```bash
cd backend
mvn test
```

Die Integrationstests (`ProjektmanagerIntegrationTest`) laufen gegen H2 und prüfen Anmeldung, Rollenrechte,
Sichtbarkeit von Projekten, Mandantentrennung, Aufgaben/Statuswechsel und Fortschrittsberechnung.

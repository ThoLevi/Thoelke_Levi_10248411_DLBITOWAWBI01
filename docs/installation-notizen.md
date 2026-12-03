# Notizen für die Installationsanleitung

Rohmaterial aus der tatsächlichen Einrichtung auf einem Windows-Rechner (Stand: läuft mit SQL Server Express).
Daraus soll später die Installationsanleitung für die Dokumentation entstehen.

## Zielsystem

- Windows 11, PowerShell 5.1
- IntelliJ IDEA (Backend), VS Code oder Terminal (Frontend)
- SQL Server Express + SQL Server Management Studio (SSMS)
- Verwendete Versionen: JDK 27 (Projekt ist für 21 gebaut, läuft aber), Node.js 22 LTS (getestet), Spring Boot 4.0.5

## Voraussetzungen und ihre Installation

| Komponente | Zweck | Hinweis |
|---|---|---|
| JDK 21 oder neuer | Backend | In IntelliJ über *Setup SDK → Download JDK* möglich |
| Maven | Backend-Build | In IntelliJ enthalten, keine separate Installation nötig |
| Node.js (LTS) + npm | Frontend | Siehe unten |
| SQL Server **Express** | Datenbank | **Nicht LocalDB**, siehe unten |
| SSMS | Datenbankverwaltung | Zum Anlegen der DB und zur Ansicht der Tabellen |

### Node.js unter Windows

- Der MSI-Installer von nodejs.org schlug auf dem Testrechner fehl (Windows-Installer-Fehler „A DLL required for this install…").
- Funktionierender Weg: `winget install Schniz.fnm`, danach in einer **neu geöffneten** PowerShell:
  ```powershell
  fnm env --use-on-cd --shell powershell | Out-String | Invoke-Expression
  fnm install --use 22
  ```
- fnm gilt nur pro Shell. Dauerhaft per PowerShell-Profil:
  ```powershell
  if (!(Test-Path $PROFILE)) { New-Item -Path $PROFILE -Force }
  Add-Content $PROFILE 'fnm env --use-on-cd --shell powershell | Out-String | Invoke-Expression'
  ```
- Fehler „Ausführung von Skripts ist deaktiviert“ (`npm.ps1`): einmalig
  `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned`, oder `npm.cmd` statt `npm` verwenden.
- Nach einer winget-Installation muss die Shell neu gestartet werden (PATH).

## Datenbank: SQL Server Express (wichtigste Stolperstelle)

### Warum nicht LocalDB

LocalDB hat keinen TCP/IP-Port und keinen Configuration Manager. Der JDBC-Treiber braucht TCP/IP.
Symptome: „Connection refused“ auf `localhost:1433`; SSMS-Abfrage `xp_readerrorlog` meldet „Error log location not found“.
Lösung: **SQL Server 2022 Express** (Installationstyp *Basic*, Instanz `SQLEXPRESS`) installieren.

### Einrichtung

1. **Configuration Manager** starten: `Win + R` → `SQLServerManager16.msc` (16 = 2022, 15 = 2019, 14 = 2017, 13 = 2016).
2. *SQL Server-Netzwerkkonfiguration → Protokolle für SQLEXPRESS*: **TCP/IP aktivieren**.
3. TCP/IP-Eigenschaften → Reiter *IP-Adressen* → ganz unten **IPAll**: *TCP Dynamic Ports* leeren, *TCP Port* = `1433`.
4. Dienst *SQL Server (SQLEXPRESS)* **neu starten**.
5. Prüfen: `Test-NetConnection localhost -Port 1433` → `TcpTestSucceeded : True`.
6. In SSMS mit `localhost\SQLEXPRESS` (Windows-Authentifizierung) verbinden.
7. **Gemischte Anmeldung** aktivieren: Server → Eigenschaften → Sicherheit → *SQL Server- und Windows-Authentifizierungsmodus*, danach Dienst neu starten.
   Prüfung: `SELECT SERVERPROPERTY('IsIntegratedSecurityOnly');` muss `0` liefern.
8. Datenbank, Login und Benutzer anlegen:
   ```sql
   IF DB_ID('projektmanager') IS NULL CREATE DATABASE projektmanager;
   GO
   IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'dbuser')
       CREATE LOGIN dbuser WITH PASSWORD = 'dbu', CHECK_POLICY = OFF;
   ELSE
       ALTER LOGIN dbuser WITH PASSWORD = 'dbu', CHECK_POLICY = OFF;
   ALTER LOGIN dbuser ENABLE;
   GO
   USE projektmanager;
   GO
   IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'dbuser')
       CREATE USER dbuser FOR LOGIN dbuser;
   ALTER ROLE db_owner ADD MEMBER dbuser;
   GO
   ```

Es genügt eine **leere** Datenbank. Es gibt keine `.bak`-/`.trn`-Datei und keinen Import:
Hibernate legt die Tabellen beim ersten Start an (`ddl-auto: update`), der `DataInitializer` trägt die Demo-Benutzer ein.

### Fehlermeldungen und Ursachen

| Meldung | Ursache | Lösung |
|---|---|---|
| `TCP/IP connection … Connection refused` | TCP/IP aus oder Port nicht 1433 | Einrichtung Schritte 2–5 |
| `ErrorCode: 18456 … Fehler bei der Anmeldung für den Benutzer "dbuser"` | Gemischte Anmeldung aus, Login fehlt oder falsches Passwort | Schritte 7 und 8 |
| `ErrorCode: 4060 … projektmanager-Datenbank kann nicht geöffnet werden` | Datenbank fehlt auf dieser Instanz, oder `dbuser` hat dort keinen Benutzer | Schritt 8 (Datenbank-Teil) |
| `Port 8080 was already in use` | Altes Backend läuft noch | In IntelliJ beenden |

Fortschritt der Fehler in der Reihenfolge des Auftretens: Connection refused → 18456 → 4060 → läuft.
Die Meldung zeigt jeweils, wie weit die Verbindung schon kommt.

## Backend in IntelliJ starten

1. *File → Open* → Ordner `backend`; Maven-Import abwarten; JDK einstellen.
2. *Run → Edit Configurations → ProjektmanagerApplication → Modify options → Environment variables* einblenden (ist standardmäßig ausgeblendet).
3. Eintragen: `DB_USER=dbuser;DB_PASSWORD=dbu` (Semikolon-getrennt, keine Leerzeichen).
   Weitere Variable bei abweichendem Port oder Instanz: `DB_URL=jdbc:sqlserver://localhost:<Port>;databaseName=projektmanager;encrypt=true;trustServerCertificate=true`
4. *Active profiles* leer lassen (kein `h2`).
5. Starten. Erfolg: Zeile `Started ProjektmanagerApplication` in der Konsole.

Alternative ohne IntelliJ: `mvn spring-boot:run` im Ordner `backend` (setzt installiertes Maven voraus).

## Frontend starten

```powershell
cd frontend
npm.cmd install      # nur beim ersten Mal
npm.cmd run dev
```

Anwendung unter `http://localhost:5173`. Vite leitet `/api` an `localhost:8080` weiter.
Hinweis: „Fehler 500“ beim Anmelden bedeutet meist, dass das **Backend nicht läuft** (Proxy-Fehler).
Direkt prüfen: `http://localhost:8080/api/me` → `401` heißt, das Backend läuft.

## Demo-Benutzer (Passwort = Benutzername)

`admin` (Administrator), `leiter` (Projektleiter), `anna`, `ben` (Mitarbeitende)

## Fallback ohne SQL Server

Umgebungsvariable `SPRING_PROFILES_ACTIVE=h2` startet das Backend mit einer lokalen H2-Datei (`backend/data/`).
Nur zum schnellen Ausprobieren; für die Abgabe gilt SQL Server.

## Offene Punkte für die Anleitung

- Screenshots der einzelnen Schritte (Configuration Manager, IntelliJ-Run-Konfiguration, SSMS-Tabellen).
- Entscheiden, ob `dbuser`/`dbu` in der Anleitung als Beispielwerte stehen (nur Demo, nicht für Produktion).
- Hinweis auf die Java-Version (21 vorgesehen, 27 funktioniert).

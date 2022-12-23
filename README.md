#Database-Manager
## Lokale Datenbank aufsetzen
Vorbedingung: Lokale Doker-Instanz läuft (z.B. Docker for Desktop).
1. In das Verzeichnis */src/main/resources/docker_dbmanager* navigieren
2. Konsole öffnen
3. *docker-compose* up -d ausführen

## Tests ausführen
Vorbedingung: Lokale Doker-Instanz läuft (z.B. Docker for Desktop).
Die Tests können auf zwei Arten ausgeführt werden:
- Menu *Run 'All Tests'* in IntelliJ
- Maven-Build mit der Phase Test (mvn test) ausführen
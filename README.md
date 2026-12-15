# Checkers Game

Prosta gra w warcaby (klient–serwer po gniazdach TCP) w Javie z użyciem Mavena.

## Wymagania
- Java (JDK 8+)
- Apache Maven
- Git

## Pobieranie i kompilacja

```bash
git clone <adres-repozytorium>
cd checkers-game
mvn compile
```

## Uruchamianie

Najpierw uruchom serwer, a następnie w dwóch osobnych terminalach połącz dwóch graczy.

### 1. Serwer
```bash
mvn exec:java -Dexec.mainClass="com.checkers.net.CheckersServer"
```
*(Opcjonalnie można podać numer portu jako argument, np. `50000`).*

### 2. Klienci (dwa osobne terminale)
```bash
java -cp target/classes com.checkers.net.CheckersClient 127.0.0.1 50000
```
*(Zmień host/port, jeśli serwer działa na innym adresie lub porcie).*

## Testy

```bash
mvn test
```

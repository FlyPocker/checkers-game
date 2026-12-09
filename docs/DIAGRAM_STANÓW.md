# Diagram stanów — cykl życia partii i sesji

Dokument opisuje przejścia między stanami sesji gry (`GameSession` i `CheckersEngine`) w Iteracji 1.

## Cykl życia gry

```mermaid
stateDiagram-v2
    state "Oczekiwanie na 2. gracza" as WaitingForPlayer
    state "Tura Białych (WHITE)" as WhiteTurn
    state "Tura Czarnych (BLACK)" as BlackTurn
    state "Sesja zamknięta (closed)" as SessionClosed

    [*] --> WaitingForPlayer : 1. gracz połączony / WAITING
    WaitingForPlayer --> WhiteTurn : 2. gracz połączony / WELCOME i START WHITE

    WhiteTurn --> BlackTurn : MOVE od WHITE (legalny) / STATE BLACK
    WhiteTurn --> WhiteTurn : MOVE nielegalny lub zła komenda / INVALID_MOVE lub ERROR

    BlackTurn --> WhiteTurn : MOVE od BLACK (legalny) / STATE WHITE
    BlackTurn --> BlackTurn : MOVE nielegalny lub zła komenda / INVALID_MOVE lub ERROR

    WhiteTurn --> SessionClosed : QUIT lub rozłączenie / OPPONENT_DISCONNECTED
    BlackTurn --> SessionClosed : QUIT lub rozłączenie / OPPONENT_DISCONNECTED

    SessionClosed --> [*] : zamknięcie gniazd obu graczy
```

> **Uwaga (Iteracja 1):** Zakres obejmuje zasady 1–4 (podstawowe ruchy i pojedyncze bicia). Warunki wygranej i remisu (zasada 9) zostaną dodane w kolejnej iteracji; obecnie partia kończy się po komendzie `QUIT` lub rozłączeniu jednego z graczy.
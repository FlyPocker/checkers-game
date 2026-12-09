# Diagram sekwencji — obsługa ruchu w spiętym systemie

Dokument opisuje przepływ komunikatu `MOVE` od klienta przez warstwę sieciową (`com.checkers.net`) do walidacji i aktualizacji stanu planszy w silniku (`com.checkers.core`).

## Przepływ wykonania ruchu (TCP + silnik gry)

```mermaid
sequenceDiagram
    actor PlayerW as Gracz (WHITE)
    participant ClientW as CheckersClient (W)
    participant ConnW as ClientConnection (W)
    participant Session as GameSession
    participant Engine as CheckersEngine
    participant Validator as MoveValidator
    participant Board as Board
    participant ClientB as CheckersClient (B)

    PlayerW->>ClientW: wpisuje A3-B4
    ClientW->>ConnW: MOVE A3-B4
    ConnW->>Session: handleCommand(WHITE, "MOVE A3-B4")
    Session->>Session: Move.fromNotation("A3-B4")
    Session->>Engine: applyMove(WHITE, move)
    Engine->>Validator: validate(board, currentTurn, WHITE, move)
    Validator->>Board: sprawdza granice, pola i reguły PieceType
    Board-->>Validator: wynik walidacji
    Validator-->>Engine: MoveValidationResult

    alt Ruch legalny
        Engine->>Board: movePiece(from, to) i ewentualnie removePiece(captured)
        Engine->>Engine: zmiana tury na BLACK i utworzenie ArrayBoardSnapshot
        Engine-->>Session: MoveResult.valid(snapshot, BLACK)
        Session-->>ConnW: STATE BLACK <board>
        Session-->>ClientB: STATE BLACK <board>
        ConnW-->>ClientW: STATE BLACK <board>
        ClientW->>ClientW: split(" ", 3) i ConsoleBoardRenderer.render()
        ClientB->>ClientB: split(" ", 3) i ConsoleBoardRenderer.render()
    else Ruch nielegalny
        Engine-->>Session: MoveResult.invalid(reason)
        Session-->>ConnW: INVALID_MOVE <reason>
        ConnW-->>ClientW: INVALID_MOVE <reason>
    end
```
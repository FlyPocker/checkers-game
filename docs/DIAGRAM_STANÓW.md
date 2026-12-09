sequenceDiagram
    actor PlayerW as Gracz (WHITE)
    participant ClientW as CheckersClient (W)
    participant ConnW as ClientConnection (W)
    participant Session as GameSession
    participant Engine as CheckersEngine
    participant Validator as MoveValidator
    participant Board as Board
    participant ClientB as CheckersClient (B)

    PlayerW->>ClientW: wpisuje "A3-B4"
    ClientW->>ConnW: TCP: "MOVE A3-B4"
    ConnW->>Session: handleCommand(WHITE, "MOVE A3-B4")
    Session->>Session: Move.fromNotation("A3-B4")
    Session->>Engine: applyMove(WHITE, move)
    Engine->>Validator: validate(board, currentTurn, WHITE, move)
    Validator->>Board: sprawdza granice, kolor pola, piona i reguły PieceType
    Board-->>Validator: wynik walidacji
    Validator-->>Engine: MoveValidationResult

    alt Ruch legalny
        Engine->>Board: movePiece(from, to) + opcjonalnie removePiece(captured)
        Engine->>Engine: zmiana tury na BLACK + new ArrayBoardSnapshot(board)
        Engine-->>Session: MoveResult.valid(snapshot, BLACK)
        Session->>ConnW: "STATE BLACK <serialized>"
        Session->>ClientB: "STATE BLACK <serialized>"
        ConnW->>ClientW: "STATE BLACK <serialized>"
        ClientW->>ClientW: split(" ", 3) -> ConsoleBoardRenderer.render()
        ClientB->>ClientB: split(" ", 3) -> ConsoleBoardRenderer.render()
    else Ruch nielegalny
        Engine-->>Session: MoveResult.invalid(reason)
        Session->>ConnW: "INVALID_MOVE <reason>"
        ConnW->>ClientW: "INVALID_MOVE <reason>"
    end
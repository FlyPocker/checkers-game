# Diagram klas — spięta architektura (`com.checkers.core` + `com.checkers.net`)

Dokument opisuje kompletną strukturę klas silnika gry oraz warstwy sieciowej po integracji w Iteracji 1.

## Diagram klas

```mermaid
classDiagram
    %% --- Warstwa sieciowa (com.checkers.net) ---
    class CheckersServer {
        -port: int
        -engineSupplier: Supplier~GameEngine~
        -pool: ExecutorService
        -serverSocket: ServerSocket
        +start() void
        +stop() void
        -listenClient(GameSession, PlayerColor, ClientConnection) void
        +main(String[])$ void
    }

    class GameSession {
        -engine: GameEngine
        -whitePlayer: ClientConnection
        -blackPlayer: ClientConnection
        -lock: Object
        -closed: boolean
        +start() void
        +handleCommand(PlayerColor, String) void
        +handleDisconnect(PlayerColor) void
        -sendTo(PlayerColor, String) void
    }

    class ClientConnection {
        -socket: Socket
        -in: BufferedReader
        -out: PrintWriter
        -sendLock: Object
        +readLine() String
        +send(String) void
        +close() void
    }

    class CheckersClient {
        -host: String
        -port: int
        -myColor: PlayerColor
        -currentTurn: PlayerColor
        +start() void
        -listenToServer(BufferedReader) void
        -handleServerMessage(String) void
        -printTurnPrompt() void
        +main(String[])$ void
    }

    class ConsoleBoardRenderer {
        +render(String)$ String
    }

    %% --- Silnik gry (com.checkers.core) ---
    class GameEngine {
        <<interface>>
        +startNewGame() void
        +getCurrentTurn() PlayerColor
        +getBoardSnapshot() BoardSnapshot
        +applyMove(PlayerColor, Move) MoveResult
    }

    class CheckersEngine {
        -board: Board
        -moveValidator: MoveValidator
        -currentTurn: PlayerColor
        +startNewGame() void
        +getCurrentTurn() PlayerColor
        +getBoardSnapshot() BoardSnapshot
        +applyMove(PlayerColor, Move) MoveResult
    }

    class MoveValidator {
        +validate(Board, PlayerColor, PlayerColor, Move) MoveValidationResult
    }

    class Board {
        +SIZE: int$
        -fields: Field[][]
        +setupInitialPieces() void
        +clear() void
        +isWithinBounds(int, int) boolean
        +isDarkSquare(int, int) boolean
        +isEmpty(int, int) boolean
        +hasPieceOfColor(int, int, PlayerColor) boolean
        +getPieceAt(int, int) Piece
        +placePiece(int, int, Piece) void
        +removePiece(int, int) void
        +movePiece(Position, Position) void
    }

    class Field {
        -row: int
        -col: int
        -dark: boolean
        -piece: Piece
        +isDark() boolean
        +isEmpty() boolean
        +getPiece() Piece
        +setPiece(Piece) void
    }

    class Piece {
        -color: PlayerColor
        -type: PieceType
        +getColor() PlayerColor
        +getType() PieceType
        +setType(PieceType) void
        +toSymbol() char
    }

    class PieceType {
        <<enumeration>>
        MAN
        +validate(Board, PlayerColor, Position, Position) MoveValidationResult
    }

    class BoardSnapshot {
        <<interface>>
        +pieceAt(int, int) char
        +serialize() String
    }

    class ArrayBoardSnapshot {
        -grid: char[][]
        +pieceAt(int, int) char
        +serialize() String
    }

    class PlayerColor {
        <<enumeration>>
        WHITE
        BLACK
    }

    class Position {
        -row: int
        -col: int
        +fromNotation(String)$ Position
        +toNotation() String
    }

    class Move {
        -from: Position
        -to: Position
        +fromNotation(String)$ Move
    }

    class MoveResult {
        -valid: boolean
        -board: BoardSnapshot
        -nextTurn: PlayerColor
        -reason: String
        +valid(BoardSnapshot, PlayerColor)$ MoveResult
        +invalid(String)$ MoveResult
    }

    %% --- Relacje sieciowe ---
    CheckersServer ..> GameSession : creates
    CheckersServer ..> ClientConnection : creates
    CheckersServer ..> CheckersEngine : instantiates
    GameSession --> GameEngine : delegates rules
    GameSession --> ClientConnection : manages 2 players
    GameSession ..> Move : parses
    GameSession ..> MoveResult : handles
    CheckersClient ..> ConsoleBoardRenderer : formats board
    CheckersClient --> PlayerColor
    CheckersClient ..> ClientConnection : TCP socket

    %% --- Relacje silnika ---
    GameEngine <|.. CheckersEngine
    BoardSnapshot <|.. ArrayBoardSnapshot
    CheckersEngine *-- Board
    CheckersEngine *-- MoveValidator
    CheckersEngine --> PlayerColor : currentTurn
    CheckersEngine ..> ArrayBoardSnapshot : creates
    CheckersEngine ..> MoveResult : returns
    Board *-- Field : 64 fields
    Field o-- Piece : 0..1
    Piece --> PlayerColor
    Piece --> PieceType
    MoveValidator ..> Board
    MoveValidator ..> PieceType
    ArrayBoardSnapshot ..> Board
    Move *-- Position : from and to
    MoveResult o-- BoardSnapshot
```
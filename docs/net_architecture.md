# Architektura warstwy sieciowej (`com.checkers.net`)

Dokument opisuje strukturę klas oraz przepływ komunikacji klient–serwer po gniazdach TCP w Iteracji 1.

## 1. Diagram klas

```mermaid
classDiagram
    class GameEngine {
        <<interface>>
        +startNewGame() void
        +getCurrentTurn() PlayerColor
        +getBoardSnapshot() BoardSnapshot
        +applyMove(PlayerColor, Move) MoveResult
    }

    class BoardSnapshot {
        <<interface>>
        +pieceAt(int row, int col) char
        +serialize() String
    }

    class StubGameEngine {
        -currentTurn: PlayerColor
        -grid: char[][]
        +startNewGame() void
        +getCurrentTurn() PlayerColor
        +getBoardSnapshot() BoardSnapshot
        +applyMove(PlayerColor, Move) MoveResult
    }

    class CheckersServer {
        -port: int
        -engineSupplier: Supplier~GameEngine~
        -pool: ExecutorService
        +start() void
        -listenClient(GameSession, PlayerColor, ClientConnection) void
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
    }

    class ConsoleBoardRenderer {
        +render(String)$ String
    }

    GameEngine <|.. StubGameEngine
    GameEngine ..> BoardSnapshot : returns
    CheckersServer --> GameSession : creates
    CheckersServer ..> GameEngine : uses Supplier
    GameSession --> GameEngine : delegates rules
    GameSession --> ClientConnection : manages 2 players
    CheckersClient ..> ConsoleBoardRenderer : formats board
    CheckersClient ..> ClientConnection : TCP socket
```

## 2. Diagram sekwencji (połączenie i wykonanie ruchu)

```mermaid
sequenceDiagram
    actor White as Klient (WHITE)
    actor Black as Klient (BLACK)
    participant Server as CheckersServer
    participant Session as GameSession
    participant Engine as GameEngine

    White->>Server: Socket connect
    Server-->>White: WELCOME WHITE
    Server-->>White: WAITING

    Black->>Server: Socket connect
    Server->>Session: new GameSession(engine, white, black)
    Session->>Engine: startNewGame()
    Session-->>White: START WHITE <board>
    Session-->>Black: START WHITE <board>

    White->>Session: MOVE A3-B4
    Session->>Engine: applyMove(WHITE, A3-B4)
    Engine-->>Session: MoveResult.valid(board, BLACK)
    Session-->>White: STATE BLACK <board>
    Session-->>Black: STATE BLACK <board>
```
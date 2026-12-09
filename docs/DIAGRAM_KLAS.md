classDiagram
    direction TB

    namespace com_checkers_net {
        class CheckersServer {
            -int port
            -Supplier~GameEngine~ engineSupplier
            -ExecutorService pool
            -ServerSocket serverSocket
            +CheckersServer(int port, Supplier~GameEngine~ engineSupplier)
            +start() void
            +stop() void
            -listenClient(GameSession session, PlayerColor color, ClientConnection conn) void
            +main(String[] args)$ void
        }

        class GameSession {
            -GameEngine engine
            -ClientConnection whitePlayer
            -ClientConnection blackPlayer
            -Object lock
            -boolean closed
            +GameSession(GameEngine engine, ClientConnection whitePlayer, ClientConnection blackPlayer)
            +start() void
            +handleCommand(PlayerColor player, String line) void
            +handleDisconnect(PlayerColor disconnectedPlayer) void
            -sendTo(PlayerColor player, String message) void
        }

        class ClientConnection {
            -Socket socket
            -BufferedReader in
            -PrintWriter out
            -Object sendLock
            +ClientConnection(Socket socket)
            +readLine() String
            +send(String message) void
            +close() void
        }

        class CheckersClient {
            -String host
            -int port
            -PlayerColor myColor
            -PlayerColor currentTurn
            +CheckersClient(String host, int port)
            +start() void
            -listenToServer(BufferedReader serverIn) void
            -handleServerMessage(String line) void
            -printTurnPrompt() void
            +main(String[] args)$ void
        }

        class ConsoleBoardRenderer {
            <<Utility>>
            +render(String serializedBoard)$ String
        }
    }

    namespace com_checkers_core {
        class GameEngine {
            <<interface>>
            +startNewGame() void
            +getCurrentTurn() PlayerColor
            +getBoardSnapshot() BoardSnapshot
            +applyMove(PlayerColor player, Move move) MoveResult
        }

        class CheckersEngine {
            <<Facade>>
            -Board board
            -MoveValidator moveValidator
            -PlayerColor currentTurn
            +CheckersEngine()
            +CheckersEngine(Board customBoard, PlayerColor startingTurn)
            +startNewGame() void
            +getCurrentTurn() PlayerColor
            +getBoardSnapshot() BoardSnapshot
            +applyMove(PlayerColor player, Move move) MoveResult
        }

        class MoveValidator {
            +validate(Board board, PlayerColor currentTurn, PlayerColor player, Move move) MoveValidationResult
        }

        class Board {
            <<Information Expert>>
            +int SIZE$
            -Field[][] fields
            +setupInitialPieces() void
            +clear() void
            +isWithinBounds(int row, int col) boolean
            +isDarkSquare(int row, int col) boolean
            +isEmpty(int row, int col) boolean
            +hasPieceOfColor(int row, int col, PlayerColor color) boolean
            +getPieceAt(int row, int col) Piece
            +placePiece(int row, int col, Piece piece) void
            +removePiece(int row, int col) void
            +movePiece(Position from, Position to) void
        }

        class Field {
            -int row
            -int col
            -boolean dark
            -Piece piece
            +isDark() boolean
            +isEmpty() boolean
            +getPiece() Piece
            +setPiece(Piece piece) void
        }

        class Piece {
            -PlayerColor color
            -PieceType type
            +getColor() PlayerColor
            +getType() PieceType
            +setType(PieceType type) void
            +toSymbol() char
        }

        class PieceType {
            <<enumeration / Strategy>>
            MAN
            +validate(Board board, PlayerColor player, Position from, Position to)* MoveValidationResult
        }

        class BoardSnapshot {
            <<interface>>
            +pieceAt(int row, int col) char
            +serialize() String
        }

        class ArrayBoardSnapshot {
            <<Snapshot>>
            -char[][] grid
            +ArrayBoardSnapshot(Board board)
            +pieceAt(int row, int col) char
            +serialize() String
        }

        class PlayerColor {
            <<enumeration>>
            WHITE
            BLACK
        }

        class Position {
            -int row
            -int col
            +fromNotation(String notation)$ Position
            +toNotation() String
        }

        class Move {
            -Position from
            -Position to
            +fromNotation(String moveText)$ Move
        }

        class MoveResult {
            -boolean valid
            -BoardSnapshot board
            -PlayerColor nextTurn
            -String reason
            +valid(BoardSnapshot board, PlayerColor nextTurn)$ MoveResult
            +invalid(String reason)$ MoveResult
        }
    }

    %% Relacje sieciowe
    CheckersServer ..> GameSession : creates
    CheckersServer ..> ClientConnection : creates
    CheckersServer ..> CheckersEngine : instantiates in main()
    GameSession --> "1" GameEngine : uses interface
    GameSession --> "2" ClientConnection : white & black
    GameSession ..> Move : parses notation
    GameSession ..> MoveResult : handles
    CheckersClient ..> ConsoleBoardRenderer : renders board
    CheckersClient --> PlayerColor
    CheckersClient ..> ClientConnection : TCP socket

    %% Relacje silnika
    CheckersEngine ..|> GameEngine
    CheckersEngine *-- "1" Board
    CheckersEngine *-- "1" MoveValidator
    CheckersEngine --> PlayerColor : currentTurn
    CheckersEngine ..> ArrayBoardSnapshot : creates
    CheckersEngine ..> MoveResult : returns
    Board *-- "64" Field
    Field o-- "0..1" Piece
    Piece --> PlayerColor
    Piece --> PieceType
    MoveValidator ..> Board
    MoveValidator ..> PieceType
    ArrayBoardSnapshot ..|> BoardSnapshot
    ArrayBoardSnapshot ..> Board
    Move *-- "2" Position
    MoveResult o-- "0..1" BoardSnapshot
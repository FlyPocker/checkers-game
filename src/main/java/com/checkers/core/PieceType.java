package com.checkers.core;

public enum PieceType {
    MAN {
        @Override
        public MoveValidationResult validate(Board board, PlayerColor player, Position from, Position to) {
            int dRow = to.getRow() - from.getRow();
            int dCol = to.getCol() - from.getCol();
            int absRow = Math.abs(dRow);
            int absCol = Math.abs(dCol);

            if (absRow != absCol) {
                return MoveValidationResult.rejected("Ruch musi odbywać się po przekątnej");
            }

            // Zwykły ruch
            if (absRow == 1) {
                int forwardDirection = (player == PlayerColor.WHITE) ? 1 : -1;
                if (dRow != forwardDirection) {
                    return MoveValidationResult.rejected("Zwykły pion może poruszać się bez bicia wyłącznie do przodu");
                }
                return MoveValidationResult.acceptedMove();
            }

            // Bicie pojedyncze
            if (absRow == 2) {
                int midRow = (from.getRow() + to.getRow()) / 2;
                int midCol = (from.getCol() + to.getCol()) / 2;
                Piece jumpedPiece = board.getPieceAt(midRow, midCol);

                if (jumpedPiece == null) {
                    return MoveValidationResult.rejected("Brak piona przeciwnika do zbicia na polu pośrednim");
                }
                if (jumpedPiece.getColor() == player) {
                    return MoveValidationResult.rejected("Nie można przeskoczyć własnego piona");
                }
                return MoveValidationResult.acceptedCapture(new Position(midRow, midCol));
            }

            return MoveValidationResult.rejected("Zwykły pion może przesunąć się o 1 pole lub wykonać pojedyncze bicie o 2 pola");
        }
    };

    public abstract MoveValidationResult validate(Board board, PlayerColor player, Position from, Position to);

    public static class MoveValidationResult {
        private final boolean valid;
        private final Position capturedPosition;
        private final String errorMessage;

        private MoveValidationResult(boolean valid, Position capturedPosition, String errorMessage) {
            this.valid = valid;
            this.capturedPosition = capturedPosition;
            this.errorMessage = errorMessage;
        }

        public static MoveValidationResult acceptedMove() {
            return new MoveValidationResult(true, null, null);
        }

        public static MoveValidationResult acceptedCapture(Position capturedPosition) {
            return new MoveValidationResult(true, capturedPosition, null);
        }

        public static MoveValidationResult rejected(String errorMessage) {
            return new MoveValidationResult(false, null, errorMessage);
        }

        public boolean isValid() {
            return valid;
        }

        public Position getCapturedPosition() {
            return capturedPosition;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }
}
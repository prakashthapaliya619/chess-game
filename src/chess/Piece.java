package chess;

public enum Piece {
    WHITE_KING, WHITE_QUEEN, WHITE_ROOK, WHITE_BISHOP, WHITE_KNIGHT, WHITE_PAWN,
    BLACK_KING, BLACK_QUEEN, BLACK_ROOK, BLACK_BISHOP, BLACK_KNIGHT, BLACK_PAWN,
    NONE;

    public boolean isWhite() {
        return name().startsWith("WHITE");
    }

    public boolean isBlack() {
        return name().startsWith("BLACK");
    }

    public boolean isEmpty() {
        return this == NONE;
    }

    public String getSymbol() {
        return switch (this) {
            case WHITE_KING   -> "\u2654";
            case WHITE_QUEEN  -> "\u2655";
            case WHITE_ROOK   -> "\u2656";
            case WHITE_BISHOP -> "\u2657";
            case WHITE_KNIGHT -> "\u2658";
            case WHITE_PAWN   -> "\u2659";
            case BLACK_KING   -> "\u265A";
            case BLACK_QUEEN  -> "\u265B";
            case BLACK_ROOK   -> "\u265C";
            case BLACK_BISHOP -> "\u265D";
            case BLACK_KNIGHT -> "\u265E";
            case BLACK_PAWN   -> "\u265F";
            default           -> "";
        };
    }
}

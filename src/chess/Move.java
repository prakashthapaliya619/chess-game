package chess;

public class Move {
    public final int fromRow, fromCol, toRow, toCol;
    public final Piece piece;
    public final Piece captured;
    public final boolean isCastling;
    public final boolean isEnPassant;
    public final Piece promotion;

    public Move(int fromRow, int fromCol, int toRow, int toCol, Piece piece, Piece captured) {
        this(fromRow, fromCol, toRow, toCol, piece, captured, false, false, null);
    }

    public Move(int fromRow, int fromCol, int toRow, int toCol, Piece piece, Piece captured,
                boolean isCastling, boolean isEnPassant, Piece promotion) {
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;
        this.piece = piece;
        this.captured = captured;
        this.isCastling = isCastling;
        this.isEnPassant = isEnPassant;
        this.promotion = promotion;
    }

    @Override
    public String toString() {
        char[] cols = {'a','b','c','d','e','f','g','h'};
        String from = "" + cols[fromCol] + (8 - fromRow);
        String to   = "" + cols[toCol]   + (8 - toRow);
        return piece.getSymbol() + from + "-" + to;
    }
}

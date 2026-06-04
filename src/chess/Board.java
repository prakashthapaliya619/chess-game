package chess;

import java.util.ArrayList;
import java.util.List;

public class Board {
    private Piece[][] grid = new Piece[8][8];

    // Castling rights
    private boolean whiteKingMoved = false, blackKingMoved = false;
    private boolean whiteRookAMoved = false, whiteRookHMoved = false;
    private boolean blackRookAMoved = false, blackRookHMoved = false;

    // En passant target square (-1 if none)
    private int enPassantRow = -1, enPassantCol = -1;

    // Move history
    private List<Move> moveHistory = new ArrayList<>();

    public Board() {
        initBoard();
    }

    private void initBoard() {
        // Black pieces
        grid[0] = new Piece[]{Piece.BLACK_ROOK, Piece.BLACK_KNIGHT, Piece.BLACK_BISHOP,
                               Piece.BLACK_QUEEN, Piece.BLACK_KING, Piece.BLACK_BISHOP,
                               Piece.BLACK_KNIGHT, Piece.BLACK_ROOK};
        for (int c = 0; c < 8; c++) grid[1][c] = Piece.BLACK_PAWN;

        // Empty
        for (int r = 2; r < 6; r++)
            for (int c = 0; c < 8; c++)
                grid[r][c] = Piece.NONE;

        // White pieces
        for (int c = 0; c < 8; c++) grid[6][c] = Piece.WHITE_PAWN;
        grid[7] = new Piece[]{Piece.WHITE_ROOK, Piece.WHITE_KNIGHT, Piece.WHITE_BISHOP,
                               Piece.WHITE_QUEEN, Piece.WHITE_KING, Piece.WHITE_BISHOP,
                               Piece.WHITE_KNIGHT, Piece.WHITE_ROOK};
    }

    public Piece get(int row, int col) {
        return grid[row][col];
    }

    public Piece[][] getGrid() { return grid; }

    public List<Move> getMoveHistory() { return moveHistory; }

    // ─────────────────────────────────────────────────────────
    //  Move generation
    // ─────────────────────────────────────────────────────────

    public List<Move> getLegalMoves(int row, int col) {
        List<Move> pseudo = getPseudoMoves(row, col);
        List<Move> legal  = new ArrayList<>();
        Piece p = grid[row][col];
        for (Move m : pseudo) {
            if (!leavesKingInCheck(m, p.isWhite())) legal.add(m);
        }
        return legal;
    }

    private List<Move> getPseudoMoves(int row, int col) {
        Piece p = grid[row][col];
        List<Move> moves = new ArrayList<>();
        if (p == null || p == Piece.NONE) return moves;

        switch (p) {
            case WHITE_PAWN -> addPawnMoves(moves, row, col, true);
            case BLACK_PAWN -> addPawnMoves(moves, row, col, false);
            case WHITE_KNIGHT, BLACK_KNIGHT -> addKnightMoves(moves, row, col, p.isWhite());
            case WHITE_BISHOP, BLACK_BISHOP -> addSlidingMoves(moves, row, col, p.isWhite(), false, true);
            case WHITE_ROOK,   BLACK_ROOK   -> addSlidingMoves(moves, row, col, p.isWhite(), true, false);
            case WHITE_QUEEN,  BLACK_QUEEN  -> addSlidingMoves(moves, row, col, p.isWhite(), true, true);
            case WHITE_KING,   BLACK_KING   -> addKingMoves(moves, row, col, p.isWhite());
        }
        return moves;
    }

    private void addPawnMoves(List<Move> moves, int r, int c, boolean isWhite) {
        int dir = isWhite ? -1 : 1;
        int startRow = isWhite ? 6 : 1;
        Piece pawn = isWhite ? Piece.WHITE_PAWN : Piece.BLACK_PAWN;

        // One step forward
        if (inBounds(r + dir, c) && grid[r + dir][c] == Piece.NONE) {
            addPawnMove(moves, r, c, r + dir, c, pawn, Piece.NONE, isWhite);
            // Two steps from start
            if (r == startRow && grid[r + 2 * dir][c] == Piece.NONE)
                moves.add(new Move(r, c, r + 2 * dir, c, pawn, Piece.NONE));
        }
        // Captures
        for (int dc : new int[]{-1, 1}) {
            int nr = r + dir, nc = c + dc;
            if (!inBounds(nr, nc)) continue;
            if (!grid[nr][nc].isEmpty() && grid[nr][nc].isWhite() != isWhite)
                addPawnMove(moves, r, c, nr, nc, pawn, grid[nr][nc], isWhite);
            // En passant
            if (nr == enPassantRow && nc == enPassantCol)
                moves.add(new Move(r, c, nr, nc, pawn, isWhite ? Piece.BLACK_PAWN : Piece.WHITE_PAWN,
                        false, true, null));
        }
    }

    private void addPawnMove(List<Move> moves, int fr, int fc, int tr, int tc,
                              Piece pawn, Piece cap, boolean isWhite) {
        int promRow = isWhite ? 0 : 7;
        if (tr == promRow) {
            moves.add(new Move(fr, fc, tr, tc, pawn, cap, false, false,
                    isWhite ? Piece.WHITE_QUEEN  : Piece.BLACK_QUEEN));
            moves.add(new Move(fr, fc, tr, tc, pawn, cap, false, false,
                    isWhite ? Piece.WHITE_ROOK   : Piece.BLACK_ROOK));
            moves.add(new Move(fr, fc, tr, tc, pawn, cap, false, false,
                    isWhite ? Piece.WHITE_BISHOP : Piece.BLACK_BISHOP));
            moves.add(new Move(fr, fc, tr, tc, pawn, cap, false, false,
                    isWhite ? Piece.WHITE_KNIGHT : Piece.BLACK_KNIGHT));
        } else {
            moves.add(new Move(fr, fc, tr, tc, pawn, cap));
        }
    }

    private void addKnightMoves(List<Move> moves, int r, int c, boolean isWhite) {
        int[][] deltas = {{-2,-1},{-2,1},{-1,-2},{-1,2},{1,-2},{1,2},{2,-1},{2,1}};
        Piece knight = isWhite ? Piece.WHITE_KNIGHT : Piece.BLACK_KNIGHT;
        for (int[] d : deltas) {
            int nr = r + d[0], nc = c + d[1];
            if (!inBounds(nr, nc)) continue;
            Piece t = grid[nr][nc];
            if (t.isEmpty() || t.isWhite() != isWhite)
                moves.add(new Move(r, c, nr, nc, knight, t));
        }
    }

    private void addSlidingMoves(List<Move> moves, int r, int c, boolean isWhite,
                                  boolean rook, boolean bishop) {
        Piece p = grid[r][c];
        int[][] rookDirs   = {{0,1},{0,-1},{1,0},{-1,0}};
        int[][] bishopDirs = {{1,1},{1,-1},{-1,1},{-1,-1}};
        List<int[]> dirs = new ArrayList<>();
        if (rook)   for (int[] d : rookDirs)   dirs.add(d);
        if (bishop) for (int[] d : bishopDirs) dirs.add(d);

        for (int[] d : dirs) {
            int nr = r + d[0], nc = c + d[1];
            while (inBounds(nr, nc)) {
                Piece t = grid[nr][nc];
                if (t.isEmpty()) {
                    moves.add(new Move(r, c, nr, nc, p, Piece.NONE));
                } else {
                    if (t.isWhite() != isWhite)
                        moves.add(new Move(r, c, nr, nc, p, t));
                    break;
                }
                nr += d[0]; nc += d[1];
            }
        }
    }

    private void addKingMoves(List<Move> moves, int r, int c, boolean isWhite) {
        Piece king = isWhite ? Piece.WHITE_KING : Piece.BLACK_KING;
        for (int dr = -1; dr <= 1; dr++) for (int dc = -1; dc <= 1; dc++) {
            if (dr == 0 && dc == 0) continue;
            int nr = r + dr, nc = c + dc;
            if (!inBounds(nr, nc)) continue;
            Piece t = grid[nr][nc];
            if (t.isEmpty() || t.isWhite() != isWhite)
                moves.add(new Move(r, c, nr, nc, king, t));
        }
        // Castling
        if (isWhite && !whiteKingMoved && r == 7 && c == 4) {
            // Kingside
            if (!whiteRookHMoved && grid[7][5] == Piece.NONE && grid[7][6] == Piece.NONE
                    && !isSquareAttacked(7, 4, false) && !isSquareAttacked(7, 5, false) && !isSquareAttacked(7, 6, false))
                moves.add(new Move(7, 4, 7, 6, king, Piece.NONE, true, false, null));
            // Queenside
            if (!whiteRookAMoved && grid[7][3] == Piece.NONE && grid[7][2] == Piece.NONE && grid[7][1] == Piece.NONE
                    && !isSquareAttacked(7, 4, false) && !isSquareAttacked(7, 3, false) && !isSquareAttacked(7, 2, false))
                moves.add(new Move(7, 4, 7, 2, king, Piece.NONE, true, false, null));
        }
        if (!isWhite && !blackKingMoved && r == 0 && c == 4) {
            if (!blackRookHMoved && grid[0][5] == Piece.NONE && grid[0][6] == Piece.NONE
                    && !isSquareAttacked(0, 4, true) && !isSquareAttacked(0, 5, true) && !isSquareAttacked(0, 6, true))
                moves.add(new Move(0, 4, 0, 6, king, Piece.NONE, true, false, null));
            if (!blackRookAMoved && grid[0][3] == Piece.NONE && grid[0][2] == Piece.NONE && grid[0][1] == Piece.NONE
                    && !isSquareAttacked(0, 4, true) && !isSquareAttacked(0, 3, true) && !isSquareAttacked(0, 2, true))
                moves.add(new Move(0, 4, 0, 2, king, Piece.NONE, true, false, null));
        }
    }

    // ─────────────────────────────────────────────────────────
    //  Apply / Undo move
    // ─────────────────────────────────────────────────────────

    public void applyMove(Move m) {
        enPassantRow = -1; enPassantCol = -1;

        if (m.isEnPassant) {
            int captureRow = m.piece.isWhite() ? m.toRow + 1 : m.toRow - 1;
            grid[captureRow][m.toCol] = Piece.NONE;
        }

        if (m.isCastling) {
            if (m.toCol == 6) { // Kingside
                grid[m.fromRow][5] = grid[m.fromRow][7];
                grid[m.fromRow][7] = Piece.NONE;
            } else { // Queenside
                grid[m.fromRow][3] = grid[m.fromRow][0];
                grid[m.fromRow][0] = Piece.NONE;
            }
        }

        // Set en passant target
        if ((m.piece == Piece.WHITE_PAWN || m.piece == Piece.BLACK_PAWN)
                && Math.abs(m.toRow - m.fromRow) == 2) {
            enPassantRow = (m.fromRow + m.toRow) / 2;
            enPassantCol = m.fromCol;
        }

        grid[m.toRow][m.toCol] = (m.promotion != null) ? m.promotion : m.piece;
        grid[m.fromRow][m.fromCol] = Piece.NONE;

        // Update castling flags
        if (m.piece == Piece.WHITE_KING) whiteKingMoved = true;
        if (m.piece == Piece.BLACK_KING) blackKingMoved = true;
        if (m.piece == Piece.WHITE_ROOK && m.fromRow == 7) {
            if (m.fromCol == 0) whiteRookAMoved = true;
            if (m.fromCol == 7) whiteRookHMoved = true;
        }
        if (m.piece == Piece.BLACK_ROOK && m.fromRow == 0) {
            if (m.fromCol == 0) blackRookAMoved = true;
            if (m.fromCol == 7) blackRookHMoved = true;
        }

        moveHistory.add(m);
    }

    // ─────────────────────────────────────────────────────────
    //  Check detection
    // ─────────────────────────────────────────────────────────

    public boolean isInCheck(boolean white) {
        int[] kingPos = findKing(white);
        if (kingPos == null) return false;
        return isSquareAttacked(kingPos[0], kingPos[1], !white);
    }

    public boolean isSquareAttacked(int row, int col, boolean byWhite) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = grid[r][c];
                if (p.isEmpty() || p.isWhite() != byWhite) continue;
                List<Move> pseudo = getPseudoMoves(r, c);
                for (Move m : pseudo)
                    if (m.toRow == row && m.toCol == col) return true;
            }
        }
        return false;
    }

    private boolean leavesKingInCheck(Move m, boolean white) {
        // Simulate move
        Piece savedFrom = grid[m.fromRow][m.fromCol];
        Piece savedTo   = grid[m.toRow][m.toCol];
        int savedEPR = enPassantRow, savedEPC = enPassantCol;
        Piece savedEPPiece = Piece.NONE;
        int epCaptureRow = -1;

        if (m.isEnPassant) {
            epCaptureRow = white ? m.toRow + 1 : m.toRow - 1;
            savedEPPiece = grid[epCaptureRow][m.toCol];
            grid[epCaptureRow][m.toCol] = Piece.NONE;
        }

        grid[m.toRow][m.toCol] = (m.promotion != null) ? m.promotion : m.piece;
        grid[m.fromRow][m.fromCol] = Piece.NONE;

        // Castling: move rook too
        Piece savedRook = Piece.NONE; int rookFrom = -1, rookTo = -1;
        if (m.isCastling) {
            if (m.toCol == 6) { rookFrom = 7; rookTo = 5; }
            else              { rookFrom = 0; rookTo = 3; }
            savedRook = grid[m.fromRow][rookFrom];
            grid[m.fromRow][rookTo]   = savedRook;
            grid[m.fromRow][rookFrom] = Piece.NONE;
        }

        boolean inCheck = isInCheck(white);

        // Restore
        grid[m.fromRow][m.fromCol] = savedFrom;
        grid[m.toRow][m.toCol]     = savedTo;
        enPassantRow = savedEPR; enPassantCol = savedEPC;
        if (m.isEnPassant) grid[epCaptureRow][m.toCol] = savedEPPiece;
        if (m.isCastling) {
            grid[m.fromRow][rookFrom] = savedRook;
            grid[m.fromRow][rookTo]   = Piece.NONE;
        }

        return inCheck;
    }

    public boolean hasAnyLegalMoves(boolean white) {
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++) {
                Piece p = grid[r][c];
                if (!p.isEmpty() && p.isWhite() == white && !getLegalMoves(r, c).isEmpty())
                    return true;
            }
        return false;
    }

    public boolean isCheckmate(boolean white) {
        return isInCheck(white) && !hasAnyLegalMoves(white);
    }

    public boolean isStalemate(boolean white) {
        return !isInCheck(white) && !hasAnyLegalMoves(white);
    }

    private int[] findKing(boolean white) {
        Piece king = white ? Piece.WHITE_KING : Piece.BLACK_KING;
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                if (grid[r][c] == king) return new int[]{r, c};
        return null;
    }

    private boolean inBounds(int r, int c) {
        return r >= 0 && r < 8 && c >= 0 && c < 8;
    }

    public int getEnPassantRow() { return enPassantRow; }
    public int getEnPassantCol() { return enPassantCol; }
}

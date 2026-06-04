package chess;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class ChessGame extends JFrame {

    // ── Palette ──────────────────────────────────────────────
    private static final Color CLR_LIGHT      = new Color(0xF0D9B5);
    private static final Color CLR_DARK       = new Color(0xB58863);
    private static final Color CLR_SELECT     = new Color(0x829769);   // selected square
    private static final Color CLR_LEGAL      = new Color(0x0000003A, true); // dot overlay
    private static final Color CLR_LEGAL_CAP  = new Color(0x0000003A, true);
    private static final Color CLR_CHECK      = new Color(0xFF000088, true);
    private static final Color CLR_LAST_FROM  = new Color(0xCDD88A90, true);
    private static final Color CLR_LAST_TO    = new Color(0xCDD88A90, true);
    private static final Color CLR_BG         = new Color(0x302E2C);
    private static final Color CLR_PANEL      = new Color(0x272522);
    private static final Color CLR_TEXT       = new Color(0xEEEEDD);
    private static final Color CLR_COORD      = new Color(0xB58863);
    private static final Color CLR_COORD_DARK = new Color(0xF0D9B5);
    private static final Color CLR_BTN        = new Color(0x4E9E6C);
    private static final Color CLR_BTN_HOV    = new Color(0x5EBE80);

    private static final int SQUARE = 78;
    private static final int BOARD_SIZE = SQUARE * 8;

    private Board board;
    private boolean whiteTurn = true;
    private int selRow = -1, selCol = -1;
    private List<Move> legalMoves = new ArrayList<>();

    private BoardPanel boardPanel;
    private JLabel statusLabel;
    private JTextArea moveLog;
    private int moveNumber = 1;

    public ChessGame() {
        board = new Board();
        buildUI();
        updateStatus();
    }

    // ─────────────────────────────────────────────────────────
    //  UI Construction
    // ─────────────────────────────────────────────────────────

    private void buildUI() {
        setTitle("Chess");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(CLR_BG);
        setLayout(new BorderLayout(16, 16));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(16, 16, 16, 16));

        boardPanel = new BoardPanel();
        add(boardPanel, BorderLayout.CENTER);
        add(buildSidePanel(), BorderLayout.EAST);

        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildSidePanel() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(200, BOARD_SIZE));
        panel.setBackground(CLR_PANEL);
        panel.setLayout(new BorderLayout(0, 12));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Title
        JLabel title = new JLabel("CHESS", SwingConstants.CENTER);
        title.setFont(new Font("Georgia", Font.BOLD, 22));
        title.setForeground(CLR_TEXT);
        panel.add(title, BorderLayout.NORTH);

        // Status
        statusLabel = new JLabel("White to move", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        statusLabel.setForeground(new Color(0xAAAAAA));
        statusLabel.setBorder(new EmptyBorder(0, 0, 4, 0));

        // Move log
        moveLog = new JTextArea();
        moveLog.setEditable(false);
        moveLog.setBackground(new Color(0x1E1C1A));
        moveLog.setForeground(new Color(0xCCCCCC));
        moveLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        moveLog.setBorder(new EmptyBorder(6, 6, 6, 6));
        JScrollPane scroll = new JScrollPane(moveLog);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0x444444)));
        scroll.setPreferredSize(new Dimension(176, 300));

        // Buttons
        JButton newGame = styledButton("New Game");
        newGame.addActionListener(e -> newGame());

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        center.add(statusLabel, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(1, 1, 0, 6));
        bottom.setOpaque(false);
        bottom.add(newGame);

        panel.add(center, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JButton styledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(CLR_BTN);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(CLR_BTN_HOV); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(CLR_BTN); }
        });
        return btn;
    }

    // ─────────────────────────────────────────────────────────
    //  Game Logic
    // ─────────────────────────────────────────────────────────

    private void handleClick(int row, int col) {
        Piece clicked = board.get(row, col);

        // If a piece is already selected
        if (selRow != -1) {
            // Try to make a move
            Move found = legalMoves.stream()
                .filter(m -> m.toRow == row && m.toCol == col)
                .findFirst().orElse(null);

            if (found != null) {
                if (found.promotion != null && found.piece == (whiteTurn ? Piece.WHITE_PAWN : Piece.BLACK_PAWN)) {
                    found = handlePromotion(found);
                    if (found == null) { clearSelection(); return; }
                }
                executeMove(found);
                return;
            }
        }

        // Select new piece
        if (!clicked.isEmpty() && clicked.isWhite() == whiteTurn) {
            selRow = row; selCol = col;
            legalMoves = board.getLegalMoves(row, col);
        } else {
            clearSelection();
        }
        boardPanel.repaint();
    }

    private Move handlePromotion(Move template) {
        // Collect all promotion options for this target square
        List<Move> promos = legalMoves.stream()
            .filter(m -> m.toRow == template.toRow && m.toCol == template.toCol && m.promotion != null)
            .toList();
        if (promos.isEmpty()) return template;

        String[] options = promos.stream().map(m -> m.promotion.getSymbol() + " " +
            m.promotion.name().replaceAll("WHITE_|BLACK_","")).toArray(String[]::new);
        int choice = JOptionPane.showOptionDialog(this, "Promote pawn to:", "Promotion",
            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        return (choice >= 0) ? promos.get(choice) : null;
    }

    private void executeMove(Move m) {
        boolean wasWhite = whiteTurn;
        board.applyMove(m);
        logMove(m, wasWhite);
        whiteTurn = !whiteTurn;
        clearSelection();
        updateStatus();
        boardPanel.repaint();
    }

    private void logMove(Move m, boolean wasWhite) {
        String prefix = wasWhite ? moveNumber + ". " : "   ... ";
        moveLog.append(prefix + m + "\n");
        if (!wasWhite) moveNumber++;
        // Scroll to bottom
        moveLog.setCaretPosition(moveLog.getDocument().getLength());
    }

    private void clearSelection() {
        selRow = -1; selCol = -1; legalMoves.clear();
    }

    private void updateStatus() {
        boolean inCheck = board.isInCheck(whiteTurn);
        if (board.isCheckmate(whiteTurn)) {
            String winner = whiteTurn ? "Black" : "White";
            statusLabel.setText(winner + " wins! Checkmate");
            statusLabel.setForeground(new Color(0xFFAA44));
            JOptionPane.showMessageDialog(this, winner + " wins by checkmate!", "Game Over",
                JOptionPane.INFORMATION_MESSAGE);
        } else if (board.isStalemate(whiteTurn)) {
            statusLabel.setText("Stalemate – Draw");
            statusLabel.setForeground(new Color(0xFFAA44));
            JOptionPane.showMessageDialog(this, "Stalemate – it's a draw!", "Game Over",
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            String turn = whiteTurn ? "White" : "Black";
            statusLabel.setText(turn + " to move" + (inCheck ? " (Check!)" : ""));
            statusLabel.setForeground(inCheck ? new Color(0xFF6666) : new Color(0xAAAAAA));
        }
    }

    private void newGame() {
        board = new Board();
        whiteTurn = true;
        moveNumber = 1;
        clearSelection();
        moveLog.setText("");
        statusLabel.setForeground(new Color(0xAAAAAA));
        updateStatus();
        boardPanel.repaint();
    }

    // ─────────────────────────────────────────────────────────
    //  Board Panel
    // ─────────────────────────────────────────────────────────

    class BoardPanel extends JPanel {
        private static final int COORD_MARGIN = 20;
        private static final int TOTAL = BOARD_SIZE + COORD_MARGIN;

        BoardPanel() {
            setPreferredSize(new Dimension(TOTAL, TOTAL));
            setBackground(CLR_BG);
            addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    int c = (e.getX() - COORD_MARGIN) / SQUARE;
                    int r = (e.getY()) / SQUARE;
                    if (r >= 0 && r < 8 && c >= 0 && c < 8) handleClick(r, c);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Move lastMove = board.getMoveHistory().isEmpty() ? null :
                            board.getMoveHistory().get(board.getMoveHistory().size() - 1);

            int[] kingCheckPos = board.isInCheck(whiteTurn) ? findKingPos(whiteTurn) : null;

            // Draw squares
            for (int r = 0; r < 8; r++) {
                for (int c = 0; c < 8; c++) {
                    int px = COORD_MARGIN + c * SQUARE;
                    int py = r * SQUARE;

                    // Base color
                    boolean light = (r + c) % 2 == 0;
                    g.setColor(light ? CLR_LIGHT : CLR_DARK);
                    g.fillRect(px, py, SQUARE, SQUARE);

                    // Last move highlight
                    if (lastMove != null &&
                        ((r == lastMove.fromRow && c == lastMove.fromCol) ||
                         (r == lastMove.toRow   && c == lastMove.toCol))) {
                        g.setColor(light ? CLR_LAST_FROM : CLR_LAST_TO);
                        g.fillRect(px, py, SQUARE, SQUARE);
                    }

                    // Selection highlight
                    if (r == selRow && c == selCol) {
                        g.setColor(CLR_SELECT);
                        g.fillRect(px, py, SQUARE, SQUARE);
                    }

                    // Check highlight
                    if (kingCheckPos != null && r == kingCheckPos[0] && c == kingCheckPos[1]) {
                        // Gradient-style red overlay
                        g.setColor(new Color(0xFF0000, false));
                        g.setColor(new Color(255, 0, 0, 100));
                        g.fillRect(px, py, SQUARE, SQUARE);
                    }
                }
            }

            // Draw legal move indicators
            for (Move m : legalMoves) {
                int px = COORD_MARGIN + m.toCol * SQUARE;
                int py = m.toRow * SQUARE;
                Piece target = board.get(m.toRow, m.toCol);
                if (target.isEmpty() && !m.isEnPassant) {
                    // Dot
                    g.setColor(new Color(0, 0, 0, 60));
                    int ds = SQUARE / 3;
                    g.fillOval(px + (SQUARE - ds) / 2, py + (SQUARE - ds) / 2, ds, ds);
                } else {
                    // Ring for captures
                    g.setColor(new Color(0, 0, 0, 60));
                    int thick = 6;
                    g.fillOval(px, py, SQUARE, SQUARE);
                    boolean light = (m.toRow + m.toCol) % 2 == 0;
                    g.setColor(light ? CLR_LIGHT : CLR_DARK);
                    g.fillOval(px + thick, py + thick, SQUARE - 2 * thick, SQUARE - 2 * thick);
                }
            }

            // Draw pieces
            Font pieceFont = new Font("Segoe UI Symbol", Font.PLAIN, SQUARE - 12);
            g.setFont(pieceFont);
            FontMetrics fm = g.getFontMetrics();
            for (int r = 0; r < 8; r++) {
                for (int c = 0; c < 8; c++) {
                    Piece p = board.get(r, c);
                    if (p.isEmpty()) continue;
                    int px = COORD_MARGIN + c * SQUARE;
                    int py = r * SQUARE;
                    String sym = p.getSymbol();

                    int tx = px + (SQUARE - fm.stringWidth(sym)) / 2;
                    int ty = py + (SQUARE + fm.getAscent() - fm.getDescent()) / 2 - 2;

                    // Shadow
                    g.setColor(new Color(0, 0, 0, 50));
                    g.drawString(sym, tx + 1, ty + 2);
                    // Main
                    g.setColor(p.isWhite() ? new Color(0xFFFAEC) : new Color(0x1A1A1A));
                    g.drawString(sym, tx, ty);
                }
            }

            // Coordinates
            Font coordFont = new Font("SansSerif", Font.BOLD, 11);
            g.setFont(coordFont);
            char[] files = {'a','b','c','d','e','f','g','h'};
            for (int i = 0; i < 8; i++) {
                boolean light = i % 2 != 0; // bottom row: dark squares have light text
                // Rank numbers (left margin)
                g.setColor(i % 2 == 0 ? CLR_COORD : CLR_COORD_DARK);
                String rank = String.valueOf(8 - i);
                g.drawString(rank, 4, i * SQUARE + SQUARE / 2 + 5);
                // File letters (bottom of board — below last row)
                g.setColor(i % 2 == 0 ? CLR_COORD : CLR_COORD_DARK);
                String file = String.valueOf(files[i]);
                g.drawString(file, COORD_MARGIN + i * SQUARE + SQUARE / 2 - 4, BOARD_SIZE + 14);
            }
        }

        private int[] findKingPos(boolean white) {
            Piece king = white ? Piece.WHITE_KING : Piece.BLACK_KING;
            for (int r = 0; r < 8; r++)
                for (int c = 0; c < 8; c++)
                    if (board.get(r, c) == king) return new int[]{r, c};
            return null;
        }
    }

    // ─────────────────────────────────────────────────────────
    //  Entry Point
    // ─────────────────────────────────────────────────────────

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new ChessGame().setVisible(true);
        });
    }
}

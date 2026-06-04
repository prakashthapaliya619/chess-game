# Java Chess Game

A fully-featured chess game with a Swing GUI.

## Features
- Full chess rules: castling, en passant, pawn promotion
- Legal move highlighting (dots for moves, rings for captures)
- Check / checkmate / stalemate detection
- Last move highlighting
- Move log panel
- New Game button

## How to Run

### Compile
```bash
mkdir out
javac -d out -sourcepath src src/chess/ChessGame.java
```

### Run
```bash
java -cp out chess.ChessGame
```

### Or use an IDE
Import the `src` folder into IntelliJ IDEA, Eclipse, or VS Code with Java extensions.
Set `chess.ChessGame` as the main class and run.

## Files
- `src/chess/Piece.java`    – Piece enum with Unicode symbols
- `src/chess/Move.java`     – Move data class
- `src/chess/Board.java`    – Full chess logic (move gen, check, castling, en passant)
- `src/chess/ChessGame.java`– Swing GUI (board rendering, click handling, side panel)

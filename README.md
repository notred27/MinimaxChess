# Chess

A Java Swing chess game where you play white against a computer opponent. The bot searches ahead with minimax and alpha-beta pruning and scores positions with material values and piece-square tables.

## Features

- Full legal move generation, including castling (no castling out of, through or into check), en passant and pawn promotion with a piece picker
- Check, checkmate, stalemate and threefold-repetition draw detection
- Move hints: hold a piece to see gray dots on the squares it can move to, and rings around pieces it can capture
- Sound effects for moves, captures, castling, check, checkmate and stalemate
- Computer opponent (black):
  - 3-ply minimax search with alpha-beta pruning
  - Capture-first move ordering (most valuable victim, least valuable attacker) so pruning cuts more
  - Evaluation from material (in centipawns) plus piece-square tables, with a separate king table for the endgame
  - Takes a repetition draw when it is losing and avoids one when it is winning

## Running it

Requires a JDK (Java 8 or newer). From the repository root:

```
javac -d out -sourcepath . Driver.java
java -cp out Driver
```

Run it from the repository root: piece images (`Pieces/`) and sounds (`Audio/`) are loaded with relative paths.

## How to play

Press on one of your pieces, drag to the target square and release. Legal destinations are shown while the piece is held. The bot replies automatically after each of your moves.

## Project layout

| Path | What it is |
|---|---|
| `Driver.java` | Entry point; opens the game window |
| `BetterGUI.java` | Board drawing, mouse input, promotion dialog, sounds, game-over dialogs |
| `GameEngine.java` | Applies moves to the game, including castling and promotion |
| `State.java` | Board state, legal move generation, check / checkmate / stalemate |
| `PieceClass/` | Piece classes and their move rules, plus `Move` and `Location` |
| `BetterAdSearch.java` | The current bot: alpha-beta search, move ordering and evaluation |
| `AdversarialSearch.java` | An earlier bot that mixes several heuristics, including the neural network |
| `AITurn.java` | Interface for anything that can take a turn |
| `learn/` | A small feed-forward neural network library and the code used to train a position classifier |
| `chessData/` | PGN game data and FEN extracts used to build the training set |

## Known limitations

- No draws by the 50-move rule or insufficient material (apart from king vs. king)
- The bot only checks for repetition on its next move, not deeper in its search
- The bot has no quiescence search, so it can still misjudge a capture on the last move it looks at
- The saved neural network (`learn/78.txt`) was serialized before the network classes moved into the `learn` package, so it no longer loads; the current bot does not use it

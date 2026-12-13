package PieceClass;

import java.util.ArrayList;
import java.util.HashMap;

public class King extends Piece {
    boolean castleLeft = true;
    boolean castleRight = true;

    public King(boolean color, int row, int col) {
        super(color, row, col);
        this.setType(6);
    }

    @Override
    public int getType() {
        return type;
    }

    @Override
    public King getCopy() {
        King k = new King(color, row, col);
        k.castleLeft = castleLeft; // Keep castling rights when the board is copied
        k.castleRight = castleRight;
        return k;
    }

    // "L" and/or "R" for the sides this king can still castle on (used to tell positions apart)
    public String castleRights() {
        return (castleLeft ? "L" : "") + (castleRight ? "R" : "");
    }

    // Removes castling on one side (e.g. when that side's rook moves or is captured)
    public void revokeCastle(boolean left) {
        if (left) {
            castleLeft = false;
        } else {
            castleRight = false;
        }
    }

    public void moveHelper(ArrayList<Move> moves, HashMap<Location, Piece> map, int rowOffset, int colOffset) {
        if ((row + rowOffset) >= 8 || (row + rowOffset) < 0 || (col + colOffset) >= 8
                || (col + colOffset) < 0) {
            return; // Escape if out of bounds
        }

        Piece p = map.get(new Location(row + rowOffset, col + colOffset));

        if (p == null) {
            moves.add(new Move(row, col, row + rowOffset, col + colOffset, 6, 0));
        } else if (p.color != color) {
            moves.add(new Move(row, col, row + rowOffset, col + colOffset, 6, p.type));
        }

    }

    @Override
    public ArrayList<Move> getPseudoMoves(HashMap<Location, Piece> map) {
        ArrayList<Move> moves = new ArrayList<Move>();
        moveHelper(moves, map, 1, 0);
        moveHelper(moves, map, 0, 1);
        moveHelper(moves, map, -1, 0);
        moveHelper(moves, map, 0, -1);
        moveHelper(moves, map, 1, 1);
        moveHelper(moves, map, -1, -1);
        moveHelper(moves, map, -1, 1);
        moveHelper(moves, map, 1, -1);

        // Castle Logic
        
        if (castleLeft) {
            if (color && row == 7 & map.get(new Location(7, 1)) == null && map.get(new Location(7, 2)) == null
                    && map.get(new Location(7, 3)) == null) {
                // White castle left
                Piece p = map.get(new Location(7, 0));
                if (p != null && p.type == 3 && p.color == color && col == 4) {
                    moves.add(new Move(row, col, row, col - 2, 6, 0));
                }
            } else if (!color && row == 0 & map.get(new Location(0, 1)) == null && map.get(new Location(0, 2)) == null
                    && map.get(new Location(0, 3)) == null) {
                // Black castle left
                Piece p = map.get(new Location(0, 0));
                if (p != null && p.type == 3 && p.color == color && col == 4) {
                    moves.add(new Move(row, col, row, col - 2, 6, 0));
                }
            }
        }

        if (castleRight) {
            if (color && row == 7 & map.get(new Location(7, 5)) == null && map.get(new Location(7, 6)) == null) {
                // White castle right
                Piece p = map.get(new Location(7, 7));
                if (p != null && p.type == 3 && p.color == color && col == 4) {
                    moves.add(new Move(row, col, row, col + 2, 6, 0));
                }
            } else if (!color && row == 0 & map.get(new Location(0, 5)) == null
                    && map.get(new Location(0, 6)) == null) {
                // Black castle right
                Piece p = map.get(new Location(0, 7));
                if (p != null && p.type == 3 && p.color == color && col == 4) {
                    moves.add(new Move(row, col, row, col + 2, 6, 0));
                }
            }
        }

        return moves;

    }

    @Override
    public void setCastle(boolean b) {
        castleLeft = b;
        castleRight = b;
    }

}

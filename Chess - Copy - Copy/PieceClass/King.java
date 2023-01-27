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
    @SuppressWarnings("unchecked")
    public King getCopy() {
        return new King(color, row, col);
    }

    public void moveHelper(ArrayList<Move> moves, HashMap<Location, Piece> map, int rowOffset, int colOffset) {
        if ((row + rowOffset) >= 8 || (row + rowOffset) < 0 || (col + colOffset) >= 8
                || (col + colOffset) < 0) {
            return; // Escape if out of bounds
        }

        Piece p = map.get(new Location(row + rowOffset, col + colOffset));

        if (p == null) {
            moves.add(new Move(this, row, col, row + rowOffset, col + colOffset, null));
        } else if (p.color != color) {
            moves.add(new Move(this, row, col, row + rowOffset, col + colOffset, p));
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
                if (p != null && p.color == color) {
                    moves.add(new Move(this, row, col, row, col - 2, null));
                }
            } else if (!color && row == 0 & map.get(new Location(0, 1)) == null && map.get(new Location(0, 2)) == null
                    && map.get(new Location(0, 3)) == null) {
                // Black castle left
                Piece p = map.get(new Location(0, 0));
                if (p != null && p.color == color) {
                    moves.add(new Move(this, row, col, row, col - 2, null));
                }
            }
        }

        if (castleRight) {
            if (color && row == 7 & map.get(new Location(7, 5)) == null && map.get(new Location(7, 6)) == null) {
                // White castle right
                Piece p = map.get(new Location(7, 7));
                if (p != null && p.color == color) {
                    moves.add(new Move(this, row, col, row, col + 2, null));
                }
            } else if (!color && row == 0 & map.get(new Location(0, 5)) == null
                    && map.get(new Location(0, 6)) == null) {
                // Black castle right
                Piece p = map.get(new Location(0, 7));
                if (p != null && p.color == color) {
                    moves.add(new Move(this, row, col, row, col + 2, null));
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

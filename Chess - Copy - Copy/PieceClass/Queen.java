package PieceClass;

import java.util.ArrayList;
import java.util.HashMap;

public class Queen extends Piece {

    public Queen(boolean color, int row, int col) {
        super(color, row, col);
        super.setType(5);
    }

    @Override
    public int getType() {
        return type;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Queen getCopy() {
        return new Queen(color, row, col);
    }

    public void moveHelper(ArrayList<Move> moves, HashMap<Location, Piece> map, int rowSign, int colSign) {
        for (int i = 1; i <= 7; i++) {
            if ((row + (i * rowSign)) >= 8 || (row + (i * rowSign)) < 0 || (col + (i * colSign)) >= 8
                    || (col + (i * colSign)) < 0) {
                break; // Escape if out of bounds
            }

            Piece p = map.get(new Location(row + (i * rowSign), col + (i * colSign)));
            if (p == null) { // Space is empty
                moves.add(new Move(this, row, col, row + (i * rowSign), col + (i * colSign), null));
            } else { // Target space is occupied

                if (p.color != color) { // Captures
                    moves.add(new Move(this, row, col, row + (i * rowSign), col + (i * colSign), p));
                }
                break;
            }
        }
    }

    @Override
    public ArrayList<Move> getPseudoMoves(HashMap<Location, Piece> map) {
        ArrayList<Move> moves = new ArrayList<Move>();
        // Rook movement
         // Vertical Movement
         for (int up = row + 1; up < 8; up++) {
            Piece p = map.get(new Location(up, col));
            if (p == null) {
                moves.add(new Move(this, row, col, up, col, null));
            } else {
                if (p.color != color) {
                    moves.add(new Move(this, row, col, up, col, p));
                }
                break;
            }
        }

        for (int down = row - 1; down >= 0; down--) {
            Piece p = map.get(new Location(down, col));
            if (p == null) {
                moves.add(new Move(this, row, col, down, col, null));
            } else {
                if (p.color != color) {
                    moves.add(new Move(this, row, col, down, col, p));
                }
                break;
            }
        }

        // Horizontal Movement

        for (int left = col - 1; left >= 0; left--) {
            Piece p = map.get(new Location(row, left));
            if (p == null) {
                moves.add(new Move(this, row, col, row, left, null));
            } else {
                if (p.color != color) {
                    moves.add(new Move(this, row, col, row, left, p));
                }
                break;
            }
        }

        for (int right = col + 1; right < 8; right++) {
            Piece p = map.get(new Location(row, right));
            if (p == null) {
                moves.add(new Move(this, row, col, row, right, null));
            } else {
                if (p.color != color) {
                    moves.add(new Move(this, row, col, row, right, p));
                }
                break;
            }
        }

        // Bishop Movement
        // Down-right
        moveHelper(moves, map, 1, 1);
        // Down-left
        moveHelper(moves, map, 1, -1);
        // Up-right
        moveHelper(moves, map, -1, 1);
        // Up-left
        moveHelper(moves, map, -1, -1);

        return moves;
    }

    @Override
    public void setCastle(boolean b) {
     
    }

}

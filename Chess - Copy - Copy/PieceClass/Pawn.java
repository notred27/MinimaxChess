package PieceClass;

import java.util.ArrayList;
import java.util.HashMap;

public class Pawn extends Piece {

    public Pawn(boolean color, int row, int col) {
        super(color, row, col);
        this.setType(1);
    }

    @Override
    public int getType() {
        return type;
    }

    @Override 
    @SuppressWarnings("unchecked")
    public Pawn getCopy() {
        return new Pawn(color, row, col);
    }

    public ArrayList<Move> getPseudoMoves(HashMap<Location, Piece> map) {
        ArrayList<Move> moves = new ArrayList<Move>();
        if (color) { // Whites turn
            // Default move
            if (map.get(new Location(row - 1, col)) == null) {
                if (row == 1) { // Promotion options
                    moves.add(new Move(new Knight(color, 0, col), row, col, 0, col, null));
                    moves.add(new Move(new Rook(color, 0, col), row, col, 0, col, null));
                    moves.add(new Move(new Bishop(color, 0, col), row, col, 0, col, null));
                    moves.add(new Move(new Queen(color, 0, col), row, col, 0, col,null));

                } else {
                    // Default move
                    if(row-1 != 0) {
                        moves.add(new Move(this, row, col, row - 1, col, null));
                    }

                    // First turn move
                    if (row == 6 && map.get(new Location(row - 1, col)) == null && map.get(new Location(row - 2, col)) == null) {
                        moves.add(new Move(this, row, col, row - 2, col, null));
                    }
                }
            }

            // Capture left
            Piece other = map.get(new Location(row - 1, col - 1));
            if (other != null) {
                if (other.color == false && row == 1) {
                    // Captures and promotes
                    moves.add(new Move(new Knight(color, 0, col - 1), row, col, 0, col - 1, other));
                    moves.add(new Move(new Rook(color, 0, col - 1),row, col, 0, col - 1, other));
                    moves.add(new Move(new Bishop(color, 0, col - 1),row, col, 0, col - 1, other));
                    moves.add(new Move(new Queen(color, 0, col - 1),row, col, 0, col - 1, other));
                } else if (other.color == false) { // Standard Capture
                    moves.add(new Move(this, row, col, row - 1, col - 1, other));
                }
            }

            // Capture right
            other = map.get(new Location(row - 1, col + 1));
            if (other != null) {
                if (other.color == false && row == 1) {
                    // Captures and promotes
                    moves.add(new Move(new Knight(color, 0, col + 1), row, col, 0, col + 1, other));
                    moves.add(new Move(new Rook(color, 0, col + 1),row, col, 0, col + 1, other));
                    moves.add(new Move(new Bishop(color, 0, col + 1),row, col, 0, col + 1, other));
                    moves.add(new Move(new Queen(color, 0, col + 1),row, col, 0, col + 1, other));
                } else if (other.color == false) { // Standard Capture
                    moves.add(new Move(this, row, col, row - 1, col + 1, other));
                }
            }
        }else  { // Black's turn
            // Default move
            if (map.get(new Location(row + 1, col)) == null) {
                if (row == 6) { // Promotion options
                    moves.add(new Move(new Knight(color, 7, col), row, col, 7, col, null));
                    moves.add(new Move(new Rook(color, 7, col),row, col, 7, col, null));
                    moves.add(new Move(new Bishop(color, 7, col),row, col, 7, col, null));
                    moves.add(new Move(new Queen(color, 7, col),row, col, 7, col, null));

                } else {
                    // Default move
                    if(row + 1 != 7) {
                        moves.add(new Move(this, row, col, row + 1, col, null));
                    }

                    // First turn move
                    if (row == 1 && map.get(new Location(row + 1, col)) == null && map.get(new Location(row + 2, col)) == null) {
                        moves.add(new Move(this, row, col, row + 2, col, null));
                    }
                }
            }

            // Capture left
            Piece other = map.get(new Location(row + 1, col - 1));
            if (other != null) {
                if (other.color == true && row == 6) {
                    // Captures and promotes
                    moves.add(new Move(new Knight(color, 7, col - 1),row, col, 7, col - 1, other));
                    moves.add(new Move(new Rook(color, 7, col - 1),row, col, 7, col - 1, other));
                    moves.add(new Move(new Bishop(color, 7, col - 1),row, col, 7, col - 1, other));
                    moves.add(new Move(new Queen(color, 7, col - 1),row, col, 7, col - 1, other));
                } else if (other.color == true) { // Standard Capture
                    moves.add(new Move(this, row, col, row + 1, col - 1, other));
                }
            }

            // Capture right
            other = map.get(new Location(row + 1, col + 1));
            if (other != null) {
                if (other.color == true && row == 6) {
                    // Captures and promotes
                    moves.add(new Move(new Knight(color, 7, col + 1),row, col, 7, col + 1, other));
                    moves.add(new Move(new Rook(color, 7, col + 1),row, col, 7, col + 1, other));
                    moves.add(new Move(new Bishop(color, 7, col + 1),row, col, 7, col + 1, other));
                    moves.add(new Move(new Queen(color, 7, col + 1),row, col, 7, col + 1, other));
                } else if (other.color == true) { // Standard Capture
                    moves.add(new Move(this, row, col, row + 1, col + 1, other));
                }
            }
        }

        return moves;
    }

    @Override
    public void setCastle(boolean b) {
    }
}

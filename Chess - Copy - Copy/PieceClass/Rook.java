package PieceClass;

import java.util.ArrayList;
import java.util.HashMap;

public class Rook extends Piece {

    public Rook(boolean color, int row, int col) {
        super(color, row, col);
        this.setType(3);
    }

    @Override
    public int getType() {
        return type;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Rook getCopy() {
        return new Rook(color, row, col);
    }

    @Override
    public ArrayList<Move> getPseudoMoves(HashMap<Location, Piece> map) {
        ArrayList<Move> moves = new ArrayList<Move>();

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

        return moves;

    }

    @Override
    public void setCastle(boolean b) {
   
    }

}

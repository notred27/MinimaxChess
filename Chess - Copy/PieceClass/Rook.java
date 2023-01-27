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
                moves.add(new Move(row, col, up, col, 3, 0));
            } else {
                if (p.color != color) {
                    moves.add(new Move(row, col, up, col, 3, p.type));
                }
                break;
            }
        }

        for (int down = row - 1; down >= 0; down--) {
            Piece p = map.get(new Location(down, col));
            if (p == null) {
                moves.add(new Move(row, col, down, col, 3, 0));
            } else {
                if (p.color != color) {
                    moves.add(new Move(row, col, down, col, 3, p.type));
                }
                break;
            }
        }

        // Horizontal Movement

        for (int left = col - 1; left >= 0; left--) {
            Piece p = map.get(new Location(row, left));
            if (p == null) {
                moves.add(new Move(row, col, row, left, 3, 0));
            } else {
                if (p.color != color) {
                    moves.add(new Move(row, col, row, left, 3, p.type));
                }
                break;
            }
        }

        for (int right = col + 1; right < 8; right++) {
            Piece p = map.get(new Location(row, right));
            if (p == null) {
                moves.add(new Move(row, col, row, right, 3, 0));
            } else {
                if (p.color != color) {
                    moves.add(new Move(row, col, row, right, 3, p.type));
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

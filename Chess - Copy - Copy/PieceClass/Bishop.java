package PieceClass;

import java.util.ArrayList;
import java.util.HashMap;

public class Bishop extends Piece {

    public Bishop(boolean color, int row, int col) {
        super(color, row, col);
        this.setType(4);
    }

    @Override
    public int getType() {
        return type;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Bishop getCopy() {
        return new Bishop(color, row, col);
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
        // Down-right
        moveHelper(moves, map, 1, 1);
        // Down-left
        moveHelper(moves, map, 1, -1);
        // Up-right
        moveHelper(moves, map, -1, 1);
        // //Up-left
        moveHelper(moves, map, -1, -1);

        return moves;

    }

    @Override
    public void setCastle(boolean b) {
     
    }
}

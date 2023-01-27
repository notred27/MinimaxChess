package PieceClass;

import java.util.ArrayList;
import java.util.HashMap;

public class Knight extends Piece {

    public Knight(boolean color, int row, int col) {
        super(color, row, col);
        this.setType(2);
    }

    @Override
    public int getType() {
        return type;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Knight getCopy() {
        return new Knight(color, row, col);
    }

    public void moveHelper(ArrayList<Move> moves, HashMap<Location, Piece> map, int rowOffset, int colOffset) {
        if ((row + rowOffset) < 8 && (row + rowOffset) >= 0 && (col + colOffset) < 8 && (col + colOffset) >= 0) {
            Piece p = map.get(new Location(row + rowOffset, col + colOffset));
            if (p == null) {    //New move if the square is empty
                moves.add(new Move(this, row, col, row + rowOffset, col + colOffset, null));
            } else if (p.color != color) {  //Valid move if it captures an enemy piece
                moves.add(new Move(this, row, col, row + rowOffset, col + colOffset, p));
            }
        }
        
    }

    @Override
    public ArrayList<Move> getPseudoMoves(HashMap<Location, Piece> map) {
        ArrayList<Move> moves = new ArrayList<Move>();
        moveHelper(moves, map, -2, 1);
        moveHelper(moves, map, -2, -1);
        moveHelper(moves, map, 2, 1);
        moveHelper(moves, map, 2, -1);

        moveHelper(moves, map, -1, 2);
        moveHelper(moves, map, -1, -2);
        moveHelper(moves, map, 1, 2);
        moveHelper(moves, map, 1, -2);

       
        return moves;

    }

    @Override
    public void setCastle(boolean b) {
     
    }
}

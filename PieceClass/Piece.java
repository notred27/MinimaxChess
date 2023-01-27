package PieceClass;

import java.util.ArrayList;
import java.util.HashMap;

abstract public class Piece {
    public int type = 0;
    public int row = -1;
    public int col = -1;
    public boolean color; //true = white, false = black

      // 1:pawn, 2:knight, 3:rook, 4:bishop, 5:queen, 6:king
    public Piece(boolean color,int row, int col) {
        this.setRow(row);
        this.setCol(col);
        this.color = color;
    }

    abstract public int getType();
    abstract public <T extends Piece> T getCopy();
    abstract public ArrayList<Move> getPseudoMoves( HashMap<Location, Piece> map);
    abstract public void setCastle(boolean b);

    public void setType(int type) {
        this.type = type;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        if(row >=0 && row <= 7){
            this.row = row;
        }
    }

    public int getCol() {
        return col;
    }

    public void setCol(int col) {
        if(col >=0 && col <= 7){
            this.col = col;
        }
    }

    public int getPieceValue() {
        switch (type) {
            case 1:
                return 1;

            case 2:
                return 3;

            case 4:
                return 3;

            case 3:
                return 5;

            case 5:
                return 9;

            case 6:
                return 100;

            default:
                return 0;
        }
    }


    @Override 
    public String toString() {

        String ret = "";
        switch(type) {
            case 1 : ret += "Pawn"; break;
            case 2 : ret += "Knight"; break;
            case 3 : ret += "Rook"; break;
            case 4 : ret += "Bishop"; break;
            case 5 : ret += "Queen"; break;
            case 6 : ret += "King"; break;
        }

        if(color) {
            ret += "(W)";
        } else {
            ret += "(B)";
        }


        return ret + "@ " + (char) (col + 65) + "" + (char) (56 - row);

    }

}

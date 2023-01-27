public class Move {
    int frow;
    int fcol;
    int trow;
    int tcol;
    int piece;  //i think this is the piece moving
    int capturedPiece;

    public Move(int frow, int fcol, int trow, int tcol, int pieceType, int capturedPiece) {
        this.frow = frow;
        this.fcol = fcol;
        this.trow = trow;
        this.tcol = tcol;
        this.piece = Math.abs(pieceType);
        this.capturedPiece = capturedPiece;
    }

    public boolean captures() {
        return (capturedPiece > 0 && piece < 0) || (capturedPiece < 0 && piece > 0) ;
    }

    public boolean defending() {
        return (capturedPiece > 0 && piece > 0) || (capturedPiece < 0 && piece < 0) ;
    }

    @Override
    public boolean equals(Object m) {
        return ((this.frow == ((Move)m).frow) && (this.fcol == ((Move)m).fcol) && (this.trow == ((Move)m).trow) && (this.tcol == ((Move)m).tcol));
    }

    @Override
    public String toString() {
        return (" @r" + frow + "c" + fcol + " to r" +trow + "c" + tcol);
    }
}

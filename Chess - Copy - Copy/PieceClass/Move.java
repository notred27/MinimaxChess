package PieceClass;

public class Move {
    public int frow;
    public int fcol;
    public int trow;
    public int tcol;
    public int piece; // i think this is the piece moving
    //public int capturedPiece;
    
    public Piece movingPiece;
    public Piece capturedPiece;

    // public Move(int frow, int fcol, int trow, int tcol, int pieceType, int capturedPiece) {

    //     this.frow = frow;
    //     this.fcol = fcol;
    //     this.trow = trow;
    //     this.tcol = tcol;
    //     this.piece = Math.abs(pieceType);
    //     this.capturedPiece = capturedPiece;
    //     movingPiece= null;
    //     capedPiece = null;

    // }

    public Move(Piece p, int frow, int fcol, int trow, int tcol, Piece capturedPiece) {

        this.frow = frow;
        this.fcol = fcol;
        this.trow = trow;
        this.tcol = tcol;
        this.movingPiece = p;
        this.capturedPiece = capturedPiece;

    }

    public boolean captures() {
        return (capturedPiece != null);
    }

    // public boolean defending() {    //this doesn't work with the new move system
    //     return (capturedPiece > 0 && piece > 0) || (capturedPiece < 0 && piece < 0);
    // }

    @Override
    public boolean equals(Object m) {
        return ((this.frow == ((Move) m).frow) && (this.fcol == ((Move) m).fcol) && (this.trow == ((Move) m).trow)
                && (this.tcol == ((Move) m).tcol));
    }

    @Override
    public String toString() {
        String p = "";
        switch (this.piece) {
            case 1:
                p += "Pawn";
                break;
            case 2:
                p += "Knight";
                break;
            case 3:
                p += "Rook";
                break;
            case 4:
                p += "Bishop";
                break;
            case 5:
                p += "Queen";
                break;
            case 6:
                p += "King";
                break;

        }

        if (capturedPiece == null) {
            return (p + ":" + (char) (fcol + 65) + "" + (char) (56 - frow) + "->" + (char) (tcol + 65)
                    + (char) (56 - trow));
        } else {
            return (p + ":" + (char) (fcol + 65) + "" + (char) (56 - frow) + "->" + (char) (tcol + 65)
                    + (char) (56 - trow)) + "(C)";
        }
    }
}

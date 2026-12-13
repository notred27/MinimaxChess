import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;

import PieceClass.*;
import learn.nn.core.MultiLayerFeedForwardNeuralNetwork;
import learn.NNChessUtil;
import learn.nn.core.*;

public class State {
    // State variables
    boolean currentTurn = true; // white:true black:false
    HashMap<Location, Piece> map = new HashMap<Location, Piece>();
    int turnNumber = 0;

    // En passant target: the square a pawn skipped over on the previous move's double step (-1 if none)
    int epRow = -1;
    int epCol = -1;

    public static MultiLayerFeedForwardNeuralNetwork nn = (MultiLayerFeedForwardNeuralNetwork) NNChessUtil.readFromFile(
            new File("learn\\78.txt"));

    public State() {
    }

    public boolean getTurn() {
        return currentTurn;
    }

    public void nextTurn() {
        currentTurn = !currentTurn;
    }

    public Piece getPieceAt(int row, int col) {
        return map.get(new Location(row, col));
    }

    public void incrementTurn() {
        turnNumber++;
    }

    public State getCopy() {
        HashMap<Location, Piece> m = new HashMap<Location, Piece>();

        for (Location l : map.keySet()) {
            Piece p = map.get(l).getCopy();
            m.put(l, p);
        }

        State n = new State();
        n.map = m;
        n.currentTurn = currentTurn;
        n.epRow = epRow;
        n.epCol = epCol;
        return n;
    }

    // True if this pawn move is an en passant capture (diagonal onto the empty target square)
    public boolean isEnPassant(Piece cur, int fcol, int trow, int tcol) {
        return cur.type == 1 && fcol != tcol && trow == epRow && tcol == epCol && getPieceAt(trow, tcol) == null;
    }

    // Call right after a piece has been moved: removes a pawn taken en passant,
    // and records a new en passant target if a pawn just moved two squares
    public void afterMove(Piece cur, int frow, int fcol, int trow, int tcol, boolean enPassant) {
        if (enPassant) {
            map.remove(new Location(frow, tcol)); // The captured pawn sits beside the start square
        }
        if (cur.type == 1 && Math.abs(trow - frow) == 2) {
            epRow = (frow + trow) / 2;
            epCol = fcol;
        } else {
            epRow = -1;
            epCol = -1;
        }
    }

    // Identifies a position for repetition: pieces, side to move, castling rights and
    // whether an en passant capture is possible
    public String positionKey() {
        String key = toFEN();
        Piece wk = null, bk = null;
        for (Piece p : map.values()) {
            if (p.type == 6) {
                if (p.color) {
                    wk = p;
                } else {
                    bk = p;
                }
            }
        }
        key += " " + (wk == null ? "" : ((King) wk).castleRights()) + "/" + (bk == null ? "" : ((King) bk).castleRights());
        for (Move m : enPassantMoves()) {
            key += " ep" + m.tcol;
            break;
        }
        return key;
    }

    // En passant captures available to the side to move (before the check test)
    ArrayList<Move> enPassantMoves() {
        ArrayList<Move> moves = new ArrayList<Move>();
        if (epCol == -1) {
            return moves;
        }
        int fromRow = epRow + (currentTurn ? 1 : -1); // White captures upward (toward row 0)
        for (int dc = -1; dc <= 1; dc += 2) {
            Piece p = getPieceAt(fromRow, epCol + dc);
            if (p != null && p.type == 1 && p.color == currentTurn) {
                moves.add(new Move(fromRow, epCol + dc, epRow, epCol, 1, 1));
            }
        }
        return moves;
    }

    int getPieceValue(int type) {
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

    public double utility() {
        double sum = 0;
        for (Piece p : map.values()) { // Basic value sum

            if (p.color) {
                sum += getPieceValue(p.type);
            } else {
                sum -= getPieceValue(p.type);
            }
        }

        // Give bonus for high pieces to be off their starting squares

        // Bonus points for threatening pieces
        for (Move m : getValidMoves()) {

            if (m.captures() && m.capturedPiece != 6) {
                sum += 1 * m.capturedPiece * (currentTurn ? 1 : -1);
            }
        }

        if (isCheckmate()) { // Stalemate is a draw, not a win
            sum += 100 * (currentTurn ? -1 : 1);
        }

        nextTurn();

        for (Move m : getValidMoves()) {

            if (m.captures() && m.capturedPiece != 6) {
                sum += 2 * m.capturedPiece * (currentTurn ? 1 : -1);
            }
        }

        if (isCheckmate()) { // Stalemate is a draw, not a win
            sum += 100 * (currentTurn ? -1 : 1);
        }
        nextTurn();

        // Bonus points for center control
        Piece p = getPieceAt(3, 3);
        if (p != null) {
            sum += 1 * (p.color ? 1 : -1);
        }

        p = getPieceAt(3, 4);
        if (p != null) {
            sum += 1 * (p.color ? 1 : -1);
        }

        p = getPieceAt(4, 3);
        if (p != null) {
            sum += 1 * (p.color ? 1 : -1);
        }

        p = getPieceAt(4, 4);
        if (p != null) {
            sum += 1 * (p.color ? 1 : -1);
        }

        sum += 0.1 * (currentTurn ? 1 : -1); // makes so bot captures faster instead of waiting
        return sum;
    }

    double testUtil() {
        // This is a decent util, but it hangs its piecees
         //return nnUtil() + utility() + sumUtility();

        return threatWithSaftey() + sumUtility() + centerUtil() + nnUtil() + utility();

        
        // TODO develop this idea. Also add points for defending pieces
        // if(turnNumber <= 6) {
        // return nnUtil();
        // } else {
        // if(Math.random() < 0.8) {
        // return utility();
        // } else {
        // return nnUtil();
        // }
        // }
    }

    public double nnUtil() {

        nn.propagate(NNChessUtil.parseFEN(toFEN(), new double[] { 0, 0 }));
        // Determine which output unit has highest activation
        int prediction = nn.getOutputValue(); // 0 means white wins, 1 means black wins

        double nnUtil = (prediction == 0 ? 1 : -1);
        double blackThreat = threatUtil();
        nextTurn();
        double whiteThreat = threatUtil();

        double ret = 1 * nnUtil + blackThreat + whiteThreat + sumUtility() + centerUtil() * 0.5;

        // double ret = blackThreat + whiteThreat;
        nextTurn();

        return ret;
    }

    // old was nnUtil * 50 + utility()

    public double threatUtil() { // this is really good, but subtract points from moves that give up material
        double sum = 0;
        for (Move m : getValidMoves()) {
            if (m.captures()) {
                if (m.capturedPiece == 6) {
                    sum += 20 * (currentTurn ? 1 : -1);
                }

                // if(m.piece == 3 && m.capturedPiece == 5){
                // sum += -1 * (currentTurn ? 1 : -1);

                // } else if(m.piece == 5 && m.capturedPiece == 5){
                // sum += -1 * (currentTurn ? 1 : -1);

                // } else if(m.piece == m.piece) {
                // sum += -1 * (currentTurn ? 1 : -1);
                // } else {
                sum += getPieceValue(m.capturedPiece) * (currentTurn ? 1 : -1);
                // }
            }
        }
        return sum;
    }

    public double centerUtil() {
        double sum = 0;
        // Bonus points for center control
        Piece p = getPieceAt(3, 3);
        if (p != null) {
            sum += 1 * (p.color ? 1 : -1);
        }

        p = getPieceAt(3, 4);
        if (p != null) {
            sum += 1 * (p.color ? 1 : -1);
        }

        p = getPieceAt(4, 3);
        if (p != null) {
            sum += 1 * (p.color ? 1 : -1);
        }

        p = getPieceAt(4, 4);
        if (p != null) {
            sum += 1 * (p.color ? 1 : -1);
        }
        return sum;
    }

    public double sumUtility() {
        double sum = 0;
        for (Piece p : map.values()) { // Basic value sum

            if (p.color) {
                sum += getPieceValue(p.type);
            } else {
                sum -= getPieceValue(p.type);
            }
        }

        return sum;
    }

    public double threatWithSaftey() {
        double sum = 0;
        // for (Move m : getValidMoves()) {
        //     if (m.captures()) {
        //         State tmp = getCopy();
        //         Piece moving = tmp.getPieceAt(m.frow, m.fcol);
        //         updatePieceInMap(tmp, moving, m.frow, m.fcol, m.trow, m.tcol);
        //         tmp.nextTurn();
        //         boolean good = true;
        //         for (Move m2 : tmp.getValidMoves()) {
        //             if (tmp.getPieceAt(m2.trow, m2.tcol) != null && tmp.getPieceAt(m2.trow, m2.tcol).equals(moving)) {
        //                 good = false;
        //                 // this causes weird king behavior
        //             }

        //             if (good && m.capturedPiece != 6) {
        //                 sum += (m2.piece - m.piece) * (currentTurn ? 1 : -1);
        //             }
        //             if (!good && m.capturedPiece != 6) {
        //                 sum -= (m2.piece - m.piece) * (currentTurn ? 1 : -1);

        //             }
        //         }
        //         sum /= tmp.getValidMoves().size();
        //         sum *= m.capturedPiece;
        //     }
        // }


        
        for (Move m : getValidMoves()) {
            if (m.captures()) {
                State tmp = getCopy();
                Piece moving = tmp.getPieceAt(m.frow, m.fcol);
                updatePieceInMap(tmp, moving, m.frow, m.fcol, m.trow, m.tcol);
                tmp.nextTurn();
                boolean good = true;
                for (Move m2 : tmp.getValidMoves()) {
                    if (tmp.getPieceAt(m2.trow, m2.tcol) != null && tmp.getPieceAt(m2.trow, m2.tcol).equals(moving)) {
                        good = false;
                        // this causes weird king behavior
                    }
                }

                if (good && m.capturedPiece != 6) {
                    sum += getPieceValue(m.capturedPiece) * (currentTurn ? 1 : -1);
                }
                if (!good && m.capturedPiece != 6) {
                    sum -= getPieceValue(m.piece) * (currentTurn ? 1 : -1);

                }
            }
        }

        //nextTurn();
        //nextTurn();


        return sum ;
    }

    // Only returns own color's moves
    public ArrayList<Move> getValidMoves() {
        ArrayList<Move> allMoves = new ArrayList<Move>();

        for (Piece p : map.values()) { // Get all pseudo moves from this turn's pieces
            if (p.color == currentTurn) {
                ArrayList<Move> moves = p.getPseudoMoves(map);
                if (moves.size() > 0) {
                    allMoves.addAll(moves);
                }
            }
        }
        allMoves.addAll(enPassantMoves());

        ArrayList<Move> rejects = new ArrayList<Move>(); // Keep track of moves that are invalid
        for (Move m : allMoves) {
            State copy = this.getCopy();

            // Piece target = copy.map.get(new Location(m.trow, m.tcol));
            Piece moving = copy.map.get(new Location(m.frow, m.fcol));

            if (moving.getType() == 6) { // Prevents castling when King is in check
                if (m.equals(new Move(m.frow, m.fcol, m.frow, m.fcol - 2, 6, -1))
                        || m.equals(new Move(m.frow, m.fcol, m.frow, m.fcol + 2, 6, -1))) {
                    if (kingThreatened() || squareAttacked(m.frow, m.fcol, m.frow, (m.fcol + m.tcol) / 2)) {
                        rejects.add(m); // Can't castle out of or through check
                    }
                }
            }

            // Make each move, and see if the resulting state has a king in check
            boolean enPassant = isEnPassant(moving, m.fcol, m.trow, m.tcol);
            updatePieceInMap(copy, moving, m.frow, m.fcol, m.trow, m.tcol);
            if (enPassant) { // Also lift the captured pawn, which can expose the king along a rank
                copy.map.remove(new Location(m.frow, m.tcol));
            }

            ArrayList<Move> nextGen = new ArrayList<Move>();
            for (Piece p : copy.map.values()) {
                if (p != null && p.color == !copy.currentTurn) {
                    nextGen.addAll(p.getPseudoMoves(copy.map));
                }
            }

            for (Move secondMove : nextGen) {
                if (secondMove.capturedPiece == 6) {
                    rejects.add(m);
                    break;
                }
            }
            // Return board to original state
            // updatePieceInMap(this, moving, m.trow, m.tcol, m.frow, m.fcol);

            // copy.map.put(new Location(m.trow, m.tcol), target);

            // copy.map.values().removeAll(Collections.singleton(null)); // Removes nulls
            // from the hashmap

        }

        allMoves.removeAll(rejects);
        return allMoves;

    }

    // True if moving the king from (frow, fcol) to (trow, tcol) would leave it attacked
    boolean squareAttacked(int frow, int fcol, int trow, int tcol) {
        State copy = this.getCopy();
        Piece king = copy.map.get(new Location(frow, fcol));
        updatePieceInMap(copy, king, frow, fcol, trow, tcol);
        return copy.kingThreatened();
    }

    public boolean isCheckmate() {
        return getValidMoves().size() == 0 && kingThreatened();
    }

    public void updatePieceInMap(State s, Piece cur, int frow, int fcol, int trow, int tcol) {
        s.map.remove(new Location(frow, fcol));
        cur.row = trow;
        cur.col = tcol;
        s.map.put(new Location(trow, tcol), cur);

    }

    public boolean kingThreatened() {
        boolean otherTurn = !currentTurn;
        ArrayList<Move> allMoves = new ArrayList<Move>();

        for (Piece p : map.values()) { // Get all pseudo moves
            if (p.color == otherTurn) {

                ArrayList<Move> moves = p.getPseudoMoves(map);
                if (moves.size() > 0) {
                    allMoves.addAll(moves);
                }
            }
        }

        for (Move m : allMoves) {
            if (m.capturedPiece == 6) {
                return true;
            }
        }

        return false;
    }

    public void printState() {
        for (int i = 0; i < 8; i++) {
            System.out.print(i + ": ");
            for (int j = 0; j < 8; j++) {
                Piece p = map.get(new Location(i, j));
                if (p != null) {
                    System.out.printf("%2d ", p.getType() * (p.color ? 1 : -1));
                } else {
                    System.out.print("   ");
                }
            }
            System.out.println();
        }
        System.out.println("   .. .. .. .. .. .. .. ..");
        System.out.println("    0  1  2  3  4  5  6  7");
    }

    public boolean gameOver() {

        if (map.values().size() == 2) {
            return true;
        }

        return (getValidMoves().size() == 0);
    }

    public String toFEN() {
        String ret = "";
        for (int i = 0; i < 8; i++) {
            int numZeros = 0;
            for (int j = 0; j < 8; j++) {
                Piece p = getPieceAt(i, j);
                if (p == null) {
                    numZeros++;
                } else {
                    if (numZeros != 0) {
                        ret += numZeros;
                        numZeros = 0;
                    }

                    switch (p.type * (p.color ? 1 : -1)) {
                        case -1:
                            ret += "p";
                            break;
                        case -2:
                            ret += "n";
                            break;
                        case -3:
                            ret += "r";
                            break;
                        case -4:
                            ret += "b";
                            break;
                        case -5:
                            ret += "q";
                            break;
                        case -6:
                            ret += "k";
                            break;

                        case 1:
                            ret += "P";
                            break;
                        case 2:
                            ret += "N";
                            break;
                        case 3:
                            ret += "R";
                            break;
                        case 4:
                            ret += "B";
                            break;
                        case 5:
                            ret += "Q";
                            break;
                        case 6:
                            ret += "K";
                            break;
                    }
                }
            }
            if (numZeros != 0) {
                ret += numZeros;
                numZeros = 0;
            }
            if (i != 7) {
                ret += "/";
            }
        }

        if (currentTurn) {
            ret += " w";
        } else {
            ret += " b";
        }

        return ret;
    }

}

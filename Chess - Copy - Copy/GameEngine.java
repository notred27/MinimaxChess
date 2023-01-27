import java.util.ArrayList;
import java.util.HashMap;

import javax.swing.JFrame;

import PieceClass.*;

public class GameEngine {

    // 1:pawn, 2:knight, 3:rook, 4:bishop, 5:queen, 6:king

    // State variables
    State s;

    // Class variables
    JFrame parent;
    AITurn aiType;

    public GameEngine(JFrame parent, AITurn ai) {
        this.parent = parent;
        this.aiType = ai;
        s = new State();
        initPieceArray(s.map);
        System.out.println(s.toFEN());
    }

    public void initPieceArray(HashMap<Location, Piece> map) {

        for (int i = 0; i < 8; i++) {
            map.put(new Location(6, i), new Pawn(true, 6, i));
            map.put(new Location(1, i), new Pawn(false, 1, i));
        }

        map.put(new Location(7, 4), new King(true, 7, 4));
        map.put(new Location(0, 4), new King(false, 0, 4));

        map.put(new Location(7, 3), new Queen(true, 7, 3));
        map.put(new Location(0, 3), new Queen(false, 0, 3));

        map.put(new Location(7, 0), new Rook(true, 7, 0));
        map.put(new Location(0, 0), new Rook(false, 0, 0));
        map.put(new Location(7, 7), new Rook(true, 7, 7));
        map.put(new Location(0, 7), new Rook(false, 0, 7));

        map.put(new Location(7, 2), new Bishop(true, 7, 2));
        map.put(new Location(0, 2), new Bishop(false, 0, 2));
        map.put(new Location(7, 5), new Bishop(true, 7, 5));
        map.put(new Location(0, 5), new Bishop(false, 0, 5));

        map.put(new Location(7, 1), new Knight(true, 7, 1));
        map.put(new Location(0, 1), new Knight(false, 0, 1));
        map.put(new Location(7, 6), new Knight(true, 7, 6));
        map.put(new Location(0, 6), new Knight(false, 0, 6));

    }

    // Returns true if the piece did castle
    public static boolean castle(State state, Piece cur, int frow, int fcol, int trow, int tcol) {
        // Castle Logic
        if (cur.type == 6) {
            if (cur.color) {
                if (fcol - tcol == 2) {// White castle left
                    state.map.remove(new Location(7, 0));
                    state.map.put(new Location(7, 3), new Rook(true, 7, 3));
                    cur.setCastle(false);
                    return true;
                } else if (fcol - tcol == -2) { // White castle right
                    state.map.remove(new Location(7, 7));
                    state.map.put(new Location(7, 5), new Rook(true, 7, 5));
                    cur.setCastle(false);
                    return true;
                }
            } else {
                if (fcol - tcol == 2) {// Black castle left
                    state.map.remove(new Location(0, 0));
                    state.map.put(new Location(0, 3), new Rook(false, 0, 3));
                    cur.setCastle(false);
                    return true;
                } else if (fcol - tcol == -2) {
                    state.map.remove(new Location(0, 7));
                    state.map.put(new Location(0, 5), new Rook(false, 0, 5));
                    cur.setCastle(false);
                    return true;
                }
            }
            cur.setCastle(false);
        }
        return false;
    }

    Move lastMove = null; // TODO: Use this to do en passant later

    public int nextTurn(int frow, int fcol, int trow, int tcol) {
        // -1: move not made
        // 0: moved normally
        // 1: captured on move
        // 2: castled
        // 3: checked king
        int retState = 0;

        ArrayList<Move> validMoves = s.getValidMoves(s.currentTurn);
        Piece cur = s.getPieceAt(frow, fcol);
        if (cur == null) {
            System.out.println("Invalid Move");
        } else {
            // Checks for a valid move, and if the player moving is the right color
            if (validMoves.contains(new Move(cur, frow, fcol, trow, tcol, null)) && cur.color == s.getTurn()) {
                lastMove = validMoves.get(validMoves.indexOf(new Move(cur, frow, fcol, trow, tcol, null)));

                Piece p = s.getPieceAt(trow, tcol);
                retState = (p != null ? 1 : retState); // Capture
                s.updatePieceInMap(s, cur, frow, fcol, trow, tcol);

                retState = (castle(s, cur, frow, fcol, trow, tcol) == true ? 2 : retState); // Castle
                s.nextTurn();
                retState = (s.kingThreatened() == true ? 3 : retState); // Check

                // System.out.println(s.utility());
                System.out.println(s.turnNumber);
                return retState;
            }
        }
        return -1;
    }

    public int nextTurnBot(State state, Move m) {
        int retState = 0;

        ArrayList<Move> validMoves = state.getValidMoves(state.currentTurn);
        Piece cur = state.getPieceAt(m.frow, m.fcol);
        if (cur == null) {
            System.out.println("Invalid Move");
        } else {
            // Checks for a valid move, and if the player moving is the right color
            if (validMoves.contains(new Move(cur, m.frow, m.fcol, m.trow, m.tcol, null))
                    && cur.color == state.getTurn()) {

                Piece p = s.getPieceAt(m.trow, m.tcol);
                retState = (p != null ? 1 : retState); // Capture
                state.updatePieceInMap(state, cur, m.frow, m.fcol, m.trow, m.tcol);

                botPromotion(cur, state, m);

                //retState = (castle(s, cur, m.frow, m.fcol, m.trow, m.tcol) == true ? 2 : retState); // Castle //TODO for some reason this causes a lot of castling errors???

                state.nextTurn();
                retState = (s.kingThreatened() == true ? 3 : retState); // Check
                return retState;
            }
        }
        return -1;
    }

    public void botPromotion(Piece cur, State state, Move m) {
        if (cur.type == 1 && m.piece != 1) {
            state.map.remove(new Location(cur.row, cur.col));
            switch (lastMove.piece) {
                case 2:
                    state.map.put(new Location(m.trow, m.tcol), new Knight(cur.color, m.trow, m.tcol));
                    break;
                case 3:
                    state.map.put(new Location(m.trow, m.tcol), new Rook(cur.color, m.trow, m.tcol));
                    break;
                case 4:
                    state.map.put(new Location(m.trow, m.tcol), new Bishop(cur.color, m.trow, m.tcol));
                    break;
                case 5:
                    state.map.put(new Location(m.trow, m.tcol), new Queen(cur.color, m.trow, m.tcol));
                    break;
            }
        }
    }

    public ArrayList<State> nextGeneration(State state) {
        ArrayList<Move> next = state.getValidMoves(state.currentTurn);
        ArrayList<State> states = new ArrayList<State>();

        for (Move m : next) {
            State child = state.getCopy();
            nextTurnBot(child, m);
            states.add(child);
        }

        //Collections.shuffle(states);

        return states;
    }

}
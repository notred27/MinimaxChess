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
        recordPosition(); // The starting position counts as the first occurrence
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

    // Removes castling rights when a rook leaves, or something lands on, a corner square
    public static void updateCastleRights(State state, int frow, int fcol, int trow, int tcol) {
        int[][] squares = { { frow, fcol }, { trow, tcol } };
        for (int[] sq : squares) {
            if ((sq[0] == 0 || sq[0] == 7) && (sq[1] == 0 || sq[1] == 7)) {
                boolean color = (sq[0] == 7); // Row 7 corners are white's rooks
                for (Piece p : state.map.values()) {
                    if (p.type == 6 && p.color == color) {
                        ((King) p).revokeCastle(sq[1] == 0);
                    }
                }
            }
        }
    }

    Move lastMove = null;

    // How many times each position has occurred in the real game (for threefold repetition)
    HashMap<String, Integer> history = new HashMap<String, Integer>();

    // Call once after every completed move in the real game (after any promotion choice)
    public void recordPosition() {
        history.merge(s.positionKey(), 1, Integer::sum);
    }

    public int timesSeen(State state) {
        return history.getOrDefault(state.positionKey(), 0);
    }

    // Draw when the current position has now occurred three times
    public boolean isRepetitionDraw() {
        return timesSeen(s) >= 3;
    }

    public int nextTurn(int frow, int fcol, int trow, int tcol) {
        // -1: move not made
        // 0: moved normally
        // 1: captured on move
        // 2: castled
        // 3: checked king
        int retState = 0;

        ArrayList<Move> validMoves = s.getValidMoves();
        Piece cur = s.getPieceAt(frow, fcol);
        if (cur == null) {
            System.out.println("Invalid Move");
        } else {
            // Checks for a valid move, and if the player moving is the right color
            if (validMoves.contains(new Move(frow, fcol, trow, tcol, cur.type, -1)) && cur.color == s.getTurn()) {
                lastMove = validMoves.get(validMoves.indexOf(new Move(frow, fcol, trow, tcol, cur.type, -1)));

                Piece p = s.getPieceAt(trow, tcol);
                boolean enPassant = s.isEnPassant(cur, fcol, trow, tcol);
                retState = (p != null || enPassant ? 1 : retState); // Capture
                s.updatePieceInMap(s, cur, frow, fcol, trow, tcol);
                s.afterMove(cur, frow, fcol, trow, tcol, enPassant);

                retState = (castle(s, cur, frow, fcol, trow, tcol) == true ? 2 : retState); // Castle
                updateCastleRights(s, frow, fcol, trow, tcol);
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

        ArrayList<Move> validMoves = state.getValidMoves();
        Piece cur = state.getPieceAt(m.frow, m.fcol);
        if (cur == null) {
            System.out.println("Invalid Move");
        } else {
            // Checks for a valid move, and if the player moving is the right color
            if (validMoves.contains(new Move(m.frow, m.fcol, m.trow, m.tcol, cur.type, -1))
                    && cur.color == state.getTurn()) {

                Piece p = state.getPieceAt(m.trow, m.tcol);
                boolean enPassant = state.isEnPassant(cur, m.fcol, m.trow, m.tcol);
                retState = (p != null || enPassant ? 1 : retState); // Capture
                state.updatePieceInMap(state, cur, m.frow, m.fcol, m.trow, m.tcol);
                state.afterMove(cur, m.frow, m.fcol, m.trow, m.tcol, enPassant);

                botPromotion(cur, state, m);

                retState = (castle(state, cur, m.frow, m.fcol, m.trow, m.tcol) == true ? 2 : retState); // Castle
                updateCastleRights(state, m.frow, m.fcol, m.trow, m.tcol);

                state.nextTurn();
                retState = (state.kingThreatened() == true ? 3 : retState); // Check
                return retState;
            }
        }
        return -1;
    }

    public void botPromotion(Piece cur, State state, Move m) {
        if (cur.type == 1 && m.piece != 1) {
            state.map.remove(new Location(cur.row, cur.col));
            switch (m.piece) { // The promotion piece chosen by this move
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
        ArrayList<Move> next = state.getValidMoves();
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
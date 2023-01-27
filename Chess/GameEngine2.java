import java.util.ArrayList;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

public class GameEngine2 {
    static int[][] startingBoard = { { -3, -2, -4, -5, -6, -4, -2, -3 },
            { -1, -1, -1, -1, -1, -1, -1, -1 },
            { 0, 0, 0, 0, 0, 0, 0, 0 },
            { 0, 0, 0, 0, 0, 0, 0, 0 },
            { 0, 0, 0, 0, 0, 0, 0, 0 },
            { 0, 0, 0, 0, 0, 0, 0, 0 },
            { 1, 1, 1, 1, 1, 1, 1, 1 },
            { 3, 2, 4, 5, 6, 4, 2, 3 } };
    // 1:pawn, 2:knight, 3:rook, 4:bishop, 5:queen, 6:king

    JFrame parent;
    AITurn aiType;
    State curState;

    public GameEngine2(JFrame parent, AITurn ai) {
        this.parent = parent;
        this.aiType = ai;
        curState = new State(startingBoard);

    }

    public boolean[][] getThreatened(State s) { // gets the pieces threatened by the current turn player
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                s.threat[i][j] = false;
            }
        }

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if ((s.turn && s.getPieceAt(i, j) > 0)
                        || (!s.turn && s.getPieceAt(i, j) < 0)) {
                    for (int row = 0; row < 8; row++) {
                        for (int col = 0; col < 8; col++) {
                            if (tryThreat(s, i, j, row, col)) {
                                s.threat[row][col] = true;
                            }
                        }
                    }
                }
            }
        }
        return s.threat;
    }

    public boolean tryThreat(State s, int frow, int fcol, int trow, int tcol) {
        // A few immediate checks to test if a move is valid
        if (s.turn && s.getPieceAt(frow, fcol) <= 0) {
            return false;
        } // White chose an invalid piece
        if (!s.turn && s.getPieceAt(frow, fcol) >= 0) {
            return false;
        } // Black chose an invalid piece
        if (trow == frow && fcol == tcol) {
            return false;
        } // Trying to place a piece in the same position

        switch (Math.abs(s.getPieceAt(frow, fcol))) {
            case (1): // pawn
                return pawnThreat(s, frow, fcol, trow, tcol);
            case (2): // knight
                return knightThreat(frow, fcol, trow, tcol);
            case (3): // rook
                return rookThreat(s, frow, fcol, trow, tcol);
            case (4): // bishop
                return bishopThreat(s, frow, fcol, trow, tcol);
            case (5): // queen
                return queenThreat(s, frow, fcol, trow, tcol);
            case (6): // king
                return kingThreat(frow, fcol, trow, tcol);
            default:
                return false;
        }
    }

    public void getValidMoves(State s) {
        // Clear any previous valid moves
        s.validMoves.clear();

        // Clear the 2d map from last cycle
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                s.possibleMoves[i][j] = false;
            }
        }
        

        // Find the position of the king
        int kingRow = -1;
        int kingCol = -1;
        for (int i = 0; i < 8; i++) {
            for (int k = 0; k < 8; k++) {
                if ((!s.turn && s.getPieceAt(i, k) == -6)
                        || (s.turn && s.getPieceAt(i, k) == 6)) {
                    kingRow = i;
                    kingCol = k;
                    break;
                }
            }
        }

        if (kingRow == -1 || kingCol == -1) { // Stops game loop if the game is over
            return;
        }

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                // If the piece matches the player's curState.turn
                if (!s.turn && s.getPieceAt(i, j) < 0 || s.turn && s.getPieceAt(i, j) > 0) {
                    // Loop over every tile on the board
                    for (int row = 0; row < 8; row++) {
                        for (int col = 0; col < 8; col++) {
                            // Sees if the attempted move is possible
                            if (checkMove(s, i, j, row, col)) {
                                // If the king is moved, get the new position so it doesnt go into check
                                if (Math.abs(s.getPieceAt(i, j)) == 6) {
                                    kingRow = row;
                                    kingCol = col;
                                }
                                // Store the piece located at the target so it doesn't get anihilated
                                int tmp = s.getPieceAt(row, col);

                                // Swap the pieces and current curState.turn
                                masterMove(s, i, j, row, col);
                                s.turn = !s.turn;

                                // Get all threatened tiles from the other player
                                getThreatened(s);

                                if (s.threat[kingRow][kingCol] == false) {
                                    // prevent king from moving into check
                                    if ((Math.abs(s.getPieceAt(row, col)) == 6
                                            && s.threat[row][col] == false)
                                            || (Math.abs(s.getPieceAt(row, col)) != 6)) {
                                        s.possibleMoves[row][col] = true;
                                        Move m = new Move(i, j, row, col, s.getPieceAt(row, col), tmp);
                                        s.validMoves.add(m);
                                    }
                                }

                                // I think this resets the king coords?
                                if (Math.abs(s.getPieceAt(row, col)) == 6) {
                                    kingRow = i;
                                    kingCol = j;
                                }

                                // Move pieces back to how they were and reset curState.turn
                                masterMove(s, row, col, i, j);
                                s.setPieceAt(row, col, tmp);
                                s.turn = !s.turn;
                            }
                        }
                    }
                }
            }
        }
    }

    public void masterMove(State s, int frow, int fcol, int trow, int tcol) {
        s.setPieceAt(trow, tcol, s.getPieceAt(frow, fcol));
        s.setPieceAt(frow, fcol, 0);
    }

    public boolean isTerminal(State s) {
        getValidMoves(s);
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (s.possibleMoves[i][j] == true) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean checkMove(State s, int frow, int fcol, int trow, int tcol) {
        // A few immediate checks to test if a move is valid
        if (s.turn && s.getPieceAt(frow, fcol) <= 0) {
            return false;
        } // White chose an invalid piece
        if (!s.turn && s.getPieceAt(frow, fcol) >= 0) {
            return false;
        } // Black chose an invalid piece
        if (trow == frow && fcol == tcol) {
            return false;
        } // Trying to place a piece in the same position
        if (s.getPieceAt(frow, fcol) > 0 && s.getPieceAt(trow, tcol) > 0) {
            return false;
        } // White capture white
        if (s.getPieceAt(frow, fcol) < 0 && s.getPieceAt(trow, tcol) < 0) {
            return false;
        } // Black capture black

        switch (Math.abs(s.getPieceAt(frow, fcol))) {
            case (1): // pawn
                return movePawn(s, frow, fcol, trow, tcol);
            case (2): // knight
                return moveKnight(s, frow, fcol, trow, tcol);
            case (3): // rook
                return moveRook(s, frow, fcol, trow, tcol);
            case (4): // bishop
                return moveBishop(s, frow, fcol, trow, tcol);
            case (5): // queen
                return moveQueen(s, frow, fcol, trow, tcol);
            case (6): // king
                return moveKing(s, frow, fcol, trow, tcol);
            default:
                return false;
        }
    }

    public boolean movePawn(State s, int frow, int fcol, int trow, int tcol) {
        // TODO: Add promotion for AI

        if (s.turn && s.getPieceAt(trow, tcol) <= 0) { // white case
            if (Math.abs(tcol - fcol) == 1 && frow - trow == 1 && s.getPieceAt(trow, tcol) < 0) {
                // capture on diag

                return true;
            }

            if ((tcol - fcol) == 0 && s.getPieceAt(trow, tcol) == 0) {
                if (frow == 6 && frow - trow == 2 && s.getPieceAt(5, tcol) == 0) {
                    // extra move from start
                    return true;
                }

                if (frow - trow == 1) {
                    // standard move
                    return true;

                }
            }

        } else if (!s.turn && s.getPieceAt(trow, tcol) >= 0) { // Black case
            if (Math.abs(tcol - fcol) == 1 && frow - trow == -1 && s.getPieceAt(trow, tcol) > 0) {
                // capture on diag
                return true;
            }

            if ((tcol - fcol) == 0 && s.getPieceAt(trow, tcol) == 0) {
                if (frow == 1 && frow - trow == -2 && s.getPieceAt(2, tcol) == 0) {
                    // extra move from start
                    return true;
                }

                if (frow - trow == -1) {
                    // standard move
                    return true;
                }
            }
        }

        return false;
    }

    public boolean moveKnight(State s, int frow, int fcol, int trow, int tcol) {
        if ((s.turn && s.getPieceAt(trow, tcol) <= 0)
                || (!s.turn && s.getPieceAt(trow, tcol) >= 0)) {
            if ((Math.abs(frow - trow) == 2 && Math.abs(fcol - tcol) == 1) ||
                    (Math.abs(frow - trow) == 1 && Math.abs(fcol - tcol) == 2)) {

                return true;
            }
        }
        return false;
    }

    // TODO figure out how to check for castling
    public boolean moveRook(State s, int frow, int fcol, int trow, int tcol) {
        if ((s.turn && s.getPieceAt(trow, tcol) <= 0)
                || (!s.turn && s.getPieceAt(trow, tcol) >= 0)) {
            if (fcol == tcol) {
                // move along row
                int min = Math.min(frow, trow);
                int max = Math.max(frow, trow);
                for (int i = min + 1; i < max; i++) {
                    if (s.getPieceAt(i, fcol) != 0) {
                        return false;
                    }
                }
                return true;

            } else if (frow == trow) {
                // move along col
                int min = Math.min(fcol, tcol);
                int max = Math.max(fcol, tcol);
                for (int i = min + 1; i < max; i++) {
                    if (s.getPieceAt(frow, i) != 0) {
                        return false;
                    }
                }
                return true;
            }
        }
        return false;
    }

    public boolean moveBishop(State s, int frow, int fcol, int trow, int tcol) {
        if (!(Math.abs(trow - frow) == Math.abs(tcol - fcol))) {
            return false;
        }

        if ((s.turn && s.getPieceAt(trow, tcol) <= 0)
                || (!s.turn && s.getPieceAt(trow, tcol) >= 0)) {
            int rowOffset = frow < trow ? 1 : -1;
            int colOffset = fcol < tcol ? 1 : -1;
            int y = fcol + colOffset;

            for (int x = frow + rowOffset; x != trow; x += rowOffset) {
                if (s.getPieceAt(x, y) != 0) {
                    return false;
                }
                y += colOffset;
            }

            return true;

        }
        return false;
    }

    public boolean moveQueen(State s, int frow, int fcol, int trow, int tcol) {
        boolean r = moveRook(s, frow, fcol, trow, tcol);
        if (!r) {
            r = moveBishop(s, frow, fcol, trow, tcol);
        }
        return r;
    }

    public boolean moveKing(State s, int frow, int fcol, int trow, int tcol) {
        // TODO Add condition so king cannot castle when in check
        if (s.wCastleR && s.getPieceAt(7, 5) == 0 && s.getPieceAt(7, 6) == 0 && trow == 7
                && tcol == 6) {
            // White castle right
            return true;
        } else if (s.wCastleL && s.getPieceAt(7, 1) == 0 && s.getPieceAt(7, 2) == 0
                && s.getPieceAt(7, 3) == 0 && trow == 7
                && tcol == 2) {
            // White castle left
            return true;
        } else if (s.bCastleL && s.getPieceAt(0, 5) == 0 && s.getPieceAt(0, 6) == 0 && trow == 0
                && tcol == 6) {
            // Black castle right
            return true;
        } else if (s.bCastleL && s.getPieceAt(0, 1) == 0 && s.getPieceAt(0, 2) == 0
                && s.getPieceAt(0, 3) == 0 && trow == 0
                && tcol == 2) {
            // Black castle left
            return true;
        }

        if ((s.turn && s.getPieceAt(trow, tcol) <= 0)
                || (!s.turn && s.getPieceAt(trow, tcol) >= 0)) {
            if (Math.abs(trow - frow) <= 1 && Math.abs(tcol - fcol) <= 1) {
                return true;
            }
        }
        return false;
    }
    /*
     * =============================================================================
     */

    public boolean pawnThreat(State s, int frow, int fcol, int trow, int tcol) {
        if (Math.abs(fcol - tcol) == 1) {
            if ((s.turn && frow - trow == 1) || (!s.turn && frow - trow == -1)) {
                return true;
            }
        }
        return false;
    }

    public boolean knightThreat(int frow, int fcol, int trow, int tcol) {

        if ((Math.abs(frow - trow) == 2 && Math.abs(fcol - tcol) == 1) ||
                (Math.abs(frow - trow) == 1 && Math.abs(fcol - tcol) == 2)) {
            return true;
        }

        return false;
    }

    public boolean rookThreat(State s, int frow, int fcol, int trow, int tcol) {

        if (fcol == tcol) {
            // move along row
            int min = Math.min(frow, trow);
            int max = Math.max(frow, trow);
            for (int i = min + 1; i < max; i++) {
                if (s.getPieceAt(i, fcol) != 0) {
                    return false;
                }
            }

            return true;

        } else if (frow == trow) {
            // move along col
            int min = Math.min(fcol, tcol);
            int max = Math.max(fcol, tcol);
            for (int i = min + 1; i < max; i++) {
                if (s.getPieceAt(frow, i) != 0) {
                    return false;
                }
            }

            return true;
        }

        return false;
    }

    public boolean bishopThreat(State s, int frow, int fcol, int trow, int tcol) {
        if (!(Math.abs(trow - frow) == Math.abs(tcol - fcol))) {
            return false;
        }

        int rowOffset = frow < trow ? 1 : -1;
        int colOffset = fcol < tcol ? 1 : -1;
        int y = fcol + colOffset;

        for (int x = frow + rowOffset; x != trow; x += rowOffset) {
            if (s.getPieceAt(x, y) != 0) {
                return false;
            }
            y += colOffset;
        }

        return true;
    }

    public boolean queenThreat(State s, int frow, int fcol, int trow, int tcol) {
        boolean r = rookThreat(s, frow, fcol, trow, tcol);
        if (!r) {
            r = bishopThreat(s, frow, fcol, trow, tcol);
        }
        return r;
    }

    public boolean kingThreat(int frow, int fcol, int trow, int tcol) {

        if (Math.abs(trow - frow) <= 1 && Math.abs(tcol - fcol) <= 1) {
            return true;
        }

        return false;
    }

    public boolean castleLogic(State s, int frow, int fcol, int trow, int tcol) {
        // Prevents moving when a piece other than the king is selected
        if (!((frow == 7 || frow == 0) && fcol == 4)) {
            return false;
        }

        if (s.wCastleR && s.getPieceAt(7, 5) == 0 && s.getPieceAt(7, 6) == 0 && trow == 7
                && tcol == 6) {
            // White castle right
            s.setPieceAt(7, 6, 6);
            s.setPieceAt(7, 5, 3);
            s.setPieceAt(7, 7, 0);
            s.setPieceAt(7, 4, 0);
            return true;

        } else if (s.wCastleL && s.getPieceAt(7, 1) == 0 && s.getPieceAt(7, 2) == 0
                && s.getPieceAt(7, 3) == 0 && trow == 7
                && tcol == 2) {
            // White castle left
            s.setPieceAt(7, 2, 6);
            s.setPieceAt(7, 3, 3);
            s.setPieceAt(7, 0, 0);
            s.setPieceAt(7, 4, 0);
            return true;

        } else if (s.bCastleL && s.getPieceAt(0, 5) == 0 && s.getPieceAt(0, 6) == 0 && trow == 0
                && tcol == 6) {
            // Black castle right
            s.setPieceAt(0, 6, -6);
            s.setPieceAt(0, 5, -3);
            s.setPieceAt(0, 7, 0);
            s.setPieceAt(0, 4, 0);
            return true;

        } else if (s.bCastleL && s.getPieceAt(0, 1) == 0 && s.getPieceAt(0, 2) == 0
                && s.getPieceAt(0, 3) == 0 && trow == 0
                && tcol == 2) {
            // Black castle left
            s.setPieceAt(0, 2, -6);
            s.setPieceAt(0, 3, -3);
            s.setPieceAt(0, 0, 0);
            s.setPieceAt(0, 4, 0);
            return true;
        }
        return false;
    }

    // Doesn't mkae thing go to next turn
    public void makeMove(State state, int frow, int fcol, int trow, int tcol, boolean AI) {
        int target = state.getPieceAt(frow, fcol);
        
        if(Math.abs(state.getPieceAt(trow, tcol)) == 6) {
            //System.out.println("BIG ERROR, "  + (state.turn ? "white " : "black ") + " KING HAS BEEN TAKEN");
            return;
         }

        if (!castleLogic(state, frow, fcol, trow, tcol)) {
            masterMove(state, frow, fcol, trow, tcol);
        }

        // TODO remove option to castle if a rook is captured

        // Logic for updating castling
        if (Math.abs(state.getPieceAt(trow, tcol)) == 3) {
            if (frow == 7) {
                // white rooks
                if (fcol == 0) {
                    state.wCastleL = false;
                } else if (fcol == 7) {
                    state.wCastleR = false;
                }
            } else if (frow == 0) {
                // black rooks
                if (fcol == 0) {
                    state.bCastleL = false;
                } else if (fcol == 7) {
                    state.bCastleR = false;
                }
            }
        }
        if (trow == 0) {
            if (tcol == 0) {
                state.bCastleL = false;
            }
            if (tcol == 7) {
                state.bCastleR = false;
            }
        } else if (trow == 7) {
            if (tcol == 0) {
                state.wCastleL = false;
            }
            if (tcol == 7) {
                state.wCastleR = false;
            }
        }

        if (state.getPieceAt(trow, tcol) == 6) {
            state.wCastleL = false;
            state.wCastleR = false;
        }

        if (state.getPieceAt(trow, tcol) == -6) {
            state.bCastleL = false;
            state.bCastleR = false;
        }

        // Promotes a pawn if it reaches the other side of the board

        String[] promotionOptions = { "Knight", "Rook", "Bishop", "Queen" };
        if (Math.abs(state.getPieceAt(trow, tcol)) == 1 && ((state.turn && trow == 0) || (!state.turn && trow == 7))) {

            if (!AI) {
                int n = JOptionPane.showOptionDialog(parent,
                        "Choose a promotion",
                        "Pawn Promotion",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        new ImageIcon("Pieces\\" + ((!state.turn) ? "b" : "w") + "Pawn.png"),
                        promotionOptions,
                        promotionOptions[3]);

                state.setPieceAt(trow, tcol, (n + 2) * (state.turn ? 1 : -1));
            } else {
                state.setPieceAt(trow, tcol, 5 * (state.turn ? 1 : -1));
            }
        }

    }

    public void nextTurn(int frow, int fcol, int trow, int tcol) {
        // if (curState.turn) {
        //     int index = miniMaxAlphaBeta(5, curState.getCopy());
        //     getValidMoves(curState);
        //     System.out.println(curState.validMoves.get(index));
        // }

        getValidMoves(curState);
        int target = curState.getPieceAt(frow, fcol);
        Move check = new Move(frow, fcol, trow, tcol, target, curState.getPieceAt(trow, tcol));

        if (curState.validMoves.contains(check)) {
            makeMove(curState, frow, fcol, trow, tcol, false);
            System.out.println(
                    "Moved " + curState.getPieceAt(trow, tcol) + " @r" + frow + "c" + fcol + " to r" + trow + "c"
                            + tcol);
            if (target != 0) {
                System.out.println("Captured " + target + " @r" + trow + "c" + tcol);
            }
            curState.turn = !curState.turn;
        } else {
            System.out.println("Invalid Move!");
        }

        if (isTerminal(curState)) { // Stops game loop if the game is over
            Driver.gameOver = true;
            Driver.winner = curState.turn;
        }

        System.out.println("Valid moves for " + ((!curState.turn) ? "Black:" : "White:"));
        for (int k = 0; k < curState.validMoves.size(); k++) {
            System.out.println("    " + curState.validMoves.get(k));
        }

        if (!curState.turn && curState.validMoves.size() > 0) {
            getValidMoves(curState);
            aiType.nextTurn(this);
        }
    }

    public void printGame(State s) {
        for (int i = 0; i < 8; i++) {
            System.out.print(i + ": ");
            for (int j = 0; j < 8; j++) {
                System.out.printf("%2d ", s.getPieceAt(i, j));
            }
            System.out.println();
        }
        System.out.println("   .. .. .. .. .. .. .. ..");
        System.out.println("    0  1  2  3  4  5  6  7");
    }

    public void printThreat() {
        System.out.println("threatened by:" + (curState.turn == true ? "white" : "black"));
        for (int i = 0; i < 8; i++) {
            System.out.print(i + ": ");
            for (int j = 0; j < 8; j++) {
                System.out.print(curState.threat[i][j] == true ? " 1 " : " 0 ");
            }
            System.out.println();
        }
        System.out.println("   .. .. .. .. .. .. .. ..");
        System.out.println("    0  1  2  3  4  5  6  7");
    }

    // Edit this to exclude searching on terminal states
    public int[] recursiveABUtil(State s, boolean max, int depth, int[] abu) {
        ArrayList<State> curLevel = new ArrayList<State>();

        isTerminal(s);
           
        //printGame(s);
        getValidMoves(s);

        // System.out.println(depth + " " + s.validMoves.size());
        for (int i = 0; i < s.validMoves.size(); i++) {
            State copy = s.getCopy();
            Move m = s.validMoves.get(i);

            makeMove(copy, m.frow, m.fcol, m.trow, m.tcol, true);
            if(s.getUtility() != 0) {
                System.out.println(m);
            }
            s.turn = !s.turn;
            curLevel.add(copy);

        }

        // had to change as double int[] storage notation was weird
        if (curLevel.size() == 0 || depth == 0) {
            System.out.println(s.getUtility());
            return new int[] { abu[0], abu[1], s.getUtility() };
        }

        if (max) {
            for (int i = 0; i < curLevel.size(); i++) {
                //if (!curLevel.get(i).isTerminal()) {

                    int[] cur = recursiveABUtil(curLevel.get(i), !max, depth - 1, abu);

                    if (cur[2] >= abu[1]) {
                        // Prune the current child

                        break;
                    }
                    abu[0] = Math.max(abu[0], cur[2]);
                    abu[2] = cur[2];
                }
            //}
            return abu;
        } else {
            for (int i = 0; i < curLevel.size(); i++) {
              //  if (!curLevel.get(i).isTerminal()) {
                    int[] cur = recursiveABUtil(curLevel.get(i), !max, depth - 1, abu);
                    if (cur[2] <= abu[0]) {
                        // Prune the current child

                        break;
                    }
                    abu[1] = Math.min(abu[1], cur[2]);
                    abu[2] = cur[2];
                //}
            }

            return abu;
        }
    }

    public int miniMaxAlphaBeta(int maxDepth, State s) {
        long start = System.nanoTime();

        ArrayList<State> nextGen = new ArrayList<State>();
        getValidMoves(s);

        for (int i = 0; i < s.validMoves.size(); i++) {
            State copy = s.getCopy();
            Move m = s.validMoves.get(i);
            makeMove(copy, m.frow, m.fcol, m.trow, m.tcol, true);
            copy.turn = !copy.turn;

            // System.out.println(copy.validMoves.size());
            nextGen.add(copy);

        }

        int[] storage = new int[nextGen.size()];

        for (int i = 0; i < storage.length; i++) {
            // Stores the utility value of int[] alpha-beta-util
            storage[i] = recursiveABUtil(nextGen.get(i), false, maxDepth,
                    new int[] { Integer.MIN_VALUE, Integer.MAX_VALUE, 0 })[2];
        }

        int max = storage[0];
        int index = 0;
        for (int i = 1; i < storage.length; i++) {
            if (storage[i] > max) {
                max = storage[i];
                index = i;
            }
        }

        System.out.print("Found best move in " + (System.nanoTime() - start) / 1000000000.0 + " seconds: ");
        return index;
    }

    // public int adversarialSearch(State s) {
    // long start = System.nanoTime();

    // ArrayList<State> nextGen = new ArrayList<State>();
    // getValidMoves();
    // for (int i = 0; i < s.validMoves.size(); i++) {
    // State copy = s.getCopy();
    // Move m = s.validMoves.get(i);
    // makeMove(copy, m.frow, m.fcol, m.trow, m.tcol);
    // //copy.turn = !copy.turn;
    // nextGen.add(copy);

    // }
    // //ArrayList<State> nextGen = nextGeneration(startingState,
    // startingState.turn);
    // int[] storage = new int[nextGen.size()];

    // for(int i = 0; i < storage.length; i++) {
    // storage[i] = recursiveUtil(nextGen.get(i), false, 0);
    // }

    // int max = storage[0];
    // int index = 0;
    // for(int i = 1; i < storage.length; i++) {
    // if(storage[i] > max) {
    // max = storage[i];
    // index = i;
    // }
    // }

    // System.out.print("Found best move in " + (System.nanoTime() -
    // start)/1000000000.0 + " seconds: ");
    // return index;
    // }

    // public int recursiveUtil(State s, boolean max, int statesSearched) {

    // ArrayList<State> nextGen = new ArrayList<State>();
    // getValidMoves();
    // for (int i = 0; i < s.validMoves.size(); i++) {
    // State copy = s.getCopy();
    // Move m = s.validMoves.get(i);
    // makeMove(copy, m.frow, m.fcol, m.trow, m.tcol);
    // nextGen.add(copy);
    // statesSearched += 1;
    // }

    // int[] utilArray = new int[nextGen.size()];

    // if(nextGen.size() == 0) {
    // return s.getUtility();
    // }
    // for(int i = 0; i < nextGen.size(); i++) {
    // if(nextGen.get(i).isTerminal()) {
    // utilArray[i] = nextGen.get(i).getUtility();
    // } else {
    // utilArray[i] = recursiveUtil(nextGen.get(i), !max, statesSearched);
    // }
    // }

    // int ret = utilArray[0];
    // for(int i = 1; i < nextGen.size(); i++) {
    // // MAX CASE || MIN CASE
    // if(max && utilArray[i] > ret || !max && utilArray[i] < ret) {
    // ret = utilArray[i];
    // }
    // }

    // return ret;
    // }

}

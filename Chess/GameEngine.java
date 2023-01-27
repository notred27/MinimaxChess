import java.util.ArrayList;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

public class GameEngine {
    int[][] gameBoard = { { -3, -2, -4, -5, -6, -4, -2, -3 },
            { -1, -1, -1, -1, -1, -1, -1, -1 },
            { 0, 0, 0, 0, 0, 0, 0, 0 },
            { 0, 0, 0, 0, 0, 0, 0, 0 },
            { 0, 0, 0, 0, 0, 0, 0, 0 },
            { 0, 0, 0, 0, 0, 0, 0, 0 },
            { 1, 1, 1, 1, 1, 1, 1, 1 },
            { 3, 2, 4, 5, 6, 4, 2, 3 } };
    // 1:pawn, 2:knight, 3:rook, 4:bishop, 5:queen, 6:king

    boolean turn = true; // white:true black:false
    boolean[][] threat = new boolean[8][8]; // An array of the current spaces that are threatened by the other player
    boolean[][] possibleMoves = new boolean[8][8];

    // Booleans to keep track of if the player can castle
    boolean bCastleL = true;
    boolean bCastleR = true;
    boolean wCastleL = true;
    boolean wCastleR = true;

    ArrayList<Move> validMoves = new ArrayList<Move>();
    JFrame parent;
    AITurn aiType;

    public GameEngine(JFrame parent, AITurn ai) {
        this.parent = parent;
        this.aiType = ai;
    }

    public boolean[][] getThreatened() { // gets the pieces threatened by the current turn player
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                threat[i][j] = false;
            }
        }

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if ((turn && gameBoard[i][j] > 0) || (!turn && gameBoard[i][j] < 0)) {
                    for (int row = 0; row < 8; row++) {
                        for (int col = 0; col < 8; col++) {
                            if (tryThreat(i, j, row, col)) {
                                threat[row][col] = true;
                            }
                        }
                    }
                }
            }
        }
        return threat;
    }

    public boolean tryThreat(int frow, int fcol, int trow, int tcol) {
        // A few immediate checks to test if a move is valid
        if (turn && gameBoard[frow][fcol] <= 0) {
            return false;
        } // White chose an invalid piece
        if (!turn && gameBoard[frow][fcol] >= 0) {
            return false;
        } // Black chose an invalid piece
        if (trow == frow && fcol == tcol) {
            return false;
        } // Trying to place a piece in the same position

        switch (Math.abs(gameBoard[frow][fcol])) {
            case (1): // pawn
                return pawnThreat(frow, fcol, trow, tcol);
            case (2): // knight
                return knightThreat(frow, fcol, trow, tcol);
            case (3): // rook
                return rookThreat(frow, fcol, trow, tcol);
            case (4): // bishop
                return bishopThreat(frow, fcol, trow, tcol);
            case (5): // queen
                return queenThreat(frow, fcol, trow, tcol);
            case (6): // king
                return kingThreat(frow, fcol, trow, tcol);
            default:
                return false;
        }
    }

    public void getValidMoves() {
        // Clear the 2d map from last cycle
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                possibleMoves[i][j] = false;
            }
        }
        // Clear any previous valid moves
        validMoves.clear();

        // Find the position of the king
        int kingRow = -1;
        int kingCol = -1;
        for (int i = 0; i < 8; i++) {
            for (int k = 0; k < 8; k++) {
                if ((!turn && gameBoard[i][k] == -6) || (turn && gameBoard[i][k] == 6)) {
                    kingRow = i;
                    kingCol = k;
                    break;
                }
            }
        }

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                //If the piece matches the player's turn
                if (!turn && gameBoard[i][j] < 0 || turn && gameBoard[i][j] > 0) {
                    //Loop over every tile on the board
                    for (int row = 0; row < 8; row++) {
                        for (int col = 0; col < 8; col++) {
                            //Sees if the attempted move is possible
                            if (checkMove(i, j, row, col)) {
                                //If the king is moved, get the new position so it doesnt go into check
                                if (Math.abs(gameBoard[i][j]) == 6) {
                                    kingRow = row;
                                    kingCol = col;
                                }
                                //Store the piece located at the target so it doesn't get anihilated 
                                int tmp = gameBoard[row][col];

                                //Swap the pieces and current turn
                                masterMove(i, j, row, col);
                                turn = !turn;

                                //Get all threatened tiles from the other player
                                getThreatened();

                                if (threat[kingRow][kingCol] == false) {
                                    // prevent king from moving into check
                                    if ((Math.abs(gameBoard[row][col]) == 6 && threat[row][col] == false) || (Math.abs(gameBoard[row][col]) != 6)) {
                                        possibleMoves[row][col] = true;
                                        Move m = new Move(i, j, row, col, gameBoard[row][col], tmp);
                                        validMoves.add(m);
                                    }
                                }

                                //I think this resets the king coords?
                                if (Math.abs(gameBoard[row][col]) == 6) {
                                    kingRow = i;
                                    kingCol = j;
                                }

                                //Move pieces back to how they were and reset turn
                                masterMove(row, col, i, j);
                                gameBoard[row][col] = tmp;
                                turn = !turn;
                            }
                        }
                    }
                }
            }
        }
    }

    public void masterMove(int frow, int fcol, int trow, int tcol) {
        gameBoard[trow][tcol] = gameBoard[frow][fcol];
        gameBoard[frow][fcol] = 0;
    }

    public boolean isTerminal() {
        getValidMoves();
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (possibleMoves[i][j] == true) {
                    return false;
                }
            }
        }
        return true;
    }

    
    public boolean checkMove(int frow, int fcol, int trow, int tcol) {
        // A few immediate checks to test if a move is valid
        if (turn && gameBoard[frow][fcol] <= 0) {
            return false;
        } // White chose an invalid piece
        if (!turn && gameBoard[frow][fcol] >= 0) {
            return false;
        } // Black chose an invalid piece
        if (trow == frow && fcol == tcol) {
            return false;
        } // Trying to place a piece in the same position
        if (gameBoard[frow][fcol] > 0 && gameBoard[trow][tcol] > 0) {
            return false;
        } // White capture white
        if (gameBoard[frow][fcol] < 0 && gameBoard[trow][tcol] < 0) {
            return false;
        } // Black capture black

        switch (Math.abs(gameBoard[frow][fcol])) {
            case (1): // pawn
                return movePawn(frow, fcol, trow, tcol);
            case (2): // knight
                return moveKnight(frow, fcol, trow, tcol);
            case (3): // rook
                return moveRook(frow, fcol, trow, tcol);
            case (4): // bishop
                return moveBishop(frow, fcol, trow, tcol);
            case (5): // queen
                return moveQueen(frow, fcol, trow, tcol);
            case (6): // king
                return moveKing(frow, fcol, trow, tcol);
            default:
                return false;
        }
    }

    public boolean movePawn(int frow, int fcol, int trow, int tcol) {
        // TODO: Add promotion for AI

        if (turn && gameBoard[trow][tcol] <= 0) { // white case
            if (Math.abs(tcol - fcol) == 1 && frow - trow == 1 && gameBoard[trow][tcol] < 0) {
                // capture on diag

                return true;
            }

            if ((tcol - fcol) == 0 && gameBoard[trow][tcol] == 0) {
                if (frow == 6 && frow - trow == 2 && gameBoard[5][tcol] == 0) {
                    // extra move from start
                    return true;
                }

                if (frow - trow == 1) {
                    // standard move
                    return true;

                }
            }

        } else if (!turn && gameBoard[trow][tcol] >= 0) { // Black case
            if (Math.abs(tcol - fcol) == 1 && frow - trow == -1 && gameBoard[trow][tcol] > 0) {
                // capture on diag
                return true;
            }

            if ((tcol - fcol) == 0 && gameBoard[trow][tcol] == 0) {
                if (frow == 1 && frow - trow == -2 && gameBoard[2][tcol] == 0) {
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

    public boolean moveKnight(int frow, int fcol, int trow, int tcol) {
        if ((turn && gameBoard[trow][tcol] <= 0) || (!turn && gameBoard[trow][tcol] >= 0)) {
            if ((Math.abs(frow - trow) == 2 && Math.abs(fcol - tcol) == 1) ||
                    (Math.abs(frow - trow) == 1 && Math.abs(fcol - tcol) == 2)) {

                return true;
            }
        }
        return false;
    }

    // TODO figure out how to check for castling
    public boolean moveRook(int frow, int fcol, int trow, int tcol) {
        if ((turn && gameBoard[trow][tcol] <= 0) || (!turn && gameBoard[trow][tcol] >= 0)) {
            if (fcol == tcol) {
                // move along row
                int min = Math.min(frow, trow);
                int max = Math.max(frow, trow);
                for (int i = min + 1; i < max; i++) {
                    if (gameBoard[i][fcol] != 0) {
                        return false;
                    }
                }
                return true;

            } else if (frow == trow) {
                // move along col
                int min = Math.min(fcol, tcol);
                int max = Math.max(fcol, tcol);
                for (int i = min + 1; i < max; i++) {
                    if (gameBoard[frow][i] != 0) {
                        return false;
                    }
                }
                return true;
            }
        }
        return false;
    }

    public boolean moveBishop(int frow, int fcol, int trow, int tcol) {
        if (!(Math.abs(trow - frow) == Math.abs(tcol - fcol))) {
            return false;
        }

        if ((turn && gameBoard[trow][tcol] <= 0) || (!turn && gameBoard[trow][tcol] >= 0)) {
            int rowOffset = frow < trow ? 1 : -1;
            int colOffset = fcol < tcol ? 1 : -1;
            int y = fcol + colOffset;

            for (int x = frow + rowOffset; x != trow; x += rowOffset) {
                if (gameBoard[x][y] != 0) {
                    return false;
                }
                y += colOffset;
            }

            return true;

        }
        return false;
    }

    public boolean moveQueen(int frow, int fcol, int trow, int tcol) {
        boolean r = moveRook(frow, fcol, trow, tcol);
        if (!r) {
            r = moveBishop(frow, fcol, trow, tcol);
        }
        return r;
    }

    public boolean moveKing(int frow, int fcol, int trow, int tcol) {
        // TODO Add condition so king cannot castle when in check
        if (wCastleR && gameBoard[7][5] == 0 && gameBoard[7][6] == 0 && trow == 7 && tcol == 6) {
            // White castle right
            return true;
        } else if (wCastleL && gameBoard[7][1] == 0 && gameBoard[7][2] == 0 && gameBoard[7][3] == 0 && trow == 7
                && tcol == 2) {
            // White castle left
            return true;
        } else if (bCastleL && gameBoard[0][5] == 0 && gameBoard[0][6] == 0 && trow == 0 && tcol == 6) {
            // Black castle right
            return true;
        } else if (bCastleL && gameBoard[0][1] == 0 && gameBoard[0][2] == 0 && gameBoard[0][3] == 0 && trow == 0
                && tcol == 2) {
            // Black castle left
            return true;
        }

        if ((turn && gameBoard[trow][tcol] <= 0) || (!turn && gameBoard[trow][tcol] >= 0)) {
            if (Math.abs(trow - frow) <= 1 && Math.abs(tcol - fcol) <= 1) {
                return true;
            }
        }
        return false;
    }
    /*
     * =============================================================================
     */

    public boolean pawnThreat(int frow, int fcol, int trow, int tcol) {
        if (Math.abs(fcol - tcol) == 1) {
            if ((turn && frow - trow == 1) || (!turn && frow - trow == -1)) {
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

    public boolean rookThreat(int frow, int fcol, int trow, int tcol) {

        if (fcol == tcol) {
            // move along row
            int min = Math.min(frow, trow);
            int max = Math.max(frow, trow);
            for (int i = min + 1; i < max; i++) {
                if (gameBoard[i][fcol] != 0) {
                    return false;
                }
            }

            return true;

        } else if (frow == trow) {
            // move along col
            int min = Math.min(fcol, tcol);
            int max = Math.max(fcol, tcol);
            for (int i = min + 1; i < max; i++) {
                if (gameBoard[frow][i] != 0) {
                    return false;
                }
            }

            return true;
        }

        return false;
    }

    public boolean bishopThreat(int frow, int fcol, int trow, int tcol) {
        if (!(Math.abs(trow - frow) == Math.abs(tcol - fcol))) {
            return false;
        }

        int rowOffset = frow < trow ? 1 : -1;
        int colOffset = fcol < tcol ? 1 : -1;
        int y = fcol + colOffset;

        for (int x = frow + rowOffset; x != trow; x += rowOffset) {
            if (gameBoard[x][y] != 0) {
                return false;
            }
            y += colOffset;
        }

        return true;
    }

    public boolean queenThreat(int frow, int fcol, int trow, int tcol) {
        boolean r = rookThreat(frow, fcol, trow, tcol);
        if (!r) {
            r = bishopThreat(frow, fcol, trow, tcol);
        }
        return r;
    }

    public boolean kingThreat(int frow, int fcol, int trow, int tcol) {

        if (Math.abs(trow - frow) <= 1 && Math.abs(tcol - fcol) <= 1) {
            return true;
        }

        return false;
    }

    public boolean castleLogic(int frow, int fcol, int trow, int tcol) {
        // Prevents moving when a piece other than the king is selected
        if (!((frow == 7 || frow == 0) && fcol == 4)) {
            return false;
        }

        if (wCastleR && gameBoard[7][5] == 0 && gameBoard[7][6] == 0 && trow == 7 && tcol == 6) {
            // White castle right
            gameBoard[7][6] = 6;
            gameBoard[7][5] = 3;
            gameBoard[7][7] = 0;
            gameBoard[7][4] = 0;
            return true;

        } else if (wCastleL && gameBoard[7][1] == 0 && gameBoard[7][2] == 0 && gameBoard[7][3] == 0 && trow == 7
                && tcol == 2) {
            // White castle left
            gameBoard[7][2] = 6;
            gameBoard[7][3] = 3;
            gameBoard[7][0] = 0;
            gameBoard[7][4] = 0;
            return true;

        } else if (bCastleL && gameBoard[0][5] == 0 && gameBoard[0][6] == 0 && trow == 0 && tcol == 6) {
            // Black castle right
            gameBoard[0][6] = -6;
            gameBoard[0][5] = -3;
            gameBoard[0][7] = 0;
            gameBoard[0][4] = 0;
            return true;

        } else if (bCastleL && gameBoard[0][1] == 0 && gameBoard[0][2] == 0 && gameBoard[0][3] == 0 && trow == 0
                && tcol == 2) {
            // Black castle left
            gameBoard[0][2] = -6;
            gameBoard[0][3] = -3;
            gameBoard[0][0] = 0;
            gameBoard[0][4] = 0;
            return true;
        }
        return false;
    }

    public void nextTurn(int frow, int fcol, int trow, int tcol) {
        getValidMoves();
        int target = gameBoard[frow][fcol];
        Move check = new Move(frow, fcol, trow, tcol, target, gameBoard[trow][tcol]);

        if (validMoves.contains(check)) {
            if (!castleLogic(frow, fcol, trow, tcol)) {
                masterMove(frow, fcol, trow, tcol);
            }

            //TODO remove option to castle if a rook is captured

            // Logic for updating castling
            if (Math.abs(gameBoard[trow][tcol]) == 3) {
                if (frow == 7) {
                    // white rooks
                    if (fcol == 0) {
                        wCastleL = false;
                    } else if (fcol == 7) {
                        wCastleR = false;
                    }
                } else if (frow == 0) {
                    // black rooks
                    if (fcol == 0) {
                        bCastleL = false;
                    } else if (fcol == 7) {
                        bCastleR = false;
                    }
                }
            }

            if (gameBoard[trow][tcol] == 6) {
                wCastleL = false;
                wCastleR = false;
            }

            if (gameBoard[trow][tcol] == -6) {
                bCastleL = false;
                bCastleR = false;
            }

            System.out.println(
                    "Moved " + gameBoard[trow][tcol] + " @r" + frow + "c" + fcol + " to r" + trow + "c" + tcol);
            if (target != 0) {
                System.out.println("Captured " + target + " @r" + trow + "c" + tcol);
            }

            // Promotes a pawn if it reaches the other side of the board
            String[] promotionOptions = { "Knight", "Rook", "Bishop", "Queen" };
            if (Math.abs(gameBoard[trow][tcol]) == 1 && ((turn && trow == 0) || (!turn && trow == 7))) {
                int n = JOptionPane.showOptionDialog(parent,
                        "Choose a promotion",
                        "Pawn Promotion",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        new ImageIcon("Pieces\\" + ((!turn) ? "b" : "w") + "Pawn.png"),
                        promotionOptions,
                        promotionOptions[3]);

                gameBoard[trow][tcol] = (n + 2) * (turn ? 1 : -1);
            }

            this.turn = !turn;
        } else {
            System.out.println("Invalid Move!");
        }

        if (isTerminal()) { // Stops game loop if the game is over
            Driver.gameOver = true;
            Driver.winner = turn;
        }

        System.out.println("Valid moves for " + ((!turn) ? "Black:" : "White:"));
        for (int k = 0; k < validMoves.size(); k++) {
            System.out.println("    " + validMoves.get(k));
        }

        if (!turn && validMoves.size() > 0) {
            getValidMoves();
            aiType.nextTurn(this);
        }
    }

    public void printGame() {
        for (int i = 0; i < 8; i++) {
            System.out.print(i + ": ");
            for (int j = 0; j < 8; j++) {
                System.out.printf("%2d ", gameBoard[i][j]);
            }
            System.out.println();
        }
        System.out.println("   .. .. .. .. .. .. .. ..");
        System.out.println("    0  1  2  3  4  5  6  7");
    }

    public void printThreat() {
        System.out.println("threatened by:" + (turn == true ? "white" : "black"));
        for (int i = 0; i < 8; i++) {
            System.out.print(i + ": ");
            for (int j = 0; j < 8; j++) {
                System.out.print(threat[i][j] == true ? " 1 " : " 0 ");
            }
            System.out.println();
        }
        System.out.println("   .. .. .. .. .. .. .. ..");
        System.out.println("    0  1  2  3  4  5  6  7");
    }
}

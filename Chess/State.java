import java.util.ArrayList;

public class State {
    int[][] board;

    boolean turn = true; // white:true black:false
    boolean[][] threat = new boolean[8][8]; // An array of the current spaces that are threatened by the other player
    boolean[][] possibleMoves = new boolean[8][8];
    ArrayList<Move> validMoves = new ArrayList<Move>();

    // Booleans to keep track of if the player can castle
    boolean bCastleL = true;
    boolean bCastleR = true;
    boolean wCastleL = true;
    boolean wCastleR = true;
    boolean gameOver = false;

    public State(int[][] board) {

        this.board = board;
        System.out.println(getUtility());
    }

    public int getPieceAt(int row, int col) {
        return board[row][col];
    }

    public void setPieceAt(int row, int col, int piece) {
        board[row][col] = piece;
    }

    public State getCopy() {

        int[][] dupe = new int[8][8];

        for(int i = 0; i < 8; i++) {
            for(int j = 0; j < 8; j++) {
                dupe[i][j] = board[i][j];
            }
        }

        State copy = new State(dupe);
        copy.turn = turn;
        copy.bCastleL = bCastleL;
        copy.bCastleR = bCastleR;
        copy.wCastleL = wCastleL;
        copy.wCastleR = wCastleR;
        return copy;

    }


     // 1:pawn, 2:knight, 3:rook, 4:bishop, 5:queen, 6:king
    public int getUtility(){
        int sum = 0;

        int turnAccount =  -1;//(turn ? 1 : -1); //TODO fix this 

        for(int i = 0; i < 8; i++) {
            for(int j = 0; j < 8; j++){
                switch(board[i][j]) {
                    //Whites Pieces
                    case 1: sum -= 1; break;
                    case 2: sum -= 3; break;
                    case 4: sum -= 3; break;
                    case 3: sum -= 5; break;
                    case 5: sum -= 9; break;
                    case 6: sum -= 100; break;

                    //Blacks Pieces
                    case -1: sum += 1; break;
                    case -2: sum += 3; break;
                    case -4: sum += 3; break;
                    case -3: sum += 5; break;
                    case -5: sum += 9; break;
                    case -6: sum += 100; break;
                    
                    default: sum += 0; break;
                }
            }
        }

        return sum;
    }

    public boolean isTerminal() {

        return validMoves.size() == 0;
    }
}

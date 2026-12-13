import java.util.ArrayList;

import PieceClass.Move;
import PieceClass.Piece;

public class BetterAdSearch implements AITurn {
    int statesSearched = 0;

    @Override
    public void nextTurn(GameEngine g) {
        Move m = minimaxTrialCall(g, false, 3);
        System.out.println(m);
        BetterGUI.soundBoard(g.nextTurnBot(g.s, m));

        System.out.println("States searched: " + statesSearched);
        statesSearched = 0;
        System.out.println(g.s.toFEN());

    }

    // alpha: best score the maximizer is already guaranteed on this path
    // beta: best score the minimizer is already guaranteed on this path
    // Both are passed down per node, so one branch's bounds never leak into another.
    public double minimaxTrial(GameEngine g, State state, boolean maximize, int depth, double alpha, double beta) {
        ArrayList<State> curLevel = g.nextGeneration(state);
        if (depth <= 0 || curLevel.size() == 0) { // Score only the position this line ends on
            return evaluate(state, curLevel.size() == 0);
        }

        if (maximize) { // maximize level
            double value = Double.NEGATIVE_INFINITY;
            for (int i = 0; i < curLevel.size(); i++) {
                statesSearched++;
                value = Math.max(value, minimaxTrial(g, curLevel.get(i), false, depth - 1, alpha, beta));
                alpha = Math.max(alpha, value);
                if (alpha >= beta) { // Minimizer above will never allow this line
                    break;
                }
            }
            return value;

        } else { // minimizing
            double value = Double.POSITIVE_INFINITY;
            for (int i = 0; i < curLevel.size(); i++) {
                statesSearched++;
                value = Math.min(value, minimaxTrial(g, curLevel.get(i), true, depth - 1, alpha, beta));
                beta = Math.min(beta, value);
                if (beta <= alpha) { // Maximizer above will never allow this line
                    break;
                }
            }
            return value;
        }
    }

    public Move minimaxTrialCall(GameEngine g, boolean maximize, int depth) {
        double alpha = Double.NEGATIVE_INFINITY;
        double beta = Double.POSITIVE_INFINITY;
        long start = System.nanoTime();
        ArrayList<State> startGeneration = g.nextGeneration(g.s);
        double[] storage = new double[startGeneration.size()];

        for (int i = 0; i < startGeneration.size(); i++) {
            statesSearched++;
            storage[i] = minimaxTrial(g, startGeneration.get(i), !maximize, depth - 1, alpha, beta);

            // Tighten the root's own bound with the best move found so far
            if (maximize) {
                alpha = Math.max(alpha, storage[i]);
            } else {
                beta = Math.min(beta, storage[i]);
            }
        }

        if (maximize) { // maximize level
            int maxIndex = 0;
            System.out.print("max: ");
            for (int i = 0; i < storage.length; i++) {
                System.out.print(storage[i] + " ");
                if (storage[i] > storage[maxIndex]) {
                    maxIndex = i;
                }
            }
            System.out.println("Found best move [" + maxIndex + "] in " + (System.nanoTime() - start) / 1000000000.0
                    + " seconds: ");
            return g.s.getValidMoves().get(maxIndex);
        } else {
            int minIndex = 0;
            System.out.print("min: ");
            for (int i = 0; i < storage.length; i++) {
                System.out.print(storage[i] + " ");
                if (storage[i] < storage[minIndex]) {
                    minIndex = i;
                }
            }
            System.out.println("Found best move [" + minIndex + "] in " + (System.nanoTime() - start) / 1000000000.0
                    + " seconds: ");
            return g.s.getValidMoves().get(minIndex);
        }
    }

    // ---------------------------------------------------------------------
    // Evaluation
    // Scores are in centipawns (100 = one pawn), from white's point of view:
    // positive is good for white, negative is good for black.
    // ---------------------------------------------------------------------

    static final double MATE = 100000;

    // Indexed by piece type: 1 pawn, 2 knight, 3 rook, 4 bishop, 5 queen, 6 king
    static final int[] VALUE = { 0, 100, 320, 500, 330, 900, 0 };

    // Piece-square tables, written from white's side with row 0 = rank 8 (the
    // same layout as the board's rows). Black pieces read the table flipped.
    static final int[][] PAWN = {
            { 0, 0, 0, 0, 0, 0, 0, 0 },
            { 50, 50, 50, 50, 50, 50, 50, 50 },
            { 10, 10, 20, 30, 30, 20, 10, 10 },
            { 5, 5, 10, 25, 25, 10, 5, 5 },
            { 0, 0, 0, 20, 20, 0, 0, 0 },
            { 5, -5, -10, 0, 0, -10, -5, 5 },
            { 5, 10, 10, -20, -20, 10, 10, 5 },
            { 0, 0, 0, 0, 0, 0, 0, 0 } };

    static final int[][] KNIGHT = {
            { -50, -40, -30, -30, -30, -30, -40, -50 },
            { -40, -20, 0, 0, 0, 0, -20, -40 },
            { -30, 0, 10, 15, 15, 10, 0, -30 },
            { -30, 5, 15, 20, 20, 15, 5, -30 },
            { -30, 0, 15, 20, 20, 15, 0, -30 },
            { -30, 5, 10, 15, 15, 10, 5, -30 },
            { -40, -20, 0, 5, 5, 0, -20, -40 },
            { -50, -40, -30, -30, -30, -30, -40, -50 } };

    static final int[][] BISHOP = {
            { -20, -10, -10, -10, -10, -10, -10, -20 },
            { -10, 0, 0, 0, 0, 0, 0, -10 },
            { -10, 0, 5, 10, 10, 5, 0, -10 },
            { -10, 5, 5, 10, 10, 5, 5, -10 },
            { -10, 0, 10, 10, 10, 10, 0, -10 },
            { -10, 10, 10, 10, 10, 10, 10, -10 },
            { -10, 5, 0, 0, 0, 0, 5, -10 },
            { -20, -10, -10, -10, -10, -10, -10, -20 } };

    static final int[][] ROOK = {
            { 0, 0, 0, 0, 0, 0, 0, 0 },
            { 5, 10, 10, 10, 10, 10, 10, 5 },
            { -5, 0, 0, 0, 0, 0, 0, -5 },
            { -5, 0, 0, 0, 0, 0, 0, -5 },
            { -5, 0, 0, 0, 0, 0, 0, -5 },
            { -5, 0, 0, 0, 0, 0, 0, -5 },
            { -5, 0, 0, 0, 0, 0, 0, -5 },
            { 0, 0, 0, 5, 5, 0, 0, 0 } };

    static final int[][] QUEEN = {
            { -20, -10, -10, -5, -5, -10, -10, -20 },
            { -10, 0, 0, 0, 0, 0, 0, -10 },
            { -10, 0, 5, 5, 5, 5, 0, -10 },
            { -5, 0, 5, 5, 5, 5, 0, -5 },
            { 0, 0, 5, 5, 5, 5, 0, -5 },
            { -10, 5, 5, 5, 5, 5, 0, -10 },
            { -10, 0, 5, 0, 0, 0, 0, -10 },
            { -20, -10, -10, -5, -5, -10, -10, -20 } };

    // King stays sheltered in the corner while there is material on the board...
    static final int[][] KING_MIDDLE = {
            { -30, -40, -40, -50, -50, -40, -40, -30 },
            { -30, -40, -40, -50, -50, -40, -40, -30 },
            { -30, -40, -40, -50, -50, -40, -40, -30 },
            { -30, -40, -40, -50, -50, -40, -40, -30 },
            { -20, -30, -30, -40, -40, -30, -30, -20 },
            { -10, -20, -20, -20, -20, -20, -20, -10 },
            { 20, 20, 0, 0, 0, 0, 20, 20 },
            { 20, 30, 10, 0, 0, 10, 30, 20 } };

    // ...and walks to the center once the board empties out.
    static final int[][] KING_END = {
            { -50, -40, -30, -20, -20, -30, -40, -50 },
            { -30, -20, -10, 0, 0, -10, -20, -30 },
            { -30, -10, 20, 30, 30, 20, -10, -30 },
            { -30, -10, 30, 40, 40, 30, -10, -30 },
            { -30, -10, 30, 40, 40, 30, -10, -30 },
            { -30, -10, 20, 30, 30, 20, -10, -30 },
            { -30, -30, 0, 0, 0, 0, -30, -30 },
            { -50, -30, -30, -30, -30, -30, -30, -50 } };

    // Endgame once both queens are gone, or little material other than pawns is left
    boolean isEndgame(State s) {
        int queens = 0;
        int nonPawnMaterial = 0;
        for (Piece p : s.map.values()) {
            if (p.type == 5) {
                queens++;
            }
            if (p.type != 1 && p.type != 6) {
                nonPawnMaterial += VALUE[p.type];
            }
        }
        return queens == 0 || nonPawnMaterial <= 2600;
    }

    // noLegalMoves: the side to move has no moves (checkmate or stalemate)
    public double evaluate(State s, boolean noLegalMoves) {
        if (noLegalMoves) {
            if (s.kingThreatened()) {
                return s.getTurn() ? -MATE : MATE; // The side to move is checkmated
            }
            return 0; // Stalemate is a draw
        }

        boolean endgame = isEndgame(s);
        double score = 0;
        for (Piece p : s.map.values()) {
            int row = p.color ? p.row : 7 - p.row; // Flip the board for black
            int v = VALUE[p.type] + squareBonus(p.type, row, p.col, endgame);
            score += p.color ? v : -v;
        }
        return score;
    }

    int squareBonus(int type, int row, int col, boolean endgame) {
        switch (type) {
            case 1:
                return PAWN[row][col];
            case 2:
                return KNIGHT[row][col];
            case 3:
                return ROOK[row][col];
            case 4:
                return BISHOP[row][col];
            case 5:
                return QUEEN[row][col];
            case 6:
                return endgame ? KING_END[row][col] : KING_MIDDLE[row][col];
            default:
                return 0;
        }
    }
}

import java.util.ArrayList;

import PieceClass.Move;
import PieceClass.Piece;

public class BetterAdSearch implements AITurn {
    int statesSearched = 0;

    @Override
    public void nextTurn(GameEngine g) {
        Move m = minimaxTrialCall(g, util(g.s), false, 3);
        // try a method that uses the nnUtil for 2 moves, then the util / sum util for 1
        // move
        System.out.println(m);
        BetterGUI.soundBoard(g.nextTurnBot(g.s, m));

        System.out.println("States searched: " + statesSearched);
        statesSearched = 0;
        System.out.println(g.s.toFEN());

    }

    double utilFactor = 0.50;

    // alpha: best score the maximizer is already guaranteed on this path
    // beta: best score the minimizer is already guaranteed on this path
    // Both are passed down per node, so one branch's bounds never leak into another.
    public double minimaxTrial(GameEngine g, State state, double startingUtil, boolean maximize, int depth,
            double alpha, double beta) {
        ArrayList<State> curLevel = g.nextGeneration(state);
        if (depth <= 0 || curLevel.size() == 0) { // Return terminal utility
            return util(state) + startingUtil;
        }

        if (maximize) { // maximize level
            double value = Double.NEGATIVE_INFINITY;
            for (int i = 0; i < curLevel.size(); i++) {
                statesSearched++;
                value = Math.max(value, minimaxTrial(g, curLevel.get(i), startingUtil + util(state) * utilFactor,
                        false, depth - 1, alpha, beta));
                alpha = Math.max(alpha, value);
                if (alpha >= beta) { // Minimizer above will never allow this line
                    break;
                }
            }
            return value; // util

        } else { // minimizing
            double value = Double.POSITIVE_INFINITY;
            for (int i = 0; i < curLevel.size(); i++) {
                statesSearched++;
                value = Math.min(value,
                        minimaxTrial(g, curLevel.get(i), startingUtil + util(state) * utilFactor, true,
                                depth - 1, alpha, beta));
                beta = Math.min(beta, value);
                if (beta <= alpha) { // Maximizer above will never allow this line
                    break;
                }
            }

            return value; // util
        }
    }

    public Move minimaxTrialCall(GameEngine g, double startingUtil, boolean maximize, int depth) {
        double alpha = Double.NEGATIVE_INFINITY;
        double beta = Double.POSITIVE_INFINITY;
        long start = System.nanoTime();
        ArrayList<State> startGeneration = g.nextGeneration(g.s);
        double[] storage = new double[startGeneration.size()];

        for (int i = 0; i < startGeneration.size(); i++) {
            statesSearched++;
            storage[i] = minimaxTrial(g, startGeneration.get(i),
                    startingUtil + util(startGeneration.get(i)) * utilFactor, !maximize, depth - 1, alpha, beta);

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
            return g.s.getValidMoves().get(minIndex); // util
        }
    }

    public int util(State s) {
        boolean turnColor = s.getTurn();
        int turn = s.getTurn() ? 1 : -1;    //maybe -1 : 1
        int util = 0;

        //Piece sum utility
        for (Piece p : s.map.values()) {
            if (p.color == turnColor) {
                if(p.getType() != 6) {
                    util += p.getPieceValue() * turn;
                }
            }
        }

        //Terminal util
        // The side to move has been checkmated, so score it as a loss for them.
        // Stalemate counts as a draw and adds nothing.
        if (s.isCheckmate()) {
            util -= 500 * turn;
        }

        // for (Move m: s.getValidMoves()) {

        // }

        return util;
    }
}

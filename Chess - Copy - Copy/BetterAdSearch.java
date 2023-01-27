import java.util.ArrayList;

import PieceClass.Move;
import PieceClass.Piece;

public class BetterAdSearch implements AITurn {
    int statesSearched = 0;

    @Override
    public void nextTurn(GameEngine g) {

        System.out.println(g.s.currentTurn);

        System.out.println("Black's moves");
        for (Move m: g.s.getValidMoves(g.s.getTurn())) {
            System.out.println(m);
        }

        System.out.println("White's moves");

        for (Move m: g.s.getValidMoves(!g.s.getTurn())) {
            System.out.println(m);
        }

        Move m = minimaxTrialCall(g, util(g.s), false, 1);
        // try a method that uses the nnUtil for 2 moves, then the util / sum util for 1
        // move
        System.out.println(m);
        BetterGUI.soundBoard(g.nextTurnBot(g.s, m));

        System.out.println(statesSearched);
        statesSearched = 0;
        System.out.println(g.s.toFEN());

    }

    double utilFactor = 0.30;
    double alpha = Integer.MIN_VALUE;
    double beta = Integer.MIN_VALUE;

    public double minimaxTrial(GameEngine g, State state, double startingUtil, boolean maximize, int depth) {
        ArrayList<State> curLevel = g.nextGeneration(state);
        if (depth <= 0 || curLevel.size() == 0) { // Return terminal utility
            return util(state) + startingUtil;
        }

        if (maximize) { // maximize level
            double value = Integer.MIN_VALUE;
            for (int i = 0; i < curLevel.size(); i++) {
                statesSearched++;
                value = Math.max(value, minimaxTrial(g, curLevel.get(i), startingUtil + util(state) * utilFactor,
                        false, depth - 1));
                if (value > beta) { // are these supposed to be equal?
                    break;
                }
                alpha = Math.max(alpha, value);
            }
            return value; // util

        } else { // minimizing
            double value = Integer.MAX_VALUE;
            for (int i = 0; i < curLevel.size(); i++) {
                statesSearched++;
                value = Math.min(value,
                        minimaxTrial(g, curLevel.get(i), startingUtil + util(state) * utilFactor, true,
                                depth - 1));
                if (value < alpha) { // are these supposed to be equal?
                    break;
                }
                beta = Math.min(beta, value);
            }

            return value; // util
        }
    }

    public Move minimaxTrialCall(GameEngine g, double startingUtil, boolean maximize, int depth) {

        alpha = Integer.MIN_VALUE;
        beta = Integer.MIN_VALUE;
        long start = System.nanoTime();
        ArrayList<State> startGeneration = g.nextGeneration(g.s);
        double[] storage = new double[startGeneration.size()];

        for (int i = 0; i < startGeneration.size(); i++) {
            statesSearched++;
            storage[i] = minimaxTrial(g, startGeneration.get(i),
                    startingUtil + util(startGeneration.get(i)) * utilFactor, !maximize, depth - 1);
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
            return g.s.getValidMoves(g.s.getTurn()).get(maxIndex);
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
            return g.s.getValidMoves(g.s.getTurn()).get(minIndex); // util
        }
    }

    public int util(State s) {
        boolean turnColor = s.getTurn();
        int turn = s.getTurn() ? 1 : -1;
        int util = 0;

        //Piece sum utility
        for (Piece p : s.map.values()) {
            if (p.color == turnColor) {
                util += p.getPieceValue() * turn;
            }
        }

        //Terminal util
        if (s.gameOver()) {
            util += 500 * turn;
        }

        return util;
    }
}

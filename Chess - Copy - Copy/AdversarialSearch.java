import java.util.ArrayList;

import PieceClass.Move;

public class AdversarialSearch implements AITurn {
    int statesSearched = 0;

    @Override
    public void nextTurn(GameEngine g) {

        // Attempt at iterative deepening, but it needs a better util function to use
        // Move best = null;
        // double util = 0;
        // for (int i = 0; i < 3; i++) {
        // Move m = minimaxCall(g, g.s.utility(), false, i);
        // if (best == null) {
        // best = m;
        // State tmp = g.s.getCopy();
        // g.nextTurnBot(tmp, m);
        // util = tmp.utility();
        // } else {
        // State tmp = g.s.getCopy();
        // g.nextTurnBot(tmp, m);
        // if (tmp.utility() < util) {
        // best = m;
        // util = tmp.utility();
        // }
        // }

        // }

        // TODO bring this back
        // Move m = minimaxCall(g, g.s.utility(), false,3);
        // System.out.println(m);
        // g.nextTurnBot(g.s, m);

        // Move m = nnMinimaxCall(g, g.s.threatUtil(), false,4);

        Move m = minimaxTrialCall(g, g.s.testUtil(), false, 3);
        //try a method that uses the nnUtil for 2 moves, then the util / sum util for 1 move
        System.out.println(m);
        BetterGUI.soundBoard(g.nextTurnBot(g.s, m));

        // System.out.println(statesSearched);
        // statesSearched = 0;
         System.out.println(g.s.toFEN());

    }

    double alpha = Integer.MIN_VALUE;
    double beta = Integer.MIN_VALUE;

    public double minimaxAlphaBeta(GameEngine g, State state, double startingUtil, boolean maximize, int depth) {
        ArrayList<State> curLevel = g.nextGeneration(state);
        if (depth <= 0 || curLevel.size() == 0) { // Return terminal utility
            return state.utility();
        }

        if (maximize) { // maximize level
            double value = Integer.MIN_VALUE;
            for (int i = 0; i < curLevel.size(); i++) {
                value = Math.max(value, minimaxAlphaBeta(g, curLevel.get(i), state.utility(), false, depth - 1));
                if (value > beta) { // are these supposed to be equal?
                    break;
                }
                alpha = Math.max(alpha, value);
            }
            return value; // util

        } else { // minimizing
            double value = Integer.MAX_VALUE;
            for (int i = 0; i < curLevel.size(); i++) {
                value = Math.min(value, minimaxAlphaBeta(g, curLevel.get(i), state.utility(), true, depth - 1));
                if (value < alpha) { // are these supposed to be equal?
                    break;
                }
                beta = Math.min(beta, value);
            }

            return value; // util
        }
    }

    public Move minimaxCall(GameEngine g, double startingUtil, boolean maximize, int depth) {
        alpha = Integer.MIN_VALUE;
        beta = Integer.MIN_VALUE;
        long start = System.nanoTime();
        ArrayList<State> startGeneration = g.nextGeneration(g.s);
        double[] storage = new double[startGeneration.size()];

        for (int i = 0; i < startGeneration.size(); i++) {
            storage[i] = minimaxAlphaBeta(g, startGeneration.get(i), startingUtil, !maximize, depth - 1);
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
            return g.s.getValidMoves(g.s.currentTurn).get(maxIndex);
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
            return g.s.getValidMoves(g.s.currentTurn).get(minIndex); // util
        }
    }

    public double nnMinimaxAlphaBeta(GameEngine g, State state, double startingUtil, boolean maximize, int depth) {
        ArrayList<State> curLevel = g.nextGeneration(state);
        if (depth <= 0 || curLevel.size() == 0) { // Return terminal nnUtility
            statesSearched++;
            return state.nnUtil();

        }

        if (maximize) { // maximize level
            double value = Integer.MIN_VALUE;
            for (int i = 0; i < curLevel.size(); i++) {
                value = Math.max(value, nnMinimaxAlphaBeta(g, curLevel.get(i), state.nnUtil(), false, depth - 1));
                if (value > beta) { // are these supposed to be equal?
                    break;
                }
                alpha = Math.max(alpha, value);
            }
            return value; // util

        } else { // minimizing
            double value = Integer.MAX_VALUE;
            for (int i = 0; i < curLevel.size(); i++) {
                value = Math.min(value, nnMinimaxAlphaBeta(g, curLevel.get(i), state.nnUtil(), true, depth - 1));
                if (value < alpha) { // are these supposed to be equal?
                    break;
                }
                beta = Math.min(beta, value);
            }

            return value; // util
        }
    }

    public Move nnMinimaxCall(GameEngine g, double startingUtil, boolean maximize, int depth) {
        alpha = Integer.MIN_VALUE;
        beta = Integer.MIN_VALUE;
        long start = System.nanoTime();
        ArrayList<State> startGeneration = g.nextGeneration(g.s);
        double[] storage = new double[startGeneration.size()];

        for (int i = 0; i < startGeneration.size(); i++) {
            storage[i] = nnMinimaxAlphaBeta(g, startGeneration.get(i), startingUtil, !maximize, depth - 1);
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
            return g.s.getValidMoves(g.s.currentTurn).get(maxIndex);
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
            return g.s.getValidMoves(g.s.currentTurn).get(minIndex); // util
        }
    }

    double utilFactor = 0.5;

    public double minimaxTrial(GameEngine g, State state, double startingUtil, boolean maximize, int depth) {
        ArrayList<State> curLevel = g.nextGeneration(state);
        if (depth <= 0 || curLevel.size() == 0) { // Return terminal utility
            return state.testUtil() + startingUtil;
        }

        if (maximize) { // maximize level
            double value = Integer.MIN_VALUE;
            for (int i = 0; i < curLevel.size(); i++) {
                value = Math.max(value, minimaxTrial(g, curLevel.get(i), startingUtil + state.testUtil() * utilFactor,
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
                value = Math.min(value,
                        minimaxTrial(g, curLevel.get(i), startingUtil + state.testUtil() * utilFactor, true, depth - 1));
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
            storage[i] = minimaxTrial(g, startGeneration.get(i),
                    startingUtil + startGeneration.get(i).testUtil() * utilFactor, !maximize, depth - 1);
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
            return g.s.getValidMoves(g.s.currentTurn).get(maxIndex);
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
            return g.s.getValidMoves(g.s.currentTurn).get(minIndex); // util
        }
    }
}
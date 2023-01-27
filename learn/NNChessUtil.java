package learn;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

import learn.nn.core.*;

public class NNChessUtil {

    public static int kSize = 10;
    public static int nEpochsToIterate = 600;
    public static double alpha = 0.002;

    public static int numTraining = 6000;
    public static int numTesting = 4000;

    public static void main(String[] args) throws FileNotFoundException {

        List<Example> chessAllExamples = parseChess(new Scanner(new File("chessData\\monthOut.txt")));
        Collections.shuffle(chessAllExamples);
        System.out.println(chessAllExamples.size());

        // trainChess(chessAllExamples);

        MultiLayerFeedForwardNeuralNetwork recover = (MultiLayerFeedForwardNeuralNetwork) readFromFile(
                new File("learn\\78.txt"));

        double numCorrect = 0;
        for (Example ex : chessAllExamples) {
            if (recover.test(ex)) {
                numCorrect++;
            }
        }

        System.out.println(" Acc: " + numCorrect / chessAllExamples.size());

    }

    public static Object readFromFile(File path) {
        Object data;

        try (ObjectInputStream inFile = new ObjectInputStream(new FileInputStream(path))) {
            data = inFile.readObject();
            return data;
        } catch (ClassNotFoundException cnfe) {
            // do something
            cnfe.printStackTrace();
        } catch (FileNotFoundException fnfe) {
            // do something
            fnfe.printStackTrace();
        } catch (IOException e) {
            // do something
            e.printStackTrace();
        }
        return null;
    }

    public static void writeToFile(File path, MultiLayerFeedForwardNeuralNetwork data) {
        try (ObjectOutputStream write = new ObjectOutputStream(new FileOutputStream(path))) {
            write.writeObject(data);
        } catch (NotSerializableException nse) {
            // do something
        } catch (IOException eio) {
            // do something
        }
    }

    public static void trainChess(List<Example> chessAllExamples) {
        // 10 hidden nodes, 100 epochs, a = 0.002 worked okish
        try {

            ArrayList<Example> chessTrainingSet = new ArrayList<>();
            for (int i = 0; i < numTraining; i++) {
                chessTrainingSet.add(chessAllExamples.get(i));
            }

            ArrayList<Example> chessTestingSet = new ArrayList<>();
            for (int i = numTraining; i < numTraining + numTesting; i++) {
                chessTestingSet.add(chessAllExamples.get(i));
            }

            MultiLayerFeedForwardNeuralNetwork m = new MultiLayerFeedForwardNeuralNetwork(65, new int[] { 50 }, 2);

            File out = new File("output.txt");
            FileWriter myWriter = new FileWriter(out);

            long startTime = System.currentTimeMillis(); // get start time
            m.kFoldCrossValidate(chessTrainingSet, kSize, nEpochsToIterate, alpha); // 0.02 is better

            long secAcc = System.currentTimeMillis();
            System.out.println("Time in minutes: " + (secAcc - startTime) * 0.00001666); // get end time and print
                                                                                         // training length

            double numCorrect = 0;
            for (Example ex : chessTestingSet) {
                if (m.test(ex)) {
                    numCorrect++;
                }
            }

            System.out.println(" Acc: " + numCorrect / chessTestingSet.size());

            myWriter.write(numCorrect / chessTestingSet.size() + "\n");
            myWriter.close();
            m.recordMLFFNN();

            writeToFile(new File("output.txt"), m);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public static List<Example> parseChess(Scanner scanner) {

        int turn = 0;
        List<Example> examps = new ArrayList<Example>();
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.equals("1-0")) {
                turn = 1;
            } else if (line.equals("0-1")) {
                turn = -1;
            } else if (Integer.parseInt((String) line.substring(line.length() - 1)) >= 3) { // line is a fen string
                                                                                            // right number is turn to
                                                                                            // start taking in examples
                // Get result from the state
                double[] out = new double[2];
                switch (turn) {
                    case 1:
                        out[0] = 1;
                        break;
                    case -1:
                        out[1] = 1;
                        break;

                }

                examps.add(parseFEN(line, out));
            }
        }
        return examps;
    }

    public static Example parseFEN(String line, double[] output) {
        String[] splitOnSpace = line.split(" ");

        String[] splitOnDash = splitOnSpace[0].split("/");

        double[] in = new double[65];
        // 1 is whites turn, -1 is blacks turn
        in[0] = splitOnSpace[1].equals("w") ? 1 : -1;

        int index = 1;
        for (int i = 0; i < splitOnDash.length; i++) {
            for (int j = 0; j < splitOnDash[i].length(); j++) {
                // Loops over every char for the
                switch (splitOnDash[i].charAt(j)) {
                    // black pieces
                    case 'p':
                        in[index] = -1;
                        index++;
                        break;
                    case 'n':
                        in[index] = -2;
                        index++;
                        break;
                    case 'b':
                        in[index] = -3;
                        index++;
                        break;
                    case 'r':
                        in[index] = -4;
                        index++;
                        break;
                    case 'q':
                        in[index] = -5;
                        index++;
                        break;
                    case 'k':
                        in[index] = -6;
                        index++;
                        break;

                    // white pieces
                    case 'P':
                        in[index] = 1;
                        index++;
                        break;
                    case 'N':
                        in[index] = 2;
                        index++;
                        break;
                    case 'B':
                        in[index] = 3;
                        index++;
                        break;
                    case 'R':
                        in[index] = 4;
                        index++;
                        break;
                    case 'Q':
                        in[index] = 5;
                        index++;
                        break;
                    case 'K':
                        in[index] = 6;
                        index++;
                        break;

                    // Empty Spaces
                    case '8':
                        in[index] = 0;
                        index++;
                    case '7':
                        in[index] = 0;
                        index++;
                    case '6':
                        in[index] = 0;
                        index++;
                    case '5':
                        in[index] = 0;
                        index++;
                    case '4':
                        in[index] = 0;
                        index++;
                    case '3':
                        in[index] = 0;
                        index++;
                    case '2':
                        in[index] = 0;
                        index++;
                    case '1':
                        in[index] = 0;
                        index++;
                        break;
                }
            }
        }
        return new Example(in, output);
    }
}

package learn;

import java.awt.Graphics;
import java.awt.*;

import java.awt.geom.Line2D;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import javax.swing.JPanel;
import javax.swing.plaf.ColorUIResource;

public class GraphData extends JPanel {
    double[] data;
    int graphWidth;
    int graphHeight;

    /*
     * Takes in the width and height of the graph to be displayed, as well as the
     * training data for the proportion correct of the samples per run
     */
    public GraphData(double[] data, int w, int h) {
        this.data = data;
        graphWidth = w;
        graphHeight = h;
    }

    /* Uses a JPanel to display a graph of the data */
    public void drawGraph(Graphics g) throws IOException {
        File out = new File("output.txt");
        FileWriter myWriter = new FileWriter(out);

        // Calculate constants
        int bm = 20; // boarder margin
        double tmpx = (double) graphWidth - 2 * (double) bm;
        double tmpy = (double) graphHeight - (double) bm;
        double tmpy2 = (double) graphHeight - 2 * (double) bm;
        Graphics2D g2 = (Graphics2D) g;

        // Draw x and y axis
        g2.setStroke(new BasicStroke(2.0f));
        g2.draw(new Line2D.Double(bm, graphHeight - bm, bm, bm));
        g2.draw(new Line2D.Double(bm, graphHeight - bm, graphWidth - bm, graphHeight - bm));

        // Changing line setting to draw steps
        g2.setStroke(new BasicStroke(1.0f));
        g2.setColor(Color.green);
        g2.draw(new Line2D.Double(bm, bm, graphWidth - bm, bm));

        // Draw the green step lines (each line is 10%)
        for (double k = 0.1; k <= 1; k += 0.1) {
            g2.draw(new Line2D.Double(bm, tmpy - (tmpy2 * k), graphWidth - bm, tmpy - (tmpy2 * k)));
        }

        // Draw the actual data points and connections in purple
        g2.setColor(new ColorUIResource(200, 50, 200));
        for (int i = 0; i < data.length - 1; i++) {
            myWriter.write(data[i] + "\n");

            double x = (double) bm + (i * (tmpx / data.length));
            double y = tmpy - (tmpy2 * data[i]);

            double x2 = (double) bm + ((i + 1) * (tmpx / data.length));
            double y2 = tmpy - (tmpy2 * data[i + 1]);

            g2.draw(new Line2D.Double(x, y, x2, y2));
        }

        myWriter.close();
    }

    /* Overload paint method so the drawGraph method will get called */
    public void paint(Graphics g) {
        super.paint(g);
        try {
            drawGraph(g);
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Couldn't find file");
        }
    }
}

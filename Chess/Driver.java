import java.awt.Dimension;

import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

public class Driver{
    static boolean gameOver = false;
    static boolean winner = true;

    public static void main(String[] args) {
       
        JFrame f = new JFrame();
        JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, 0));

        JPanel edge = new JPanel();
        edge.setPreferredSize(new Dimension(50, 400));
        group.add(edge);
        group.add(new GUI2(f, new AdversarialSearch()));
        
        JPanel group2 = new JPanel();
        group2.setLayout(new BoxLayout(group2, 1));
        group2.add(group);

        JPanel edge2 = new JPanel(); 
        edge2.setPreferredSize(new Dimension(450, 50));
        group2.add(edge2);

        f.setContentPane(group2); 
        f.pack();
        f.setResizable(false);
        f.setTitle("Chess");
        f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        f.setVisible(true);
        
        //TODO: add en passant
        

        
    }
}

import javax.swing.JFrame;
import javax.swing.WindowConstants;

public class Driver{
   
    public static void main(String[] args) {

        JFrame f = new JFrame();
        f.setContentPane(new BetterGUI(f, new AdversarialSearch()));
        f.pack();
        f.setResizable(false);
        f.setTitle("Chess");
        f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        f.setVisible(true);
    }
}
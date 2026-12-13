import java.awt.Dimension;
import java.awt.event.MouseEvent;
import java.awt.*;

import javax.imageio.ImageIO;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.*;
import javax.swing.event.MouseInputListener;

import PieceClass.Bishop;
import PieceClass.Knight;
import PieceClass.Location;
import PieceClass.Move;
import PieceClass.Piece;
import PieceClass.Queen;
import PieceClass.Rook;

import java.io.File;
import java.io.IOException;

public class BetterGUI extends JPanel implements MouseInputListener {
    GameEngine engine;
    JFrame parent;
    boolean showThreat = false;
    int windowSize = 400;
    int trueWindow = 420;
    int boarderOffset = trueWindow - windowSize;

    public BetterGUI(JFrame parent, AITurn ai) {

        this.setPreferredSize(new Dimension(trueWindow + 100, trueWindow));
        engine = new GameEngine(parent, ai);
        this.addMouseListener(this);
        this.parent = parent;

    }

    /* Draws the current game state to the JPanel */
    public void drawGame(Graphics g) throws IOException {
        int w = windowSize / 8; // size of tiles

        // Draw background board
        g.setColor(new Color(156, 113, 73));
        g.drawRect(0, 0, trueWindow, trueWindow);
        g.fillRect(0, 0, trueWindow, trueWindow);

        Graphics2D m = (Graphics2D) g;
        m.setColor(Color.white);
        m.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw the numbers/letters around the board
        for (int i = 1; i <= 8; i++) {
            m.drawString(Character.toString(64 + i), boarderOffset + w * i - (w / 2), trueWindow - boarderOffset / 3);
            m.drawString(Character.toString(48 + i), boarderOffset / 3, trueWindow - (boarderOffset + w * i - (w / 2)));
        }

        drawBoard(m, w);

        drawUtilInfo(m);
    }


    public void drawUtilInfo(Graphics m) {
        m.setColor(getBackground());
        m.drawRect(420, 0, 100, 160);
        m.fillRect(420, 0, 100, 160);


        m.setColor(Color.black);

        m.drawString("Current turn" + (engine.s.currentTurn ? "White" : "Black"), 425, 20);
       
        m.drawString("W Threat: " + engine.s.threatUtil(), 425, 40);
       // m.drawString("W nnUtil: " + (engine.s.nnUtil()), 425, 60);
       // m.drawString("W test: " + (engine.s.testUtil()), 425, 80);
        engine.s.nextTurn();

        m.setColor(Color.black);
        m.drawString("B Threat: " + engine.s.threatUtil(), 425, 100);
       // m.drawString("B nnUtil: " + (engine.s.nnUtil()), 425, 120);
       // m.drawString("B test: " + (engine.s.testUtil()), 425, 140);

        engine.s.nextTurn();
    }

    public void drawBoard(Graphics2D g, int w) throws IOException {
        // Draw the board tiles
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (i % 2 != j % 2) {
                    g.setColor(new Color(100, 150, 100));
                } else {
                    g.setColor(Color.white);
                }
                g.drawRect(i * w + boarderOffset, j * w, w, w);
                g.fillRect(i * w + boarderOffset, j * w, w, w);
            }
        }

        for (Piece select : engine.s.map.values()) {
            if (select != null) {
                String piece = getImage(select.getType(), select.color);

                g.drawImage(ImageIO.read(new File(piece)), select.getCol() * w + boarderOffset, select.getRow() * w, w,
                        w,
                        null);
            }
        }
    }

    /*
     * Selects the right image to display based on the int at the specified position
     */
    public String getImage(int type, boolean color) {

        String ret = "Pieces\\";
        if (color) {
            ret += "w";

        } else {
            ret += "b";
        }

        switch (type) {
            case (1):
                ret += "Pawn.png";
                break;
            case (2):
                ret += "Knight.png";
                break;
            case (3):
                ret += "Rook.png";
                break;
            case (4):
                ret += "Bishop.png";
                break;
            case (5):
                ret += "Queen.png";
                break;
            case (6):
                ret += "King.png";
                break;
        }
        return ret;
    }

    public static void playSound(String soundName) {

        String name = "Audio\\" + soundName + ".wav";
        try {
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(new File(name).getAbsoluteFile());
            Clip clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            clip.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* Overload so we can update the game board when the JPanel is painted */
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        try {
            drawGame(g);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    int frow = -1; // temp vars to store where mouse pressed started
    int fcol = -1;

    /*
     * mousePressed and mouseReleased are used to the the players move their pieces
     */
    @Override
    public void mousePressed(MouseEvent e) {
        int w = windowSize / 8; // size of tiles

        // Get tile mouse clicked on
        fcol = ((e.getX() - boarderOffset) / w);
        frow = (e.getY() / w);

        if (fcol >= 8) { // Keep mouse in the board bounds
            return;
        }

        // Sets selected tile to a pink color
        Graphics g = this.getGraphics();
        g.setColor(new Color(255, 150, 150));
        g.drawRect(fcol * w + boarderOffset, frow * w, w, w);
        g.fillRect(fcol * w + boarderOffset, frow * w, w, w);

        // Draws piece over tile so it doesn't disappear
        Piece select = engine.s.getPieceAt(frow, fcol);
        if (select != null) {
            String piece = getImage(select.type, select.color);
            try {
                g.drawImage(ImageIO.read(new File(piece)), fcol * w + boarderOffset, frow * w, w, w, null);
            } catch (IOException e1) {
                e1.printStackTrace();
            }

            drawMoveHints((Graphics2D) g, w);
        }

    }

    // Draws a gray dot on every tile the selected piece can legally move to,
    // and a gray ring around pieces it can capture (so the dot doesn't cover them)
    public void drawMoveHints(Graphics2D g, int w) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(80, 80, 80, 110));
        g.setStroke(new BasicStroke(w / 12f));

        boolean[][] drawn = new boolean[8][8]; // Promotions list the same square once per piece choice
        for (Move m : engine.s.getValidMoves()) { // Only the side to move's legal moves
            if (m.frow != frow || m.fcol != fcol || drawn[m.trow][m.tcol]) {
                continue;
            }
            drawn[m.trow][m.tcol] = true;
            int x = m.tcol * w + boarderOffset;
            int y = m.trow * w;
            if (engine.s.getPieceAt(m.trow, m.tcol) != null) {
                int inset = w / 16;
                g.drawOval(x + inset, y + inset, w - 2 * inset, w - 2 * inset);
            } else {
                int d = w / 3;
                g.fillOval(x + (w - d) / 2, y + (w - d) / 2, d, d);
            }
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        int w = windowSize / 8;

        // Get tile mouse released on
        int col = ((e.getX() - boarderOffset) / w);
        int row = (e.getY() / w);

        if (col >= 8) { // Keep mouse in the board bounds
            return;
        }

        // Try to move the selected piece to the new tile

        int move = engine.nextTurn(frow, fcol, row, col);

        if (move != -1) { // This is a valid move
            soundBoard(move);
            engine.s.incrementTurn();
            promotePawns(row, col); // For human players
            engine.recordPosition();

            try {
                drawBoard((Graphics2D) this.getComponentGraphics(getGraphics()), windowSize / 8);
            } catch (IOException e1) {
                // TODO Auto-generated catch block
                e1.printStackTrace();
            }

            repaint(); // Repaint to move piece and remove marked tile from mousePressed
            testGameOver();

            drawUtilInfo(getGraphics());

            engine.aiType.nextTurn(engine);
            engine.s.incrementTurn();
            engine.recordPosition();
            repaint(); // Repaint to move piece and remove marked tile from mousePressed
            testGameOver();

        } else {
            repaint(); // Repaint to move piece and remove marked tile from mousePressed
            // To get rid of pink square
            System.out.println("Invalid Move");
        }

        // Reset row and column variables
        frow = -1;
        fcol = -1;

    }

    public static void soundBoard(int i) {
        // -1: move not made
        // 0: moved normally
        // 1: captured on move
        // 2: castled
        // 3: checked king

        switch (i) {
            case -1:
                break;
            case 0:
                playSound("move");
                break;
            case 1:
                playSound("capture");
                break;
            case 2:
                playSound("castle");
                break;
            case 3:
                playSound("check");
                break;

        }
    }

    public void testGameOver() {
        // Shows a win dialog box if a player has won, or a stalemate has been reached
        if (engine.isRepetitionDraw()) {
            playSound("stalemate");
            JOptionPane.showMessageDialog(parent,
                    "Draw! The same position has occurred three times.",
                    "GAME OVER",
                    JOptionPane.INFORMATION_MESSAGE);
            parent.setVisible(false);
            System.exit(0);
        }

        if (engine.s.gameOver()) {

            if (!engine.s.kingThreatened()) {
                playSound("stalemate");
                // stalemate
                JOptionPane.showMessageDialog(parent,
                        "Stalemate! " + ((engine.s.getTurn()) ? "Black"
                                : "White") + " was cornered, but unable to be captured.",
                        "GAME OVER",
                        JOptionPane.INFORMATION_MESSAGE,
                        new ImageIcon("Pieces\\" + (engine.s.getTurn() ? "b" : "w") + "King.png"));

            } else {
                // Checkmate
                playSound("checkmate");
                JOptionPane.showMessageDialog(parent,
                        "Checkmate! " + (engine.s.getTurn() ? "Black wins!" : "White wins!"),
                        "GAME OVER",
                        JOptionPane.INFORMATION_MESSAGE,
                        new ImageIcon("Pieces\\" + (engine.s.getTurn() ? "b" : "w") + "King.png"));
            }

            parent.setVisible(false);
            System.exit(0); // TODO do I want the program to end?
        }
    }

    public void promotePawns(int row, int col) {
        // Promotion logic for player
        String[] promotionOptions = { "Knight", "Rook", "Bishop", "Queen" };
        Piece p = engine.s.map.get(new Location(row, col));

        // Turns are swapped in the condition as the nextTurn function swaps turns
        if (p != null && p.type == 1
                && ((row == 0 && engine.s.getTurn() == false) || (row == 7 && engine.s.getTurn() == true))) {
            int n = JOptionPane.showOptionDialog(parent,
                    "Choose a promotion",
                    "Pawn Promotion",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    new ImageIcon("Pieces\\" + ((!engine.s.getTurn()) ? "w" : "b") + "Pawn.png"),
                    promotionOptions,
                    promotionOptions[3]);
            // Get rid of old pawn
            engine.s.map.remove(new Location(row, col));

            // Add new piece (closing the dialog defaults to a queen)
            switch (n < 0 ? 3 : n) {
                case 0:
                    engine.s.map.put(new Location(row, col), new Knight(!engine.s.getTurn(), row, col));
                    break;
                case 1:
                    engine.s.map.put(new Location(row, col), new Rook(!engine.s.getTurn(), row, col));
                    break;
                case 2:
                    engine.s.map.put(new Location(row, col), new Bishop(!engine.s.getTurn(), row, col));
                    break;
                case 3:
                    engine.s.map.put(new Location(row, col), new Queen(!engine.s.getTurn(), row, col));
                    break;
            }
        }
    }

    /* Mouse methods that don't need to be implemented, but had to be overriden */
    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }

    @Override
    public void mouseDragged(MouseEvent e) {
    }

    @Override
    public void mouseMoved(MouseEvent e) {
    }
}

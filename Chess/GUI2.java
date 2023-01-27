import java.awt.Dimension;
import java.awt.event.MouseEvent;
import java.awt.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.MouseInputListener;

import java.io.File;
import java.io.IOException;


public class GUI2 extends JPanel implements MouseInputListener {
    GameEngine2 e;
    JFrame parent;
    boolean showThreat = false;
    int windowSize = 400;

    public GUI2(JFrame parent, AITurn ai) {
        this.setPreferredSize(new Dimension(windowSize, windowSize));
        e = new GameEngine2(parent, ai);
        this.addMouseListener(this);
        this.parent = parent;
    }

    /* Draws the current game state to the JPanel */
    public void drawGame(Graphics g) throws IOException {
        int w = windowSize / 8; // size of tiles

        // Draw the board background
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (i % 2 != j % 2) {
                    g.setColor(new Color(100, 150, 100));
                } else {
                    g.setColor(Color.white);
                }
                g.drawRect(i * w, j * w, w, w);
                g.fillRect(i * w, j * w, w, w);
            }
        }

        e.getThreatened(e.curState); // updates the threatened tiles that will be shown
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {

                // temp code for threat TODO remove later
                if (showThreat) { // Paints tiles blue if you can attack that tile
                    if (e.curState.threat[i][j] == true) {
                        g.setColor(Color.blue);
                        g.drawRect(j * w, i * w, w, w);
                        g.fillRect(j * w, i * w, w, w);
                    }
                }

                // Draws on the board pieces
                if (e.curState.getPieceAt(i,j) != 0) {
                    String piece = getImage(i, j);
                    g.drawImage(ImageIO.read(new File(piece)), j * w, i * w, w, w, null);
                }
            }
        }
    }

    /*
     * Selects the right image to display based on the int at the specified position
     */
    public String getImage(int row, int col) {
        int piece = e.curState.getPieceAt(row,col);
        String ret = "Pieces\\";
        if (piece < 0) {
            ret += "b";
        } else {
            ret += "w";
        }

        switch (Math.abs(piece)) {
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
        fcol = (e.getX() / w);
        frow = (e.getY() / w);

        // Sets selected tile to a pink color
        Graphics g = this.getGraphics();
        g.setColor(new Color(255, 150, 150));
        g.drawRect(fcol * w, frow * w, w, w);
        g.fillRect(fcol * w, frow * w, w, w);

        // Draws piece over tile so it doesn't disappear
        if (this.e.curState.getPieceAt(frow,fcol) != 0) {
            String piece = getImage(frow, fcol);
            try {
                g.drawImage(ImageIO.read(new File(piece)), fcol * w, frow * w, w, w, null);
            } catch (IOException e1) {
                e1.printStackTrace();
            }
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        int w = windowSize / 8;

        // Get tile mouse released on
        int col = (e.getX() / w);
        int row = (e.getY() / w);

        // Try to move the selected piece to the new tile
        this.e.nextTurn(frow, fcol, row, col);

        // Repaint to move piece and remove marked tile from mousePressed
        repaint();
        frow = -1;
        fcol = -1;

        // Shows a win dialog box if a player has won, or a stalemate has been reached
        if (Driver.gameOver) {
            for (int i = 0; i < 8; i++) {
                for (int j = 0; j < 8; j++) {
                    if (this.e.curState.getPieceAt(i,j) == (Driver.winner ? 6 : -6)) {
                        this.e.curState.turn = !this.e.curState.turn;
                        this.e.getThreatened(this.e.curState);
                        if (this.e.curState.threat[i][j] == false) {
                            // stalemate
                            JOptionPane.showMessageDialog(parent,
                                    "Stalemate! " + ((!Driver.winner) ? "Black"
                                            : "White" + " was cornered, but unable to be captured."),
                                    "GAME OVER",
                                    JOptionPane.INFORMATION_MESSAGE,
                                    new ImageIcon("Pieces\\" + ((Driver.winner) ? "b" : "w") + "King.png"));
                                    
                        } else if (this.e.curState.threat[i][j] == true) {
                            // Checkmate
                            JOptionPane.showMessageDialog(parent,
                                    "Checkmate! " + ((Driver.winner) ? "Black wins!" : "White wins!"),
                                    "GAME OVER",
                                    JOptionPane.INFORMATION_MESSAGE,
                                    new ImageIcon("Pieces\\" + ((Driver.winner) ? "b" : "w") + "King.png"));
                        }

                        parent.setVisible(false);
                        System.exit(0);                 //TODO do I want the program to end?
                    }
                }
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

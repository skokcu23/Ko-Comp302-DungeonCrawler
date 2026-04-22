import Controller.GameManager;
import UI.GamePanel;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        GameManager gameManager = new GameManager();
        GamePanel panel = new GamePanel(gameManager);
        gameManager.setGameListener(panel);

        JFrame frame = new JFrame("Grid & Collision Demo");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        gameManager.startGame();
    }
}
package UI;

import Interfaces.GameListener;
import Interfaces.GameState;
import Controller.GameManager;
import Domain.*;
import Domain.Action;
import Technical.GameConfig;

import javax.swing.*;
import java.util.List;
import java.awt.*;
import java.awt.event.*;

public class GamePanel extends JPanel implements GameListener, KeyListener, MouseListener {

    private GameManager gameManager;
    private GameState currentState;

    public GamePanel(GameManager gameManager) {
        this.gameManager = gameManager;
        setPreferredSize(new Dimension(GameConfig.MAP_PIXEL_WIDTH, GameConfig.MAP_PIXEL_HEIGHT));
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
    }

    @Override
    public void onRepaint(GameState state) {
        this.currentState = state;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (currentState == null)
            return;

        Graphics2D g2 = (Graphics2D) g;
        Map map = currentState.getMap();
        Hero hero = currentState.getHero();
        if (map == null)
            return;

        GameObject[][] grid = map.getGrid();
        for (int tx = 0; tx < map.getWidth(); tx++) {
            for (int ty = 0; ty < map.getHeight(); ty++) {
                int px = tx * GameConfig.TILE_SIZE;
                int py = ty * GameConfig.TILE_SIZE;

                g2.setColor(new Color(220, 215, 200));
                g2.fillRect(px, py, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);

                GameObject obj = grid[tx][ty];
                if (obj != null) {
                    int m = 2;
                    int s = GameConfig.TILE_SIZE - m * 2;

                    if (obj instanceof Obstacle) {
                        g2.setColor(new Color(60, 60, 60));
                        g2.fillRect(px + m, py + m, s, s);
                        //System.out.println("Obstacle");
                    } else if (obj instanceof Chest) {
                        g2.setColor(new Color(180, 130, 50));
                        g2.fillRect(px + m, py + m, s, s);
                        //System.out.println("chest");

                    } else if (obj instanceof Item) {
                        g2.setColor(new Color(50, 200, 80));
                        g2.fillOval(px + m, py + m, s, s);
                        //System.out.println("Obstacle");

                    }
                }
            }
        }

        if (hero != null) {
            int drawX = (int) hero.getX() - GameConfig.TILE_SIZE / 2;
            int drawY = (int) hero.getY() - GameConfig.TILE_SIZE / 2;
            g2.setColor(new Color(50, 120, 220));
            g2.fillOval(drawX, drawY, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
        }
    }


    @Override
    public void keyPressed(KeyEvent e) {
        gameManager.keyPressed(e.getKeyCode());
    }

    @Override
    public void keyReleased(KeyEvent e) {
        gameManager.keyReleased(e.getKeyCode());
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        List<Action> actions = gameManager.mouseClicked(e.getX(), e.getY());
        
        if (actions != null && !actions.isEmpty()) {
            showActionMenu(e.getX(), e.getY(), actions);
        }
    }

    private void showActionMenu(int x, int y, List<Action> actions) {
        JPopupMenu menu = new JPopupMenu();

        for (Action action : actions) {
            JMenuItem item = new JMenuItem(action.getActionName());
            item.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    action.execute();
                    repaint(); // Refresh UI after action
                }
            });
            menu.add(item);
        }

        menu.show(this, x, y);
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void mousePressed(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }
}
package controller;

import java.util.Set;

import config.GameConfig;
import domain.character.Hero;

import java.awt.event.KeyEvent;

public class InputHandler {

    Hero hero;

    public InputHandler(Hero hero) {
        this.hero = hero;
    }

    public void handle(Set<Integer> pressedKeys) {
        if (hero == null)
            return;

        double vx = 0, vy = 0;

        if (pressedKeys.contains(KeyEvent.VK_W) || pressedKeys.contains(KeyEvent.VK_UP))
            vy = -hero.getSpeed();
        if (pressedKeys.contains(KeyEvent.VK_S) || pressedKeys.contains(KeyEvent.VK_DOWN))
            vy = hero.getSpeed();
        if (pressedKeys.contains(KeyEvent.VK_A) || pressedKeys.contains(KeyEvent.VK_LEFT))
            vx = -hero.getSpeed();
        if (pressedKeys.contains(KeyEvent.VK_D) || pressedKeys.contains(KeyEvent.VK_RIGHT))
            vx = hero.getSpeed();

        if (vx != 0 && vy != 0) {
            vx *= GameConfig.DIAGONAL_FACTOR;
            vy *= GameConfig.DIAGONAL_FACTOR;
        }

        hero.setVx(vx);
        hero.setVy(vy);
    }
}

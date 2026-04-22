package Interfaces;

import Domain.Map;
import Domain.Hero;

public class GameState {

    private final Map map;
    private final Hero hero;

    public GameState(Map map, Hero hero) {
        this.map = map;
        this.hero = hero;
    }

    public Map getMap() {
        return map;
    }

    public Hero getHero() {
        return hero;
    }
}
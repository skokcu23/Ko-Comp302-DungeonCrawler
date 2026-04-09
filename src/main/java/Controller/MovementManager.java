package Controller;

import Domain.Map;
import Domain.Character;

public class MovementManager {

    private Map map;

    public MovementManager() {
    }

    // From Diagram 6 (Move Hero): moves a character to the target (x, y)
    // Delegates to map.changePosition which validates bounds and blocking objects
    public void move(Character character, int x, int y) {
        if (map != null) {
            map.changePosition(character, x, y);
        }
    }

    public void setMap(Map map) {
        this.map = map;
    }

    public Map getMap() {
        return map;
    }
}

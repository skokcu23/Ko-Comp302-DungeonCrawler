package controller;

import config.GameConfig;
import domain.character.Character;
import domain.world.Map;

public class MovementManager {

    private Map map;

    public MovementManager() {
    }

    // NEW: called every frame, moves character based on velocity
    public void moveChar(Character character, double deltaTime) {
        double nextX = character.getX() + character.getVx() * deltaTime;
        double nextY = character.getY() + character.getVy() * deltaTime;

        // Check horizontal movement (X axis)
        if (character.getVx() != 0) {
            if (canMoveTo(nextX, character.getY())) {
                character.setX(nextX);
            } else {
                character.setVx(0);
            }
        }

        if (character.getVy() != 0) {
            if (canMoveTo(character.getX(), nextY)) {
                character.setY(nextY);
            } else {
                character.setVy(0);
            }
        }

        // Clamp to map bounds (keep character inside the map)
        double halfTile = GameConfig.TILE_SIZE / 2.0;
        double maxX = GameConfig.MAP_PIXEL_WIDTH - halfTile;
        double maxY = GameConfig.MAP_PIXEL_HEIGHT - halfTile;
        character.setX(Math.max(halfTile, Math.min(maxX, character.getX())));
        character.setY(Math.max(halfTile, Math.min(maxY, character.getY())));

    }

    // NEW: checks all four corners of the character's hitbox against the tile grid
    private boolean canMoveTo(double newX, double newY) {
        if (map == null)
            return false;

        int tileX = (int) (newX / GameConfig.TILE_SIZE);
        int tileY = (int) (newY / GameConfig.TILE_SIZE);

        return map.isWalkable(tileX, tileY);
    }

    public void setMap(Map map) {
        this.map = map;
    }

    public Map getMap() {
        return map;
    }
}
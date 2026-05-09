package domain.character;

import java.util.ArrayList;
import java.util.List;

import config.GameConfig;
import domain.status.StatusContainer;
import domain.world.Targetable;
import domain.action.Action;

public class Character implements Targetable {

    private int id;
    private Stats stats;

    private double x;
    private double y;

    private double Vx;
    private double Vy;

    private double speed;

    private final StatusContainer statusContainer; // NEW

    private final List<Action> actions = new ArrayList<>();

    public enum Direction {
        UP, DOWN, LEFT, RIGHT
    }

    private Direction facing;

    public Character() {
        this.speed = GameConfig.ENEMY_SPEED;
        this.facing = Direction.DOWN;
        this.stats = new Stats(); // ← initialize here so getStats() is never null
        this.statusContainer = new StatusContainer(); // NEW
    }

    public void placeAtTile(int tileX, int tileY) {
        this.x = tileX * GameConfig.TILE_SIZE + GameConfig.TILE_SIZE / 2.0;
        this.y = tileY * GameConfig.TILE_SIZE + GameConfig.TILE_SIZE / 2.0;
    }

    public int getTileX() {
        return (int) (x / GameConfig.TILE_SIZE);
    }

    public int getTileY() {
        return (int) (y / GameConfig.TILE_SIZE);
    }

    // === Getters and Setters ===

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Stats getStats() {
        return stats;
    }

    public void setStats(Stats stats) {
        this.stats = stats;
    }

    // CHANGED: x and y are now double (pixels)
    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public double getVx() {
        return Vx;
    }

    public void setVx(double Vx) {
        this.Vx = Vx;
    }

    public double getVy() {
        return Vy;
    }

    public void setVy(double Vy) {
        this.Vy = Vy;
    }

    public Direction getFacing() {
        return facing;
    }

    public void setFacing(Direction facing) {
        this.facing = facing;
    }

    public StatusContainer getStatusContainer() { // NEW
        return statusContainer;
    }

    public List<Action> getInteractions() {
        return actions;
    }

    public void addAction(Action action) {
        actions.add(action);
    }
}
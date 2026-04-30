package domain;

public class Tile {

    private int x;
    private int y;
    private GameObject occupant; // the object sitting on this tile (null if empty)

    public Tile(int x, int y) {
        this.x = x;
        this.y = y;
        this.occupant = null;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public GameObject getOccupant() {
        return occupant;
    }

    public void setOccupant(GameObject occupant) {
        this.occupant = occupant;
    }

    public boolean isEmpty() {
        return occupant == null;
    }
}

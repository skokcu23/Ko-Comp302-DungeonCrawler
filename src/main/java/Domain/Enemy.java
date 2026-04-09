package Domain;

public class Enemy extends Character {

    private String type;

    public Enemy() {
    }

    public String getType() {
        return type; // was: return null;
    }

    public void setType(String type) {
        this.type = type; // was: empty body
    }
}

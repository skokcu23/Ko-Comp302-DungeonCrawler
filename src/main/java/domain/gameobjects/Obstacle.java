package domain.gameobjects;

import domain.character.Stats;

public class Obstacle extends GameObject {

    private Stats stats;

    public Obstacle(String type) {
        this.setType(type);
        this.setName(type); // Set the name of the obstacle to its type for easier identification
    }
}

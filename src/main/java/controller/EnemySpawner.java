package controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import config.GameConfig;
import domain.character.Hero;
import domain.character.enemy.Enemy;
import domain.world.Map;
import factory.CharacterFactory;

public class EnemySpawner {

    private Map currentMap;
    private Hero hero;
    private List<Enemy> enemies = new ArrayList<>();
    private CharacterFactory characterFactory;
    private Random rand;

    public EnemySpawner(Map currentMap, Hero hero, List<Enemy> enemies, CharacterFactory characterFactory) {
        this.currentMap = currentMap;
        this.hero = hero;
        this.enemies = enemies;
        this.characterFactory = characterFactory;
        this.rand = new Random();
    }

    public void spawnEnemy() {
        if (currentMap == null || hero == null)
            return;
        if (enemies.size() >= GameConfig.MAX_ENEMIES_ON_FLOOR)
            return;

        Enemy enemy = characterFactory.createEnemy();
        if (enemy == null)
            return;

        List<int[]> emptyTiles = currentMap.getEmptyTiles();
        if (emptyTiles.isEmpty())
            return;

        int[] tile = emptyTiles.get(rand.nextInt(emptyTiles.size()));
        enemy.placeAtTile(tile[0], tile[1]);
        enemies.add(enemy);
        System.out.println("Spawned " + enemy.getType() + " at tile (" + tile[0] + "," + tile[1] + ")");
    }
}

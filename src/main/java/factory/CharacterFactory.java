package factory;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import config.GameConfig;
import domain.action.Actions;
import domain.character.Character;
import domain.character.Hero;
import domain.character.Stats;
import domain.character.enemy.Enemy;
import domain.character.enemy.Knight;
import domain.character.enemy.Sorcerer;
import domain.character.enemy.ai.KnightMeleeStrategy;

public class CharacterFactory {

    private final Random random = new Random();

    public CharacterFactory() {
    }

    public Enemy createEnemy() {
        double roll = random.nextDouble();

        Enemy enemy;
        if (roll < GameConfig.KNIGHT_SPAWN_CHANCE) {
            enemy = new Knight();
            enemy.setType("Knight");
            enemy.setAIStrategy(new KnightMeleeStrategy()); // NEW

            Stats stats = new Stats();
            stats.setHp(GameConfig.KNIGHT_STARTING_HP);
            stats.setDef(GameConfig.KNIGHT_DEF);
            enemy.setStats(stats);
            enemy.addAction(Actions.HERO_ATTACK); // NEW

        } else if (roll < GameConfig.KNIGHT_SPAWN_CHANCE + GameConfig.SORCERER_SPAWN_CHANCE) {
            enemy = new Sorcerer();
            enemy.setType("Sorcerer");
            // NOTE: Sorcerer has no strategy yet — its behavior (teleport
            // and ranged projectile) is added when combat is implemented.
            // Until then, sorcerers spawn but don't act. This is acceptable
            // because sorcerers are non-functional today anyway (no combat
            // means they can't damage anything).

            Stats stats = new Stats();
            stats.setHp(GameConfig.SORCERER_STARTING_HP);
            enemy.setStats(stats);

        } else {
            return null;
        }

        return enemy;
    }

    // From Diagram 5 (Start GamePlay): creates and returns the list of characters
    // At game start, only the Hero is created with initial stats from the design
    // doc:
    // HP = 17, Mana = 80, STR = random 8-15, DEF = 2
    // Energy is a design decision (set to 100 as a sensible default)
    // Enemies are spawned later during gameplay, not at initialization
    public List<Character> initializeCharacters() {
        List<Character> characters = new ArrayList<>();
        Random random = new Random();

        Hero hero = new Hero();
        Stats heroStats = new Stats();
        heroStats.setHp(GameConfig.HERO_STARTING_HP);
        heroStats.setMana(GameConfig.HERO_STARTING_MANA);
        heroStats.setStr(
                random.nextInt(GameConfig.HERO_MAX_STR - GameConfig.HERO_MIN_STR + 1) + GameConfig.HERO_MIN_STR);
        heroStats.setDef(GameConfig.HERO_STARTING_DEF);
        heroStats.setEnergy(GameConfig.HERO_STARTING_ENERGY);
        hero.setStats(heroStats);

        characters.add(hero);

        return characters;
    }
}

package Domain;


import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import Technical.GameConfig;

public class CharacterFactory {

    public CharacterFactory() {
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

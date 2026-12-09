package enemy;

import logic.GameMap;

/**
 * Final-wave robot with the most HP, lowest speed and largest reward. It reuses {@link Enemy}
 * movement and damage handling with 1,000 HP, a speed of 25 map units per second and a 200-gold
 * reward.
 */
public class BossRobot extends Enemy {
    /**
     * Creates a full-health boss at the route entrance.
     *
     * @param gameMap map that supplies the boss's route
     */
    public BossRobot(GameMap gameMap) {
        super(gameMap, 1000, 25, 200);
    }
}

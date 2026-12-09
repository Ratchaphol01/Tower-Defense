package enemy;

import logic.GameMap;

/**
 * Standard robot and the fastest robot type. It uses the movement and damage rules of {@link Enemy}
 * with 60 HP, a speed of 90 map units per second and a 15-gold reward. {@link logic.WaveManager}
 * queues these robots before tanks and bosses.
 */
public class NormalRobot extends Enemy {
    /**
     * Creates a full-health standard robot at the route entrance.
     *
     * @param gameMap map that supplies the robot's route
     */
    public NormalRobot(GameMap gameMap) {
        super(gameMap, 60, 90, 15);
    }
}

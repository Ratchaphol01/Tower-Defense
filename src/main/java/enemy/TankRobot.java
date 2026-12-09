package enemy;

import logic.GameMap;

/**
 * Armored robot that inherits {@link Enemy} movement and damage handling. Compared with a
 * {@link NormalRobot}, it has more HP, moves more slowly and grants more gold. Its values are 150
 * HP, 45 map units per second and a 30-gold reward.
 */
public class TankRobot extends Enemy {
    /**
     * Creates a full-health tank at the route entrance.
     *
     * @param gameMap map that supplies the robot's route
     */
    public TankRobot(GameMap gameMap) {
        super(gameMap, 150, 45, 30);
    }
}

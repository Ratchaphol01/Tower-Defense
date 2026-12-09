package enemy;

import logic.GameMap;

public class NormalRobot extends Enemy {
    public NormalRobot(GameMap gameMap) {
        super(gameMap, 60, 90, 15);
    }
}

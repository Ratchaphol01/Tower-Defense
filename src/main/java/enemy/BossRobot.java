package enemy;

import logic.GameMap;

public class BossRobot extends Enemy {
    public BossRobot(GameMap gameMap) {
        super(gameMap, 1000, 25, 200);
    }
}

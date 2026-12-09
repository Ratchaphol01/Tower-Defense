package logic;

import enemy.BossRobot;
import enemy.Enemy;
import enemy.NormalRobot;
import enemy.TankRobot;
import java.util.ArrayList;

public final class WaveManager {
    private static final double SPAWN_DELAY = 0.8;
    private static final int[] NORMAL_ROBOTS_PER_WAVE = {8, 12, 15, 20, 15};
    private static final int[] TANK_ROBOTS_PER_WAVE = {0, 2, 5, 8, 10};
    private static final int[] BOSSES_PER_WAVE = {0, 0, 0, 0, 1};

    private final GameMap gameMap;
    private final ArrayList<Enemy> pendingEnemies = new ArrayList<>();
    private int currentWave;
    private boolean active;
    private boolean completedAllWaves;
    private double spawnTimer;

    public WaveManager(GameMap gameMap) {
        this.gameMap = gameMap;
    }

    public boolean startNextWave() {
        if (active || currentWave == getTotalWaves()) {
            return false;
        }

        for (int i = 0; i < NORMAL_ROBOTS_PER_WAVE[currentWave]; i++) {
            pendingEnemies.add(new NormalRobot(gameMap));
        }
        for (int i = 0; i < TANK_ROBOTS_PER_WAVE[currentWave]; i++) {
            pendingEnemies.add(new TankRobot(gameMap));
        }
        for (int i = 0; i < BOSSES_PER_WAVE[currentWave]; i++) {
            pendingEnemies.add(new BossRobot(gameMap));
        }

        currentWave++;
        active = true;
        spawnTimer = SPAWN_DELAY;
        return true;
    }

    public Enemy update(double deltaTime) {
        if (!active || pendingEnemies.isEmpty() || !Double.isFinite(deltaTime) || deltaTime < 0) {
            return null;
        }

        spawnTimer += deltaTime;
        if (spawnTimer < SPAWN_DELAY) {
            return null;
        }

        spawnTimer = 0;
        return pendingEnemies.remove(0);
    }

    public boolean completeWaveIfCleared(int enemiesOnMap) {
        if (!active || !pendingEnemies.isEmpty() || enemiesOnMap != 0) {
            return false;
        }

        active = false;
        completedAllWaves = currentWave == getTotalWaves();
        return true;
    }

    public void cancelWave() {
        pendingEnemies.clear();
        active = false;
    }

    public int getCurrentWave() {
        return currentWave;
    }

    public static int getTotalWaves() {
        return NORMAL_ROBOTS_PER_WAVE.length;
    }

    public int getRemainingToSpawn() {
        return pendingEnemies.size();
    }

    public boolean isWaveActive() {
        return active;
    }

    public boolean hasCompletedAllWaves() {
        return completedAllWaves;
    }
}

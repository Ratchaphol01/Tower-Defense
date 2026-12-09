package logic;

import enemy.BossRobot;
import enemy.Enemy;
import enemy.NormalRobot;
import enemy.TankRobot;
import java.util.ArrayList;

/**
 * Owns the sequence of five enemy waves and the queue for the active wave. It builds the queue from
 * robot subclasses and returns spawns to the controller. The controller tracks enemies already on
 * the map and tells this manager when both groups are empty.
 */
public final class WaveManager {
    /** Target delay in seconds between consecutive spawns. */
    private static final double SPAWN_DELAY = 0.8;
    /** Count of normal robots at each zero-based wave index. */
    private static final int[] NORMAL_ROBOTS_PER_WAVE = {8, 12, 15, 20, 15};
    /** Count of tanks at each zero-based wave index. */
    private static final int[] TANK_ROBOTS_PER_WAVE = {0, 2, 5, 8, 10};
    /** Count of bosses at each zero-based wave index. */
    private static final int[] BOSSES_PER_WAVE = {0, 0, 0, 0, 1};

    /** Map whose route is passed to each enemy. */
    private final GameMap gameMap;
    /** Ordered queue of enemies waiting to enter the battlefield. */
    private final ArrayList<Enemy> pendingEnemies = new ArrayList<>();
    /** Number of waves started, beginning at zero. */
    private int currentWave;
    /** Whether a wave is awaiting spawns or clearance. */
    private boolean active;
    /** Whether clearance has been recorded for the final wave. */
    private boolean completedAllWaves;
    /** Accumulated seconds toward the next spawn. */
    private double spawnTimer;

    /**
     * Creates an idle manager at wave zero with an empty queue.
     *
     * @param gameMap map passed to each newly created enemy
     */
    public WaveManager(GameMap gameMap) {
        this.gameMap = gameMap;
    }

    /**
     * Queues the next wave in normal, tank, then boss order. Sets the spawn timer so the first
     * enemy can appear on the next update, even if that update has zero elapsed time.
     *
     * @return whether a wave started, which requires an idle manager with a wave remaining
     */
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

    /**
     * Advances the active spawn timer and releases at most one enemy per call. After spawning,
     * resets the timer to zero, discarding any excess elapsed time.
     *
     * @param deltaTime nonnegative elapsed seconds, with non-finite or negative values ignored
     * @return the next queued enemy when due, or {@code null} when no spawn occurs
     */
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

    /**
     * Ends an active wave when the spawn queue and battlefield are both empty. Marks all waves
     * complete if this was the final wave.
     *
     * @param enemiesOnMap number of active enemies after dead enemies and arrivals are removed
     * @return whether this call completed a wave
     */
    public boolean completeWaveIfCleared(int enemiesOnMap) {
        if (!active || !pendingEnemies.isEmpty() || enemiesOnMap != 0) {
            return false;
        }

        active = false;
        completedAllWaves = currentWave == getTotalWaves();
        return true;
    }

    /**
     * Drops pending enemies and deactivates the wave. The wave number and completion flag keep
     * their current values.
     */
    public void cancelWave() {
        pendingEnemies.clear();
        active = false;
    }

    /**
     * Provides the wave number for the display and outcome screen.
     *
     * @return number of the most recently started wave, or zero before play
     */
    public int getCurrentWave() {
        return currentWave;
    }

    /**
     * Provides the number of waves configured by the roster.
     *
     * @return total number of waves
     */
    public static int getTotalWaves() {
        return NORMAL_ROBOTS_PER_WAVE.length;
    }

    /**
     * Counts enemies that are still waiting in the queue.
     *
     * @return number of enemies queued for future spawning
     */
    public int getRemainingToSpawn() {
        return pendingEnemies.size();
    }

    /**
     * Reports whether a wave has started and is still awaiting completion or cancellation.
     *
     * @return whether the wave is active
     */
    public boolean isWaveActive() {
        return active;
    }

    /**
     * Reports whether the final wave was cleared.
     *
     * @return whether all waves have been completed
     */
    public boolean hasCompletedAllWaves() {
        return completedAllWaves;
    }
}

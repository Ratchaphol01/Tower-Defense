package logic;

import enemy.BossRobot;
import enemy.Enemy;
import enemy.NormalRobot;
import enemy.TankRobot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WaveManagerTest {
    private static final double SPAWN_DELAY = 0.8;

    private WaveManager waves;

    @BeforeEach
    void setUp() {
        waves = new WaveManager(new GameMap());
    }

    @Nested
    @DisplayName("Constructor and initial wave state")
    class Construction {
        @Test
        void constructorStartsIdleWithNoQueuedEnemies() {
            assertEquals(0, waves.getCurrentWave());
            assertEquals(5, WaveManager.getTotalWaves());
            assertEquals(0, waves.getRemainingToSpawn());
            assertFalse(waves.isWaveActive());
            assertFalse(waves.hasCompletedAllWaves());
            assertNull(waves.update(10));
        }
    }

    @Nested
    @DisplayName("Wave start, spawn timing, and robot composition")
    class Spawning {
        @Test
        void startingFirstWaveQueuesEightEnemies() {
            assertTrue(waves.startNextWave());

            assertEquals(1, waves.getCurrentWave());
            assertEquals(8, waves.getRemainingToSpawn());
            assertTrue(waves.isWaveActive());
        }

        @Test
        void firstEnemySpawnsImmediatelyAndNextWaitsForSpawnDelay() {
            waves.startNextWave();

            assertNotNull(waves.update(0));
            assertNull(waves.update(0.75));
            assertNotNull(waves.update(0.05));
            assertEquals(6, waves.getRemainingToSpawn());
        }

        @Test
        void invalidElapsedTimeDoesNotSpawnOrConsumeAnEnemy() {
            waves.startNextWave();

            assertNull(waves.update(-1));
            assertNull(waves.update(Double.NaN));
            assertNull(waves.update(Double.POSITIVE_INFINITY));

            assertEquals(8, waves.getRemainingToSpawn());
            assertNotNull(waves.update(0));
        }

        @Test
        void activeWaveCannotBeStartedTwice() {
            waves.startNextWave();

            assertFalse(waves.startNextWave());
            assertEquals(1, waves.getCurrentWave());
            assertEquals(8, waves.getRemainingToSpawn());
        }

        @Test
        void wavesProgressWithTheirConfiguredRobotComposition() {
            int[] normalCounts = {8, 12, 15, 20, 15};
            int[] tankCounts = {0, 2, 5, 8, 10};
            int[] bossCounts = {0, 0, 0, 0, 1};

            for (int i = 0; i < normalCounts.length; i++) {
                assertTrue(waves.startNextWave());
                assertEquals(i + 1, waves.getCurrentWave());
                int total = normalCounts[i] + tankCounts[i] + bossCounts[i];
                assertEquals(total, waves.getRemainingToSpawn());
                for (int n = 0; n < total; n++) {
                    Enemy enemy = waves.update(SPAWN_DELAY);
                    if (n < normalCounts[i]) {
                        assertInstanceOf(NormalRobot.class, enemy);
                    } else if (n < normalCounts[i] + tankCounts[i]) {
                        assertInstanceOf(TankRobot.class, enemy);
                    } else {
                        assertInstanceOf(BossRobot.class, enemy);
                    }
                }
                assertEquals(0, waves.getRemainingToSpawn());
                assertTrue(waves.completeWaveIfCleared(0));
            }
        }
    }

    @Nested
    @DisplayName("Wave completion, final wave, and reset")
    class Progression {
        @Test
        void waveCompletesOnlyWhenQueueAndBattlefieldAreEmpty() {
            waves.startNextWave();
            assertFalse(waves.completeWaveIfCleared(0));
            for (int i = 0; i < 8; i++) {
                assertNotNull(waves.update(SPAWN_DELAY));
            }

            assertNull(waves.update(SPAWN_DELAY));
            assertFalse(waves.completeWaveIfCleared(1));
            assertTrue(waves.isWaveActive());
            assertTrue(waves.completeWaveIfCleared(0));
            assertFalse(waves.isWaveActive());
            assertFalse(waves.hasCompletedAllWaves());
            assertFalse(waves.completeWaveIfCleared(0));
        }

        @Test
        void clearingFinalWaveMarksGameCompleteAndRejectsAnotherWave() {
            for (int wave = 1; wave <= 5; wave++) {
                assertTrue(waves.startNextWave());
                int total = waves.getRemainingToSpawn();
                for (int i = 0; i < total; i++) {
                    assertNotNull(waves.update(SPAWN_DELAY));
                }
                assertFalse(waves.hasCompletedAllWaves());
                assertTrue(waves.completeWaveIfCleared(0));
            }

            assertEquals(5, waves.getCurrentWave());
            assertTrue(waves.hasCompletedAllWaves());
            assertFalse(waves.isWaveActive());
            assertFalse(waves.startNextWave());
        }

        @Test
        void cancelClearsSpawnQueueAndFreshManagerRestartsProgression() {
            waves.startNextWave();
            waves.update(0);

            waves.cancelWave();

            assertEquals(0, waves.getRemainingToSpawn());
            assertEquals(1, waves.getCurrentWave());
            assertFalse(waves.isWaveActive());
            assertFalse(waves.hasCompletedAllWaves());
            assertNull(waves.update(SPAWN_DELAY));

            WaveManager freshWaves = new WaveManager(new GameMap());
            assertTrue(freshWaves.startNextWave());
            assertEquals(1, freshWaves.getCurrentWave());
            assertEquals(8, freshWaves.getRemainingToSpawn());
        }
    }
}

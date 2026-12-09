package controller;

import enemy.BossRobot;
import enemy.Enemy;
import enemy.NormalRobot;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.geometry.Point2D;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import logic.GameMap;
import logic.Projectile;
import logic.Projectile.Type;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import tower.Archer;
import tower.Gunner;
import tower.Hero;
import tower.Mage;
import utils.SoundManager;

import static org.junit.jupiter.api.Assertions.*;

// These tests create controls, but no Scene or Stage. Run with TOWER_TEST_JAVAFX=true
// when a graphical JavaFX environment is available.
@EnabledIfEnvironmentVariable(named = "TOWER_TEST_JAVAFX", matches = "true")
class GameControllerTest {
    @BeforeAll
    static void startJavaFx() {
        Platform.startup(() -> {});
    }

    @AfterAll
    static void stopJavaFx() {
        Platform.exit();
    }

    @Nested
    @DisplayName("Constructor overloads and initial game state")
    class Construction {
        @Test
        void constructorWithSharedSoundStartsWithInitialGameState() throws Exception {
            withGame(game -> {
                assertEquals("300", hudValue(game, "GOLD"));
                assertEquals("100", hudValue(game, "BASE HP"));
                assertEquals("0 / 5", hudValue(game, "WAVE"));
            });
        }

        @Test
        void constructorWithDefaultSoundCreatesAReadyGame() throws Exception {
            onJavaFxThread(() -> {
                GameController game = new GameController(() -> {}, () -> {});
                try {
                    assertNotNull(game.getGameScreen());
                    assertTrue(game.canPlaceTower(0));
                    assertEquals("300", hudValue(game, "GOLD"));
                    assertEquals("100", hudValue(game, "BASE HP"));
                    assertEquals("0 / 5", hudValue(game, "WAVE"));
                } finally {
                    game.close();
                }
            });
        }
    }

    @Nested
    @DisplayName("Hero purchases and placement validation")
    class Purchases {
        @Test
        void buyingAHeroDeductsItsPriceAndPlacesItAtThePlatformCenter() throws Exception {
            withGame(game -> {
                Hero archer = new Archer(0, 0);
                Point2D center = new GameMap().getTowerPosition(0);

                assertTrue(game.placeTower(0, archer));

                assertSame(archer, game.getTowerAt(center));
                assertEquals("200", hudValue(game, "GOLD"));
            });
        }

        @Test
        void goldExactlyEqualToPurchasePriceIsEnough() throws Exception {
            withGame(game -> {
                assertTrue(game.placeTower(0, new Archer(0, 0)));

                assertTrue(game.placeTower(1, new Gunner(0, 0)));

                assertEquals("0", hudValue(game, "GOLD"));
            });
        }

        @Test
        void insufficientGoldLeavesPlatformAndBalanceUnchanged() throws Exception {
            withGame(game -> {
                assertTrue(game.placeTower(0, new Archer(0, 0)));
                assertTrue(game.placeTower(1, new Mage(0, 0)));
                for (int i = 0; i < 3; i++) {
                    rewardKill(game, new NormalRobot(new GameMap()));
                }

                assertFalse(game.placeTower(2, new Archer(0, 0)));

                assertEquals("95", hudValue(game, "GOLD"));
                assertTrue(game.canPlaceTower(2));
            });
        }

        @Test
        void invalidPlacementDoesNotSpendGold() throws Exception {
            withGame(game -> {
                Hero mage = new Mage(0, 0);

                assertFalse(game.placeTower(-1, mage));
                assertFalse(game.placeTower(18, mage));

                assertEquals("300", hudValue(game, "GOLD"));
            });
        }

        @Test
        void rejectsDuplicatePlatformAndDuplicateHeroInstance() throws Exception {
            withGame(game -> {
                Hero archer = new Archer(0, 0);
                assertTrue(game.placeTower(0, archer));

                assertFalse(game.placeTower(0, new Archer(0, 0)));
                assertFalse(game.placeTower(1, archer));

                assertSame(archer, game.getTowerAt(new GameMap().getTowerPosition(0)));
                assertTrue(game.canPlaceTower(1));
                assertEquals("200", hudValue(game, "GOLD"));
            });
        }
    }

    @Nested
    @DisplayName("Kill rewards and hero upgrades")
    class RewardsAndUpgrades {
        @Test
        void defeatOfAnEnemyAwardsGoldOnce() throws Exception {
            withGame(game -> {
                Enemy enemy = new NormalRobot(new GameMap());
                rewardKill(game, enemy);
                assertEquals("315", hudValue(game, "GOLD"));

                game.addEnemy(enemy);
                game.update(0);

                assertEquals("315", hudValue(game, "GOLD"));
            });
        }

        @Test
        void upgradingAPlacedHeroChargesItsCurrentUpgradeCost() throws Exception {
            withGame(game -> {
                Hero archer = new Archer(0, 0);
                assertTrue(game.placeTower(0, archer));

                assertTrue(game.canUpgradeTower(archer));
                game.upgradeTower(archer);

                assertEquals(2, archer.getLevel());
                assertEquals(15, archer.getDamage());
                assertEquals("125", hudValue(game, "GOLD"));
                assertFalse(game.canUpgradeTower(archer));
                game.upgradeTower(archer);
                assertEquals(2, archer.getLevel());
                assertEquals("125", hudValue(game, "GOLD"));
            });
        }

        @Test
        void maxLevelHeroCannotSpendMoreGoldOnUpgrades() throws Exception {
            withGame(game -> {
                rewardKill(game, new BossRobot(new GameMap()));
                Hero archer = new Archer(0, 0);
                assertTrue(game.placeTower(0, archer));
                game.upgradeTower(archer);
                game.upgradeTower(archer);

                assertFalse(game.canUpgradeTower(archer));
                game.upgradeTower(archer);

                assertEquals(3, archer.getLevel());
                assertEquals("175", hudValue(game, "GOLD"));
            });
        }
    }

    @Nested
    @DisplayName("Base damage, defeat, and victory")
    class BaseAndResults {
        @Test
        void enemyReachingBaseCostsHealthAndDoesNotAwardGold() throws Exception {
            withGame(game -> {
                game.addEnemy(new NormalRobot(new GameMap()));

                game.update(1000);
                game.update(0);

                assertEquals("90", hudValue(game, "BASE HP"));
                assertEquals("300", hudValue(game, "GOLD"));
            });
        }

        @Test
        void zeroBaseHealthTriggersDefeatAndBlocksFurtherPlacement() throws Exception {
            withGame(game -> {
                for (int i = 0; i < 11; i++) {
                    game.addEnemy(new NormalRobot(new GameMap()));
                }

                game.update(1000);

                assertEquals("0", hudValue(game, "BASE HP"));
                assertFalse(game.canPlaceTower(0));
                assertNotNull(button(game, "TRY AGAIN"));
            });
        }

        @Test
        void survivingAllFiveWavesTriggersVictory() throws Exception {
            withGame(game -> {
                GameMap map = new GameMap();
                // Seed enough gold to deploy the defense before starting the wave simulation.
                for (int i = 0; i < 13; i++) {
                    rewardKill(game, new BossRobot(map));
                }
                for (int i = 0; i < 18; i++) {
                    assertTrue(game.placeTower(i, new Mage(0, 0)));
                }

                for (int wave = 1; wave <= 5; wave++) {
                    game.startWave();
                    assertEquals(wave + " / 5", hudValue(game, "WAVE"));
                    for (int tick = 0; tick < 750; tick++) {
                        game.update(0.2);
                    }
                }

                assertNotNull(button(game, "PLAY AGAIN"));
                assertFalse(game.canPlaceTower(0));
            });
        }
    }

    @Nested
    @DisplayName("Pause, resume, and restart")
    class GameLifecycle {
        @Test
        void pauseFreezesMovementAndPlacementAndResumeRestoresThem() throws Exception {
            withGame(game -> {
                GameMap map = new GameMap();
                Enemy enemy = new NormalRobot(map);
                game.startWave();
                game.addEnemy(enemy);
                game.pause();

                game.update(0.25);

                assertEquals(map.getWaypoints().getFirst().getX(), enemy.getX(), 0.000001);
                assertFalse(game.canPlaceTower(0));
                game.resume();
                game.update(0.25);
                assertTrue(enemy.getX() > map.getWaypoints().getFirst().getX());
                assertTrue(game.canPlaceTower(0));
            });
        }

        @Test
        void restartDispatchesCallbackAndANewControllerStartsWithCleanState() throws Exception {
            AtomicInteger restartCalls = new AtomicInteger();
            withGame(restartCalls::incrementAndGet, game -> {
                assertTrue(game.placeTower(0, new Archer(0, 0)));
                game.addEnemy(new NormalRobot(new GameMap()));
                game.update(1000);
                game.startWave();
                game.pause();

                button(game, "RESTART").fire();

                assertEquals(1, restartCalls.get());
            });
            withGame(game -> {
                assertEquals("300", hudValue(game, "GOLD"));
                assertEquals("100", hudValue(game, "BASE HP"));
                assertEquals("0 / 5", hudValue(game, "WAVE"));
                assertTrue(game.canPlaceTower(0));
                assertNull(game.getTowerAt(new GameMap().getTowerPosition(0)));
            });
        }
    }

    @Nested
    @DisplayName("Attack range, projectile types, and impact damage")
    class Combat {
        @Test
        void screenMapsHeroTypesToTheCorrectProjectiles() throws Exception {
            withGame(game -> {
                rewardKill(game, new BossRobot(new GameMap()));
                List<Projectile> shots = new ArrayList<>();
                Point2D target = new Point2D(60, 30);
                Hero archer = new Archer(0, 0);
                Hero gunner = new Gunner(0, 0);
                Hero mage = new Mage(0, 0);
                assertTrue(game.placeTower(0, archer));
                assertTrue(game.placeTower(1, gunner));
                assertTrue(game.placeTower(2, mage));

                game.getGameScreen().playHeroAttack(archer, target, shots::add);
                game.getGameScreen().playHeroAttack(gunner, target, shots::add);
                game.getGameScreen().playHeroAttack(mage, target, shots::add);
                game.getGameScreen().updateAnimations(0.25);

                assertEquals(3, shots.size());
                assertEquals(Type.ARROW, shots.get(0).getType());
                assertEquals(Type.EXPLOSIVE, shots.get(1).getType());
                assertEquals(Type.MAGIC, shots.get(2).getType());
            });
        }

        @Test
        void eachHeroDealsDamageAtAttackTimeAndProjectileArrivalDoesNotHitAgain() throws Exception {
            assertSingleHit(new Archer(0, 0), 50, 0.16);
            assertSingleHit(new Gunner(0, 0), 35, 0.36);
            assertSingleHit(new Mage(0, 0), 20, 0.41);
        }

        @Test
        void projectileFinishesSafelyWhenItsTargetIsKilledInFlight() throws Exception {
            withGame(game -> {
                Enemy target = new NormalRobot(new GameMap());
                assertTrue(game.placeTower(0, new Archer(0, 0)));
                game.addEnemy(target);
                game.update(0);
                game.update(0.17);

                target.takeDamage(target.getHp());
                game.update(0.16);
                game.update(0);

                assertTrue(target.isDead());
                assertEquals("215", hudValue(game, "GOLD"));
            });
        }

        @Test
        void controllerDoesNotAttackAnEnemyOutsideHeroRange() throws Exception {
            withGame(game -> {
                Enemy target = new NormalRobot(new GameMap());
                assertTrue(game.placeTower(17, new Archer(0, 0)));
                game.addEnemy(target);

                game.update(0);

                assertEquals(60, target.getHp());
            });
        }
    }

    private void rewardKill(GameController game, Enemy enemy) {
        game.addEnemy(enemy);
        enemy.takeDamage(enemy.getHp());
        game.update(0);
    }

    private void assertSingleHit(Hero hero, int remainingHp, double flightTime) throws Exception {
        withGame(game -> {
            Enemy target = new NormalRobot(new GameMap());
            assertTrue(game.placeTower(0, hero));
            game.addEnemy(target);

            game.update(0);
            assertEquals(remainingHp, target.getHp());
            game.update(0.25); // All three heroes reach their release cue.
            game.update(flightTime); // Impact occurs before the next attack is due.

            assertEquals(remainingHp, target.getHp());
        });
    }

    private void withGame(Consumer<GameController> test) throws Exception {
        withGame(() -> {}, test);
    }

    private void withGame(Runnable restart, Consumer<GameController> test) throws Exception {
        onJavaFxThread(() -> {
            try (SoundManager sound = new SoundManager()) {
                sound.setEffectsVolume(0);
                GameController game = new GameController(restart, () -> {}, sound);
                try {
                    test.accept(game);
                } finally {
                    game.close();
                }
            }
        });
    }

    private void onJavaFxThread(Runnable test) throws Exception {
        FutureTask<Void> task = new FutureTask<>(test, null);
        Platform.runLater(task);
        task.get(20, TimeUnit.SECONDS);
    }

    private String hudValue(GameController game, String caption) {
        for (var node : game.getGameScreen().lookupAll(".label")) {
            Label label = (Label) node;
            if (caption.equals(label.getText())) {
                Parent row = label.getParent();
                return ((Label) row.getChildrenUnmodifiable().getLast()).getText();
            }
        }
        return fail("Missing HUD label: " + caption);
    }

    private Button button(GameController game, String title) {
        for (var node : game.getGameScreen().getRoot().lookupAll(".button")) {
            Button button = (Button) node;
            if (title.equals(button.getText())) {
                return button;
            }
        }
        return fail("Missing button: " + title);
    }
}

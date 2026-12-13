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
        // สร้าง GameController โดยส่ง SoundManager เข้าไป แล้วอ่าน HUD ตอนเริ่มเกม
        // ต้องมี 300 Gold ฐานมี 100 HP และเวฟเป็น 0 / 5
        @Test
        void constructorWithSharedSoundStartsWithInitialGameState() throws Exception {
            withGame(game -> {
                assertEquals("300", hudValue(game, "GOLD"));
                assertEquals("100", hudValue(game, "BASE HP"));
                assertEquals("0 / 5", hudValue(game, "WAVE"));
            });
        }

        // สร้าง GameController ด้วยเสียงเริ่มต้น แล้วเช็กว่ามี GameScreen และวางฮีโร่ที่แท่น 0 ได้
        // HUD ต้องแสดง 300 Gold ฐาน 100 HP และเวฟ 0 / 5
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
        // ใช้ placeTower() ซื้อ Archer ราคา 100 Gold จากเงินเริ่มต้น 300 Gold
        // ต้องหา Archer ตัวเดิมเจอตรงกลางแท่น 0 และ HUD ต้องเหลือ 200 Gold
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

        // ซื้อ Archer ราคา 100 Gold ก่อน แล้วใช้เงินที่เหลือ 200 Gold ซื้อ Gunner ที่แท่น 1
        // เงินพอดีราคาต้องซื้อได้และเหลือ 0 Gold
        @Test
        void goldExactlyEqualToPurchasePriceIsEnough() throws Exception {
            withGame(game -> {
                assertTrue(game.placeTower(0, new Archer(0, 0)));

                assertTrue(game.placeTower(1, new Gunner(0, 0)));

                assertEquals("0", hudValue(game, "GOLD"));
            });
        }

        // ซื้อ Archer กับ Mage แล้วรับรางวัลจาก NormalRobot 3 ตัวจนมี 95 Gold
        // ลองซื้อ Archer ราคา 100 Gold ต้องซื้อไม่ได้ แท่น 2 ยังว่างและเงินยังอยู่ครบ 95 Gold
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

        // ลองวาง Mage ที่แท่น -1 และ 18 ซึ่งอยู่นอกช่วง 0–17
        // placeTower() ต้องปฏิเสธทั้งสองครั้งและยังมี 300 Gold
        @Test
        void invalidPlacementDoesNotSpendGold() throws Exception {
            withGame(game -> {
                Hero mage = new Mage(0, 0);

                assertFalse(game.placeTower(-1, mage));
                assertFalse(game.placeTower(18, mage));

                assertEquals("300", hudValue(game, "GOLD"));
            });
        }

        // วาง Archer ที่แท่น 0 แล้วลองวางตัวใหม่ทับและนำตัวเดิมไปวางที่แท่น 1
        // ทั้งสองครั้งต้องถูกปฏิเสธ ตัวเดิมอยู่แท่น 0 แท่น 1 ว่าง และเหลือ 200 Gold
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
        // กำจัด NormalRobot แล้วเช็กว่าเงินเพิ่มจาก 300 เป็น 315 Gold
        // ลองเพิ่มศัตรูตัวเดิมกลับเข้าเกมแล้วเรียก update(0) เงินต้องยังเป็น 315 Gold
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

        // ซื้อ Archer แล้วเรียก upgradeTower() ใช้ 75 จาก 200 Gold ต้องได้เลเวล 2 ดาเมจ 15
        // เงินที่เหลือ 125 Gold จ่ายรอบถัดไป 150 Gold ไม่พอ ลองอีกครั้งก็ต้องอยู่เลเวล 2 และเงินเท่าเดิม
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

        // รับ 200 Gold จาก BossRobot ซื้อ Archer แล้วอัปเกรดสองครั้งในราคา 75 และ 150 Gold
        // ลองอัปเกรดอีกครั้งเมื่อเต็มแล้ว เลเวลต้องหยุดที่ 3 และเงินเหลือ 175 Gold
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
        // เพิ่ม NormalRobot แล้วเรียก update(1000) ให้เดินถึงฐาน จากนั้นเรียก update(0) ซ้ำ
        // ฐานต้องเสีย 10 HP จาก 100 เหลือ 90 และเงินยังเป็น 300 Gold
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

        // ปล่อย NormalRobot 11 ตัวเดินถึงฐานด้วย update(1000)
        // HP ฐานต้องหยุดที่ 0 วางฮีโร่ที่แท่น 0 ไม่ได้ และมีปุ่ม TRY AGAIN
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

        // ใช้รางวัลจาก BossRobot 13 ตัวซื้อ Mage ให้ครบ 18 แท่น แล้วจำลองทั้ง 5 เวฟ
        // HUD ต้องบอกเลขเวฟถูกทุกครั้ง เมื่อชนะต้องเจอปุ่ม PLAY AGAIN และวางที่แท่น 0 ไม่ได้
        @Test
        void survivingAllFiveWavesTriggersVictory() throws Exception {
            withGame(game -> {
                GameMap map = new GameMap();
                // Seed enough gold to deploy the defense before starting the wave simulation.
                // เก็บรางวัลจากบอสให้พอซื้อ Mage ทั้ง 18 ตัว
                for (int i = 0; i < 13; i++) {
                    rewardKill(game, new BossRobot(map));
                }
                for (int i = 0; i < 18; i++) {
                    assertTrue(game.placeTower(i, new Mage(0, 0)));
                }

                // เริ่มทีละเวฟแล้วเทียบเลขที่ HUD แสดงกับรอบที่กำลังจำลอง
                for (int wave = 1; wave <= 5; wave++) {
                    game.startWave();
                    assertEquals(wave + " / 5", hudValue(game, "WAVE"));
                    // เดินเวลาครั้งละ 0.2 วินาที รวม 150 วินาทีต่อเวฟ
                    for (int tick = 0; tick < 750; tick++) {
                        game.update(0.2);
                    }
                }

                // เช็กปุ่มที่ปรากฏเมื่อชนะหลังผ่านเวฟสุดท้าย
                assertNotNull(button(game, "PLAY AGAIN"));
                assertFalse(game.canPlaceTower(0));
            });
        }
    }

    @Nested
    @DisplayName("Pause, resume, and restart")
    class GameLifecycle {
        // เริ่มเวฟแล้วเพิ่ม NormalRobot ลองเรียก update(0.25) ทั้งตอน pause() และหลัง resume()
        // ตอนพักค่า X ต้องคงที่และวางฮีโร่ไม่ได้ พอเล่นต่อค่า X ต้องเพิ่มและวางได้
        @Test
        void pauseFreezesMovementAndPlacementAndResumeRestoresThem() throws Exception {
            withGame(game -> {
                GameMap map = new GameMap();
                Enemy enemy = new NormalRobot(map);
                game.startWave();
                game.addEnemy(enemy);
                game.pause();

                game.update(0.25);

                // ตอนพักเกม แม้เวลาผ่านไป 0.25 วินาที ค่า X ก็ต้องเท่ากับจุดเกิด
                assertEquals(map.getWaypoints().getFirst().getX(), enemy.getX(), 0.000001);
                assertFalse(game.canPlaceTower(0));
                // เล่นต่อแล้วเดินเวลาเท่าเดิมเพื่อเทียบกับตอนพัก
                game.resume();
                game.update(0.25);
                assertTrue(enemy.getX() > map.getWaypoints().getFirst().getX());
                assertTrue(game.canPlaceTower(0));
            });
        }

        // ซื้อ Archer ปล่อยศัตรูถึงฐาน แล้วเริ่มเวฟและพักเกมเพื่อกด RESTART ต้องเรียก callback ครั้งเดียว
        // สร้างเกมใหม่แล้วเช็กว่าแท่น 0 ว่าง มี 300 Gold ฐาน 100 HP และเวฟ 0 / 5
        @Test
        void restartDispatchesCallbackAndANewControllerStartsWithCleanState() throws Exception {
            AtomicInteger restartCalls = new AtomicInteger();
            withGame(restartCalls::incrementAndGet, game -> {
                assertTrue(game.placeTower(0, new Archer(0, 0)));
                game.addEnemy(new NormalRobot(new GameMap()));
                game.update(1000);
                game.startWave();
                game.pause();

                // จำลองการกดปุ่มแล้วนับจำนวนครั้งที่ callback ทำงาน
                button(game, "RESTART").fire();

                assertEquals(1, restartCalls.get());
            });
            // สร้าง GameController ใหม่แยกจากเกมที่เพิ่งกด RESTART แล้วตรวจค่าเริ่มต้น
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
        // วาง Archer, Gunner และ Mage แล้วเรียก playHeroAttack() ให้ยิงไปที่ (60, 30)
        // หลังเดินแอนิเมชัน 0.25 วินาที ต้องได้กระสุน 3 นัดเรียงเป็น ARROW, EXPLOSIVE และ MAGIC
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

                // ใช้ shots::add เก็บกระสุนตามลำดับที่แอนิเมชันปล่อยออกมา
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

        // ให้ Archer, Gunner และ Mage โจมตี NormalRobot แยกกัน จาก 60 HP ต้องเหลือ 50, 35 และ 20 ตามลำดับ
        // เช็ก HP ทันทีที่โจมตีและตอนกระสุนถึงเป้า ค่าต้องเท่ากันทั้งสองจังหวะ
        @Test
        void eachHeroDealsDamageAtAttackTimeAndProjectileArrivalDoesNotHitAgain() throws Exception {
            assertSingleHit(new Archer(0, 0), 50, 0.16);
            assertSingleHit(new Gunner(0, 0), 35, 0.36);
            assertSingleHit(new Mage(0, 0), 20, 0.41);
        }

        // วาง Archer ที่แท่น 0 แล้วทำให้ NormalRobot ตายระหว่างที่ลูกธนูกำลังบิน
        // เรียก update() จนพ้นเวลาบิน ต้องยังตรวจพบว่าศัตรูตายและได้เงินครั้งเดียวจาก 200 เป็น 215 Gold
        @Test
        void projectileFinishesSafelyWhenItsTargetIsKilledInFlight() throws Exception {
            withGame(game -> {
                Enemy target = new NormalRobot(new GameMap());
                assertTrue(game.placeTower(0, new Archer(0, 0)));
                game.addEnemy(target);
                game.update(0);
                // เดินแอนิเมชันถึงจังหวะที่ Archer ปล่อยลูกธนู
                game.update(0.17);

                // ให้เป้าตายก่อนลูกธนูถึง แล้วเดินเวลาต่อให้พ้นจังหวะกระทบ
                target.takeDamage(target.getHp());
                game.update(0.16);
                game.update(0);

                assertTrue(target.isDead());
                assertEquals("215", hudValue(game, "GOLD"));
            });
        }

        // วาง Archer ที่แท่น 17 แล้วเพิ่ม NormalRobot ที่จุดเกิดซึ่งอยู่นอกระยะยิง
        // หลังเรียก update(0) ศัตรูต้องมี HP เต็ม 60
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

    // เพิ่มศัตรูแล้วลด HP จนหมด ให้เกมคิดรางวัลด้วย update(0) โดยไม่เดินเวลา
    private void rewardKill(GameController game, Enemy enemy) {
        game.addEnemy(enemy);
        enemy.takeDamage(enemy.getHp());
        game.update(0);
    }

    // เทียบ HP หลังโจมตีกับหลังผ่าน flightTime เพื่อจับกรณีกระสุนทำดาเมจซ้ำ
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

    // สร้างเกมสำหรับเทสต์ที่ไม่ต้องตรวจการกด RESTART
    private void withGame(Consumer<GameController> test) throws Exception {
        withGame(() -> {}, test);
    }

    // สร้างเกมบนเธรด JavaFX พร้อม callback สำหรับ restart ปิดเสียงเอฟเฟกต์ และคืนทรัพยากรเมื่อจบเทสต์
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

    // ส่งงานไปทำบนเธรด JavaFX แล้วรอผลไม่เกิน 20 วินาที เพื่อให้เทสต์รู้ถ้างานล้มเหลว
    private void onJavaFxThread(Runnable test) throws Exception {
        FutureTask<Void> task = new FutureTask<>(test, null);
        Platform.runLater(task);
        task.get(20, TimeUnit.SECONDS);
    }

    // หาแถวที่มี caption แล้วอ่านค่าจาก Label ตัวท้ายตามที่ผู้เล่นเห็นบน HUD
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

    // ค้นปุ่มจากข้อความบนหน้าจอ ถ้าหาไม่เจอให้เทสต์ล้มเหลว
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

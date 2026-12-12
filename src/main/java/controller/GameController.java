package controller;

import enemy.Enemy;
import java.util.ArrayList;
import javafx.animation.AnimationTimer;
import javafx.geometry.Point2D;
import logic.GameMap;
import logic.Projectile;
import logic.WaveManager;
import tower.Hero;
import ui.GameScreen;
import utils.SoundManager;
import utils.SoundManager.Effect;

/**
 * Coordinates one game session. It owns the enemies, deployed heroes, visual projectiles, map,
 * waves and economy. {@link GameScreen} forwards player actions and renders updates, while
 * {@link application.Main} owns navigation and restart. One {@link AnimationTimer} delivers frame
 * callbacks on the JavaFX Application Thread. The game rules and scene updates run there in the
 * normal game.
 */
public final class GameController {
    /**
     * Describes which actions and frame updates a game session permits. The controller uses the
     * state to stop play on pause or a final outcome.
     */
    private enum GameState {
        /** The game is waiting for the first or next wave to start. */
        READY,
        /** A wave is active. */
        PLAYING,
        /** The frame timer is stopped and the pause overlay is open. */
        PAUSED,
        /** The final wave has been cleared with the base still standing. */
        VICTORY,
        /** The base has reached zero HP. */
        DEFEAT
    }

    /** Base HP lost for each enemy that completes the route. */
    private static final int BASE_HIT_DAMAGE = 10;
    /** Base HP provided to each new session. */
    private static final int STARTING_BASE_HP = 100;
    /** Gold available before the first purchase. */
    private static final int STARTING_GOLD = 300;
    /** Conversion factor from timer nanoseconds to simulation seconds. */
    private static final double NANOS_PER_SECOND = 1_000_000_000.0;

    /** Active enemies in spawn order, mirrored by the screen's enemy and health layers. */
    private final ArrayList<Enemy> enemies = new ArrayList<>();
    /** Deployed heroes in placement order, which also determines their attack order. */
    private final ArrayList<Hero> towers = new ArrayList<>();
    /** Visual shots in the same order as the screen's projectile nodes. */
    private final ArrayList<Projectile> projectiles = new ArrayList<>();
    /** Session map and platform occupancy state. */
    private final GameMap gameMap = new GameMap();
    /** Wave queue and spawn timing for this session. */
    private final WaveManager waveManager = new WaveManager(gameMap);
    /** JavaFX view for the current session. */
    private final GameScreen gameScreen;
    /** Audio manager used by the session, normally shared with the main menu. */
    private final SoundManager sound;
    /** JavaFX timer that calls the simulation once per active frame on the Application Thread. */
    private final AnimationTimer gameLoop;
    /** Current phase of the session. */
    private GameState state = GameState.READY;
    /** Ready or playing phase to restore on resume. */
    private GameState stateBeforePause;
    /** Whether this session has been permanently closed. */
    private boolean closed;
    /** Whether this controller has started its frame timer without stopping it. */
    private boolean loopRunning;
    /** Current base health, reduced to a minimum of zero. */
    private int baseHp = STARTING_BASE_HP;
    /** Balance used to pay for deployments and upgrades. */
    private int gold = STARTING_GOLD;
    /** Previous callback timestamp in nanoseconds. Zero marks the first frame after starting or resuming. */
    private long previousFrame;

    /**
     * Creates a ready session with a new sound manager and a stopped frame timer.
     *
     * @param restartGame action that replaces the session with a new game
     * @param returnToMainMenu action that returns to the main menu
     */
    public GameController(Runnable restartGame, Runnable returnToMainMenu) {
        this(restartGame, returnToMainMenu, new SoundManager());
    }

    /**
     * Creates a ready session with an empty battlefield, initial base HP and gold, and a stopped
     * timer. The supplied audio manager can be shared across sessions.
     *
     * @param restartGame action for restarting or replaying
     * @param returnToMainMenu action for leaving the session
     * @param sound manager used for music and sound effects
     */
    public GameController(Runnable restartGame, Runnable returnToMainMenu, SoundManager sound) {
        this.sound = sound;
        gameScreen = new GameScreen(this, gameMap, restartGame, returnToMainMenu, sound);
        gameScreen.setBaseHp(baseHp);
        gameScreen.setGold(gold);
        updateWaveStatus();

        gameLoop = new AnimationTimer() {
            /**
             * Advances the simulation on the JavaFX Application Thread. The first frame uses zero elapsed
             * time. Later frames convert the difference between nanosecond timestamps to seconds.
             *
             * @param now current JavaFX frame timestamp in nanoseconds
             */
            @Override
            public void handle(long now) {
                double deltaTime = 0;
                if (previousFrame != 0) {
                    deltaTime = (now - previousFrame) / NANOS_PER_SECOND;
                }
                previousFrame = now;
                update(deltaTime);
            }
        };
    }

    /**
     * Provides the view so the application can attach its root to the scene.
     *
     * @return the screen owned by this session
     */
    public GameScreen getGameScreen() {
        return gameScreen;
    }

    /**
     * Starts the frame timer when play is allowed and the timer is stopped. The first callback uses
     * zero elapsed seconds.
     */
    public void start() {
        if (canPlay() && !loopRunning) {
            previousFrame = 0;
            gameLoop.start();
            loopRunning = true;
        }
    }

    /**
     * Permanently closes this session, stops the timer and sound effects, and clears projectile and
     * overlay state. The owner manages the shared music and disposes the sound manager.
     */
    public void close() {
        closed = true;
        stop();
        sound.stopEffects();
        projectiles.clear();
        gameScreen.clearCombatVisuals();
        gameScreen.clearOverlay();
    }

    /**
     * Stops frame callbacks and clears the previous timestamp so the next start begins with a zero
     * time step.
     */
    private void stop() {
        gameLoop.stop();
        loopRunning = false;
        previousFrame = 0;
    }

    /**
     * Remembers whether the game was ready or playing, stops frame updates and opens the pause
     * menu. The session keeps its current data and background music continues playing.
     *
     * @see #resume()
     */
    public void pause() {
        if (canPlay()) {
            stateBeforePause = state;
            state = GameState.PAUSED;
            stop();
            gameScreen.showPauseMenu();
        }
    }

    /**
     * Restores the saved state and restarts the timer after dismissing the pause menu. The first
     * resumed frame excludes time spent paused.
     */
    public void resume() {
        if (!closed && state == GameState.PAUSED) {
            state = stateBeforePause;
            gameScreen.hidePauseMenu();
            start();
        }
    }

    /**
     * Queues the next wave when the session is ready, sets the state to playing, refreshes the
     * status and plays the wave-start sound. Other states and unavailable waves leave the session
     * as it was.
     */
    public void startWave() {
        if (!closed && state == GameState.READY && waveManager.startNextWave()) {
            state = GameState.PLAYING;
            updateWaveStatus();
            sound.playEffect(Effect.WAVE_START);
        }
    }

    /**
     * Passes the wave number and active flag to the screen, which controls the Start Wave button.
     */
    private void updateWaveStatus() {
        gameScreen.setWaveStatus(waveManager.getCurrentWave(), waveManager.isWaveActive());
    }

    /**
     * Checks whether the session permits frame updates and battlefield actions.
     *
     * @return whether the session is open and either ready or playing
     */
    private boolean canPlay() {
        return !closed && (state == GameState.READY || state == GameState.PLAYING);
    }

    /**
     * Checks whether the session allows placement on an unused platform.
     *
     * @param padIndex zero-based platform index
     * @return whether the platform can be occupied in the current state
     */
    boolean canPlaceTower(int padIndex) {
        return canPlay() && gameMap.canPlaceTower(padIndex);
    }

    /**
     * Validates the platform, gold balance and hero eligibility for a placement preview or
     * purchase.
     *
     * @param padIndex zero-based platform index
     * @param tower hero proposed for deployment
     * @return whether the hero is non-null, undeployed and affordable and the platform is available
     */
    public boolean canPlaceTower(int padIndex, Hero tower) {
        return tower != null && canPlaceTower(padIndex)
                && gold >= tower.getCost() && !towers.contains(tower);
    }

    /**
     * Reserves the platform, moves the hero to its center, adds the hero and sprite to the
     * battlefield, and deducts the purchase price after validation. Plays the deployment effect on
     * success.
     *
     * @param padIndex zero-based platform index
     * @param tower hero to deploy
     * @return whether the placement succeeded
     */
    public boolean placeTower(int padIndex, Hero tower) {
        if (!canPlaceTower(padIndex, tower) || !gameMap.occupyTowerPosition(padIndex)) {
            return false;
        }

        Point2D position = gameMap.getTowerPosition(padIndex);
        tower.setPosition(position.getX(), position.getY());
        towers.add(tower);
        gameScreen.addTower(tower);
        changeGold(-tower.getCost());
        sound.playEffect(Effect.HERO_DEPLOY);
        return true;
    }

    /**
     * Checks whether the current state, deployed hero, maximum level and available gold permit an
     * upgrade.
     *
     * @param tower hero proposed for upgrading
     * @return whether the upgrade is currently available
     */
    public boolean canUpgradeTower(Hero tower) {
        return canPlay() && towers.contains(tower) && tower.canUpgrade() && gold >= tower.getUpgradeCost();
    }

    /**
     * Upgrades an eligible deployed hero and charges the price calculated before increasing its
     * level. Refreshes gold and plays an effect on success.
     *
     * @param tower deployed hero to upgrade
     */
    public void upgradeTower(Hero tower) {
        if (canUpgradeTower(tower)) {
            int cost = tower.getUpgradeCost();
            tower.upgrade();
            changeGold(-cost);
            sound.playEffect(Effect.HERO_UPGRADE);
        }
    }

    /**
     * Applies a signed change and refreshes the gold-dependent controls and display.
     *
     * @param amount gold to add or subtract
     */
    private void changeGold(int amount) {
        gold += amount;
        gameScreen.setGold(gold);
    }

    /**
     * Finds a deployed hero whose coordinates exactly match a platform center.
     *
     * @param position position to look up
     * @return the matching hero, or {@code null} when none is found
     */
    public Hero getTowerAt(Point2D position) {
        for (Hero tower : towers) {
            if (tower.getX() == position.getX() && tower.getY() == position.getY()) {
                return tower;
            }
        }
        return null;
    }

    /**
     * Runs one frame in the ready or playing state. Moves existing enemies, adds any new spawn,
     * advances visual effects and projectiles, processes attacks and enemy removals, refreshes the
     * view, then checks the outcome.
     *
     * @param deltaTime elapsed seconds since the preceding frame, or zero on the first frame
     */
    void update(double deltaTime) {
        if (!canPlay()) {
            return;
        }
        //เมธอดใน controller วนเรียก enemy.move(deltaTime) ให้แต่ละตัวเปลี่ยนพิกัด
        moveEnemies(deltaTime);
        //ถาม WaveManager ว่าถึงเวลาปล่อยศัตรูหรือยัง ถ้าได้ตัวใหม่ addEnemy(...) จะเพิ่มทั้งข้อมูลและรูปบนจอ
        Enemy spawnedEnemy = waveManager.update(deltaTime);
        if (spawnedEnemy != null) {
            addEnemy(spawnedEnemy);
        }

        gameScreen.updateProjectileImpacts(deltaTime);
        //เมธอดใน controller เรียก projectile.update(deltaTime) ให้กระสุนเคลื่อนที่ ถ้าถึงปลายทางก็ลบออกและเล่นเสียงกระทบ
        updateProjectiles(deltaTime);
        gameScreen.updateAnimations(deltaTime);
        attackWithTowers(deltaTime);
        removeFinishedEnemies();
        //เมธอดฝั่งหน้าจอเดินเฟรมของฮีโร่และเอฟเฟกต์ เช่น ท่าศัตรูตาย
        gameScreen.updateEnemies(enemies, deltaTime);
        gameScreen.updateProjectiles(projectiles);
        gameScreen.setBaseHp(baseHp);

        checkWaveOutcome();
    }

    /**
     * Checks for defeat first when base HP reaches zero. Otherwise a cleared final wave wins the
     * game, while an earlier cleared wave returns the session to ready.
     */
    private void checkWaveOutcome() {
        if (baseHp == 0) {
            state = GameState.DEFEAT;
            waveManager.cancelWave();
            endGame();
        } else if (waveManager.completeWaveIfCleared(enemies.size())) {
            if (waveManager.hasCompletedAllWaves()) {
                state = GameState.VICTORY;
                endGame();
            } else {
                state = GameState.READY;
                updateWaveStatus();
            }
        }
    }

    /**
     * Stops the timer and music, plays the outcome sound, removes active projectiles and displays
     * the result with replay and menu actions.
     */
    private void endGame() {
        boolean victory = state == GameState.VICTORY;
        stop();
        sound.stopMusic();
        sound.playEffect(victory ? Effect.VICTORY : Effect.DEFEAT);
        projectiles.clear();
        gameScreen.showGameResult(victory, waveManager.getCurrentWave(), baseHp, gold);
    }

    /**
     * Passes the frame time to each enemy so it can follow its map route.
     *
     * @param deltaTime elapsed seconds for this frame
     */
    private void moveEnemies(double deltaTime) {
        for (Enemy enemy : enemies) {
            enemy.move(deltaTime);
        }
    }

    /**
     * Registers a living enemy that has neither reached the base nor been added already, and
     * creates its view when the session accepts updates.
     *
     * @param enemy enemy to register
     */
    void addEnemy(Enemy enemy) {
        if (canPlay() && !enemy.isDead() && !enemy.hasReachedBase() && !enemies.contains(enemy)) {
            enemies.add(enemy);
            gameScreen.addEnemy(enemy);
        }
    }

    /**
     * Reduces each hero's cooldown and checks targets in enemy list order. A valid attack deals
     * damage immediately and resets the cooldown. The visual attack uses a snapshot of the hit
     * location and may release its projectile on a later sprite frame.
     *
     * @param deltaTime seconds to subtract from each hero's remaining cooldown
     * @see Hero#findTarget(java.util.List)
     */
    private void attackWithTowers(double deltaTime) {
        for (Hero tower : towers) {
            tower.updateCooldown(deltaTime);
            if (!tower.canAttack()) {
                continue;
            }
            Enemy target = tower.findTarget(enemies);
            if (target == null) {
                continue;
            }
            tower.attack(target, enemies);
            tower.resetCooldown();
            // Keep the impact at the position where combat applied the hit.
            Point2D impactPosition = new Point2D(target.getX(), target.getY());
            gameScreen.playHeroAttack(tower, impactPosition, this::launchProjectile);
        }
    }

    /**
     * Registers a visual shot, creates its view node and plays the release sound for its type.
     * Called from the hero animation cue or its immediate fallback.
     *
     * @param projectile visual projectile to launch
     */
    private void launchProjectile(Projectile projectile) {
        projectiles.add(projectile);
        gameScreen.addProjectile(projectile);
        sound.playEffect(switch (projectile.getType()) {
            case ARROW -> Effect.ARROW_RELEASE;
            case EXPLOSIVE -> Effect.GUNSHOT;
            case MAGIC -> Effect.MAGIC_RELEASE;
        });
    }

    /**
     * Advances visual shots and removes those that finish. Keeps the view in list order and plays
     * the impact effect for each completed shot.
     *
     * @param deltaTime elapsed seconds for projectile travel
     */
    private void updateProjectiles(double deltaTime) {
        for (int i = projectiles.size() - 1; i >= 0; i--) {
            Projectile projectile = projectiles.get(i);
            projectile.update(deltaTime);
            if (projectile.isFinished()) {
                projectiles.remove(i);
                gameScreen.finishProjectile(i, projectile);
                sound.playEffect(switch (projectile.getType()) {
                    case ARROW -> Effect.ARROW_IMPACT;
                    case EXPLOSIVE -> Effect.EXPLOSION;
                    case MAGIC -> Effect.MAGIC_IMPACT;
                });
            }
        }
    }

    /**
     * Removes enemies that reached the base or died. Base arrivals reduce HP to a minimum of zero.
     * Other removals award gold, with all rewards from the frame credited together.
     */
    private void removeFinishedEnemies() {
        int rewards = 0;
        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);
            if (enemy.hasReachedBase()) {
                if (baseHp > 0) {
                    sound.playEffect(Effect.BASE_HIT);
                }
                baseHp = Math.max(0, baseHp - BASE_HIT_DAMAGE);
            } else if (enemy.isDead()) {
                rewards += enemy.getReward();
                sound.playEffect(Effect.ENEMY_DEATH);
            } else {
                continue;
            }
            enemies.remove(i);
            gameScreen.removeEnemy(i, enemy);
        }
        if (rewards > 0) {
            changeGold(rewards);
        }
    }
}

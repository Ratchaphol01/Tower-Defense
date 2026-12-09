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

public final class GameController {
    private enum GameState {
        READY, PLAYING, PAUSED, VICTORY, DEFEAT
    }

    private static final int BASE_HIT_DAMAGE = 10;
    private static final int STARTING_BASE_HP = 100;
    private static final int STARTING_GOLD = 300;
    private static final double NANOS_PER_SECOND = 1_000_000_000.0;

    private final ArrayList<Enemy> enemies = new ArrayList<>();
    private final ArrayList<Hero> towers = new ArrayList<>();
    private final ArrayList<Projectile> projectiles = new ArrayList<>();
    private final GameMap gameMap = new GameMap();
    private final WaveManager waveManager = new WaveManager(gameMap);
    private final GameScreen gameScreen;
    private final SoundManager sound;
    private final AnimationTimer gameLoop;
    private GameState state = GameState.READY;
    private GameState stateBeforePause;
    private boolean closed;
    private boolean loopRunning;
    private int baseHp = STARTING_BASE_HP;
    private int gold = STARTING_GOLD;
    private long previousFrame;

    public GameController(Runnable restartGame, Runnable returnToMainMenu) {
        this(restartGame, returnToMainMenu, new SoundManager());
    }

    public GameController(Runnable restartGame, Runnable returnToMainMenu, SoundManager sound) {
        this.sound = sound;
        gameScreen = new GameScreen(this, gameMap, restartGame, returnToMainMenu, sound);
        gameScreen.setBaseHp(baseHp);
        gameScreen.setGold(gold);
        updateWaveStatus();

        gameLoop = new AnimationTimer() {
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

    public GameScreen getGameScreen() {
        return gameScreen;
    }

    public void start() {
        if (canPlay() && !loopRunning) {
            previousFrame = 0;
            gameLoop.start();
            loopRunning = true;
        }
    }

    public void close() {
        closed = true;
        stop();
        sound.stopEffects();
        projectiles.clear();
        gameScreen.clearCombatVisuals();
        gameScreen.clearOverlay();
    }

    private void stop() {
        gameLoop.stop();
        loopRunning = false;
        previousFrame = 0;
    }

    public void pause() {
        if (canPlay()) {
            stateBeforePause = state;
            state = GameState.PAUSED;
            stop();
            gameScreen.showPauseMenu();
        }
    }

    public void resume() {
        if (!closed && state == GameState.PAUSED) {
            state = stateBeforePause;
            gameScreen.hidePauseMenu();
            start();
        }
    }

    public void startWave() {
        if (!closed && state == GameState.READY && waveManager.startNextWave()) {
            state = GameState.PLAYING;
            updateWaveStatus();
            sound.playEffect(Effect.WAVE_START);
        }
    }

    private void updateWaveStatus() {
        gameScreen.setWaveStatus(waveManager.getCurrentWave(), waveManager.isWaveActive());
    }

    private boolean canPlay() {
        return !closed && (state == GameState.READY || state == GameState.PLAYING);
    }

    boolean canPlaceTower(int padIndex) {
        return canPlay() && gameMap.canPlaceTower(padIndex);
    }

    public boolean canPlaceTower(int padIndex, Hero tower) {
        return tower != null && canPlaceTower(padIndex)
                && gold >= tower.getCost() && !towers.contains(tower);
    }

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

    public boolean canUpgradeTower(Hero tower) {
        return canPlay() && towers.contains(tower) && tower.canUpgrade() && gold >= tower.getUpgradeCost();
    }

    public void upgradeTower(Hero tower) {
        if (canUpgradeTower(tower)) {
            int cost = tower.getUpgradeCost();
            tower.upgrade();
            changeGold(-cost);
            sound.playEffect(Effect.HERO_UPGRADE);
        }
    }

    private void changeGold(int amount) {
        gold += amount;
        gameScreen.setGold(gold);
    }

    public Hero getTowerAt(Point2D position) {
        for (Hero tower : towers) {
            if (tower.getX() == position.getX() && tower.getY() == position.getY()) {
                return tower;
            }
        }
        return null;
    }

    void update(double deltaTime) {
        if (!canPlay()) {
            return;
        }

        moveEnemies(deltaTime);
        Enemy spawnedEnemy = waveManager.update(deltaTime);
        if (spawnedEnemy != null) {
            addEnemy(spawnedEnemy);
        }
        gameScreen.updateProjectileImpacts(deltaTime);
        updateProjectiles(deltaTime);
        gameScreen.updateAnimations(deltaTime);
        attackWithTowers(deltaTime);
        removeFinishedEnemies();
        gameScreen.updateEnemies(enemies, deltaTime);
        gameScreen.updateProjectiles(projectiles);
        gameScreen.setBaseHp(baseHp);

        checkWaveOutcome();
    }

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

    private void endGame() {
        boolean victory = state == GameState.VICTORY;
        stop();
        sound.stopMusic();
        sound.playEffect(victory ? Effect.VICTORY : Effect.DEFEAT);
        projectiles.clear();
        gameScreen.showGameResult(victory, waveManager.getCurrentWave(), baseHp, gold);
    }

    private void moveEnemies(double deltaTime) {
        for (Enemy enemy : enemies) {
            enemy.move(deltaTime);
        }
    }

    void addEnemy(Enemy enemy) {
        if (canPlay() && !enemy.isDead() && !enemy.hasReachedBase() && !enemies.contains(enemy)) {
            enemies.add(enemy);
            gameScreen.addEnemy(enemy);
        }
    }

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

    private void launchProjectile(Projectile projectile) {
        projectiles.add(projectile);
        gameScreen.addProjectile(projectile);
        sound.playEffect(switch (projectile.getType()) {
            case ARROW -> Effect.ARROW_RELEASE;
            case EXPLOSIVE -> Effect.GUNSHOT;
            case MAGIC -> Effect.MAGIC_RELEASE;
        });
    }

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

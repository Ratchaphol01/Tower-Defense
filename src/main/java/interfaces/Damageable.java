package interfaces;

/**
 * Defines how combat applies damage and checks whether a target can continue. {@link enemy.Enemy}
 * implements this contract so callers can ask about damage and death without accessing the target's
 * health field.
 */
public interface Damageable {
    /**
     * Applies a damage request to this target.
     *
     * @param damage amount of damage requested in hit points
     */
    void takeDamage(int damage);

    /**
     * Reports whether the target has no life remaining.
     *
     * @return whether the target is dead
     */
    boolean isDead();
}

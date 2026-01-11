/**
 * The Card class represents a single battle card with attack and health attributes.
 * Each card keeps track of its base and current stats, as well as revival and discard states.
 *
 * This class is designed to support both Type-1 and Type-2 (revival mechanics)
 * phases of the game. For this purpose it uses time stamps and base values.
 */
public class Card {
    // --- Identity and Insertion ---
    public String cardName;
    public int intoDeckOrder;
    public static int intoGameNumber;

    // --- Battle and Stats ---
    public int attackBaseValue;  // Base attack for changing revival process
    public int attackCurrentValue;
    public int healthBaseValue;  // Base attack for changing revival proccess
    public int healthCurrentValue;

    // --- Revival Variables for Type 2 ---
    public int revivalProgress;              // Accumulated healing points for dead cards.
    private long discardTimestamp;           // Timestamp representing the card's discard order.
    private static long globalDiscardTimestamp = 0; // Global discard timestamp counter to ensure FIFO order.

    // --- Constructor ---
    /**
     * Creates a new card with the specified name, attack, and health values.
     *
     * @param cardName           name of the card
     * @param attackInitialValue initial attack value (A_init)
     * @param healthInitialValue initial health value (H_base)
     */
    public Card(String cardName, int attackInitialValue, int healthInitialValue) {
        this.cardName = cardName;
        this.attackBaseValue    = attackInitialValue;
        this.attackCurrentValue = attackInitialValue;
        this.healthBaseValue    = healthInitialValue;
        this.healthCurrentValue = healthInitialValue;
        this.revivalProgress    = 0;
        this.intoDeckOrder = intoGameNumber++;
    }

    // ===================== Getters =====================
    public String getName() { return cardName; }

    public int getCurrentAttack() { return attackCurrentValue; }

    public int getCurrentHealth() { return healthCurrentValue; }

    public int getMissingHealth() {
        int missing = healthBaseValue - revivalProgress;
        return Math.max(0, missing);
    }

    public long getDiscardTimestamp() { return discardTimestamp; }

    // ===================== Discard / Revival =====================

    /**
     * Marks the card as discarded when it dies in battle.
     * Resets its healing progress and assigns a discard timestamp.
     */
    public void setAsDiscarded() {
        this.revivalProgress = 0;
        this.attackCurrentValue = this.attackBaseValue;
        this.healthCurrentValue = 0;
        this.discardTimestamp = globalDiscardTimestamp++;
      }

    /**
     * Updates the discard timestamp for cases where a card
     * is treated as newly discarded (e.g., after partial revival).
     */
    public void updateDiscardTimestamp() {
        this.discardTimestamp = globalDiscardTimestamp++;
    }

    /**
     * Adds healing points to a dead card during revival.
     * Checks that cannot exceed the base health value.
     */
    public void applyHealing(int points) {
        if (points <= 0) return;
        this.revivalProgress += points;
        if (this.revivalProgress > this.healthBaseValue) {
            this.revivalProgress = this.healthBaseValue;
        }
        this.healthCurrentValue = this.revivalProgress;
    }

    /**
     * Applies a partial revival penalty by reducing base attack
     * to 95% of its previous value (permanent reduction).
     */
    public void applyPartialRevivePenalty() {
        this.attackBaseValue = (int) Math.floor(this.attackBaseValue * 0.95);
        this.attackCurrentValue = this.attackBaseValue;
     }

    /**
     * Applies a full revival penalty by setting base attack
     * to 90% of the initial attack value (A_init).
     */
    public void applyFullRevivePenalty() {
        this.attackBaseValue = (int) Math.floor(this.attackBaseValue * 0.90);
        this.attackCurrentValue = this.attackBaseValue;
    }

    /**
     * Completes a full revival by applying the full penalty
     * and restoring full attack and health values.
     */
    public void finishFullRevival() {
        applyFullRevivePenalty();
        this.revivalProgress    = 0;
        this.healthCurrentValue = this.healthBaseValue;
        this.attackCurrentValue = this.attackBaseValue;
    }

    /**
     * Completes a partial revival by updating health,
     * applying the partial penalty, and refreshing the discard order.
     */
    public void finishPartialRevival() {
        this.healthCurrentValue = this.revivalProgress;
        applyPartialRevivePenalty();
        updateDiscardTimestamp();
    }
}

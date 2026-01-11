import java.lang.Math;

/**
 * The central game controller that manages all battle logic, card management,
 * and scoring between the Survivor and the Stranger.
 *
 * This class connects and orchestrates all major structures:
 * AttackTree, HealthTree, and DiscardPile.
 * It handles drawing cards, simulating battles, stealing cards,
 * and tracking game scores.
 */
public class Game {

    /** The primary tree structure storing all active (alive) cards by attack value. */
    private AttackTree attackTree;

    /** Stores dead cards waiting for revival. */
    private DiscardPile discardPile = new DiscardPile();

    private int survivorScore;
    private int strangerScore;
    private int deckSize;

    // ------------- Constructor --------------
    public Game() {
        this.attackTree = new AttackTree();
        this.survivorScore = 0;
        this.strangerScore = 0;
        this.deckSize = 0;
    }

    // ------------- Draw Card --------------
    /**
     * Adds a new card to the active deck.
     *
     * This method is equivalent to the draw_card command.
     * A new Card object is created with given base stats and
     * inserted into the AttackTree, ordered by attack value.
     *
     * @param name the name of the new card
     * @param initialAttack the initial attack value (A_init)
     * @param initialHealth the initial health value (H_init)
     * @return confirmation message of the insertion
     */
    public String drawCard(String name, int initialAttack, int initialHealth) {
        Card card = new Card(name, initialAttack, initialHealth);
        attackTree.rootAttackNode = attackTree.insertAttackNode(attackTree.rootAttackNode, initialAttack, card);
        this.deckSize++;
        return "Added " + name + " to the deck";
    }

    // ------------- Battle --------------
    /**
     * Simulates a full battle round between the Stranger and the Survivor’s best available card.
     * This method implements the logic of the battle command.
     * It finds the most optimal card according to priority rules (1–4),
     * calculates combat outcomes, updates scores, and handles card state transitions.
     *
     * Steps:
     *     Find the best candidate card to play.
     *     Simulate combat using both attack and health values.
     *     Update both Survivor and Stranger scores based on outcome.
     *     Handle whether the card dies or returns to deck.
     *     Calculate the score changing.
     *
     * @param strangerAttack the Stranger’s attack value for this battle
     * @param strangerHealth the Stranger’s health value for this battle
     * @param heal the amount of healing available for revivals (currently unused in Type-1 mode)
     * @return battle outcome string describing which card played and what happened
     */
    public String battle(int strangerAttack, int strangerHealth, int heal) {
        // Step 1: Find the best card based on current priorities (AttackTree logic)
        AttackTree.CardPriority bestCard = attackTree.findBestCard(strangerAttack, strangerHealth);

        // Step 2: No available card -> loss for Survivor
        if (bestCard == null || bestCard.card == null) {
            strangerScore += 2;
            int revivedCount = processHealing(heal);
            return "No card to play, " + revivedCount + " cards revived";
        }

        Card card = bestCard.card;
        int priority = bestCard.priority;

        // Step 3: Remove selected card from tree before the battle
        attackTree.rootAttackNode =
                attackTree.removeAttackNode(attackTree.rootAttackNode, card.attackCurrentValue, card);

        int survivorAttack = card.attackCurrentValue;
        int survivorHealth = card.healthCurrentValue;

        // Step 4: Simulate battle
        int survivorRemainingHealth = survivorHealth - strangerAttack;
        int strangerRemainingHealth = strangerHealth - survivorAttack;
        boolean survivorDied = (survivorRemainingHealth <= 0);

        // Step 5: Score calculation
        if (strangerRemainingHealth <= 0) {
            survivorScore += 2;  // Survivor killed the Stranger
        } else if (strangerRemainingHealth < strangerHealth) {
            survivorScore += 1;  // Survivor dealt damage
        }

        if (survivorDied) {
            strangerScore += 2;  // Stranger killed the Survivor’s card
        } else if (survivorRemainingHealth < card.healthBaseValue) {
            strangerScore += 1;  // Stranger dealt damage
        }

        // Step 6: Card outcome handling
        String battleOutcome;
        if (survivorDied) {
            // Case 1: Survivor card dies → move to discard
            this.deckSize--;
            battleOutcome = "the played card is discarded";
            card.setAsDiscarded();
            discardPile.add(card);
        } else {
            // Case 2: Card survives → update stats and reinsert into deck
            card.healthCurrentValue = survivorRemainingHealth;
            card.attackCurrentValue = (int) Math.max(1L,
                    ((long) card.attackBaseValue * (long) card.healthCurrentValue)
                            / (long) card.healthBaseValue
            );

            attackTree.rootAttackNode =
                    attackTree.insertAttackNode(attackTree.rootAttackNode, card.attackCurrentValue, card);
            battleOutcome = "the played card returned to deck";
        }

        // Step 7: Generate battle summary output
        int revivedCount = processHealing(heal);
        return "Found with priority " + priority + ", Survivor plays " + card.cardName +
                ", " + battleOutcome + ", " + revivedCount + " cards revived";
    }

    // ---------------- Healing Phase ----------------
    /**
     * Implements the Type-2 healing phase logic.
     * Revives cards from the discard pile using available heal pool.
     */
    private int processHealing(int healPool) {
        if (healPool <= 0 || discardPile.getSize() == 0) return 0;

        int revivedCount = 0;
        int points = healPool;

        // --- Step 1–2: Full revives ---
        while (true) {
            Card candidate = discardPile.findCardToFullyRevive(points);
            if (candidate == null) break;
            points -= candidate.getMissingHealth();
            revivedCount++;

            discardPile.remove(candidate);
            candidate.finishFullRevival();

            attackTree.rootAttackNode =
                    attackTree.insertAttackNode(attackTree.rootAttackNode,
                            candidate.attackCurrentValue, candidate);
            deckSize++;
        }

        // --- Step 3: Partial revive ---
        if (points > 0) {
            Card partial = discardPile.findCardForPartialRevive();
            if (partial != null) {
                discardPile.remove(partial);
                partial.applyHealing(points);
                partial.finishPartialRevival();
                discardPile.add(partial);
                points = 0;
            }
        }
        return revivedCount;
    }

    /**
     * Executes the steal_card command.
     *
     * The Stranger attempts to steal a Survivor’s card with both attack and health
     * below given limits. The first card matching these constraints is permanently removed
     * from the active deck.
     *
     * @param attackLimit maximum attack value the Stranger can steal
     * @param healthLimit maximum health value the Stranger can steal
     * @return a message describing whether the card was stolen or not
     */
    public String stealCard(int attackLimit, int healthLimit) {

        // Step 1: Start from the first attack node with attack > limit
        AttackNode node = attackTree.findLowerBoundAttack(attackLimit + 1);
        if (node == null) return "No card to steal";
        HealthNode targetHealthNode = null;

        // Step 2: Traverse nodes until a suitable health node is found
        while (node != null) {
            targetHealthNode = node.healthTree.findCapbleMinHealthNode(
                    node.healthTree.rootHealthNode, healthLimit + 1);
            if (targetHealthNode != null && !targetHealthNode.cardList.isEmpty()) break;
            node = attackTree.smallestOfGraterAttack(node.attackKey);
        }

        if (node == null || targetHealthNode == null || targetHealthNode.cardList.isEmpty()) {
            return "No card to steal";
        }
        // Step 3: Retrieve the stolen card (FIFO)
        Card stolen = targetHealthNode.cardList.peekFirst();
        // Step 4: Permanently remove from attack tree
        attackTree.rootAttackNode = attackTree.removeAttackNode(
                attackTree.rootAttackNode, stolen.attackCurrentValue, stolen);
        this.deckSize--;
        return "The Stranger stole the card: " + stolen.cardName;
    }

    /**
     * Returns the number of active cards in the Survivor’s deck.
     * @return formatted string showing deck size
     */
    public String getDeckCount() {
        return "Number of cards in the deck: " + this.deckSize;
    }

    /**
     * Returns the number of dead cards waiting in the discard pile.
     * @return formatted string showing discard pile size
     */
    public String getDiscardPileCount() {
        return "Number of cards in the discard pile: " + discardPile.getSize();
    }

    /**
     * Determines and announces which player currently leads by score.
     * @return winner name and their score in formatted text
     */
    public String findWinning() {
        if (survivorScore >= strangerScore) {
            return "The Survivor, Score: " + survivorScore;
        } else {
            return "The Stranger, Score: " + strangerScore;
        }
    }
}
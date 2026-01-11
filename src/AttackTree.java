/**
 * Represents the root structure of the game’s attack-based AVL tree.
 * Each AttackNode corresponds to an attack value and contains
 * a HealthTree that manages all cards sharing that attack.
 *
 * The tree maintains balance automatically and supports:
 *     Insertion and removal of cards by attack value
 *     Efficient lookups based on priority rules
 *     Tracking of maximum health across subtrees
 */
public class AttackTree {

    public AttackNode rootAttackNode; // Root node of the Attack Tree.

    // ===================== Helper Struct =====================

    /**
     * Represents the result of a priority-based card selection.
     * Stores both the selected card and its priority level.
     */
    public static class CardPriority {
        public Card card = null;
        public int priority = 0;

        public CardPriority(Card card, int priority){
            this.card = card;
            this.priority = priority;
        }

        // ----------- Getters and Setters ------------
        public Card getCard() {
            return card;
        }

        public void setCard(Card card) {
            this.card = card;
        }

        public int getPriority() {
            return priority;
        }

        public void setPriority(int priority) {
            this.priority = priority;
        }
    }

    /** @return the height of the given node (0 if null) */
    private int getHeight(AttackNode ode) {
        if (ode == null) {
            return (0);
        }
        return ode.height;
    }

    // ===================== AVL Utilities =====================

    /** Updates the height of a given node based on its children. */
    private void updateHeight(AttackNode node) {
        if (node == null) return;
        int leftH  = (node.leftNode  == null) ? 0 : node.leftNode.height;
        int rightH = (node.rightNode == null) ? 0 : node.rightNode.height;
        node.height = Math.max(leftH, rightH) + 1;
    }

    /** Recomputes the maximum health for the given node and its subtrees. */
    private void findMaxHealth(AttackNode n) {
        if (n == null) return;
        int leftMax = (n.leftNode != null) ? n.leftNode.maxHealth : 0;
        int rightMax = (n.rightNode != null) ? n.rightNode.maxHealth : 0;
        int selfMax = (n.healthTree != null) ? n.healthTree.getMaxHealth() : 0;
        n.maxHealth = Math.max(selfMax, Math.max(leftMax, rightMax));
    }

    /** Performs a right rotation around the given node in AVL Tree. */
    private AttackNode rotateRight(AttackNode y) {
        AttackNode x  = y.leftNode;
        AttackNode copy = (x != null) ? x.rightNode : null;
        x.rightNode = y;
        y.leftNode = copy;
        updateHeight(y);
        updateHeight(x);
        findMaxHealth(y);
        findMaxHealth(x);
        return x;
    }

    /** Performs a left rotation around the given node in AVL Tree. */
    private AttackNode rotateLeft(AttackNode x) {
        AttackNode y  = x.rightNode;
        AttackNode copy = (y != null) ? y.leftNode : null;
        y.leftNode = x;
        x.rightNode = copy;
        updateHeight(x);
        updateHeight(y);
        findMaxHealth(x);
        findMaxHealth(y);
        return y;
    }

    /**
     * Computes the balance factor (left height - right height).
     * Used for AVL balancing decisions.
     */
    private int getBalanceFactor(AttackNode n) {
        if (n == null)
            return 0;
        return getHeight(n.leftNode) - getHeight(n.rightNode);
    }

    /**
     * Restores AVL balance to the given node by applying
     * appropriate rotations if necessary.
     */
    private AttackNode balanceNode(AttackNode node) {
        if (node == null) return null;
        int bf = getBalanceFactor(node);

        // Left-heavy subtree
        if (bf > 1) {
            int leftBF = getBalanceFactor(node.leftNode);
            if (leftBF < 0) {                // Left-Right case
                node.leftNode = rotateLeft(node.leftNode);
            }
            return rotateRight(node);        // Left-Left or after LR rotation
        }

        // Right-heavy subtree
        if (bf < -1) {
            int rightBF = getBalanceFactor(node.rightNode);
            if (rightBF > 0) {               // Right-Left case
                node.rightNode = rotateRight(node.rightNode);
            }
            return rotateLeft(node);         // Right-Right or after RL rotation
        }
        return node; // already balanced
    }

    // ------------ Tree Operations ---------------

    /**
     * Inserts a new card into the tree under its attack key.
     * Creates a new AttackNode if necessary, or inserts into an existing HealthTree.
     *
     * @param node current AttackNode in recursion
     * @param attackKey attack value of the card
     * @param card the card to insert
     * @return updated subtree root
     */
    public AttackNode insertAttackNode(AttackNode node, int attackKey, Card card) {
        // Empty spot → create new AttackNode
        if (node == null) {
            AttackNode fresh = new AttackNode(attackKey);
            fresh.healthTree.insertHealthNode(card);
            fresh.maxHealth = card.healthCurrentValue;
            return fresh;
        }
        // Recursive descent
        if (attackKey != node.attackKey) {
            if (attackKey < node.attackKey)
                node.leftNode = insertAttackNode(node.leftNode, attackKey, card);
            else
                node.rightNode = insertAttackNode(node.rightNode, attackKey, card);
        } else {
            // Existing key → insert into HealthTree
            node.healthTree.insertHealthNode(card);
        }
        // Recalculate and balance
        updateHeight(node);
        findMaxHealth(node);
        return balanceNode(node);
    }

    /**
     * Removes a card from the tree. If its AttackNode becomes empty,
     * removes the node entirely while maintaining AVL balance.
     * @param node current AttackNode in recursion
     * @param attackKey attack value of the card
     * @param card the card to remove
     * @return updated subtree root
     */
    public AttackNode removeAttackNode(AttackNode node, int attackKey, Card card) {
        if (node == null) return null;
        // Navigate by attackKey
        if (attackKey < node.attackKey) {
            node.leftNode = removeAttackNode(node.leftNode, attackKey, card);
        } else if (attackKey > node.attackKey) {
            node.rightNode = removeAttackNode(node.rightNode, attackKey, card);
        } else {
            // Key match → remove from HealthTree
            node.healthTree.removeHealthNode(card);

            // If node has no cards left, remove the node
            if (node.healthTree.isEmpty()) {
                if (node.leftNode == null)  return node.rightNode;
                if (node.rightNode == null) return node.leftNode;

                // Two children → find inorder successor
                AttackNode succ = leftestAttackNode(node.rightNode);
                node.attackKey  = succ.attackKey;
                node.healthTree = succ.healthTree;
                node.rightNode  = delLeftestAttackNode(node.rightNode);
            }
        }

        // Update and balance on the way back
        updateHeight(node);
        findMaxHealth(node);
        return balanceNode(node);
    }

    /** @return the minimum AttackNode (leftmost) in a subtree */
    private AttackNode leftestAttackNode(AttackNode n) {
        while (n.leftNode != null) {
            n = n.leftNode;
        }
        return n;
    }

    /** Deletes the minimum AttackNode (leftmost) in a subtree and returns new subtree root */
    private AttackNode delLeftestAttackNode(AttackNode n) {
        if (n.leftNode == null) return n.rightNode;
        n.leftNode = delLeftestAttackNode(n.leftNode);
        updateHeight(n);
        findMaxHealth(n);
        return balanceNode(n);
    }

    /** @return the smallest AttackNode whose key is greater than the given key */
    public AttackNode smallestOfGraterAttack(int key) {
        AttackNode current = rootAttackNode;
        AttackNode successor = null;

        while (current != null) {
            if (key < current.attackKey) {
                successor = current;
                current = current.leftNode;
            } else {
                current = current.rightNode;
            }
        }
        return successor;
    }

    // ---------- Search Helpers ------------

    /** @return the first AttackNode with key ≥ given key */
    public AttackNode findLowerBoundAttack(int key) {
        AttackNode current = rootAttackNode;
        AttackNode res = null;
        while (current != null) {
            if (current.attackKey >= key) {
                res = current; current = current.leftNode;
            }
            else current = current.rightNode;
        }
        return res;
    }

    /** @return the largest AttackNode with key < given key */
    public AttackNode predecessorAttack(int key) {
        AttackNode node = rootAttackNode;
        AttackNode prev = null;

        while (node != null) {
            if (key <= node.attackKey) {
                node = node.leftNode;          // move left, smaller keys
            } else {
                prev = node;                   // potential predecessor
                node = node.rightNode;         // try to find closer one
            }
        }
        return prev;
    }

    // ------------- Priority Selections ---------------

    /**
     * Priority 1:
     * Selects the minimal A_cur ≥ H_str such that H_cur > A_str.
     */
     private CardPriority findPriority1(int Astr, int Hstr) {
        AttackNode node = findLowerBoundAttack(Hstr);
        while (node != null) {
            if (node.maxHealth > Astr) {
                HealthNode h = node.healthTree.findCapbleMinHealthNode(
                        node.healthTree.rootHealthNode, Astr + 1);
                if (h != null && !h.cardList.isEmpty()) {
                    Card c = h.cardList.peekFirst();
                    return new CardPriority(c, 1);
                }
            }
            node = smallestOfGraterAttack(node.attackKey);
        }
        return null;
    }

    /**
     * Priority 2:
     * Selects the maximal A_cur < H_str such that H_cur > A_str.
     */
    private CardPriority findPriority2(int Astr, int Hstr) {
        AttackNode node = predecessorAttack(Hstr);
        while (node != null) {
            if (node.maxHealth > Astr) {
                HealthNode h = node.healthTree.findCapbleMinHealthNode(
                        node.healthTree.rootHealthNode, Astr + 1);
                if (h != null && !h.cardList.isEmpty()) {
                    Card c = h.cardList.peekFirst();
                    return new CardPriority(c, 2);
                }
            }
            node = predecessorAttack(node.attackKey);
        }
        return null;
    }

    /**
     * Priority 3:
     * Selects the minimal A_cur ≥ H_str such that H_cur ≤ A_str (will die).
     */
    private CardPriority findPriority3(int Astr, int Hstr) {
        AttackNode node = findLowerBoundAttack(Hstr);

        while (node != null) {
            HealthNode current = node.healthTree.rootHealthNode;
            if (current != null) {
                while (current.leftNode != null) {
                    current = current.leftNode;
                }
                if (!current.cardList.isEmpty() && current.healthKey <= Astr) {
                    Card c = current.cardList.peekFirst();
                    return new CardPriority(c, 3);
                }
            }
            node = smallestOfGraterAttack(node.attackKey);
        }
        return null;
    }

    /**
     * Priority 4:
     * Selects a card that neither kills nor survives the opponent.
     * Starts from the highest attack value and scans downward.
     */
    private CardPriority findPriority4(int Astr, int Hstr) {
        AttackNode bestAttack = null;
        AttackNode current = rootAttackNode;
        while (current != null) {
            if (current.healthTree != null && !current.healthTree.isEmpty()) {
                bestAttack = current;
                current = current.rightNode;
            } else {
                current = current.rightNode;
            }
        }
        if (bestAttack == null) return null;
        AttackNode iter = bestAttack;
        while (iter != null) {
            if (iter.healthTree != null && !iter.healthTree.isEmpty()) {
                // minHealthNode inline
                HealthNode minH = iter.healthTree.rootHealthNode;
                while (minH != null && minH.leftNode != null) {
                    minH = minH.leftNode;
                }

                if (minH != null && !minH.cardList.isEmpty()) {
                    Card candidate = minH.cardList.peekFirst();
                    int Acur = candidate.attackCurrentValue;
                    int Hcur = candidate.healthCurrentValue;

                    boolean doesNotKill = (Acur < Hstr);
                    boolean doesNotSurvive = (Hcur - Astr) <= 0;

                    if (doesNotKill && doesNotSurvive) {
                        return new CardPriority(candidate, 4);
                    }
                }
            }
            AttackNode next = null;
            AttackNode n = rootAttackNode;
            while (n != null) {
                if (n.attackKey < iter.attackKey) {
                    next = n;
                    n = n.rightNode;
                } else {
                    n = n.leftNode;
                }
            }
            iter = next;
        }
        return null;
    }

    /**
     * Finds the best possible card according to the four priority rules.
     * Returns a {SelectedCard} with the chosen card and priority.
     */
    public CardPriority findBestCard(int strangerAttack, int strangerHealth) {
        CardPriority[] candidates = {
                findPriority1(strangerAttack, strangerHealth),
                findPriority2(strangerAttack, strangerHealth),
                findPriority3(strangerAttack, strangerHealth),
                findPriority4(strangerAttack, strangerHealth)
        };

        for (CardPriority candidate : candidates) {
            if (candidate != null) {
                return candidate;
            }
        }
        return new CardPriority(null, 0);
    }
}

/**
 * Represents an AVL-based Health Tree structure used inside each AttackNode.
 *
 * Each HealthNode corresponds to a specific health value (H_cur)
 * and holds one or more Card objects with that value in a FIFO list.
 * This tree allows insertion, deletion, and lookup of cards
 * by their current health values while maintaining AVL balance.
 */
public class HealthTree {
    public HealthNode rootHealthNode;

    // --------- AVL Utilities ----------
    public boolean isEmpty() {
        return rootHealthNode == null;
    }

    private int getBalanceFactor(HealthNode node) {
        if (node == null) return 0;
        return getHeight(node.leftNode) - getHeight(node.rightNode);
    }

    /**
     * @return the maximum health value (rightmost node's key)
     * or 0 if the tree is empty
     */
    public int getMaxHealth() {
        if (rootHealthNode == null) return 0;
        HealthNode healthNode = rootHealthNode;
        while (healthNode.rightNode != null) {
            healthNode = healthNode.rightNode;
        }
        return healthNode.healthKey;
    }

    private int getHeight(HealthNode node) {
        return (node == null) ? 0 : node.height;
    }

    private void updateHeight(HealthNode node) {
        if (node != null) {
            node.height = 1 + Math.max(getHeight(node.leftNode), getHeight(node.rightNode));
        }
    }

    private HealthNode rotateRight(HealthNode pivot) {
        HealthNode newRoot = pivot.leftNode;
        HealthNode orphanSubtree = newRoot.rightNode;
        // rotation
        newRoot.rightNode = pivot;
        pivot.leftNode = orphanSubtree;
        // update heights bottom-up
        updateHeight(pivot);
        updateHeight(newRoot);
        return newRoot;
    }

    private HealthNode rotateLeft(HealthNode pivot) {
        HealthNode newRoot = pivot.rightNode;
        HealthNode orphanSubtree = newRoot.leftNode;
        // rotation
        newRoot.leftNode = pivot;
        pivot.rightNode = orphanSubtree;
        // update heights bottom-up
        updateHeight(pivot);
        updateHeight(newRoot);
        return newRoot;
    }

    /**
     * Inserts a new Card into the Health Tree based on its current health value.
     *
     * @param card the card to insert
     */
    public void insertHealthNode(Card card) {
        rootHealthNode = insertHealthNodeRec(rootHealthNode, card.healthCurrentValue, card);
    }

    /**
     * Recursive helper for inserting nodes and maintaining AVL balance.
     */
    private HealthNode insertHealthNodeRec(HealthNode node, int healthKey, Card card) {
        if (node == null)
            return new HealthNode(healthKey, card);

        if (healthKey < node.healthKey)
            node.leftNode = insertHealthNodeRec(node.leftNode, healthKey, card);
        else if (healthKey > node.healthKey)
            node.rightNode = insertHealthNodeRec(node.rightNode, healthKey, card);
        else {
            node.cardList.add(card);
            return node;
        }

        updateHeight(node);
        int balance = getBalanceFactor(node);

        // Rebalance if necessary
        if (balance > 1 && healthKey < node.leftNode.healthKey)
            return rotateRight(node);
        if (balance < -1 && healthKey > node.rightNode.healthKey)
            return rotateLeft(node);
        if (balance > 1 && healthKey > node.leftNode.healthKey) {
            node.leftNode = rotateLeft(node.leftNode);
            return rotateRight(node);
        }
        if (balance < -1 && healthKey < node.rightNode.healthKey) {
            node.rightNode = rotateRight(node.rightNode);
            return rotateLeft(node);
        }
        return node;
    }

    /**
     * Removes a given Card from the Health Tree.
     * If the health node becomes empty, it is removed entirely.
     *
     * @param card the card to remove
     */
    public void removeHealthNode(Card card) {
        rootHealthNode = removeRec(rootHealthNode, card.healthCurrentValue, card);
    }

    /**
     * Removes a card from the AVL tree, pruning empty nodes.
     */
    private HealthNode removeRec(HealthNode node, int key, Card card) {
        if (node == null) return null;

        // Standard BST deletion
        if (key < node.healthKey) {
            node.leftNode = removeRec(node.leftNode, key, card);
        } else if (key > node.healthKey) {
            node.rightNode = removeRec(node.rightNode, key, card);
        } else {
            node.cardList.remove(card);

            // If no cards left in this node → remove the node itself
            if (node.cardList.isEmpty()) {
                if (node.leftNode == null) return node.rightNode;
                if (node.rightNode == null) return node.leftNode;

                HealthNode successor = findMinHealthNode(node.rightNode);
                node.healthKey = successor.healthKey;
                node.cardList = successor.cardList;
                node.rightNode = deleteMinHealthNode(node.rightNode);
            }
        }

        // Recompute height and balance
        updateHeight(node);
        int bf = getBalanceFactor(node);

        // Rebalance cases
        if (bf > 1) {
            if (getBalanceFactor(node.leftNode) < 0)
                node.leftNode = rotateLeft(node.leftNode);
            return rotateRight(node);
        }

        if (bf < -1) {
            if (getBalanceFactor(node.rightNode) > 0)
                node.rightNode = rotateRight(node.rightNode);
            return rotateLeft(node);
        }

        return node;
    }

    /**
     * Deletes the smallest node and rebalances the subtree.
     */
    private HealthNode deleteMinHealthNode(HealthNode node) {
        if (node.leftNode == null)
            return node.rightNode;

        node.leftNode = deleteMinHealthNode(node.leftNode);
        updateHeight(node);

        int balance = getBalanceFactor(node);
        if (balance < -1 && getBalanceFactor(node.rightNode) <= 0)
            return rotateLeft(node);
        if (balance < -1 && getBalanceFactor(node.rightNode) > 0) {
            node.rightNode = rotateRight(node.rightNode);
            return rotateLeft(node);
        }
        return node;
    }

    /**
     * @return the leftmost node (smallest healthKey) in a subtree
     */
    public HealthNode findMinHealthNode(HealthNode node) {
        while (node.leftNode != null)
            node = node.leftNode;
        return node;
    }

    /**
     * Finds the smallest HealthNode with a healthKey ≥ the given key.
     * Used for sufficient health lookups.
     */
    public HealthNode findCapbleMinHealthNode(HealthNode node, int key) {
        HealthNode result = null;
        while (node != null) {
            if (node.healthKey >= key) {
                result = node;
                node = node.leftNode;
            } else {
                node = node.rightNode;
            }
        }
        return result;
    }
}
/**
 * Represents the discard pile that manages dead cards awaiting revival.
 *
 * The structure internally maintains two balanced AVL trees:
 *      DiscardTreeLargest — ordered by largest missing health (descending),
 *      used for selecting cards for full revival (Priority 1–2).
 *      DiscardTreeSmallest — ordered by smallest missing health (ascending),
 *      used for selecting cards for partial revival (Priority 3).
 *
 * Both trees store Card objects by reference and remain synchronized
 * when cards are added or removed.
 */
public class DiscardPile {

    /** AVL tree ordered by largest missing health (descending). */
    private DiscardTreeLargest treeByLargestMissing;
    /** AVL tree ordered by smallest missing health (ascending). */
    private DiscardTreeSmallest treeBySmallestMissing;

    private int size;

    // -------------- Constructor ---------------
    public DiscardPile() {
        treeByLargestMissing = new DiscardTreeLargest();
        treeBySmallestMissing = new DiscardTreeSmallest();
        size = 0;
    }

    /**
     * Adds a card to both discard trees.
     *
     * @param c the Card to be inserted into the discard pile
     */
    public void add(Card c) {
        boolean added1 = treeByLargestMissing.insert(c);
        boolean added2 = treeBySmallestMissing.insert(c);
        if (added1 || added2) this.size++;
    }

    /**
     * Removes a card from both discard trees.
     *
     * @param c the Card to be removed from the discard pile
     */
    public void remove(Card c) {
        boolean removed1 = treeByLargestMissing.remove(c);
        boolean removed2 = treeBySmallestMissing.remove(c);
        if (removed1 || removed2) this.size--;
    }

    /**
     * Finds a card suitable for a full revival (Priority 1–2).
     * Returns the card with the largest missing health that does not exceed the available heal pool.
     * @param healPool available healing points
     * @return the best candidate Card for full revival, or null if none found
     */
    public Card findCardToFullyRevive(int healPool) {
        return treeByLargestMissing.findCardToFullyRevive(healPool);
    }

    /**
     * Finds the card with the smallest missing health for partial revival (Priority 3).
     * @return the best candidate Card} for partial revival, or null if empty
     */
    public Card findCardForPartialRevive() {
        return treeBySmallestMissing.findSmallestMissingCard();
    }

    /** Prints the descending (largest missing health) AVL tree for debugging. */
    public void printLargestTree() {
        System.out.println("LargestMissingTree (desc):");
        treeByLargestMissing.printInOrder(treeByLargestMissing.root);
    }

    /** @return total number of cards currently stored in the discard pile */
    public int getSize() {
        return this.size;
    }

    /**
     * AVL tree ordering Card}s by largest missing health (descending).
     * Used to select the most suitable cards for full revival.
     */
    private static class DiscardTreeLargest {
        private Node root;
        private int size = 0;

        /** Internal AVL node structure storing a single Card} reference. */
        private static class Node {
            Card card;
            Node left, right;
            int height;
            Node(Card c) { this.card = c; this.height = 1; }
        }

        // ---------------- AVL Utilities ----------------

        private int height(Node n) { return n == null ? 0 : n.height; }
        private int balance(Node n) { return n == null ? 0 : height(n.left) - height(n.right); }
        private void updateHeight(Node n) { n.height = 1 + Math.max(height(n.left), height(n.right)); }

        private Node rotateRight(Node y) {
            Node x = y.left;
            Node t2 = x.right;
            x.right = y;
            y.left = t2;
            updateHeight(y); updateHeight(x);
            return x;
        }

        private Node rotateLeft(Node x) {
            Node y = x.right;
            Node t2 = y.left;
            y.left = x;
            x.right = t2;
            updateHeight(x); updateHeight(y);
            return y;
        }

        // ---------------- Insertion ----------------
        /**
         * Inserts a Card into the AVL tree if not already present.
         * The tree is automatically rebalanced after insertion.
         * @param c the card to insert
         * @return true if the card was newly added, false if it already existed
         */
        public boolean insert(Card c) {
            int before = size;
            root = insertRec(root, c);
            return size > before;
        }

        /**
         * Recursive helper for insertion with AVL balancing.
         */
        private Node insertRec(Node node, Card c) {
            if (node == null) { size++; return new Node(c); }

            int cmp = compareCards(c, node.card);
            if (cmp < 0) node.left = insertRec(node.left, c);
            else if (cmp > 0) node.right = insertRec(node.right, c);
            else return node; // duplicates not expected

            updateHeight(node);
            int bf = balance(node);

            if (bf > 1 && compareCards(c, node.left.card) < 0) return rotateRight(node);
            if (bf < -1 && compareCards(c, node.right.card) > 0) return rotateLeft(node);
            if (bf > 1 && compareCards(c, node.left.card) > 0) { node.left = rotateLeft(node.left); return rotateRight(node); }
            if (bf < -1 && compareCards(c, node.right.card) < 0) { node.right = rotateRight(node.right); return rotateLeft(node); }

            return node;
        }

        // ---------------- Removal ----------------

        /**
         * Removes the given Card from the tree, if it exists.
         * Balancing is performed automatically.
         * @param c the card to remove
         * @return true if the card was successfully removed
         */
        public boolean remove(Card c) {
            int before = size;
            root = removeRec(root, c);
            return size < before;
        }

        /**
         * Recursive helper for removing a node and rebalancing the AVL tree.
         */
        private Node removeRec(Node node, Card c) {
            if (node == null) return null;
            int cmp = compareCards(c, node.card);

            if (cmp < 0)
                node.left = removeRec(node.left, c);
            else if (cmp > 0)
                node.right = removeRec(node.right, c);
            else {
                size--;
                if (node.left == null) return node.right;
                if (node.right == null) return node.left;
                Node minRight = minNode(node.right);
                node.card = minRight.card;
                node.right = deleteMin(node.right);
            }

            updateHeight(node);
            int bf = balance(node);

            if (bf > 1 && balance(node.left) >= 0) return rotateRight(node);
            if (bf > 1 && balance(node.left) < 0) { node.left = rotateLeft(node.left); return rotateRight(node); }
            if (bf < -1 && balance(node.right) <= 0) return rotateLeft(node);
            if (bf < -1 && balance(node.right) > 0) { node.right = rotateRight(node.right); return rotateLeft(node); }

            return node;
        }

        private Node minNode(Node n) { while (n.left != null) n = n.left; return n; }
        private Node deleteMin(Node n) { if (n.left == null) return n.right; n.left = deleteMin(n.left); updateHeight(n); return n; }

        /**
         * Compares two cards by missing health (descending).
         * If equal, the card with an earlier discard timestamp is considered smaller.
         */
        private int compareCards(Card a, Card b) {
            int hmA = a.getMissingHealth();
            int hmB = b.getMissingHealth();
            if (hmA != hmB) return hmB - hmA; // DESC
            return Long.compare(a.getDiscardTimestamp(), b.getDiscardTimestamp()); // ASC
        }

        /**
         * Finds the card with the largest missing health ≤ the available heal pool.
         *
         * @param healPool available healing points
         * @return the best Card candidate for full revival
         */
        public Card findCardToFullyRevive(int healPool) {
            return findCardRec(root, healPool, null);
        }

        /**
         * Recursively traverses the tree to find the optimal revival candidate.
         */
        // DiscardTreeLargest sınıfı içine
        private Card findCardRec(Node node, int healPool, Card currentBest) {
            if (node == null) {
                return currentBest;
            }

            int missing = node.card.getMissingHealth();

            if (missing <= healPool) {
                if (currentBest == null ||
                        missing > currentBest.getMissingHealth() ||
                        (missing == currentBest.getMissingHealth() &&
                                node.card.getDiscardTimestamp() < currentBest.getDiscardTimestamp())) {
                    currentBest = node.card;
                }
                return findCardRec(node.left, healPool, currentBest);

            } else {
                return findCardRec(node.right, healPool, currentBest);
            }
        }

        /** Prints the contents of the tree in-order (descending order). */
        public void printInOrder(Node n) {
            if (n == null) return;
            printInOrder(n.left);
            System.out.println("Card: " + n.card.getName() +
                    " Hmissing=" + n.card.getMissingHealth() +
                    " T=" + n.card.getDiscardTimestamp());
            printInOrder(n.right);
        }
    }

    /**
     * AVL tree ordering Card's by smallest missing health (ascending)
     * Used to select cards for partial revival (Priority 3).
     */
    private static class DiscardTreeSmallest {
        private Node root;
        private int size = 0;

        /** Internal AVL node structure holding a single Card reference. */
        private static class Node {
            Card card;
            Node left, right;
            int height;
            Node(Card c) { this.card = c; this.height = 1; }
        }

        private int height(Node n) { return n == null ? 0 : n.height; }
        private int balance(Node n) { return n == null ? 0 : height(n.left) - height(n.right); }
        private void updateHeight(Node n) { n.height = 1 + Math.max(height(n.left), height(n.right)); }

        private Node rotateRight(Node y) {
            Node x = y.left; Node t2 = x.right;
            x.right = y; y.left = t2; updateHeight(y); updateHeight(x); return x;
        }

        private Node rotateLeft(Node x) {
            Node y = x.right; Node t2 = y.left;
            y.left = x; x.right = t2; updateHeight(x); updateHeight(y); return y;
        }

        // ---------------- Insertion ----------------
        /**
         * Inserts a Card into the AVL tree if not already present.
         * The tree is automatically rebalanced after insertion.
         * @param c the card to insert
         * @return true if the card was newly added, false if it already existed
         */
        public boolean insert(Card c) {
            int before = size;
            root = insertRec(root, c);
            return size > before;
        }

        private Node insertRec(Node node, Card c) {
            if (node == null) { size++; return new Node(c); }

            int cmp = compareCards(c, node.card);
            if (cmp < 0)
                node.left = insertRec(node.left, c);
            else if (cmp > 0)
                node.right = insertRec(node.right, c);
            else
                return node;

            updateHeight(node);
            int bf = balance(node);
            if (bf > 1 && compareCards(c, node.left.card) < 0) return rotateRight(node);
            if (bf < -1 && compareCards(c, node.right.card) > 0) return rotateLeft(node);
            if (bf > 1 && compareCards(c, node.left.card) > 0) { node.left = rotateLeft(node.left); return rotateRight(node); }
            if (bf < -1 && compareCards(c, node.right.card) < 0) { node.right = rotateRight(node.right); return rotateLeft(node); }

            return node;
        }

        // ---------------- Removal ----------------
        /**
         * Removes the given Card from the tree, if it exists.
         * Balancing is performed automatically.
         * @param c the card to remove
         * @return true if the card was successfully removed
         */
        public boolean remove(Card c) {
            int before = size;
            root = removeRec(root, c);
            return size < before;
        }

        private Node removeRec(Node node, Card c) {
            if (node == null) return null;
            int cmp = compareCards(c, node.card);
            if (cmp < 0)
                node.left = removeRec(node.left, c);
            else if (cmp > 0)
                node.right = removeRec(node.right, c);
            else {
                size--;
                if (node.left == null) return node.right;
                if (node.right == null) return node.left;
                Node minRight = minNode(node.right);
                node.card = minRight.card;
                node.right = deleteMin(node.right);
            }

            updateHeight(node);
            int bf = balance(node);
            if (bf > 1 && balance(node.left) >= 0) return rotateRight(node);
            if (bf > 1 && balance(node.left) < 0) { node.left = rotateLeft(node.left); return rotateRight(node); }
            if (bf < -1 && balance(node.right) <= 0) return rotateLeft(node);
            if (bf < -1 && balance(node.right) > 0) { node.right = rotateRight(node.right); return rotateLeft(node); }

            return node;
        }

        private Node minNode(Node n) { while (n.left != null) n = n.left; return n; }
        private Node deleteMin(Node n) { if (n.left == null) return n.right; n.left = deleteMin(n.left); updateHeight(n); return n; }

        /**
         * Compares two cards by missing health (ascending).
         * If equal, earlier discard timestamp takes priority.
         */
        private int compareCards(Card a, Card b) {
            int hmA = a.getMissingHealth();
            int hmB = b.getMissingHealth();
            if (hmA != hmB) return hmA - hmB; // ASC
            return Long.compare(a.getDiscardTimestamp(), b.getDiscardTimestamp());
        }

        /**
         * Returns the card with the smallest missing health in the tree.
         *
         * @return the Card with minimal missing health, or {null} if empty
         */
        public Card findSmallestMissingCard() {
            if (root == null) return null;
            Node current = root;
            while (current.left != null) current = current.left;
            return current.card;
        }
    }
}


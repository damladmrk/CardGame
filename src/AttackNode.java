/**
 * Represents a node in the Attack Tree.
 * Each AttackNode holds an attack key and a corresponding HealthTree
 * that stores all cards sharing this attack value.
 *
 * The node also tracks AVL-related information such as height
 * and the maximum health value among its subtree.
 */

public class AttackNode {
    public int attackKey;
    public AttackNode leftNode;
    public AttackNode rightNode;
    public HealthTree healthTree; // A HealthTree containing cards with the same attack value.
    public int height;
    public int maxHealth;

    // ---------- Constructor -----------
    public AttackNode(int attackKey) {
        this.attackKey = attackKey;
        this.leftNode = null;
        this.rightNode = null;
        this.healthTree = new HealthTree();
        this.height = 1;
        findMaxHealth(); // Initializes its HealthTree and calculates the maximum health.
    }

    /**
     * Recalculates the maximum health value for this node.
     * Considers the max health from the left subtree, right subtree,
     * and its own HealthTree.
     */
    public void findMaxHealth() {
        int leftMax = (leftNode != null) ? leftNode.maxHealth : 0;
        int rightMax = (rightNode != null) ? rightNode.maxHealth : 0;
        int selfMax = (healthTree != null) ? healthTree.getMaxHealth() : 0;

        this.maxHealth = Math.max(selfMax, Math.max(leftMax, rightMax));
    }

    // ---------- Getters and Setters -----------

    public int getAttackKey() {
        return attackKey;
    }

    public void setAttackKey(int attackKey) {
        this.attackKey = attackKey;
    }

    public AttackNode getLeftNode() {
        return leftNode;
    }

    public void setLeftNode(AttackNode leftNode) {
        this.leftNode = leftNode;
    }

    public AttackNode getRightNode() {
        return rightNode;
    }

    public void setRightNode(AttackNode rightNode) {
        this.rightNode = rightNode;
    }

    public HealthTree getHealthTree() {
        return healthTree;
    }

    public void setHealthTree(HealthTree healthTree) {
        this.healthTree = healthTree;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public void setMaxHealth(int maxHealth) {
        this.maxHealth = maxHealth;
    }
}

public class AttackNode {
    public int attackKey;
    public AttackNode leftAttackNode, rightAttackNode;
    public HealthTree healthTree;
    public int height;
    public int maxHealth;

    public AttackNode(int attackKey) {
        this.attackKey = attackKey;
        this.leftAttackNode = null;
        this.rightAttackNode = null;
        this.healthTree = new HealthTree();
        this.height = 1;


        //her attacknode girişinde o nodedaki health agacının max canlı kartını bulmak için yapıyoruz. bu değeri max healthte saklıyoruz.
        recalculateMaxHealth();
    }
    public void recalculateMaxHealth() {
        int leftMax = (leftAttackNode != null) ? leftAttackNode.maxHealth : 0;
        int rightMax = (rightAttackNode != null) ? rightAttackNode.maxHealth : 0;
        int selfMax = (healthTree != null) ? healthTree.getMaxHealth() : 0;

        this.maxHealth = Math.max(selfMax, Math.max(leftMax, rightMax));
    }

    public int getAttackKey() {
        return attackKey;
    }

    public void setAttackKey(int attackKey) {
        this.attackKey = attackKey;
    }

    public AttackNode getLeftAttackNode() {
        return leftAttackNode;
    }

    public void setLeftAttackNode(AttackNode leftAttackNode) {
        this.leftAttackNode = leftAttackNode;
    }

    public AttackNode getRightAttackNode() {
        return rightAttackNode;
    }

    public void setRightAttackNode(AttackNode rightAttackNode) {
        this.rightAttackNode = rightAttackNode;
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

/**
 * Represents a node in the Health Tree.
 * Each HealthNode corresponds to a specific health value (H_cur)
 * and stores all cards that currently have this health using a FIFO list.
 *
 * The Health Tree forms an AVL structure for efficient lookups and updates
 * within a given AttackNode.
 */
public class HealthNode {
    public int healthKey;
    public HealthNode leftNode;
    public HealthNode rightNode;
    public MyFIFOList cardList;
    public int height;

    // ----------- Constructor --------------
    public HealthNode(int healthKey, Card card) {
        this.healthKey = healthKey;
        this.leftNode = null;
        this.rightNode = null;
        this.cardList = new MyFIFOList(); // FIFO List for the same attack same health
        this.cardList.add(card);
        this.height = 1;
    }

    // ------------- FIFO Wrapper ---------------
    public void addCard(Card card) {
        cardList.add(card);
    }

    public Card peekFirstCard() {
        return cardList.peekFirst();
    }

    public Card pollFirstCard() {
        return cardList.pollFirst();
    }

    public boolean isEmpty() {
        return cardList.isEmpty();
    }

    public boolean removeCard(Card card) {
        return cardList.remove(card);
    }
}


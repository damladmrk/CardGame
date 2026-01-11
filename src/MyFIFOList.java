/**
 * A custom FIFO queue implementation for Card objects.
 * Each node stores a single Card reference and a pointer to the next node.
 */
public class MyFIFOList {
    /**
     * Inner class representing a single node in the linked structure.
     * Each node holds a Card and a reference to the next node.
     */
    class Node {
        Card card;
        Node next;

        Node(Card card) {
            this.card = card;
            this.next = null;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    // ------------- Constructor ------------------
    public MyFIFOList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }
    /**
     * Checks whether the list is empty.
     * @return true if the list contains no elements
     */
    public boolean isEmpty() {
        return this.size == 0;
    }

    /**
     * Returns the head node of the list.
     * @return the first {@link Node} in the list, or null if empty
     */
    public Node getHeadNode() {
        return this.head;
    }

    /**
     * Adds a new card to the end of the queue (FIFO order).
     * @param card the Card to be added
     */
    public void add(Card card) {
        Node newNode = new Node(card);
        if (isEmpty()) {
            this.head = newNode;
            this.tail = newNode;
        } else {
            this.tail.next = newNode;
            this.tail = newNode;
        }
        this.size++;
    }

    /**
     * Returns the first card in the queue without removing it.
     * @return the card at the front of the queue, or null if empty
     */
    public Card peekFirst() {
        if (isEmpty()) {
            return null;
        }
        return this.head.card;
    }

    /**
     * Removes and returns the first card from the queue.
     * @return the removed card, or null if the queue is empty
     */
    public Card pollFirst() {
        if (isEmpty()) {
            return null;
        }

        Card cardToReturn = this.head.card;
        this.head = this.head.next;

        if (this.head == null) {
            this.tail = null;
        }

        this.size--;
        return cardToReturn;
    }

    /**
     * Returns the number of cards currently stored in the queue.
     * @return the current size of the queue
     */
    public int size() {
        return this.size;
    }

    /**
     * Removes a specific Card instance from the queue.
     * @param card the card to be removed
     * @return true if the card was found and removed, false otherwise
     */
    public boolean remove(Card card) {
        if (isEmpty()) return false;
        if (this.head.card == card) {
            pollFirst();
            return true;
        }
        Node current = this.head;
        while (current.next != null) {
            if (current.next.card == card) {
                Node nodeToRemove = current.next;
                current.next = nodeToRemove.next;
                if (nodeToRemove == this.tail) {
                    this.tail = current;
                }

                this.size--;
                return true;
            }
            current = current.next;
        }
        return false;
    }
}
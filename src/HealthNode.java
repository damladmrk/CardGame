// import java.util.LinkedList; // BU SATIRI SİL
// ArrayList'e de gerek kalmadı (eğer sadece MyFIFOList kullanıyorsak)

public class HealthNode {
    public int healthKey;                            // Hcur değeri
    public HealthNode leftHealthNode, rightHealthNode; // Sol ve sağ alt düğümler
    public MyFIFOList cardList;                      // Aynı healthKey'e sahip kartlar (FIFO)
    public int height;                               // AVL yüksekliği

    public HealthNode(int healthKey, Card card) {
        this.healthKey = healthKey;
        this.leftHealthNode = null;
        this.rightHealthNode = null;
        this.cardList = new MyFIFOList(); // LinkedList yerine
        this.cardList.add(card);
        this.height = 1;
    }

    // --- MyFIFOList metotlarını sarmalayan yardımcılar ---

    public void addCard(Card card) {
        cardList.add(card); // (Sona ekler)
    }

    public Card peekFirstCard() {
        return cardList.peekFirst(); // (Baştakine bakar)
    }

    public Card pollFirstCard() {
        return cardList.pollFirst(); // (Baştakini çıkarır)
    }

    public boolean isEmpty() {
        return cardList.isEmpty();
    }

    /**
     * Belirli bir kartı listeden kaldırır (O(N)).
     * HealthTree'deki removeRec içinde kullanılır.
     */
    public boolean removeCard(Card card) {
        return cardList.remove(card);
    }
}


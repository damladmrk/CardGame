import java.util.ArrayList;

public class Deck {
    private ArrayList<Card> cards;

    public Deck() {
        cards = new ArrayList<>();
    }

    public ArrayList<Card> getCards() {
        return cards;
    }

    public int getCount() {
        return cards.size();
    }

    public boolean isEmpty() {
        return (cards.isEmpty());
    }

    public void addCard(Card card) {
        cards.add(card);
    }

    public void removeCard(Card card) {
        cards.remove(card);
    }

    public Card findBestPriority1Card(int strangerAttack, int strangerHealth) {
        Card bestCard = null;
        for (Card currentCard : cards) {
            // ... (currentCard, P1 şartlarını sağlıyor mu diye bak) ...
            // ... (Eğer sağlıyorsa, 'bestCard'dan daha "iyi" mi diye bak) ...
            // ... (Daha iyiyse: bestCard = currentCard) ...
        }
        return bestCard;
    }

    /**
     * Battle 2. Öncelik: (max Atk, min Hp, min timeId) [cite: 121-124]
     */
    public Card findBestPriority2Card(int strangerAttack, int strangerHealth) {
        Card bestCard = null;
        for (Card currentCard : cards) {
            // ... (currentCard, P2 şartlarını sağlıyor mu diye bak) ...
            // ... (Eğer sağlıyorsa, 'bestCard'dan daha "iyi" mi diye bak) ...
        }
        return bestCard;
    }

    /**
     * Battle 3. Öncelik: (max Atk, min Hp, min timeId) [cite: 125-128]
     */
    public Card findBestPriority3Card(int strangerAttack) {
        Card bestCard = null;
        for (Card currentCard : cards) {
            // ... (currentCard, P3 şartlarını sağlıyor mu diye bak) ...
            // ... (Eğer sağlıyorsa, 'bestCard'dan daha "iyi" mi diye bak) ...
        }
        return bestCard;
    }

    /**
     * Steal Card: (min Atk, min Hp, min timeId) [cite: 266-267]
     */
    public Card findBestStealCard(int attackLimit, int healthLimit) {
        Card bestCard = null;
        for (Card currentCard : cards) {
            // ... (currentCard, steal şartlarını sağlıyor mu diye bak) ...
            // ... (Eğer sağlıyorsa, 'bestCard'dan daha "iyi" mi diye bak) ...
        }
        return bestCard;
    }

    /**
     * Healing 1. Öncelik: (max H_missing) [cite: 178]
     */
    public Card findBestHealP1Card(int healPool) {
        Card bestCard = null;
        for (Card currentCard : cards) {
            // ... (currentCard, tam canlanabiliyor mu diye bak) ...
            // ... (Eğer evetse, H_missing'i 'bestCard'dan daha mı büyük?) ...
        }
        return bestCard;
    }

    /**
     * Healing 3. Öncelik: (min H_missing, min timeId) [cite: 183]
     */
    public Card findBestHealP3Card() {
        Card bestCard = null;
        for (Card currentCard : cards) {
            // ... (currentCard, H_missing > 0 mı?) ...
            // ... (Eğer evetse, 'bestCard'dan daha "iyi" mi?) ...
        }
        return bestCard;
    }
}

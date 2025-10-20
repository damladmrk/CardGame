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
            boolean survives = currentCard.getCurrentHealth() > strangerAttack;
            boolean kills = currentCard.getCurrentAttack() >= strangerHealth;

            if (survives && kills) {
                // Evet, uygun. Şimdi 'bestCard' ile kıyasla.
                if (bestCard == null) {
                    // Bulduğumuz ilk uygun kart, şimdilik en iyisi bu.
                    bestCard = currentCard;
                } else {// Kıyaslama: min Atk -> min Hp -> min timeId [cite: 120, 130]
                    if (currentCard.getCurrentAttack() < bestCard.getCurrentAttack()) {
                        bestCard = currentCard; // Daha düşük saldırı, bu daha iyi.
                    } else if (currentCard.getCurrentAttack() == bestCard.getCurrentAttack()) {
                        if (currentCard.getCurrentHealth() < bestCard.getCurrentHealth()) {
                            bestCard = currentCard; // Saldırılar eşit, daha düşük can, bu daha iyi.
                        } else if (currentCard.getCurrentHealth() == bestCard.getCurrentHealth()) {
                            if (currentCard.getTimeId() < bestCard.getTimeId()) {
                                bestCard = currentCard; // Her şey eşit, daha eski (düşük timeId), bu daha iyi.
                            }
                        }
                    }
                }
            }
        }
        return bestCard;
    }

    /**
     * Battle 2. Öncelik: (max Atk, min Hp, min timeId) [cite: 121-124]
     */
    public Card findBestPriority2Card(int strangerAttack, int strangerHealth) {
        Card bestCard = null;
        for (Card currentCard : cards) {
            // Kural kontrolü
            boolean survives = currentCard.getCurrentHealth() > strangerAttack;
            boolean notKills = currentCard.getCurrentAttack() <= strangerHealth;

            if (survives && notKills) {
                if (bestCard == null) {
                    bestCard = currentCard;
                } else {
                    // Kıyaslama: max Atk -> min Hp -> min timeId [cite: 124, 130]
                    if (currentCard.getCurrentAttack() > bestCard.getCurrentAttack()) {
                        bestCard = currentCard; // Daha yüksek saldırı, bu daha iyi.
                    } else if (currentCard.getCurrentAttack() == bestCard.getCurrentAttack()) {
                        if (currentCard.getCurrentHealth() < bestCard.getCurrentHealth()) {
                            bestCard = currentCard; // Saldırılar eşit, daha düşük can, bu daha iyi.
                        } else if (currentCard.getCurrentHealth() == bestCard.getCurrentHealth()) {
                            if (currentCard.getTimeId() < bestCard.getTimeId()) {
                                bestCard = currentCard; // Her şey eşit, daha eski, bu daha iyi.
                            }
                        }
                    }
                }
            }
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
            boolean notSurvives = currentCard.getCurrentHealth() <= strangerAttack;

            if (notSurvives) {
                if (bestCard == null) {
                    bestCard = currentCard;
                } else {
                    // Kıyaslama: max Atk -> min Hp -> min timeId [cite: 128, 130]
                    if (currentCard.getCurrentAttack() > bestCard.getCurrentAttack()) {
                        bestCard = currentCard; // Daha yüksek saldırı, bu daha iyi.
                    } else if (currentCard.getCurrentAttack() == bestCard.getCurrentAttack()) {
                        if (currentCard.getCurrentHealth() < bestCard.getCurrentHealth()) {
                            bestCard = currentCard; // Saldırılar eşit, daha düşük can, bu daha iyi.
                        } else if (currentCard.getCurrentHealth() == bestCard.getCurrentHealth()) {
                            if (currentCard.getTimeId() < bestCard.getTimeId()) {
                                bestCard = currentCard; // Her şey eşit, daha eski, bu daha iyi.
                            }
                        }
                    }
                }
            }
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
            boolean attackAbove = currentCard.getCurrentAttack() > attackLimit;
            boolean healthAbove = currentCard.getCurrentHealth() > healthLimit;

            if (attackAbove && healthAbove) {
                if (bestCard == null) {
                    bestCard = currentCard;
                } else {
                    // Kıyaslama: min Atk -> min Hp -> min timeId [cite: 266-267]
                    if (currentCard.getCurrentAttack() < bestCard.getCurrentAttack()) {
                        bestCard = currentCard; // Daha düşük saldırı, bu daha iyi.
                    } else if (currentCard.getCurrentAttack() == bestCard.getCurrentAttack()) {
                        if (currentCard.getCurrentHealth() < bestCard.getCurrentHealth()) {
                            bestCard = currentCard; // Saldırılar eşit, daha düşük can, bu daha iyi.
                        } else if (currentCard.getCurrentHealth() == bestCard.getCurrentHealth()) {
                            if (currentCard.getTimeId() < bestCard.getTimeId()) {
                                bestCard = currentCard; // Her şey eşit, daha eski, bu daha iyi.
                            }
                        }
                    }
                }
            }
        }
        return bestCard;
    }

    /**
     * Healing 1. Öncelik: (max H_missing) [cite: 178]
     */
    public Card findBestHealP1Card(int healPool) {
        Card bestCard = null;

        for (Card currentCard : cards) {
            // Kural kontrolü
            boolean canFullyRevive = currentCard.getMissingHealth() > 0 &&
                    currentCard.getMissingHealth() <= healPool;

            if (canFullyRevive) {
                if (bestCard == null) {
                    bestCard = currentCard;
                } else {
                    // Kıyaslama: max H_missing [cite: 178]
                    if (currentCard.getMissingHealth() > bestCard.getMissingHealth()) {
                        bestCard = currentCard; // Daha yüksek H_missing (daha "pahalı"), bu daha iyi.
                    }
                    // Not: Eşitlik bozma kuralı belirtilmemiş,
                    // ilk bulduğumuzu (veya timeId'yi) kullanabiliriz.
                    // Şimdilik kurala sadık kalıyoruz.
                }
            }
        }
        return bestCard;
    }

    /**
     * Healing 3. Öncelik: (min H_missing, min timeId)
     * [cite_start]Kural: Kısmen canlanabilir (H_missing > 0) [cite: 183]
     */
    public Card findBestHealP3Card() {
        Card bestCard = null;

        for (Card currentCard : cards) {
            // Kural kontrolü
            boolean needsHealing = currentCard.getMissingHealth() > 0;

            if (needsHealing) {
                if (bestCard == null) {
                    bestCard = currentCard;
                } else {
                    // Kıyaslama: min H_missing -> min timeId [cite: 183]
                    if (currentCard.getMissingHealth() < bestCard.getMissingHealth()) {
                        bestCard = currentCard; // Daha düşük H_missing (daha "ucuz"), bu daha iyi.
                    } else if (currentCard.getMissingHealth() == bestCard.getMissingHealth()) {
                        if (currentCard.getTimeId() < bestCard.getTimeId()) {
                            bestCard = currentCard;
                        }
                    }
                }
            }
        }
        return bestCard;
    }
}
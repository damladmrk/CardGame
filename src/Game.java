// Game.java

import java.lang.Math;

public class Game {

    private AttackTree attackTree;
    private int survivorScore;
    private int strangerScore;
    private int deckSize; // O(1) sayım için

    public Game() {
        this.attackTree = new AttackTree();
        this.survivorScore = 0;
        this.strangerScore = 0;
        this.deckSize = 0;
    }

    /**
     * Komut: draw_card (GÜNCELLENDİ)
     * Senin eski Main'indeki 'initialAttack' anahtarını kullanır.
     */
    public String drawCard(String name, int initialAttack, int initialHealth) {
        Card card = new Card(name, initialAttack, initialHealth);
        // Anahtar olarak 'initialAttack' kullanılıyor (senin kodunla aynı)
        attackTree.rootAttackNode = attackTree.insertAttackNode(attackTree.rootAttackNode, initialAttack, card);
        this.deckSize++;
        return "Added " + name + " to the deck";
    }

    /**
     * Komut: battle (GÜNCELLENDİ)
     * 'takeDamage' metodu yerine 'battle' içine senin hasar mantığını geri getirdim.
     * 'card.attackCurrentValue' gibi public değişkenleri kullanır.
     */
    public String battle(int strangerAttack, int strangerHealth, int heal) {
        // Adım 1: Savaşacak en iyi kartı bul
        AttackTree.SelectedCard bestCard = attackTree.findBestCard(strangerAttack, strangerHealth);

        // Adım 2: Durum 3 (Kart yoksa)
        if (bestCard == null || bestCard.card == null) {
            strangerScore += 2;
            int k_revived = 0;
            return "No card to play, " + k_revived + " cards revived";
        }

        Card card = bestCard.card;
        int priority = bestCard.priority;

        // Adım 3: Kartı savaştan önce ağaçtan çıkar (SENİN DEĞİŞKEN ADLARINLA)
        attackTree.rootAttackNode = attackTree.removeAttackNode(attackTree.rootAttackNode, card.attackCurrentValue, card);
        int oldSurvivorAttack = card.attackCurrentValue;
        int oldSurvivorHealth = card.healthCurrentValue; // Bu, Type-1'de H_base'e eşittir

        // Adım 4: Savaş simülasyonu (SENİN ESKİ MAİN'İNDEKİ MANTIK)
        int survivorRemainingHealth = oldSurvivorHealth - strangerAttack;
        int strangerRemainingHealth = strangerHealth - oldSurvivorAttack;
        boolean didSurvivorCardDie = (survivorRemainingHealth <= 0);

        // Adım 5: Skorlama (PDF'e göre düzeltilmiş mantık)
        if (strangerRemainingHealth <= 0) {
            survivorScore += 2; // Survivor öldürdü
        } else if (strangerRemainingHealth < strangerHealth) {
            survivorScore += 1; // Survivor hasar verdi
        }

        if (didSurvivorCardDie) {
            strangerScore += 2; // Stranger öldürdü
        } else if (survivorRemainingHealth < card.healthBaseValue) { // H_base ile kontrol
            strangerScore += 1; // Stranger hasar verdi
        }

        // Adım 6: Kartı Geri Ekleme veya Atma
        String battleOutcome;
        if (didSurvivorCardDie) {
            // Durum 1: Kart öldü
            this.deckSize--;
            battleOutcome = "the played card is discarded";
        } else {
            // Durum 2: Kart hayatta kaldı (SENİN ESKİ MAİN'İNDEKİ GÜNCELLEME)
            card.healthCurrentValue = survivorRemainingHealth;
            card.attackCurrentValue = (int) Math.max(1L, ((long) card.attackBaseValue * (long) card.healthCurrentValue) / (long) card.healthBaseValue);

            // Yeni değerleriyle ağaca geri ekle (SENİN DEĞİŞKEN ADLARINLA)
            attackTree.rootAttackNode = attackTree.insertAttackNode(attackTree.rootAttackNode, card.attackCurrentValue, card);
            battleOutcome = "the played card returned to deck";
        }

        // Adım 7: Çıktıyı formatla (SENİN DEĞİŞKEN ADLARINLA)
        int k_revived = 0; // Type-1
        return "Found with priority " + priority + ", Survivor plays " + card.cardName +
                ", " + battleOutcome + ", " + k_revived + " cards revived";
    }

    /**
     * Komut: steal_card (GÜNCELLENDİ)
     * 'stolen.cardName' gibi public değişkenleri kullanır.
     */
    public String stealCard(int attackLimit, int healthLimit) {
        // ... (Arama mantığı aynı, P1'e benzer) ...
        AttackNode node = attackTree.lowerBoundAttack(attackLimit + 1);
        if (node == null) {
            return "No card to steal";
        }
        HealthNode h = null;
        while (node != null) {
            h = node.healthTree.findSufficientAndMinHealthNode(
                    node.healthTree.rootHealthNode, healthLimit + 1);
            if (h != null && !h.cardList.isEmpty()) break;
            node = attackTree.successorAttack(node.attackKey);
        }
        if (node == null || h == null || h.cardList.isEmpty()) {
            return "No card to steal";
        }

        // Kartı al (henüz silme)
        Card stolen = h.cardList.peekFirst();

        // Kartı ağaçtan kalıcı olarak sil (SENİN DEĞİŞKEN ADLARINLA)
        attackTree.rootAttackNode = attackTree.removeAttackNode(
                attackTree.rootAttackNode, stolen.attackCurrentValue, stolen);

        this.deckSize--;

        // Çıktı (SENİN DEĞİŞKEN ADINLA)
        return "The Stranger stole the card: " + stolen.cardName;
    }

    // --- DEĞİŞMEYEN METOTLAR ---

    public String getDeckCount() {
        // Bu O(1) sayaç çok önemli, AttackTree'deki O(N) sayımı kullanma.
        return "Number of cards in the deck: " + this.deckSize;
    }

    public String getDiscardPileCount() {
        return "Number of cards in the discard pile: 0";
    }

    public String findWinning() {
        if (survivorScore >= strangerScore) {
            return "The Survivor, Score: " + survivorScore;
        } else {
            return "The Stranger, Score: " + strangerScore;
        }
    }
}
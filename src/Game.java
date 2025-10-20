import java.util.ArrayList;

public class Game {
    private Deck theDeck;
    private Deck discardPile;
    private int survivorScore;
    private int strangerScore;
    private int timeCounter;

    public Game() {
        this.theDeck = new Deck();
        this.discardPile = new Deck();
        this.survivorScore = 0;
        this.strangerScore = 0;
        this.timeCounter = 0;
    }

    public String deckCount() {
        return "Number of cards in the deck: " + theDeck.getCount();
    }

    public String discardPileCount() {
        return "Number of cards in the discard pile: " + discardPile.getCount();
    }

    public String drawCard(String name, int attack, int health) {
        // 1. Yeni timeId al ve sayacı artır
        int newTimeId = this.timeCounter++;

        // 2. Yeni Card nesnesi oluştur
        Card newCard = new Card(name, attack, health, newTimeId);

        // 3. Kartı 'theDeck'e ekle
        theDeck.addCard(newCard);

        return "Added " + name + " to the deck";
    }

    public String battle(int strangerAttack, int strangerHealth, int healPool) {

        String battleOutcome; // "No cards to play", "Found with priority..." vb.
        int priority = 0;

        // --- 1. SAVAŞ AŞAMASI: KART SEÇİMİ ---
        // Deck'ten en iyi kartı sırayla iste
        Card cardToPlay = theDeck.findBestPriority1Card(strangerAttack, strangerHealth);
        if (cardToPlay != null) {
            priority = 1;
        } else {
            cardToPlay = theDeck.findBestPriority2Card(strangerAttack, strangerHealth);
            if (cardToPlay != null) {
                priority = 2;
            } else {
                cardToPlay = theDeck.findBestPriority3Card(strangerAttack);
                if (cardToPlay != null) {
                    priority = 3;
                }
            }
        }

        // --- 2. SAVAŞ ÇÖZÜMLEMESİ ---
        if (cardToPlay == null) {
            // Kart bulunamadı [cite: 103, 137]
            this.strangerScore += 2;
            battleOutcome = "No cards to play";

        } else {
            // Kart bulundu, savaşı gerçekleştir
            int survivorAttack = cardToPlay.getCurrentAttack();
            int strangerOriginalHealth = strangerHealth;
            // ... (Puanlamayı yap: survivorScore ve strangerScore güncelle) [cite: 138-141] ...
            int survivorFinalHealth = cardToPlay.getCurrentHealth() - strangerAttack;
            int strangerFinalHealth = strangerHealth - survivorAttack;
            // ... (Kartın canını güncelle) ...
            cardToPlay.setCurrentHealth(survivorFinalHealth);
            boolean cardDied = cardToPlay.getCurrentHealth() <= 0;
            boolean strangerDied = (strangerFinalHealth <= 0);

            if (cardDied) {
                this.strangerScore += 2;
            } else if (cardToPlay.getCurrentHealth() < cardToPlay.getBaseHealth()) {
                // Kart hayatta kaldı ama hasar aldı
                this.strangerScore += 1;
            }

            if (strangerDied) {
                this.survivorScore += 2;
            } else if (strangerFinalHealth < strangerOriginalHealth) {
                // Rakip hayatta kaldı ama hasar aldı
                this.survivorScore += 1;
            }
            // --- Kart Durum Güncellemesi ---
            if (cardDied) {
                // Kart öldü: onDeath çağır ve ıskartaya taşı
                cardToPlay.onDeath(); // H_missing ayarlar, H_cur=0 yapar
                theDeck.removeCard(cardToPlay);
                discardPile.addCard(cardToPlay);

                // Çıktı metnini ayarla [cite: 206]
                battleOutcome = "Found with priority " + priority + ", Survivor plays "
                        + cardToPlay.getName() + ", the played card is discarded";
            } else {
                // Kart hayatta kaldı: A_cur'u yeniden hesapla ve timeId güncelle
                cardToPlay.recomputeCurrentAttack();
                cardToPlay.setTimeId(this.timeCounter++); // Kart "yeni" sayılır [cite: 101, 131]

                // Çıktı metnini ayarla [cite: 209]
                battleOutcome = "Found with priority " + priority + ", Survivor plays "
                        + cardToPlay.getName() + ", the played card returned to deck";
            }
        }

        // --- 3. İYİLEŞTİRME AŞAMASI ---
        int revivedCount = performHealing(healPool);

        // --- 4. FİNAL ÇIKTISINI OLUŞTUR ---
        // Çıktı formatı, savaş sonucunu ve iyileşme sayısını birleştirir [cite: 207, 210, 213]
        return battleOutcome + ", " + revivedCount + " cards revived";
    }

    /**
     * İyileştirme mantığını (Tip-2) uygular. Battle tarafından çağrılır.
     * @return Tam canlandırılan kart sayısı (k)
    * [cite: 177-186]
     */
    private int performHealing(int healPool) {
        if (healPool == 0 || discardPile.isEmpty()) {
            return 0; // Tip-1 veya canlanacak kart yok
        }

        int fullyRevivedCount = 0;

        // --- ADIM 1 & 2: Tam Canlandırma Döngüsü ---
        while (true) {
            Card cardToRevive = discardPile.findBestHealP1Card(healPool);

            if (cardToRevive == null) {
                break; // Tam canlanacak kart kalmadı
            }

            // ... (healPool'u azalt) ...
            int healCost = cardToRevive.getMissingHealth();
            healPool -= healCost;
            // ... (kartı discardPile'dan çıkar, theDeck'e ekle) ...
            // ... (cardToRevive.onFullRevival() çağır) ...
            cardToRevive.fullRevival();
            // ... (kartın timeId'sini güncelle: cardToRevive.setTimeId(this.timeCounter++))[cite: 101]...
            discardPile.removeCard(cardToRevive);
            theDeck.addCard(cardToRevive);
            cardToRevive.setTimeId(this.timeCounter++);
            fullyRevivedCount++;
        }

        // --- ADIM 3: Kısmi Canlandırma ---
        if (healPool > 0 && !discardPile.isEmpty()) {
            Card cardToPartialRevive = discardPile.findBestHealP3Card();

            if (cardToPartialRevive != null) {
                // ... (cardToPartialRevive.onPartialRevival(healPool) çağır) ...
                cardToPartialRevive.partialRevival(healPool);
                cardToPartialRevive.setTimeId(this.timeCounter++); // emin miyiz!!!!!!!!!!
                // ... (kartın timeId'sini güncelle: cardToPartialRevive.setTimeId(this.timeCounter++))[cite: 193]...
                healPool = 0;
            }
        }

        return fullyRevivedCount;
    }

    /**
     * steal_card <att_lim> <hp_lim>
     * [cite: 62, 271]
     */
    public String stealCard(int attackLimit, int healthLimit) {
        Card stolenCard = theDeck.findBestStealCard(attackLimit, healthLimit);

        if (stolenCard == null) {
            return "No card to steal";
        } else {
            theDeck.removeCard(stolenCard);
            return "The Stranger stole the card: " + stolenCard.getName();
        }
    }

    /**
     * find_winning
     * [cite: 66, 250]
     */
    public String findWinning() {
        // Tip-2 cezası (discard pile'daki kart sayısı)
        int finalSurvivorScore = this.survivorScore - this.discardPile.getCount();

        // Eşitlikte Survivor kazanır [cite: 248]
        if (finalSurvivorScore >= this.strangerScore) {
            return "The Survivor, Score: " + finalSurvivorScore;
        } else {
            return "The Stranger, Score: " + this.strangerScore;
        }
    }
}

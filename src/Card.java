public class Card {
    private String name;
    private int timeId;

    private int A_init, H_init;  // Hiç değişmeyen başlangıç değerleri
    private int A_base, H_base;  // Kalıcı cezalarla (revival) değişebilen "potansiyel"
    private int A_cur, H_cur;

    private int revival_progress; // Ne kadar iyileşme puanı aldığı
    private int H_missing;

    public Card(String name, int attack, int health, int timeId) {
        this.name = name;
        this.timeId = timeId;

        this.A_init = attack;
        this.A_base = attack;
        this.A_cur = attack;

        this.H_init = health;
        this.H_base = health;
        this.H_cur = health;

        this.revival_progress = 0;
        this.H_missing = 0;
    }

    public String getName() { return name; }
    public int getTimeId() { return timeId; }
    public int getCurrentHealth() { return H_cur; }
    public int getCurrentAttack() { return A_cur; }
    public int getBaseHealth() { return H_base; }
    public int getBaseAttack() { return A_base; }
    public int getMissingHealth() { return H_missing; }

    public void setCurrentHealth(int newHealth) {
        if (newHealth <= 0) {
            this.H_cur = 0; // 0'ın altına inemez
        } else if (newHealth > this.H_base) {
            this.H_cur = this.H_base; // H_base'i geçemez
        } else {
            this.H_cur = newHealth;
        }
    }

    public void setCurrentAttack(int newAttack) {
        this.A_cur = newAttack;
    }

    public void setBaseAttack(int newBaseAttack) {
        this.A_base = newBaseAttack;
    }

    public void setTimeId(int newTimeId) {
        this.timeId = newTimeId;
    }

    public void recomputeCurrentAttack() {
        // ... A_cur = max(1, floor(A_base * H_cur / H_base)) formülü ...
        long attackHealthProduct = (long) this.A_base * this.H_cur;
        double divisionResult = (double) attackHealthProduct / this.H_base;
        int flooredValue = (int) Math.floor(divisionResult);
        int newCurAttack = Math.max(1, flooredValue);
        this.setCurrentAttack(newCurAttack);
    }

    public void partialRevival(int healAmount) {
        double newBaseAttackDouble = this.A_base * 0.95;
        this.setBaseAttack((int) Math.floor(newBaseAttackDouble)); // [cite: 307]

        // 2. İyileşme ilerlemesi güncellenir
        this.revival_progress += healAmount;

        // 3. Eksik can (H_missing) yeniden hesaplanır [cite: 172, 193]
        this.H_missing = this.H_base - this.revival_progress;

        // 4. Sınır kontrolü (Verilen puan kartı yanlışlıkla tam canlandırırsa)
        if (this.H_missing <= 0) {
            this.H_missing = 0;
            this.revival_progress = this.H_base;
        }

        // 5. Kart ölü kalır (H_cur = 0) ve ıskarta yığınındadır
        // Geçici etki (A_cur) sıfırlanmış kalır, yeni A_base değerini alır.git
        this.setCurrentAttack(this.A_base);

        // 6. Kart "yeni" sayılır
        // (Game sınıfı bu metodu çağırdıktan sonra kartın timeId'sini güncellemeli )
    }

    /**
     * Tam canlanır (%10 kalıcı ceza) [cite: 189, 308]
     */
    public void fullRevival() {
        // ... A_base'i %10 azalt, H_cur = H_base yap, H_missing = 0 yap ...
        double newBaseAttackDouble = this.A_base * 0.90;
        this.setBaseAttack((int) Math.floor(newBaseAttackDouble));

        this.setCurrentHealth(this.H_base); // Canı dolar
        this.setCurrentAttack(this.A_base);

        this.revival_progress = 0;
        this.H_missing = 0;
        // 4. Kart "yeni" sayılır
        // (Game sınıfı bu metodu çağırdıktan sonra kartın timeId'sini güncellemeli ) !!!!!!!!!!!!!!!!!!!!!!
    }

    /**
     * Kart öldüğünde (desteden ıskartaya geçerken) çağrılır.
     * Canlandırma için H_missing değerini ayarlar.
     */
    public void onDeath() {
        this.H_cur = 0; // Canı sıfırla
        this.A_cur = this.A_base; // Geçici savaş hasarını sıfırla

        // Canlandırma için gereken puanı ayarla
        this.revival_progress = 0;
        this.H_missing = this.H_base; // Artık H_base kadar puana ihtiyacı var [cite: 172]
    }
}

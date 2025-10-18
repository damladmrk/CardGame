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
        this.H_cur = newHealth;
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
}

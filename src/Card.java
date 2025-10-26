public class Card {
    public String cardName;
    public int attackBaseValue;
    public int healthBaseValue;
    public int attackCurrentValue;
    public int healthCurrentValue;
    public int insertionNum;
    public static int sequenceNumber;

    public Card(String cardName, int attackInitialValue, int healthInitialValue) {
        this.cardName = cardName;
        this.attackBaseValue = attackInitialValue;
        this.healthBaseValue = healthInitialValue;
        this.attackCurrentValue = attackInitialValue;
        this.healthCurrentValue = healthInitialValue;
        this.insertionNum = sequenceNumber;
        sequenceNumber++;
    }
}
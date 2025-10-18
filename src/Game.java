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
}

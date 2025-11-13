package ca.ucalgary.cpsc219.a3.memorygame3;

public class Card {
    private final String symbol; //This holds the final value of the "Card" and it's called letters because we are using letters
    private boolean revealed; // This boolean keeps track if the card is revealed or not

    public Card(String letter) { //Constructor for card and checks if the value from the config file is valid or not
        if(letter == null || letter.isEmpty()){
            throw new IllegalArgumentException();
        }
        this.symbol = letter;
        this.revealed = false;
    }

    public String getSymbol() { //Getter for the letter, returns the letter that is linked to the card, don't need setter because we don't need to change it
        return symbol;
    }
    public boolean isRevealed() { //Getter for revealed status
        return revealed;
    }
    public void reveal(){ //Method to reveal a card when it is matched
        this.revealed = true;
    }
    public void hide(){ //Method for keeping a card hidden
        this.revealed = false;
    }
    @Override
    public String toString() { //Override the toString method so we can easier print out the letter or * on the board
        if (revealed)
            return symbol;
        else
            return "*";
    }

}


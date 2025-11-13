package ca.ucalgary.cpsc219.a3.memorygame3;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Board {
    private final ArrayList<Card> cards; //All card objects in one list
    private final int rows; //# of rows
    private final int columns;// # of columns

    private Board(ArrayList<Card> cards, int rows, int columns) { //Constructor for board
        this.cards = cards;
        this.rows = rows;
        this.columns = columns;
    }


    public int getRows() { //Getter for rows
        return rows;
    }

    public int getColumns() {//Getter for columns
        return columns;
    }

    public int getSize() {
        return cards.size(); //Getter for the size of cards
    }

    private int index(int x, int y) { //This converts a coordinate with a specific index by doing math
        if (x < 0 || y < 0 || x >= rows || y >= columns) { //Stops the program and gives custom error message if the inputted coordinates out of bounds
            throw new IndexOutOfBoundsException("Out of bounds: (" + x + ", " + y + ")");
        }
        return x * columns + y; // This is the math, I got this from https://www.geeksforgeeks.org/python/flatten-a-matrix-in-python-using-numpy/
    }

    public Card getCardAt(int x, int y) { //Return the card located at given row and column
        return cards.get(index(x, y));
    }
    public static Board fromConfigResource(String configFile)  {//Gets the config file
        ArrayList<String> symbols = new ArrayList<>();

        try (InputStream is = Board.class.getResourceAsStream(configFile)) {
            if (is == null) {
                throw new RuntimeException("Config file not found: " + configFile); //Error message if config file is not found
            }

            Scanner scanner = new Scanner(is);
            while (scanner.hasNext()) {
                symbols.add(scanner.next());
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Error reading config file: " + configFile, e);
        }
        return validateAndCreateBoard(symbols);
    }
    private static Board validateAndCreateBoard(ArrayList<String> symbols) { //Makes sure the config file is valid
        int n = symbols.size();
        if (n < 16) { //Make sure there enough symbols
            throw new IllegalArgumentException("Config must contain at least 8 distinct symbols. Found: " + n);
        }
        if (n % 2 != 0) { //Make sure your count is even
            throw new IllegalArgumentException("Total amount of symbols must be even. Found: " + n);
        }
        int k = (int)Math.round(Math.sqrt(n)); // Make sure you can make it a perfect square
        if ( k * k != n) {
            throw new IllegalArgumentException("Total amount of symbols must be a perfect square. Found: " + n); //Got this idea from Chat-GPT
        }
        Map<String, Integer> counts = new HashMap<>();
        for (String s: symbols) counts.put(s, counts.getOrDefault(s, 0) + 1);
        for (Map.Entry<String, Integer> map : counts.entrySet()) {
            if (map.getValue() != 2) {
                throw new IllegalArgumentException("Each symbol must appear exactly twice. Symbol '" + map.getKey() + "' appears " + map.getValue() + " time(s).");
            }
        }


        ArrayList<Card> cards = new ArrayList<>(n); //Makes cards and shuffles them
        for (String s :  symbols) cards.add(new Card(s));
        Collections.shuffle(cards); //Got this from https://www.geeksforgeeks.org/java/how-to-shuffle-the-elements-of-array-in-java/

        return new Board(cards, k, k); //Creates a board, rows and columns are equal to k

    }



    public void revealPair(int r1, int c1, int r2, int c2) { //Reveals both card coordinates
        getCardAt(r1, c1).reveal();
        getCardAt(r2, c2).reveal();
    }

    public void hidePair(int r1, int c1, int r2, int c2) { //Hides the card coordinate after no match
        getCardAt(r1, c1).hide();
        getCardAt(r2, c2).hide();
    }
    public boolean allRevealed() { //Return true when all cards have been revealed
        for (Card card : cards) if (!card.isRevealed())
            return false;
        return true;
    }

    public ArrayList<int[]> unrevealedCoords() { //Makes all unrevealed positions as a list of coordinate pairs
        ArrayList<int[]> unrevealedCoords = new ArrayList<>();
        for (int x = 0; x < rows; x++) {
            for (int y = 0; y < columns; y++) {
                if (!getCardAt(x, y).isRevealed()) unrevealedCoords.add(new int[]{x, y});
            }
        }
        return unrevealedCoords;
    }
}




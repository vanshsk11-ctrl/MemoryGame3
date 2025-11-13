package ca.ucalgary.cpsc219.a3.memorygame3;

import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;


public class Player { //Player class represents a player, and it can have different characteristics like name and if they are cpu
    private final String name; //Players name
    private final boolean computer; //True is computer and false is human, final value because you cannot change midgame
    private int score; //Players current score
    private final Random rand = new Random(); //Random object so computer can pick rnadom cards

    public Player(String name, boolean computer) { //Constructor for player
        this.name = name;
        this.computer = computer;
        this.score = 0;
    }

    public String getName() { //Getter for players name
        return name;
    }
    public boolean isComputer() {
        return computer;
    }
    public int getScore() { //Getter for players current score
        return score;
    }
    public void incrementScore() { //Method for incrementing score
        score++;
    }
   public int [][] getComputerMove(Board board){ //Gets computer move
        ArrayList<int[]> choices = board.unrevealedCoords();

        if (choices.size() < 2){
            throw new IllegalStateException("Not enough revealed cards left"); //Checks if there is enough cards
        }

        int[] first = choices.get(rand.nextInt(choices.size()));//Picks a random first card

        int[] second;
        do {
            second = choices.get(rand.nextInt(choices.size()));//Picks a random second card
        }
        while (second[0] == first[0] &&  second[1] == first[1]); //Makes sure it's not the same card, keeps picking until they are differnt

        return new int[][]{first, second};
   }

   public void reset(){ //Rests score
        this.score = 0;
   }

}



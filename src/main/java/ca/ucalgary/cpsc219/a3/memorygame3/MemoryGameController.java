package ca.ucalgary.cpsc219.a3.memorygame3;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

public class MemoryGameController {
    @FXML
    private GridPane cardGrid; //Where the cards are arranged in buttons and columns

    @FXML
    private Label statusLabel; //Message bar for what is currently happening

    @FXML
    private Label playerScoreLabel; //Shows players score

    @FXML
    private Label computerScoreLabel;//Shows computers score



    private Board board; //Board Object
    private Player human;//Human player object
    private Player computer;//Computer player object

    private boolean isPlayerTurn = true; //True when player is playing
    private CardButton firstCard = null;//First card player selects, is null until card is clicked
    private CardButton secondCard = null;//Second card player selects, is null until card is clicked
    private boolean canClick = true; //Make sure player can't click when it's not their turn
    private CardButton[][] cardButtons;//2d coordinates aligned with the Board's coordinates

    @FXML
    private void initialize(){ //Called automatically, starts a new game
        startNewGame();
    }

    private void startNewGame(){ //Loads the UI, and resets for a new hame
        try {
            board = Board.fromConfigResource("config.txt");//Load the board from config.txt

            if (human == null) { //Create or reset human player and their scores
                human = new Player("Player", false);
                computer = new Player("Computer", true);
            }
            else {
                human.reset();
                computer.reset();
            }
            isPlayerTurn = true;
            firstCard = null;
            secondCard = null;
            canClick = true;

            setUpGrid(); //Build the grid and the scoreboard
            updateScore();
            statusLabel.setText("Player's turn - Pick 2 cards!");
        } catch (Exception e) {
            statusLabel.setText("Error loading game: " + e.getMessage()); //If config cannot load
        }
    }

    private void setUpGrid(){ //Builds/rebuilds GridPane by creating a button for each card
        cardGrid.getChildren().clear(); //Remove any old children so we can rebuild the current board
        int rows = board.getRows();
        int columns = board.getColumns();
        cardButtons = new CardButton[rows][columns];

        for (int x = 0; x < rows; x++){ //Make a grid row by row
            for (int y = 0; y < columns; y++){
                Card card = board.getCardAt(x, y); //Gets the card at that positon
                CardButton cardButton = new CardButton(card, x, y);//Creates a card button for that coordinate
                cardButtons[x][y] = cardButton;
                cardGrid.add(cardButton, y,x);
            }
        }
    }
    private void cardClick(CardButton clickedCard) {//Handles the clicks from the human player
        if (!canClick || !isPlayerTurn || clickedCard.card.isRevealed()) {
            return;
        }

        if (firstCard == null) { //First pick
            firstCard = clickedCard;
            firstCard.reveal();
            statusLabel.setText("Player's turn - Pick 2nd card!");
        } else if (secondCard == null && clickedCard != firstCard) { //Second pick
            secondCard = clickedCard;
            secondCard.reveal();
            canClick = false;

            checkMatch();
        }
    }

    private void checkMatch(){ //Check if the cards match
        boolean match = firstCard.card.getSymbol().equals(secondCard.card.getSymbol());

        if (match) {
            human.incrementScore(); //Add to players score if there was a match
            updateScore();
            statusLabel.setText("Match Found!! Player Scored. Pick 2 more cards");

            if (board.allRevealed()) {
                endGame(); //If this was the last match it ends the game
            } else {
                resetPickedCards(); //If not last pair, lets player continue
                canClick = true;
            }
        }
        else {
            statusLabel.setText("No Match. Cards flipping back in a sec."); //If not match

            PauseTransition pause = new PauseTransition(Duration.seconds(1)); //Delays the flip for a second so player can see what they picked
            pause.setOnFinished(e -> {
                firstCard.hide();
                secondCard.hide();
                board.hidePair(firstCard.row, firstCard.column ,secondCard.row, secondCard.column);
                resetPickedCards();

                isPlayerTurn = false;
                statusLabel.setText("Computer's turn."); //Makes it computers turn
                computerTurn();
            });
            pause.play();
        }
    }

    private void computerTurn(){  // Computers turn, recursive function
        if (board.unrevealedCoords().size() < 2) { //If there is no pair than games ends
            endGame();
            return;
        }

        int[][] move = computer.getComputerMove(board); //Gets computer's move
        int [] first = move[0];
        int [] second = move[1];

        CardButton firstButton = cardButtons[first[0]][first[1]]; //Links the buttons ot the coordinates
        CardButton secondButton = cardButtons[second[0]][second[1]];

        PauseTransition pause1 = new PauseTransition(Duration.seconds(0.5)); //Little pause after first card revealed
        pause1.setOnFinished(e1 -> {
            firstButton.reveal();
            board.getCardAt(first[0],first[1]).reveal();

            PauseTransition pause2 = new PauseTransition(Duration.seconds(0.5));//Little pause after second card revealed
            pause2.setOnFinished(e2 -> {
                secondButton.reveal();
                board.getCardAt(second[0],second[1]).reveal();

                boolean match = firstButton.card.getSymbol().equals(secondButton.card.getSymbol()); //Check if they match

                PauseTransition pause3 = new PauseTransition(Duration.seconds(1)); //Makes it so if no match it resets after a second
                pause3.setOnFinished(e3 -> {
                    if (match) { //If there was a match
                        computer.incrementScore();
                        updateScore();
                        statusLabel.setText("Computer matched!! Computer goes again.");

                        if (board.allRevealed()) { //If it was the last match
                            endGame();
                        }
                        else {
                            computerTurn(); //Calls on the function again if there are remaining pairs
                        }
                    }
                    else {
                        firstButton.hide();
                        secondButton.hide();
                        board.hidePair(first[0], first[1], second[0], second[1]); //If it wasn't a match hides both cards

                        isPlayerTurn = true;
                        canClick = true;
                        statusLabel.setText("Player's turn.");
                    }
                });
                pause3.play();
            });
            pause2.play();
        });
        pause1.play();
    }

    private void resetPickedCards(){ //Erases memory for the picked cards
        firstCard = null;
        secondCard = null;
    }

    private void updateScore(){ //Updates the score
        playerScoreLabel.setText("Player's Score: " + human.getScore());
        computerScoreLabel.setText("Computer's Score: " + computer.getScore());
    }

    private void endGame(){ //When game ends checks who won and then print out the appropriate message
        canClick = false;
        int playerScore = human.getScore();
        int computerScore = computer.getScore();

        if (playerScore > computerScore){ //If player won
            statusLabel.setText("Game Over! Player wins " + playerScore + " to " + computerScore + "!");
        }
        else if (playerScore < computerScore){//If computer won
            statusLabel.setText("Game Over! Computer wins " + computerScore + " to " + playerScore + "!");
        }
        else{ //If tie
            statusLabel.setText("Game Over! It's a tie " + playerScore + " to " + computerScore + "!");
        }
    }

    @FXML
    private void handleNewGame(){ //New game button
        startNewGame();
    }
    @FXML
    private void handleQuit(){ //Quit GUI
        System.exit(0);
    }
    private class CardButton extends StackPane { //Creates the card button object, got this from https://www.geeksforgeeks.org/java/javafx-stackpane-class/
        private final Card card;
        private final int row;
        private final int column;
        private final Rectangle background;
        private final Label label;

        public CardButton(Card card, int row, int column) { //Makes each button and wires it the click handler
            this.card = card;
            this.row = row;
            this.column = column;

            background = new Rectangle(120, 120); //Visual for a laying down card
            background.setStrokeWidth(2);
            background.setArcHeight(10);
            background.setArcWidth(10);
            background.setFill(Color.LIGHTGRAY);

            label = new Label("?");
            label.setFont(Font.font("Arial", FontWeight.BOLD, 36));
            label.setTextFill(Color.DARKGRAY);

            getChildren().addAll(background, label); //Assemble each card and center them
            setAlignment(Pos.CENTER);

            setOnMouseClicked(e -> cardClick(this)); //Click wired to the logic portion
        }

        public void reveal(){ //Reveals the card
            card.reveal();
            label.setText(card.getSymbol());
            label.setTextFill(Color.WHITE);
        }
        public void hide(){ //Hides the card
            card.hide();
            label.setText("?");
            label.setTextFill(Color.DARKGRAY);

        }
    }
}

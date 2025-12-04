//Board
//-> size: int
//-> cells: 2D Array of Cell
//-> displayBoard()
//-> isFull(): boolean
//-> checkWin(): CellValue
//-> makeMove(row,col): bool

//Cell
//-> CellValue

//Player
//-> PlayerType
//-> symbol: CellValue
//-> name: String

//GameController
//-> game: Game
//-> start()
//-> processMove(row, col): boolean

//GameFactory
//-> createPlayer(type, symbol, name): Player
//-> createBoard(size): Board
//-> createGame(board, players): Game

//Game
//-> board: Board
//-> players: List of Player
//-> currentPlayer: Player


//MoveStrategy
//-> makeMove()

//enum CellValue { EMPTY, X, O }
//enum PlayerType { HUMAN, COMPUTER }

import java.util.*;

enum CellValue { EMPTY, X, O }

enum PlayerType { HUMAN, COMPUTER }

//############HUMAN MOVE STRATEGY################
interface MoveStrategy {
    Move makeMove(Game game);
}

class Move{
    int row;
    int col;

    public Move(int row, int col) {
        this.row = row;
        this.col = col;
    }
}

class HumanMove implements MoveStrategy {
    @Override
    public Move makeMove(Game game) {
        Scanner sc=new Scanner(System.in);
        System.out.print("Enter your move (row and column): ");
        int row = sc.nextInt();
        int col = sc.nextInt();

        return new Move(row, col);
    }
}

//############CELL################
class Cell{
    private CellValue value;
    public Cell() {
        this.value = CellValue.EMPTY;
    }

    public CellValue getValue() {
        return value;
    }

    public void setValue(CellValue value) {
        this.value = value;
    }
}

//############PLAYER################
class Player{
    private PlayerType type;
    private CellValue symbol;
    private String name;

    private MoveStrategy moveStrategy;

    public Player(PlayerType type, CellValue symbol, String name, MoveStrategy moveStrategy) {
        this.type = type;
        this.symbol = symbol;
        this.name = name;
        this.moveStrategy = moveStrategy;
    }

    public PlayerType getType() {
        return type;
    }

    public CellValue getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }
    public MoveStrategy getMoveStrategy() {
        return moveStrategy;
    }
}

//############BOARD################
class Board{
    int size;
    Cell [][] cells;
    public Board(int size) {
        this.size = size;
        cells = new Cell[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                cells[i][j] = new Cell();
            }
        }
    }

    public void displayBoard(){
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                System.out.print(cells[i][j].getValue() + " ");
            }
            System.out.println();
        }
    }

    public boolean isFull(){
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if(cells[i][j].getValue() == CellValue.EMPTY){
                    return false;
                }
            }
        }
        return true;
    }

    public CellValue checkWin(){
        for(int i=0 ; i<size ; i++){
            if(cells[i][0].getValue() != CellValue.EMPTY){
                boolean win = true;
                for(int j=1 ; j<size ; j++){
                    if(cells[i][j].getValue() != cells[i][0].getValue()){
                        win = false;
                        break;
                    }
                }
                if(win) return cells[i][0].getValue();
            }
        }

        for(int j=0 ; j<size ; j++){
            if(cells[0][j].getValue() != CellValue.EMPTY){
                boolean win = true;
                for(int i=1 ; i<size ; i++){
                    if(cells[i][j].getValue() != cells[0][j].getValue()){
                        win = false;
                        break;
                    }
                }
                if(win) return cells[0][j].getValue();
            }
        }

        if(cells[0][0].getValue() != CellValue.EMPTY){
            boolean win = true;
            for(int i=1 ; i<size ; i++){
                if(cells[i][i].getValue() != cells[0][0].getValue()){
                    win = false;
                    break;
                }
            }
            if(win) return cells[0][0].getValue();
        }

        if(cells[0][size-1].getValue() != CellValue.EMPTY){
            boolean win = true;
            for(int i=1 ; i<size ; i++){
                if(cells[i][size-1-i].getValue() != cells[0][size-1].getValue()){
                    win = false;
                    break;
                }
            }
            if(win) return cells[0][size-1].getValue();
        }

        return CellValue.EMPTY;
    }

    public boolean makeMove(int row,int col, CellValue symbol){
        if(row<0 || row>=size || col<0 || col>=size){
            return false;
        }
        if(cells[row][col].getValue() == CellValue.EMPTY){
            cells[row][col].setValue(symbol);
            return true;
        }
        return false;
    }

}

//############GAME
class Game{
    private Board board;
    Deque<Player> players;
    private Player currentPlayer;

    public Game(Board board, Player[] playersArr) {
        players = new LinkedList<>();
        this.board = board;
        for(Player p:playersArr) players.addLast(p);
        this.currentPlayer = playersArr[0];
    }

    public Board getBoard() {
        return board;
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public void switchPlayer(){
        players.addLast(players.removeFirst());
        currentPlayer = players.peekFirst();
    }

}

//############GAME CONTROLLER
class GameController{
    private Game game;
    public GameController(Game game) {
        this.game = game;
    }

    void startGame() {
        System.out.println("Game Started!");
        while (game.getBoard().checkWin() == CellValue.EMPTY && !game.getBoard().isFull()) {
            game.getBoard().displayBoard();
            System.out.println("Current Player: " + game.getCurrentPlayer().getName());

            Move move = game.getCurrentPlayer().getMoveStrategy().makeMove(game);
            boolean validMove = game.getBoard().makeMove(move.row, move.col, game.getCurrentPlayer().getSymbol());
            if (!validMove) {
                System.out.println("Invalid move! Try again.");
                continue;
            }
            game.switchPlayer();

        }
        if (game.getBoard().checkWin() != CellValue.EMPTY) {
            System.out.println("Player " + game.getBoard().checkWin().name() + " wins!");
        } else {
            System.out.println("It's a draw!");
        }
    }

}


//############GAME FACTORY
class GameFactory{
    public Player createHumanPlayer(CellValue symbol, String name){
        return new Player(PlayerType.HUMAN, symbol, name, new HumanMove());
    }
    public Board createBoard(int size){
        return new Board(size);
    }

    public Game createGame(Board board, Player[] players){
        return new Game(board, players);
    }
}



//############MAIN CLASS#################

public class TicTacToe {
    public static void main(String[] args) {
        GameFactory gameFactory=new GameFactory();
        Board board = gameFactory.createBoard(3);
        Player player1 = gameFactory.createHumanPlayer(CellValue.X, "Alice");
        Player player2 = gameFactory.createHumanPlayer(CellValue.O, "Bob");

        Game game = new GameFactory().createGame(board, new Player[]{player1, player2});
        GameController controller = new GameController(game);
        controller.startGame();
    }
}

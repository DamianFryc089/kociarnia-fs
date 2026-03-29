package damianfryc.chaoschess.core;

import damianfryc.chaoschess.core.boards.BoardFactory;
import damianfryc.chaoschess.core.models.ActionResult;
import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.models.Game;
import damianfryc.chaoschess.core.models.Team;
import damianfryc.chaoschess.core.playerinteractions.PlayerConsoleInput;
import damianfryc.chaoschess.core.playerinteractions.PlayerMove;

import java.util.List;

public class Main {
    private static BoardFactory boardFactory;

    public Main(BoardFactory boardFactory) {
        Main.boardFactory = boardFactory;
    }


    public static void main(String[] args) {
        System.out.println("Welcome to Chaos Chess!");
        runGameInConsole(args);
    }

    private static List<Long> getAllPlayers(List<Team> teams) {
        return teams.stream()
                .flatMap(team -> team.getPlayers().stream())
                .toList();
    }


    private static void printBoard(Board board) {
        for (int y = board.getHeight() - 1; y >= 0; y--) {
            for (int x = 0; x < board.getWidth(); x++) {
                if (board.getPieceAtPosition(new int[]{x,y}) == null) {
                    System.out.print(". ");
                } else {
                    System.out.print(board.getPieceAtPosition(new int[]{x,y}).getSymbol() + " ");
                }
            }
            System.out.println();
        }
    }

    public static void runGameInConsole(String[] args) {
        List<Team> teams = List.of(
                new Team(0, List.of(1L)),
                new Team(1, List.of(2L))
        );

        int boardId = args.length == 1 ? Integer.parseInt(args[0]) : 1;
        Board board = boardFactory.createFromId(boardId, teams.size(), 0);
        Game game = new Game(board, teams, "TEST GAME");

        PlayerConsoleInput consoleInteraction = new PlayerConsoleInput();


        printBoard(board);

        while (game.getState() != Game.State.OVER) {
            for (Long playerId : getAllPlayers(teams)) {

                System.out.println("PlayerH " + playerId + "'s turn.");
                while (true) {
                    PlayerMove move = consoleInteraction.getPlayerMove();
                    ActionResult actionResult = game.processMove(playerId, move.from(), move.to());
                    System.out.println(actionResult.message());
                    if (actionResult.status() == ActionResult.Status.MOVE_ACCEPTED) {
                        break;
                    }
                }
                printBoard(board);
                List<Integer> won = game.getTeamsWon();
                if (!won.isEmpty()) {
                    System.out.println("WON - " + won);
                    return;
                }
            }
        }
    }
}

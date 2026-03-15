package damianfryc.chaoschess.core.playerinteractions;

import java.util.Scanner;

public class PlayerConsoleInput {
    final Scanner scanner = new Scanner(System.in);

    public PlayerMove getPlayerMove() {
        while (true) {
            System.out.print("Enter the coordinates (fromX fromY toX toY) or 'exit' to quit: ");
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("exit")) System.exit(0);

            PlayerMove move = parseMove(input);
            if (move != null) return move;
        }
    }

    private PlayerMove parseMove(String input) {
        String[] parts = input.split(" ");
        if (parts.length != 4) {
            System.out.println("Invalid input. Please enter four integers.");
            return null;
        }

        try {
            int fromX = Integer.parseInt(parts[0]);
            int fromY = Integer.parseInt(parts[1]);
            int toX = Integer.parseInt(parts[2]);
            int toY = Integer.parseInt(parts[3]);
            return new PlayerMove(new int[]{fromX, fromY}, new int[]{toX, toY});
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter valid integers.");
            return null;
        }
    }
}

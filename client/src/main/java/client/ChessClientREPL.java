package client;

import exception.ClientException;

import java.util.Arrays;
import java.util.Scanner;

public class ChessClientREPL {
    private enum State {
        SIGNEDOUT,
        SIGNEDIN,
        QUIT
    }

    private State currentState = State.SIGNEDOUT;
    private final ServerFacade facade;

    public ChessClientREPL(ServerFacade facade) {
        this.facade = facade;
    }

    public void run() {
        System.out.println("Welcome to Chess. Type Help to get started.");

        Scanner scanner = new Scanner(System.in);

        while (!currentState.equals(State.QUIT)) {
            String input = scanner.nextLine();
            String result;
            if (currentState == State.SIGNEDOUT) {
                result = handlePreLogin(input);
            } else {
                result = handlePostLogin(input);
            }
            System.out.println(result);
        }
    }

    private String handlePreLogin(String input) {
        try {
            String[] tokens = input.toLowerCase().split(" ");
            String cmd = (tokens.length > 0) ? tokens[0] : "help";
            String[] params = Arrays.copyOfRange(tokens, 1, tokens.length);
            return switch (cmd) {
                case "register" -> register(params);
                case "login" -> login(params);
                case "quit" -> "quit";
                default -> help();
            };
        } catch (ClientException ex) {
            return "still need code";
        }
    }

    private String help() {
        if (currentState == State.SIGNEDOUT) {
            return """
                    - register <USERNAME> <PASSWORD> <EMAIL> - to create an account
                    - login <USERNAME> <PASSWORD - to play chess
                    - quit - playing chess
                    - help - with possible commands
                    """;
        }
        return """
                - create <NAME> - a game
                - list - games
                - join <ID> [WHITE|BLACK] - a game
                - observe <ID> - a game
                - logout - when you are done
                - quit - playing chess
                - help - with possible commands
                """;
    }

    private String register(String[] params) {
        return "still need code";
    }

    private String login(String[] params) {
        return "still need code";
    }

    private String handlePostLogin(String input) {
        return "still need code";
    }
}

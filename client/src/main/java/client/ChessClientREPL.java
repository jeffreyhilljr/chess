package client;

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
            if (currentState == State.SIGNEDOUT) {
                handlePreLogin(input);
            } else {
                handlePostLogin(input);
            }
        }
    }

    private void handlePreLogin(String input) {

    }

    private void handlePostLogin(String input) {

    }
}

package client;

public class ClientMain {
    public static void main(String[] args) {
        int port = 8080;
        var facade = new ServerFacade(port);
        var repl = new ChessClientREPL(facade);

        repl.run();
    }
}

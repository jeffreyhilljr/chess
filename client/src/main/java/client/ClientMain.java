package client;

public class ClientMain {
    public static void main(String[] args) {
        var serverUrl = "http://localhost:8080";
        var facade = new ServerFacade(serverUrl);
        var repl = new ChessClientREPL(facade);

        repl.run();
    }
}

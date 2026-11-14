package ui;

import chess.ChessGame;

import java.util.Objects;

import static ui.EscapeSequences.*;

public class Format {
    public static String welcome(String msg) {
        return SET_TEXT_BOLD + msg + RESET_TEXT_BOLD_FAINT;
    }

    public static String prompt(String status) {
        return SET_TEXT_ITALIC + SET_TEXT_COLOR_LIGHT_GREY + "[" + status + "] >>> " + RESET_TEXT_COLOR + RESET_TEXT_ITALIC;
    }

    public static String helpLine(String command, String description) {
        return "   " + SET_TEXT_COLOR_BLUE + command + RESET_TEXT_COLOR + " - " + description;
    }

    public static String listGamesHeader(String number, String name, String whiteUser, String blackUser) {
        return SET_TEXT_BOLD + String.format("%4s  %-10s  %-10s  %-10s", "", name, whiteUser, blackUser) + RESET_TEXT_BOLD_FAINT;
    }

    public static String listGamesLine(String number, String name, String whiteUser, String blackUser) {
        String nullWhiteUser = whiteUser == null ? "---" : whiteUser;
        String nullBlackUser = blackUser == null ? "---" : blackUser;
        return String.format("%4s  %-10s  %-10s  %-10s", number + ".", name, nullWhiteUser, nullBlackUser);
    }

    public static String printBoard(ChessGame.TeamColor team, ChessGame chessGame) {
        return SET_BG_COLOR_BLACK;
    }
}

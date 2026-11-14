package ui;

import chess.ChessGame;

import static ui.EscapeSequences.*;

public class BoardRenderer {
    public static String renderBoard(ChessGame.TeamColor currentTeam, ChessGame chessGame) {
        var sb = new StringBuilder();
        for (int i = 0; i < 4; i ++) {
            for (int j = 0; j < 8; j ++) {
                if (j % 2 == 0) {
                    sb.append(SET_BG_COLOR_WHITE + EMPTY);
                } else {
                    sb.append(SET_BG_COLOR_BLACK + EMPTY);
                }
            }
            sb.append(RESET_BG_COLOR + "\n");
            for (int j = 0; j < 8; j ++) {
                if (j % 2 != 0) {
                    sb.append(SET_BG_COLOR_WHITE + EMPTY);
                } else {
                    sb.append(SET_BG_COLOR_BLACK + EMPTY);
                }
            }
            sb.append(RESET_BG_COLOR + "\n");
        }
        sb.deleteCharAt(sb.length() - 1);
        return sb.toString();
    }
}

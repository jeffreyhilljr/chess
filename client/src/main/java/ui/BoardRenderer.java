package ui;

import chess.ChessGame;
import chess.ChessPiece;
import chess.ChessPosition;

import static ui.EscapeSequences.*;
import static ui.EscapeSequences.BLACK_PAWN;
import static ui.EscapeSequences.BLACK_ROOK;

public class BoardRenderer {
    public static String renderBoard(ChessGame.TeamColor currentTeam, ChessGame chessGame) {
        var sb = new StringBuilder();
        int colorInt = 1;

        sb.append("   \u2003a \u2003b \u2003c \u2003d \u2003e \u2003f \u2003g \u2003h \n");
        for (int i = 0; i < 8; i ++) {
            sb.append(" ").append(8 - i).append(" ");
            for (int j = 0; j < 8; j ++) {
                if (colorInt == 1) {
                    sb.append(SET_BG_COLOR_WHITE);
                    colorInt = -1;
                } else {
                    sb.append(SET_BG_COLOR_BLACK);
                    colorInt = 1;
                }
                sb.append(printPiece(chessGame.getBoard().getPiece(new ChessPosition(8 - i, j + 1))));
                sb.append(RESET_BG_COLOR);
            }
            sb.append(" ").append(8 - i).append(" \n");
            colorInt = -1 * colorInt;

        }
        sb.append("  \u2003a \u2003b \u2003c \u2003d \u2003e \u2003f \u2003g \u2003h");
        return sb.toString();
    }

    public static String printPiece(ChessPiece chessPiece) {
        if (chessPiece == null) {
            return EMPTY;
        }

        if (chessPiece.getTeamColor() == ChessGame.TeamColor.WHITE) {
            return switch (chessPiece.getPieceType()) {
                case KING   -> WHITE_KING;
                case QUEEN  -> WHITE_QUEEN;
                case BISHOP -> WHITE_BISHOP;
                case KNIGHT -> WHITE_KNIGHT;
                case ROOK   -> WHITE_ROOK;
                case PAWN   -> WHITE_PAWN;
            };
        } else {
            return switch (chessPiece.getPieceType()) {
                case KING   -> BLACK_KING;
                case QUEEN  -> BLACK_QUEEN;
                case BISHOP -> BLACK_BISHOP;
                case KNIGHT -> BLACK_KNIGHT;
                case ROOK   -> BLACK_ROOK;
                case PAWN   -> BLACK_PAWN;
            };
        }
    }

}

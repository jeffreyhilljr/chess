package ui;

import chess.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static ui.EscapeSequences.*;
import static ui.EscapeSequences.BLACK_PAWN;
import static ui.EscapeSequences.BLACK_ROOK;

public class BoardRenderer {
    public static String renderBoard(ChessGame.TeamColor currentTeam, ChessGame chessGame) {
        var sb = new StringBuilder();
        int colorInt = 1;

        if (currentTeam == ChessGame.TeamColor.WHITE) {
            sb.append("   \u2003a \u2003b \u2003c \u2003d \u2003e \u2003f \u2003g \u2003h \n");
        } else {
            sb.append("   \u2003h \u2003g \u2003f \u2003e \u2003d \u2003c \u2003b \u2003a \n");
        }

        for (int i = 0; i < 8; i ++) {

            if (currentTeam == ChessGame.TeamColor.WHITE) {
                sb.append(" ").append(8 - i).append(" ");
            } else {
                sb.append(" ").append(i + 1).append(" ");
            }

            for (int j = 0; j < 8; j ++) {
                if (colorInt == 1) {
                    sb.append(SET_BG_COLOR_TAN);
                    colorInt = -1;
                } else {
                    sb.append(SET_BG_COLOR_BROWN);
                    colorInt = 1;
                }

                if (currentTeam == ChessGame.TeamColor.WHITE) {
                    sb.append(printPiece(chessGame.getBoard().getPiece(new ChessPosition(8 - i, j + 1))));
                } else {
                    sb.append(printPiece(chessGame.getBoard().getPiece(new ChessPosition(i + 1, 8 - j))));
                }

                sb.append(RESET_BG_COLOR);
            }

            if (currentTeam == ChessGame.TeamColor.WHITE) {
                sb.append(" ").append(8 - i).append("\n");
            } else {
                sb.append(" ").append(i + 1).append("\n");
            }

            colorInt = -1 * colorInt;

        }

        if (currentTeam == ChessGame.TeamColor.WHITE) {
            sb.append("   \u2003a \u2003b \u2003c \u2003d \u2003e \u2003f \u2003g \u2003h");
        } else {
            sb.append("   \u2003h \u2003g \u2003f \u2003e \u2003d \u2003c \u2003b \u2003a");
        }

        return sb.toString();
    }

    public static String renderValidMoves(ChessGame.TeamColor currentTeam, ChessGame chessGame, ChessPosition piecePosition, Collection<ChessMove> validMoves) {
        List<ChessPosition> validPositions = new ArrayList<>();

        for (ChessMove validMove : validMoves) {
            validPositions.add(validMove.getEndPosition());
        }

        var sb = new StringBuilder();
        int colorInt = 1;

        if (currentTeam == ChessGame.TeamColor.WHITE) {
            sb.append("   \u2003a \u2003b \u2003c \u2003d \u2003e \u2003f \u2003g \u2003h \n");
        } else {
            sb.append("   \u2003h \u2003g \u2003f \u2003e \u2003d \u2003c \u2003b \u2003a \n");
        }

        for (int i = 0; i < 8; i ++) {

            if (currentTeam == ChessGame.TeamColor.WHITE) {
                sb.append(" ").append(8 - i).append(" ");
            } else {
                sb.append(" ").append(i + 1).append(" ");
            }

            for (int j = 0; j < 8; j ++) {
                if (colorInt == 1) {
                    sb.append(SET_BG_COLOR_TAN);
                    colorInt = -1;
                } else {
                    sb.append(SET_BG_COLOR_BROWN);
                    colorInt = 1;
                }

                ChessPosition thisPosition;
                if (currentTeam == ChessGame.TeamColor.WHITE) {
                    thisPosition = new ChessPosition(8 - i, j + 1);
                    if (validPositions.contains(thisPosition) && colorInt == 1) {
                        sb.append(SET_BG_COLOR_LIGHT_GREEN);
                    } else if (validPositions.contains(thisPosition) && colorInt == -1) {
                        sb.append(SET_BG_COLOR_DARKER_GREEN);
                    } else if (piecePosition.equals(thisPosition)) {
                        sb.append(SET_BG_COLOR_SOFT_YELLOW);
                    }
                    sb.append(printPiece(chessGame.getBoard().getPiece(thisPosition)));
                } else {
                    thisPosition = new ChessPosition(i + 1, 8 - j);
                    if (validPositions.contains(thisPosition) && colorInt == 1) {
                        sb.append(SET_BG_COLOR_LIGHT_GREEN);
                    } else if (validPositions.contains(thisPosition) && colorInt == -1) {
                        sb.append(SET_BG_COLOR_DARKER_GREEN);
                    } else if (piecePosition.equals(thisPosition)) {
                        sb.append(SET_BG_COLOR_SOFT_YELLOW);
                    }
                    sb.append(printPiece(chessGame.getBoard().getPiece(thisPosition)));
                }

                sb.append(RESET_BG_COLOR);
            }

            if (currentTeam == ChessGame.TeamColor.WHITE) {
                sb.append(" ").append(8 - i).append("\n");
            } else {
                sb.append(" ").append(i + 1).append("\n");
            }

            colorInt = -1 * colorInt;

        }

        if (currentTeam == ChessGame.TeamColor.WHITE) {
            sb.append("   \u2003a \u2003b \u2003c \u2003d \u2003e \u2003f \u2003g \u2003h");
        } else {
            sb.append("   \u2003h \u2003g \u2003f \u2003e \u2003d \u2003c \u2003b \u2003a");
        }

        return sb.toString();
    }

    public static String printPiece(ChessPiece chessPiece) {
        if (chessPiece == null) {
            return EMPTY;
        }

        if (chessPiece.getTeamColor() == ChessGame.TeamColor.WHITE) {
            return switch (chessPiece.getPieceType()) {
                case KING   -> SET_TEXT_COLOR_WHITE + BLACK_KING + RESET_TEXT_COLOR;
                case QUEEN  -> SET_TEXT_COLOR_WHITE + BLACK_QUEEN + RESET_TEXT_COLOR;
                case BISHOP -> SET_TEXT_COLOR_WHITE + BLACK_BISHOP + RESET_TEXT_COLOR;
                case KNIGHT -> SET_TEXT_COLOR_WHITE + BLACK_KNIGHT + RESET_TEXT_COLOR;
                case ROOK   -> SET_TEXT_COLOR_WHITE + BLACK_ROOK + RESET_TEXT_COLOR;
                case PAWN   -> SET_TEXT_COLOR_WHITE + BLACK_PAWN + RESET_TEXT_COLOR;
            };
        } else {
            return switch (chessPiece.getPieceType()) {
                case KING   -> SET_TEXT_COLOR_BLACK + BLACK_KING + RESET_TEXT_COLOR;
                case QUEEN  -> SET_TEXT_COLOR_BLACK + BLACK_QUEEN + RESET_TEXT_COLOR;
                case BISHOP -> SET_TEXT_COLOR_BLACK + BLACK_BISHOP + RESET_TEXT_COLOR;
                case KNIGHT -> SET_TEXT_COLOR_BLACK + BLACK_KNIGHT + RESET_TEXT_COLOR;
                case ROOK   -> SET_TEXT_COLOR_BLACK + BLACK_ROOK + RESET_TEXT_COLOR;
                case PAWN   -> SET_TEXT_COLOR_BLACK + BLACK_PAWN + RESET_TEXT_COLOR;
            };
        }
    }

}

package ui;

import static ui.EscapeSequences.*;

public class Format {
    public static String welcome(String msg) {
        return SET_TEXT_BOLD + msg + RESET_TEXT_BOLD_FAINT;
    }

    public static String prompt(String msg) {
        return SET_TEXT_COLOR_RED + msg + RESET_TEXT_COLOR;
    }
}

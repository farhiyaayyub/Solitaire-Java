package com.svi.solitaire.io;

/**
 * The text colors used in the console: cyan, yellow, and red.
 *
 * @author Farhiya Ayyub
 */
public enum ConsoleColor {
    CYAN("\u001B[36m"),
    YELLOW("\u001B[33m"),
    RED("\u001B[31m");

    private static final String RESET = "\u001B[0m";
    // Set once at start-up by --no-color; color codes would show as text in a saved file.
    private static boolean enabled = true;
    private final String escapeCode;

    ConsoleColor(String escapeCode) {
        this.escapeCode = escapeCode;
    }

    public static void disable() {
        enabled = false;
    }

    public String paint(String text) {
        if (!enabled) {
            return text;
        }
        return escapeCode + text + RESET;
    }
}

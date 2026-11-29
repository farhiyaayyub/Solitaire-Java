package com.svi.solitaire.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;

/**
 * The program settings: the solver's move limit, the game counts, and the card-files folder.
 *
 * @author Farhiya Ayyub
 */
public record GameConfig(int maxMoves, int defaultGameCount, int maxGameCount,
        Path cardFilesFolder) {

    public static final Path DEFAULT_FILE = Path.of("solitaire.properties");

    private static final String DEFAULTS_RESOURCE = "/default.properties";
    private static final String DEFAULTS_NAME = "default.properties";

    public GameConfig {
        Objects.requireNonNull(cardFilesFolder, "cardFilesFolder");
        requirePositive("solver.maxMoves", maxMoves);
        requirePositive("simulation.defaultGameCount", defaultGameCount);
        requirePositive("simulation.maxGameCount", maxGameCount);
    }

    /**
     * Reads the default settings, then the player's file if it exists, whose values replace the
     * defaults.
     *
     * @param file the player's settings file
     * @return the checked settings
     * @throws IOException if the player's file cannot be read
     * @throws IllegalArgumentException on an unknown setting name or an invalid value
     */
    public static GameConfig load(Path file) throws IOException {
        Properties settings = readDefaults();
        Properties overrides = new Properties();
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                overrides.load(reader);
            }
        }
        Set<String> fromFile = overrides.stringPropertyNames();
        for (String name : fromFile) {
            if (settings.getProperty(name) == null) {
                throw new IllegalArgumentException(file + ": unknown setting '" + name + "'");
            }
        }
        settings.putAll(overrides);
        Path cardFilesFolder = Path.of(settings.getProperty("cardFiles.folder").trim());
        int maxMoves = readInt(settings, file, fromFile, "solver.maxMoves");
        int defaultGameCount = readInt(settings, file, fromFile, "simulation.defaultGameCount");
        int maxGameCount = readInt(settings, file, fromFile, "simulation.maxGameCount");
        try {
            return new GameConfig(maxMoves, defaultGameCount, maxGameCount, cardFilesFolder);
        } catch (IllegalArgumentException exception) {
            String name = exception.getMessage().split(" ")[0];
            throw new IllegalArgumentException(
                    source(file, fromFile, name) + ": " + exception.getMessage());
        }
    }

    private static Properties readDefaults() throws IOException {
        Properties defaults = new Properties();
        try (InputStream stream = GameConfig.class.getResourceAsStream(DEFAULTS_RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException(DEFAULTS_NAME + " is missing from the program");
            }
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                defaults.load(reader);
            }
        }
        return defaults;
    }

    private static int readInt(Properties settings, Path file, Set<String> fromFile, String name) {
        String value = settings.getProperty(name).trim();
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(source(file, fromFile, name) + ": " + name
                    + " must be a whole number up to " + Integer.MAX_VALUE + ", but is '"
                    + value + "'");
        }
    }

    private static String source(Path file, Set<String> fromFile, String name) {
        if (fromFile.contains(name)) {
            return file.toString();
        }
        return DEFAULTS_NAME;
    }

    private static void requirePositive(String name, int value) {
        if (value < 1) {
            throw new IllegalArgumentException(name + " must be at least 1, but is " + value);
        }
    }
}

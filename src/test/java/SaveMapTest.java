
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import Controller.LevelEditor;
import Technical.GameConfig;

/**
 * Tests for Diagram 2 — Save Map
 * Flow: LevelEditor.requestSave() -> PersistenceManager.saveMap(map) ->
 * writeJson(fileName, data)
 */
@DisplayName("Diagram 2: Save Map")
class SaveMapTest {

    private LevelEditor levelEditor;

    @BeforeEach
    void setUp() {
        levelEditor = new LevelEditor();
        levelEditor.startDesign();
    }

    @Test
    @DisplayName("requestSave creates a JSON file on disk")
    void testRequestSaveCreatesFile() {
        levelEditor.placeObject("wall", 1, 1);
        levelEditor.requestSave();

        File savedFile = new File(GameConfig.DEFAULT_SAVE_FILE_NAME);
        assertTrue(savedFile.exists(), "Save file should exist after requestSave");

        // Cleanup
        savedFile.delete();
    }

    @Test
    @DisplayName("Saved JSON contains the placed objects")
    void testSavedJsonContainsObjects() throws IOException {
        levelEditor.placeObject("wall", 3, 4);
        levelEditor.placeObject("potion", 5, 6);
        levelEditor.requestSave();

        File savedFile = new File(GameConfig.DEFAULT_SAVE_FILE_NAME);
        String content = new String(Files.readAllBytes(savedFile.toPath()));

        assertTrue(content.contains("\"type\": \"wall\""), "JSON should contain wall");
        assertTrue(content.contains("\"type\": \"potion\""), "JSON should contain potion");
        assertTrue(content.contains("\"x\": 3"), "JSON should contain correct x for wall");
        assertTrue(content.contains("\"y\": 4"), "JSON should contain correct y for wall");

        // Cleanup
        savedFile.delete();
    }

    @Test
    @DisplayName("Saved JSON contains map dimensions")
    void testSavedJsonContainsDimensions() throws IOException {
        levelEditor.requestSave();

        File savedFile = new File(GameConfig.DEFAULT_SAVE_FILE_NAME);
        String content = new String(Files.readAllBytes(savedFile.toPath()));

        assertTrue(content.contains("\"width\": " + GameConfig.MAP_DEFAULT_WIDTH));
        assertTrue(content.contains("\"height\": " + GameConfig.MAP_DEFAULT_HEIGHT));

        // Cleanup
        savedFile.delete();
    }

    @Test
    @DisplayName("Empty map saves with empty objects array")
    void testSaveEmptyMap() throws IOException {
        levelEditor.requestSave();

        File savedFile = new File(GameConfig.DEFAULT_SAVE_FILE_NAME);
        String content = new String(Files.readAllBytes(savedFile.toPath()));

        assertTrue(content.contains("\"objects\": ["));
        // Should have no object blocks
        assertFalse(content.contains("\"name\":"));

        // Cleanup
        savedFile.delete();
    }
}

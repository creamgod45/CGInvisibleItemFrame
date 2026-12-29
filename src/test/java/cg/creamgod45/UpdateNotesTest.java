package cg.creamgod45;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UpdateNotesTest {
    @Test
    void versionCodes() {
        assertEquals(132, UpdateNotes.versionCode("1.3.2"));
        assertEquals(200, UpdateNotes.versionCode("2.0.0"));
        assertEquals(200, UpdateNotes.versionCode("2.0.0-SNAPSHOT"));
        assertEquals(132, UpdateNotes.versionCode("132"));
        assertEquals(-1, UpdateNotes.versionCode("abc"));
        assertEquals(-1, UpdateNotes.versionCode(null));
    }

    @Test
    void onlyNewerNotesInOrder() {
        Map<String, String> notes = Map.of("111", "a", "131", "b", "200", "c", "150", "d", "x", "bad");
        assertEquals(List.of("d", "c"), UpdateNotes.notesNewerThan(notes, 132));
        assertEquals(List.of(), UpdateNotes.notesNewerThan(notes, 200));
    }

    @Test
    void readsVersionTxtShape() {
        var json = JsonParser.parseString("{\"version\":\"200\",\"update-suggestion\":{\"default\":{\"131\":\"old\",\"200\":\"new\"}}}")
                .getAsJsonObject();
        assertEquals(List.of("new"), UpdateChecker.notesFor(json, "default", 132));
        assertEquals(List.of(), UpdateChecker.notesFor(json, "custom", 132));
    }
}

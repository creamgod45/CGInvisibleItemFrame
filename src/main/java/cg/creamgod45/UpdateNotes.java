package cg.creamgod45;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** 更新檢查用的版本號換算與更新建議挑選。純邏輯，方便單元測試。 */
public final class UpdateNotes {

    private UpdateNotes() {
    }

    /** "1.3.2" → 132、"2.0.0-SNAPSHOT" → 200；看不懂就回傳 -1。 */
    public static int versionCode(String version) {
        if (version == null) {
            return -1;
        }
        String core = version.trim();
        int dash = core.indexOf('-');
        if (dash >= 0) {
            core = core.substring(0, dash);
        }
        StringBuilder digits = new StringBuilder();
        for (String part : core.split("\\.")) {
            if (part.isEmpty() || !part.chars().allMatch(Character::isDigit)) {
                return -1;
            }
            digits.append(part);
        }
        try {
            return digits.length() == 0 ? -1 : Integer.parseInt(digits.toString());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** 回傳比目前版本新的更新建議，依版本由舊到新排列。 */
    public static List<String> notesNewerThan(Map<String, String> notes, int current) {
        TreeMap<Integer, String> sorted = new TreeMap<>();
        if (notes != null) {
            for (Map.Entry<String, String> e : notes.entrySet()) {
                int code = parseIntOrMinus(e.getKey());
                if (code > current && e.getValue() != null) {
                    sorted.put(code, e.getValue());
                }
            }
        }
        return new ArrayList<>(sorted.values());
    }

    private static int parseIntOrMinus(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (RuntimeException e) {
            return -1;
        }
    }
}

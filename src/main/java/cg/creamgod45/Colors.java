package cg.creamgod45;

/**
 * 把設定檔裡的 &amp; 顏色碼轉成 § 顏色碼。
 * 不依賴已棄用的 org.bukkit.ChatColor，行為與 ChatColor.translateAlternateColorCodes('&', ...) 相同。
 */
public final class Colors {
    private static final String CODES = "0123456789AaBbCcDdEeFfKkLlMmNnOoRrXx";

    private Colors() {
    }

    public static String translate(String text) {
        if (text == null) {
            return "";
        }
        char[] chars = text.toCharArray();
        for (int i = 0; i < chars.length - 1; i++) {
            if (chars[i] == '&' && CODES.indexOf(chars[i + 1]) > -1) {
                chars[i] = '\u00A7';
                chars[i + 1] = Character.toLowerCase(chars[i + 1]);
            }
        }
        return new String(chars);
    }
}

package id.my.javrock.fish;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;

import java.util.HashMap;
import java.util.Map;

public class TextUtil {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final Map<Character, Character> SMALL_CAPS = new HashMap<>();

    static {
        String normal = "abcdefghijklmnopqrstuvwxyz";
        String small  = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀsᴛᴜᴠᴡxʏᴢ";
        for (int i = 0; i < normal.length(); i++) {
            SMALL_CAPS.put(normal.charAt(i), small.charAt(i));
        }
    }

    public static Component parse(String input) {
        if (input == null) return Component.empty();
        return MM.deserialize(input).decoration(TextDecoration.ITALIC, false);
    }

    public static String toSmallCaps(String text) {
        if (text == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : text.toLowerCase().toCharArray()) {
            sb.append(SMALL_CAPS.getOrDefault(c, c));
        }
        return sb.toString();
    }
}

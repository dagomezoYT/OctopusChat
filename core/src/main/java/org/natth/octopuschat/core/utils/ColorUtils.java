package org.natth.octopuschat.core.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ColorUtils {
    
    // Pattern to match &#RRGGBB
    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");

    /**
     * Translates &#RRGGBB to Bungee API hex colors and normal &a to §a.
     * Compatible with 1.16+ Spigot and BungeeCord servers.
     * On 1.8 servers, the hex color string might just break or show raw, so a strip function
     * could be used if necessary, but Spigot 1.16+ handles net.md_5.bungee.api.ChatColor.of().
     */
    public static String color(String message) {
        if (message == null || message.isEmpty()) return message;

        // Replace HEX
        Matcher matcher = HEX_PATTERN.matcher(message);
        StringBuffer buffer = new StringBuffer(message.length() + 4 * 8);
        while (matcher.find()) {
            String hexCode = matcher.group(1);
            try {
                // If the server supports net.md_5.bungee.api.ChatColor.of (1.16+)
                matcher.appendReplacement(buffer, net.md_5.bungee.api.ChatColor.of("#" + hexCode).toString());
            } catch (NoSuchMethodError e) {
                // 1.8 to 1.15.2 fallback: Strip the hex and use the closest legacy color if possible,
                // or just remove the hex code to avoid breaking chat. For simplicity here:
                matcher.appendReplacement(buffer, ""); 
            }
        }
        matcher.appendTail(buffer);

        // Translate legacy & colors
        return net.md_5.bungee.api.ChatColor.translateAlternateColorCodes('&', buffer.toString());
    }

    public static String strip(String message) {
        if (message == null) return null;
        return net.md_5.bungee.api.ChatColor.stripColor(color(message));
    }

    public static String getLastColor(String message) {
        if (message == null || message.isEmpty()) return "";
        String colored = color(message);
        StringBuilder result = new StringBuilder();
        int length = colored.length();
        
        // Search backwards for the last color code
        int lastColorPos = -1;
        for (int i = length - 2; i >= 0; i--) {
            if (colored.charAt(i) == '§') {
                char c = colored.charAt(i + 1);
                // If it's a color (0-9, a-f) or reset (r), this is the base color
                if ((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F') || c == 'r') {
                    lastColorPos = i;
                    break;
                }
                // If it's a hex start
                if (c == 'x' && i + 13 < length) {
                    lastColorPos = i;
                    break;
                }
            }
        }

        if (lastColorPos != -1) {
            // Found a base color, now collect any formatting codes (§l, §m, etc.) that follow it
            int start = lastColorPos;
            int end = (colored.charAt(start + 1) == 'x') ? start + 14 : start + 2;
            result.append(colored, start, end);
            
            for (int i = end; i <= length - 2; i += 2) {
                if (colored.charAt(i) == '§') {
                    char c = colored.charAt(i + 1);
                    // Check for formatting codes: l(bold), m(strikethrough), n(underline), o(italic)
                    if (c == 'l' || c == 'm' || c == 'n' || c == 'o' || c == 'L' || c == 'M' || c == 'N' || c == 'O') {
                        result.append("§").append(c);
                    } else if ((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F') || c == 'r' || c == 'x') {
                        // Another color code found, reset and use this one as the base
                        result.setLength(0);
                        if (c == 'x' && i + 13 < length) {
                            result.append(colored, i, i + 14);
                            i += 12; // Skip hex
                        } else {
                            result.append("§").append(c);
                        }
                    }
                } else {
                    // Non-color character encountered, but formatting might still be active
                    // Usually we only care about codes that immediately precede the text
                }
            }
        }
        
        return result.toString();
    }
}

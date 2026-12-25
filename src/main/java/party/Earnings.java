package party;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

public class Earnings {
    // Anchored to the start, so someone typing "paid you" in chat is not counted
    private static final Pattern PAID = Pattern.compile("^\\.?\\w+ paid you \\$([\\d,]+(?:\\.\\d+)?)([KMB]?)\\b", Pattern.CASE_INSENSITIVE);
    public static double total = 0;

    public static void register() {
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (overlay) return;
            Matcher m = PAID.matcher(message.getString().replaceAll("\u00a7.", ""));
            if (!m.find()) return;
            double amount = Double.parseDouble(m.group(1).replace(",", ""));
            amount *= switch (m.group(2).toUpperCase()) {
                case "K" -> 1e3;
                case "M" -> 1e6;
                case "B" -> 1e9;
                default -> 1;
            };
            total += amount;
        });
    }
}

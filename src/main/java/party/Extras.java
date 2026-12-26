package party;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class Extras {
    public static double goal = 10_000_000;
    // Private messages only. Public chat does not match, so it cannot add names
    private static final Pattern JOIN = Pattern.compile(
            "^(?:From:? (\\.?\\w+):|\\[?(\\.?\\w+) -> (?:you|me)\\]?:?|(\\.?\\w+) whispers to you:) *!join\\s*$",
            Pattern.CASE_INSENSITIVE);

    public static void register() {
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) read(message.getString());
        });
        ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, time) -> read(message.getString()));

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("partymenu", "goal"), (g, delta) -> {
            String line = String.format("Money: $%,.0f / $%,.0f", Earnings.total, goal);
            var font = Minecraft.getInstance().font;
            int w = Math.max(120, font.width(line)) + 8;
            g.fill(4, 4, 4 + w, 24, 0xA0000000);
            g.text(font, line, 8, 8, 0xFF55FF55);
            int bar = (int) ((w - 8) * Math.min(1, Earnings.total / Math.max(1, goal)));
            g.fill(8, 19, 8 + bar, 21, 0xFF55FF55);
        });
    }

    private static void read(String text) {
        Matcher m = JOIN.matcher(text.replaceAll("\u00a7.", ""));
        if (!m.find()) return;
        String name = m.group(1) != null ? m.group(1) : m.group(2) != null ? m.group(2) : m.group(3);
        PartyScreen.join(name);
    }

    public static void setGoal(String text) {
        Matcher m = Pattern.compile("^(\\d+(?:\\.\\d+)?)([KMB]?)$", Pattern.CASE_INSENSITIVE).matcher(text.trim());
        if (!m.find()) return;
        double scale = switch (m.group(2).toUpperCase()) {
            case "K" -> 1e3;
            case "M" -> 1e6;
            case "B" -> 1e9;
            default -> 1;
        };
        goal = Double.parseDouble(m.group(1)) * scale;
    }
}

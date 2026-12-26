package party;

import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;

public class PartyScreen extends Screen {
    private static final Random RANDOM = new Random();
    private static final String[] WORDS = {"diamond", "creeper", "netherite", "villager", "beacon", "elytra", "spawner", "shulker"};
    private static final Map<String, Integer> SCORES = new LinkedHashMap<>();
    private static String names = "", seconds = "30";
    private static String message = "Pick a giveaway or a game";
    private static String answer = "";
    private static long drawAt = 0, spinAt = 0;
    private static List<String> reel = List.of();
    private static int winner = 0;
    private static String goalText = "10M";

    public static void join(String name) {
        if (drawAt == 0) return;
        boolean there = Arrays.stream(names.split(",")).anyMatch(n -> n.trim().equalsIgnoreCase(name));
        if (!there) names = names.isBlank() ? name : names + ", " + name;
    }

    private EditBox input, timer;

    public PartyScreen() {
        super(Component.literal("Party Menu"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 150;
        input = new EditBox(font, x, 40, 230, 20, Component.literal("Names"));
        input.setMaxLength(20000);
        input.setValue(names);
        input.setResponder(v -> names = v);
        addRenderableWidget(input);
        timer = new EditBox(font, x + 240, 40, 60, 20, Component.literal("Seconds"));
        timer.setValue(seconds);
        timer.setResponder(v -> seconds = v);
        addRenderableWidget(timer);

        button("Clear join list", x, 138, () -> input.setValue(""));
        EditBox goalBox = new EditBox(font, x + 152, 138, 148, 20, Component.literal("Goal"));
        goalBox.setValue(goalText);
        goalBox.setResponder(v -> { goalText = v; Extras.setGoal(v); });
        addRenderableWidget(goalBox);
        button("Start giveaway", x, 66, this::startGiveaway);
        button("Guess the number", x + 152, 66, () -> {
            answer = String.valueOf(1 + RANDOM.nextInt(100));
            message = "Guess my number from 1 to 100!";
        });
        button("Word scramble", x, 90, this::scramble);
        button("Quick maths", x + 152, 90, () -> {
            int a = 2 + RANDOM.nextInt(19), b = 2 + RANDOM.nextInt(11);
            answer = String.valueOf(a * b);
            message = "First to solve " + a + " x " + b + " wins!";
        });
        button("Copy announcement", x, 114, () -> minecraft.keyboardHandler.setClipboard(message));
        button("+1 point (name in box)", x + 152, 114, () -> {
            String name = names.trim();
            if (!name.isEmpty() && !name.contains(",")) SCORES.merge(name, 1, Integer::sum);
        });
    }

    private void button(String label, int x, int y, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(x, y, 148, 20).build());
    }

    private void startGiveaway() {
        try {
            int wait = Math.max(1, Math.min(3600, Integer.parseInt(seconds.trim())));
            spinAt = 0;
            drawAt = System.currentTimeMillis() + wait * 1000L;
            answer = "";
            message = "Free giveaway! Message me !join. Drawing in " + wait + " seconds.";
        } catch (NumberFormatException e) {
            message = "Enter the seconds as a number";
        }
    }

    private void scramble() {
        String word = WORDS[RANDOM.nextInt(WORDS.length)];
        List<String> letters = new ArrayList<>(Arrays.asList(word.split("")));
        Collections.shuffle(letters);
        answer = word;
        message = "Unscramble: " + String.join("", letters);
    }

    @Override
    public void tick() {
        if (!input.getValue().equals(names)) input.setValue(names);
        if (drawAt == 0 || System.currentTimeMillis() < drawAt) return;
        drawAt = 0;
        reel = Arrays.stream(names.split(",")).map(String::trim).filter(v -> !v.isEmpty()).toList();
        if (reel.isEmpty()) {
            message = "No names entered";
            return;
        }
        winner = RANDOM.nextInt(reel.size());
        spinAt = System.currentTimeMillis();
        message = "Drawing...";
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int mid = width / 2;
        if (spinAt != 0) {
            double t = Math.min(1, (System.currentTimeMillis() - spinAt) / 4000.0);
            // Starts fast, slows down, and stops on the winner
            int left = (int) Math.round(40 * Math.pow(1 - t, 3));
            String shown = reel.get(Math.floorMod(winner - left, reel.size()));
            g.centeredText(font, ">  " + shown + "  <", mid, 178, 0xFFFFFFFF);
            if (t == 1) message = reel.get(winner) + " wins the giveaway!";
        }
        g.centeredText(font, "Money received this session: $" + String.format("%,.0f", Earnings.total), mid, 10, 0xFF55FF55);
        g.centeredText(font, "Party Menu  (names, separated by commas | seconds)", mid, 24, 0xFFFFFFFF);
        g.centeredText(font, message, mid, 164, 0xFFFFFF55);
        if (!answer.isEmpty()) g.centeredText(font, "Answer (only you see this): " + answer, mid, 192, 0xFFAAAAAA);
        int y = 206;
        for (Map.Entry<String, Integer> e : SCORES.entrySet()) {
            g.centeredText(font, e.getKey() + ": " + e.getValue(), mid, y, 0xFF55FF55);
            y += 11;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

package dev.krlsp.reversecraft.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.concurrent.ThreadLocalRandom;

public final class ReverseCraftScreen extends Screen {
    private static final String[] WORDS = {
        "Grass Block", "Oak Log", "Diamond Ore", "Crafting Table",
        "Redstone Lamp", "Enchantment Table", "Obsidian", "Cobblestone",
        "Emerald Block", "Netherite Ingot", "Glowstone", "Bookshelf",
        "Amethyst Shard", "Ancient Debris", "Sea Lantern"
    };

    private String currentWord;
    private EditBox answerBox;
    private String feedback = "Type the word backwards, then submit!";
    private int correct;
    private int attempts;
    private int streak;
    private int bestStreak;
    private boolean lastCorrect;

    public ReverseCraftScreen() {
        super(Component.literal("ReverseCraft"));
        nextWord();
    }

    private void nextWord() {
        currentWord = WORDS[ThreadLocalRandom.current().nextInt(WORDS.length)];
        if (answerBox != null) answerBox.setValue("");
        feedback = "Type the word backwards, then submit!";
        lastCorrect = false;
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(340, this.width - 28);
        int left = (this.width - panelWidth) / 2;
        int top = Math.max(24, (this.height - 270) / 2);

        answerBox = new EditBox(this.font, left + 22, top + 142, panelWidth - 44, 22,
            Component.literal("Your backwards answer"));
        answerBox.setMaxLength(64);
        answerBox.setHint(Component.literal("Type it backwards..."));
        addRenderableWidget(answerBox);

        addRenderableWidget(Button.builder(Component.literal("SUBMIT ANSWER"), button -> submit())
            .bounds(left + 22, top + 178, panelWidth - 44, 22).build());

        addRenderableWidget(Button.builder(Component.literal("NEXT WORD"), button -> nextWord())
            .bounds(left + 22, top + 207, (panelWidth - 50) / 2, 20).build());

        addRenderableWidget(Button.builder(Component.literal("CLOSE"), button -> onClose())
            .bounds(left + 28 + (panelWidth - 50) / 2, top + 207, (panelWidth - 50) / 2, 20).build());

        setInitialFocus(answerBox);
    }

    private void submit() {
        if (lastCorrect) return;
        String expected = new StringBuilder(currentWord).reverse().toString();
        String entered = answerBox.getValue().trim();
        if (entered.isEmpty()) {
            feedback = "Enter an answer first!";
            return;
        }
        attempts++;
        if (entered.equalsIgnoreCase(expected)) {
            correct++;
            streak++;
            bestStreak = Math.max(bestStreak, streak);
            feedback = "CORRECT! +1 point";
            lastCorrect = true;
        } else {
            streak = 0;
            feedback = "Answer: " + expected;
            lastCorrect = true;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        int panelWidth = Math.min(340, this.width - 28);
        int left = (this.width - panelWidth) / 2;
        int top = Math.max(24, (this.height - 270) / 2);

        graphics.fill(left - 3, top - 3, left + panelWidth + 3, top + 250, 0xFF050914);
        graphics.fill(left - 1, top - 1, left + panelWidth + 1, top + 248, 0xFF53658D);
        graphics.fill(left, top, left + panelWidth, top + 242, 0xFF171F35);
        graphics.fill(left, top, left + panelWidth, top + 4, 0xFFFFC34D);
        graphics.fill(left + 12, top + 54, left + panelWidth - 12, top + 112, 0xFF090F1D);
        graphics.fill(left + 12, top + 117, left + panelWidth - 12, top + 135, 0xFF10182A);

        graphics.drawCenteredString(font, Component.literal("REVERSECRAFT"), this.width / 2, top + 15, 0xFFFFC34D);
        graphics.drawCenteredString(font, Component.literal("THE BLOCK & ITEM WORD CHALLENGE"), this.width / 2, top + 34, 0xFFB9C8E8);
        graphics.drawCenteredString(font, Component.literal("ROUND " + (attempts + 1) + "  •  REVERSE THIS WORD"), this.width / 2, top + 66, 0xFF9EABC7);
        graphics.drawCenteredString(font, Component.literal(currentWord), this.width / 2, top + 86, 0xFFFFFFFF);

        super.render(graphics, mouseX, mouseY, partialTick);

        int feedbackColor = feedback.startsWith("CORRECT") ? 0xFF65E69A :
            feedback.startsWith("Not") || feedback.startsWith("Enter") ? 0xFFFF7777 : 0xFFB9C8E8;
        graphics.drawCenteredString(font, Component.literal(feedback), this.width / 2, top + 235, feedbackColor);
        int accuracy = attempts == 0 ? 0 : correct * 100 / attempts;
        graphics.drawCenteredString(font,
            Component.literal("SCORE  " + correct + " / " + attempts + "     ACCURACY  " + accuracy + "%"),
            this.width / 2, top + 125, 0xFFFFD36A);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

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

        graphics.fill(left - 6, top - 6, left + panelWidth + 6, top + 254, 0xDD02050D);
        graphics.fill(left - 3, top - 3, left + panelWidth + 3, top + 251, 0xFF273654);
        graphics.fill(left - 1, top - 1, left + panelWidth + 1, top + 248, 0xFF53658D);
        graphics.fill(left, top, left + panelWidth, top + 242, 0xFF151F35);
        graphics.fill(left, top + 4, left + panelWidth, top + 5, 0xFF596B91);
        graphics.fill(left, top, left + panelWidth, top + 4, 0xFFFFC34D);
        graphics.fill(left + 12, top + 54, left + panelWidth - 12, top + 112, 0xFF090F1D);
        graphics.fill(left + 12, top + 117, left + panelWidth - 12, top + 135, 0xFF10182A);

        graphics.fill(left + 14, top + 12, left + 50, top + 48, 0xFF202D49);
        graphics.fill(left + 17, top + 16, left + 47, top + 24, 0xFF438D36);
        graphics.fill(left + 17, top + 23, left + 47, top + 43, 0xFF805333);
        graphics.fill(left + 21, top + 17, left + 28, top + 21, 0xFF8BCB55);
        graphics.drawString(font, Component.literal("REVERSECRAFT"), left + 58, top + 14, 0xFFFFC34D, false);
        graphics.drawString(font, Component.literal("THE BLOCK & ITEM WORD CHALLENGE"), left + 58, top + 29, 0xFFB9C8E8, false);
        graphics.fill(left + 12, top + 54, left + panelWidth - 12, top + 112, 0xFF090F1D);
        graphics.fill(left + 12, top + 54, left + panelWidth - 12, top + 55, 0xFF52658D);
        graphics.drawCenteredString(font, Component.literal("CHALLENGE " + String.format("%02d", attempts + 1) + "  •  REVERSE THIS WORD"), this.width / 2, top + 66, 0xFF9EABC7);
        graphics.drawCenteredString(font, Component.literal(currentWord), this.width / 2, top + 86, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.literal("Reverse every letter, including spaces."), this.width / 2, top + 101, 0xFF8C9AB5);

        int accuracy = attempts == 0 ? 0 : correct * 100 / attempts;
        graphics.fill(left + 12, top + 117, left + panelWidth - 12, top + 123, 0xFF080E1A);
        graphics.fill(left + 12, top + 117, left + 12 + (panelWidth - 24) * accuracy / 100, top + 123, 0xFF5ACB8B);
        graphics.drawCenteredString(font, Component.literal("SCORE " + correct + "/" + attempts + "    ACCURACY " + accuracy + "%    STREAK " + streak), this.width / 2, top + 132, 0xFFFFD36A);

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

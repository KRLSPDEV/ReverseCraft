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
    private String feedback = "Reverse the complete name, including spaces.";
    private int correct;
    private int attempts;
    private int streak;
    private boolean answered;

    public ReverseCraftScreen() {
        super(Component.literal("ReverseCraft"));
        nextWord();
    }

    private void nextWord() {
        currentWord = WORDS[ThreadLocalRandom.current().nextInt(WORDS.length)];
        if (answerBox != null) answerBox.setValue("");
        feedback = "Reverse the complete name, including spaces.";
        answered = false;
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(340, this.width - 24);
        int left = (this.width - panelWidth) / 2;
        int top = Math.max(12, (this.height - 282) / 2);

        answerBox = new EditBox(this.font, left + 18, top + 145, panelWidth - 36, 22,
            Component.literal("Speak or type the reversed name"));
        answerBox.setMaxLength(64);
        answerBox.setHint(Component.literal("Reversed block name..."));
        addRenderableWidget(answerBox);

        addRenderableWidget(Button.builder(Component.literal("CHECK ANSWER"), button -> submit())
            .bounds(left + 18, top + 176, panelWidth - 36, 22).build());

        addRenderableWidget(Button.builder(Component.literal("NEXT CHALLENGE"), button -> nextWord())
            .bounds(left + 18, top + 205, (panelWidth - 42) / 2, 20).build());

        addRenderableWidget(Button.builder(Component.literal("CLOSE"), button -> onClose())
            .bounds(left + 24 + (panelWidth - 42) / 2, top + 205, (panelWidth - 42) / 2, 20).build());

        setInitialFocus(answerBox);
    }

    private void submit() {
        if (answered) return;
        String expected = new StringBuilder(currentWord).reverse().toString();
        String entered = answerBox.getValue().trim();
        if (entered.isEmpty()) {
            feedback = "Enter or dictate your answer first.";
            return;
        }
        attempts++;
        if (entered.equalsIgnoreCase(expected)) {
            correct++;
            streak++;
            feedback = "CORRECT! Challenge completed.";
        } else {
            streak = 0;
            feedback = "Not quite. Try reversing every letter.";
        }
        answered = true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        int panelWidth = Math.min(340, this.width - 24);
        int left = (this.width - panelWidth) / 2;
        int top = Math.max(12, (this.height - 282) / 2);

        graphics.fill(left - 5, top - 5, left + panelWidth + 5, top + 260, 0xDD02050D);
        graphics.fill(left - 2, top - 2, left + panelWidth + 2, top + 257, 0xFF35496B);
        graphics.fill(left, top, left + panelWidth, top + 254, 0xFF151F35);
        graphics.fill(left, top, left + panelWidth, top + 4, 0xFFFFC34D);

        graphics.fill(left + 14, top + 12, left + 48, top + 46, 0xFF202D49);
        graphics.fill(left + 17, top + 16, left + 45, top + 23, 0xFF438D36);
        graphics.fill(left + 17, top + 23, left + 45, top + 42, 0xFF805333);
        graphics.drawString(font, Component.literal("REVERSECRAFT"), left + 56, top + 14, 0xFFFFC34D, false);
        graphics.drawString(font, Component.literal("VOICE WORD CHALLENGE"), left + 56, top + 29, 0xFFB9C8E8, false);

        graphics.fill(left + 12, top + 54, left + panelWidth - 12, top + 112, 0xFF090F1D);
        graphics.fill(left + 12, top + 54, left + panelWidth - 12, top + 55, 0xFF52658D);
        graphics.drawCenteredString(font, Component.literal("REVERSE THIS BLOCK NAME"), this.width / 2, top + 66, 0xFF9EABC7);
        graphics.drawCenteredString(font, Component.literal(currentWord), this.width / 2, top + 84, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.literal("Say or type the letters in reverse order."), this.width / 2, top + 101, 0xFF8C9AB5);

        int accuracy = attempts == 0 ? 0 : correct * 100 / attempts;
        graphics.drawCenteredString(font, Component.literal("CORRECT " + correct + " / " + attempts
            + "     ACCURACY " + accuracy + "%     STREAK " + streak),
            this.width / 2, top + 126, 0xFFFFD36A);

        super.render(graphics, mouseX, mouseY, partialTick);

        int feedbackColor = feedback.startsWith("CORRECT") ? 0xFF65E69A :
            feedback.startsWith("Not") || feedback.startsWith("Enter") ? 0xFFFF7777 : 0xFFB9C8E8;
        graphics.drawCenteredString(font, Component.literal(feedback), this.width / 2, top + 235, feedbackColor);
        graphics.drawCenteredString(font,
            Component.literal("ANDROID TIP: use your keyboard's microphone for voice typing"),
            this.width / 2, top + 246, 0xFF8C9AB5);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

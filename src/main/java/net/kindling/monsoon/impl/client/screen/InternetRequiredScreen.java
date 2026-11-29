package net.kindling.monsoon.impl.client.screen;

import net.kindling.monsoon.impl.util.ToastHelper;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.MultilineTextWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class InternetRequiredScreen extends Screen {

    public InternetRequiredScreen() {
        super(Text.of(""));
    }

    @Override
    protected void init() {
        int buttonWidth = 120;
        int buttonHeight = 20;
        int spacing = 10;
        int totalWidth = buttonWidth * 2 + spacing;
        int startX = (this.width - totalWidth) / 2;
        int y = this.height - 40;
        int maxTextWidth = Math.min(this.width - 40, 320);


        Text message = Text.literal("MONSOON").formatted(Formatting.GOLD)
                .append(Text.literal(" requires an ").formatted(Formatting.GRAY))
                .append(Text.literal("internet connection").formatted(Formatting.YELLOW))
                .append(Text.literal(" to load worlds (for some reason?). While you can start the game and take a look around the modpack's main menu, you are ").formatted(Formatting.GRAY))
                .append(Text.literal("required to have a functional internet connection").formatted(Formatting.RED))
                .append(Text.literal(" to load games.").formatted(Formatting.GRAY));

        MultilineTextWidget messageWidget = new MultilineTextWidget(message, this.textRenderer)
                .setMaxWidth(maxTextWidth)
                .setCentered(true);
        messageWidget.setPosition(
                (this.width - messageWidget.getWidth()) / 2,
                this.height / 2 - 10
        );
        this.addDrawableChild(messageWidget);

        ButtonWidget closeScreenButton = ButtonWidget.builder(
                Text.literal("Ignore"),
                button -> {
                    if (this.client != null) {
                        this.client.setScreen(new TitleScreen());
                        ToastHelper.showToast("No internet: Cannot load worlds");
                    }
                }
        ).dimensions(startX, y, buttonWidth, buttonHeight).build();

        ButtonWidget closeGameButton = ButtonWidget.builder(
                Text.literal("Close Game"),
                button -> {
                    if (this.client != null) {
                        this.client.scheduleStop();
                    }
                }
        ).dimensions(startX + buttonWidth + spacing, y, buttonWidth, buttonHeight).build();

        this.addDrawableChild(closeScreenButton);
        this.addDrawableChild(closeGameButton);
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(new TitleScreen());
        }
    }
}

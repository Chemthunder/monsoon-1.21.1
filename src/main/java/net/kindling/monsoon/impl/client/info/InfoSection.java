package net.kindling.monsoon.impl.client.info;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class InfoSection {
    private static final int LINE = 9;
    private static final int HEADING_GAP = 1;
    private static final int HEADING_COLOR = 0xFFFFFFFF;
    private static final int BODY_COLOR = 0xFFB0B0B0;

    private final @Nullable Text heading;
    private final List<Text> body;

    private InfoSection(@Nullable Text heading, List<Text> body) {
        this.heading = heading;
        this.body = List.copyOf(body);
    }

    public static InfoSection heading(Text heading) {
        return new InfoSection(heading, List.of());
    }

    public static InfoSection of(Text heading, List<Text> body) {
        return new InfoSection(heading, body);
    }

    public static InfoSection of(List<Text> body) {
        return new InfoSection(null, body);
    }

    public static InfoSection of(Text... body) {
        return new InfoSection(null, List.of(body));
    }

    public int width(TextRenderer font) {
        int w = heading == null ? 0 : font.getWidth(heading);
        for (Text line : body) {
            w = Math.max(w, font.getWidth(line));
        }
        return w;
    }

    public int height() {
        int h = body.size() * LINE;
        if (heading != null) {
            h += LINE + (body.isEmpty() ? 0 : HEADING_GAP);
        }
        return h;
    }

    public void draw(DrawContext context, TextRenderer font, int x, int y) {
        int cursor = y;
        if (heading != null) {
            context.drawText(font, heading, x, cursor, HEADING_COLOR, false);
            cursor += LINE + (body.isEmpty() ? 0 : HEADING_GAP);
        }
        for (Text line : body) {
            context.drawText(font, line, x, cursor, BODY_COLOR, false);
            cursor += LINE;
        }
    }
}
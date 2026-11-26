package net.kindling.monsoon.impl.client.info;

public final class TooltipBorder {
    public static final int DEFAULT_TOP = 0x505000FF;
    public static final int DEFAULT_BOTTOM = 0x5028007F;

    private static int top = DEFAULT_TOP;
    private static int bottom = DEFAULT_BOTTOM;
    private static boolean marked;

    private TooltipBorder() {
    }

    public static void mark(int topColor, int bottomColor) {
        top = topColor;
        bottom = bottomColor;
        marked = true;
    }

    public static int top() {
        return top;
    }

    public static int bottom() {
        return bottom;
    }

    public static boolean isMarked() {
        return marked;
    }

    public static void reset() {
        top = DEFAULT_TOP;
        bottom = DEFAULT_BOTTOM;
        marked = false;
    }
}
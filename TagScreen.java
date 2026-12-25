package de.buntername;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.function.IntConsumer;
import java.util.function.Supplier;

public class TagScreen extends Screen {
    private static final int[] PALETTE = {0xFFFFFF, 0xFF5555, 0xFFAA00, 0xFFFF55, 0x55FF55,
            0x55FFFF, 0x5555FF, 0xAA00AA, 0xFF55FF, 0x222222};
    private static final int SPEC_Y = 180, SPEC_W = 310;

    private final EditBox[] hexFields = new EditBox[2];
    private int target = 0; // welche Farbe das Spektrum ändert

    public TagScreen() {
        super(Component.literal("Nametag bearbeiten"));
    }

    @Override
    protected void init() {
        TagConfig c = TagConfig.INSTANCE;
        int left = width / 2 - 155, right = width / 2 + 5, y = 55;

        cycle(left, y, () -> "Form: " + c.shape, () -> c.shape = next(c.shape));
        cycle(right, y, () -> "Animation: " + c.animation, () -> c.animation = next(c.animation));
        colorRow(left, y + 24, "Farbe 1", c.color1, v -> c.color1 = v, 0);
        colorRow(right, y + 24, "Farbe 2", c.color2, v -> c.color2 = v, 1);
        cycle(left, y + 48, () -> "Tempo: " + c.speed, () -> c.speed = c.speed % 5 + 1);
        cycle(right, y + 48, () -> "Fett: " + onOff(c.bold), () -> c.bold = !c.bold);
        cycle(left, y + 72, () -> "Kursiv: " + onOff(c.italic), () -> c.italic = !c.italic);
        cycle(right, y + 72, () -> "Unterstrichen: " + onOff(c.underline), () -> c.underline = !c.underline);
        cycle(left, y + 96, () -> "Mod: " + onOff(c.enabled), () -> c.enabled = !c.enabled);
        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
                .bounds(right, y + 96, 150, 20).build());
        cycle(width / 2 - 75, SPEC_Y + specHeight() + 4, () -> "Spektrum ändert: Farbe " + (target + 1),
                () -> target = 1 - target);
    }

    private void cycle(int x, int y, Supplier<String> label, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label.get()), b -> {
            action.run();
            b.setMessage(Component.literal(label.get()));
        }).bounds(x, y, 150, 20).build());
    }

    /** Knopf zum Durchschalten der Palette plus Feld für beliebige Hex-Farben. */
    private void colorRow(int x, int y, String label, int start, IntConsumer setter, int slot) {
        EditBox hex = new EditBox(font, x + 80, y, 70, 20, Component.literal(label));
        hex.setMaxLength(6);
        hex.setValue(String.format("%06X", start));
        hex.setResponder(s -> {
            if (s.matches("[0-9a-fA-F]{6}")) setter.accept(Integer.parseInt(s, 16));
        });
        int[] index = {0};
        addRenderableWidget(Button.builder(Component.literal(label + " ▶"), b -> {
            int color = PALETTE[index[0]++ % PALETTE.length];
            hex.setValue(String.format("%06X", color));
        }).bounds(x, y, 76, 20).build());
        addRenderableWidget(hex);
        hexFields[slot] = hex;
    }

    private int specHeight() {
        return Math.max(20, Math.min(50, height - SPEC_Y - 26));
    }

    /** Waagerecht der Farbton, oben hell (Richtung Weiß), Mitte kräftig, unten dunkel. */
    private static int spectrumColor(double x, double y) {
        float saturation = (float) Math.min(1, y * 2);
        float brightness = (float) Math.min(1, 2 - y * 2);
        return java.awt.Color.HSBtoRGB((float) x, saturation, brightness) & 0xFFFFFF;
    }

    private boolean pick(double mouseX, double mouseY) {
        int x0 = width / 2 - SPEC_W / 2, h = specHeight();
        if (mouseX < x0 || mouseX >= x0 + SPEC_W || mouseY < SPEC_Y || mouseY >= SPEC_Y + h) return false;
        int color = spectrumColor((mouseX - x0) / SPEC_W, (mouseY - SPEC_Y) / h);
        hexFields[target].setValue(String.format("%06X", color));
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0 && pick(event.x(), event.y())) return true;
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (event.button() == 0 && pick(event.x(), event.y())) return true;
        return super.mouseDragged(event, dragX, dragY);
    }

    private static <E extends Enum<E>> E next(E value) {
        E[] all = value.getDeclaringClass().getEnumConstants();
        return all[(value.ordinal() + 1) % all.length];
    }

    private static String onOff(boolean b) {
        return b ? "An" : "Aus";
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(font, title, width / 2, 15, 0xFFFFFFFF);
        String name = minecraft.getUser().getName();
        graphics.centeredText(font, TagStyler.style(name), width / 2, 35, 0xFFFFFFFF);

        int x0 = width / 2 - SPEC_W / 2, h = specHeight();
        for (int x = 0; x < SPEC_W; x += 2) {
            for (int y = 0; y < h; y += 2) {
                int color = spectrumColor((double) x / SPEC_W, (double) y / h);
                graphics.fill(x0 + x, SPEC_Y + y, x0 + x + 2, Math.min(SPEC_Y + y + 2, SPEC_Y + h), 0xFF000000 | color);
            }
        }
    }

    @Override
    public void onClose() {
        TagConfig.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

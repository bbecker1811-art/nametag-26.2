package de.buntername;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.awt.Color;

/** Baut das Nametag Zeichen für Zeichen neu auf. Wird jeden Frame aufgerufen. */
public final class TagStyler {
    private TagStyler() {}

    public static Component style(String name) {
        TagConfig c = TagConfig.INSTANCE;
        String text = c.shape.left + name + c.shape.right;
        double time = System.currentTimeMillis() / 1000.0 * c.speed;
        int[] chars = text.codePoints().toArray();

        int visible = chars.length;
        if (c.animation == TagConfig.Animation.SCHREIBMASCHINE) {
            // tippt den Text und hält ihn danach kurz an
            visible = Math.min(chars.length, 1 + (int) (time * 4) % (chars.length + 8));
        }

        MutableComponent result = Component.empty();
        for (int i = 0; i < visible; i++) {
            double pos = chars.length > 1 ? (double) i / (chars.length - 1) : 0;
            int color = switch (c.animation) {
                case STATISCH, SCHREIBMASCHINE -> c.color1;
                case VERLAUF -> mix(c.color1, c.color2, pos);
                case REGENBOGEN -> Color.HSBtoRGB((float) (time * 0.25 - i * 0.07), 0.8f, 1f) & 0xFFFFFF;
                case WELLE -> mix(c.color1, c.color2, 0.5 + 0.5 * Math.sin(time * 3 - i * 0.6));
                case PULSIEREN -> mix(c.color1, c.color2, 0.5 + 0.5 * Math.sin(time * 2));
                case BLINKEN -> (long) (time * 1.5) % 2 == 0 ? c.color1 : c.color2;
            };
            Style style = Style.EMPTY.withColor(color)
                    .withBold(c.bold).withItalic(c.italic).withUnderlined(c.underline);
            result.append(Component.literal(new String(chars, i, 1)).setStyle(style));
        }
        return result;
    }

    private static int mix(int a, int b, double t) {
        int r = (int) ((a >> 16 & 255) + ((b >> 16 & 255) - (a >> 16 & 255)) * t);
        int g = (int) ((a >> 8 & 255) + ((b >> 8 & 255) - (a >> 8 & 255)) * t);
        int bl = (int) ((a & 255) + ((b & 255) - (a & 255)) * t);
        return r << 16 | g << 8 | bl;
    }
}

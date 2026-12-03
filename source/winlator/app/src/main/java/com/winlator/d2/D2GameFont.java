package com.winlator.d2;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;

import java.io.IOException;







final class D2GameFont {

    static final class Img {
        final int width, height;
        final int[] argb;

        Img(int width, int height, int[] argb) {
            this.width = width;
            this.height = height;
            this.argb = argb;
        }
    }

    private final D2Sprites.Frame[] glyphs;
    private final int[] widths;
    final int height;

    private D2GameFont(D2Sprites.Frame[] glyphs, int[] widths) {
        this.glyphs = glyphs;
        this.widths = widths;
        int h = 0;
        for (D2Sprites.Frame g : glyphs) if (g != null) h = Math.max(h, g.height);
        height = h;
    }


    static D2GameFont load(D2Sprites sprites, String name) throws IOException {
        D2Sprites.Frame[] glyphs = sprites.dc6("data\\local\\font\\latin\\" + name + ".dc6");
        if (glyphs == null || glyphs.length < 256) return null;
        byte[] tbl = sprites.read("data\\local\\font\\latin\\" + name + ".tbl");
        int[] widths = new int[256];
        for (int i = 0; i < 256; i++) {
            widths[i] = tbl != null && tbl.length >= 12 + 14 * 256 ? tbl[12 + i * 14 + 3] & 0xFF : glyphs[i].width;
        }
        return new D2GameFont(glyphs, widths);
    }


    private static boolean hasUnicode(String text) {
        if (text == null) return false;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) > 0xFF) return true;
        }
        return false;
    }

    private Paint unicodePaint(int rgb, int gainPercent) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTypeface(height >= 14 || rgb == STONE_RGB ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        p.setTextSize(Math.max(11f, height * 0.88f));
        if (rgb == STONE_RGB) {
            p.setColor(0xFF1A1815);
            return p;
        }
        int r = Math.min(255, ((rgb >> 16) & 0xFF) * gainPercent / 100);
        int g = Math.min(255, ((rgb >> 8) & 0xFF) * gainPercent / 100);
        int b = Math.min(255, (rgb & 0xFF) * gainPercent / 100);
        p.setColor(0xFF000000 | (r << 16) | (g << 8) | b);
        return p;
    }

    int width(String text) {
        if (hasUnicode(text)) {
            return Math.max(1, (int) Math.ceil(unicodePaint(0xFFFFFF, 100).measureText(text)) + 2);
        }
        return D2FontText.width(widths, text);
    }






    static final int STONE_RGB = 0x696969;





    Img render(String text, int rgb) {
        return render(text, rgb, 100);
    }





    Img render(String text, int rgb, int gainPercent) {
        if (hasUnicode(text)) {
            int w = Math.max(1, width(text)), h = Math.max(1, height);
            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(bmp);
            Paint p = unicodePaint(rgb, gainPercent);
            Paint.FontMetrics fm = p.getFontMetrics();
            float y = (h - (fm.ascent + fm.descent)) * 0.5f;
            if (rgb != STONE_RGB) {
                Paint shadow = new Paint(p);
                shadow.setColor(0xD0000000);
                c.drawText(text, 2f, y + 1f, shadow);
            }
            c.drawText(text, 1f, y, p);
            int[] out = new int[w * h];
            bmp.getPixels(out, 0, w, 0, 0, w, h);
            bmp.recycle();
            return new Img(w, h, out);
        }
        text = D2FontText.map(text);
        int w = Math.max(1, width(text)), h = Math.max(1, height);
        int[] out = new int[w * h];
        int cr = rgb >> 16 & 0xFF, cg = rgb >> 8 & 0xFF, cb = rgb & 0xFF;
        int x = 0;
        for (int i = 0; i < text.length(); i++) {
            int c = text.charAt(i);
            D2Sprites.Frame g = glyphs[c];
            for (int gy = 0; g != null && gy < g.height && gy < h; gy++) {
                for (int gx = 0; gx < g.width && x + gx < w; gx++) {
                    int p = g.argb[gy * g.width + gx];
                    if (p == 0 || x + gx < 0) continue;
                    int lum = Math.max(p >> 16 & 0xFF, Math.max(p >> 8 & 0xFF, p & 0xFF));
                    int lit = Math.min(255, lum * gainPercent / 100);
                    int r = cr * lit / 255, gg = cg * lit / 255, b = cb * lit / 255;
                    out[(gy) * w + x + gx] = 0xFF000000 | r << 16 | gg << 8 | b;
                }
            }
            x += widths[c];
        }
        return new Img(w, h, out);
    }


    static int[] inkRows(Img img) {
        int first = -1, last = -1;
        for (int y = 0; y < img.height; y++) {
            for (int x = 0; x < img.width; x++) {
                int p = img.argb[y * img.width + x];
                if ((p >>> 24) == 0 || Math.max(p >> 16 & 0xFF, Math.max(p >> 8 & 0xFF, p & 0xFF)) < 48) continue;
                if (first < 0) first = y;
                last = y;
                break;
            }
        }
        return first < 0 ? new int[]{0, img.height} : new int[]{first, last + 1};
    }


    java.util.List<String> wrap(String text, float maxWidth) {
        java.util.List<String> out = new java.util.ArrayList<>();
        for (String paragraph : text.split("\n")) {
            if (hasUnicode(paragraph)) {
                StringBuilder line = new StringBuilder();
                for (int i = 0; i < paragraph.length(); i++) {
                    char ch = paragraph.charAt(i);
                    String next = line.toString() + ch;
                    if (line.length() > 0 && width(next) > maxWidth) {
                        out.add(line.toString());
                        line = new StringBuilder();
                    }
                    line.append(ch);
                }
                out.add(line.toString());
                continue;
            }
            StringBuilder line = new StringBuilder();
            for (String word : paragraph.split(" ")) {
                String next = line.length() == 0 ? word : line + " " + word;
                if (line.length() > 0 && width(next) > maxWidth) {
                    out.add(line.toString());
                    line = new StringBuilder(word);
                }
                else line = new StringBuilder(next);
            }
            out.add(line.toString());
        }
        return out;
    }


    static D2GameFont of(D2Sprites.Frame[] glyphs, int[] widths) {
        return new D2GameFont(glyphs, widths);
    }
}

package bioshock.game;

import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;

// $SF: renamed from: z
public class BitmapFont {
    // $SF: renamed from: nO
    private static char[] scratchChars;
    // $SF: renamed from: nP
    private Font fallbackFont;
    // $SF: renamed from: nQ
    private int options;
    // $SF: renamed from: nR
    private boolean colorOverrideEnabled;
    // $SF: renamed from: nS
    private int textColor;
    // $SF: renamed from: nT
    private SpriteFrame[] glyphs;
    // $SF: renamed from: nU
    private int transform;
    // $SF: renamed from: nV
    private IntObjectHashMap glyphCache;

    public BitmapFont() {
        this.fallbackFont = Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_MEDIUM);
        this.options = 1;
    }

    // $SF: renamed from: a
    public void setGlyphs(SpriteFrame[] glyphs) {
        this.glyphs = glyphs;
        if (this.glyphs == null || glyphs[3].fontMetric != 255) {
            return;
        }
        glyphs[3].fontMetric = 0;
        short v0 = 0;
        for (int i = 0; i < glyphs.length; i++) {
            SpriteFrame v1 = glyphs[i];
            v0 += (v1.offsetX << 8) + (v1.offsetY & 0xff);
            v1.offsetX = v1.characterCode;
            v1.offsetY = v1.characterCodeHighByte;
            v1.characterCode = v0;
        }
    }

    // $SF: renamed from: a
    public SpriteFrame getGlyph(char ch) {
        SpriteFrame v0 = null;
        if (this.glyphs == null) {
            return v0;
        }
        if (this.glyphCache != null) {
            v0 = (SpriteFrame) this.glyphCache.get(ch);
        }
        if (v0 != null) {
            return v0;
        }

        int v1 = this.glyphs.length - 1;
        int v2 = 0;

        while (v2 <= v1) {
            int v3 = (v2 + v1) >> 1;
            char v4 = (char) this.glyphs[v3].characterCode;

            if (v4 < ch) {
                v2 = v3 + 1;
            } else if (v4 > ch) {
                v1 = v3 - 1;
            } else {
                return this.glyphs[v3];
            }
        }

        return v0;
    }

    public int getBaselinePosition() {
        short v0 = 0;
        int v1;

        if (this.glyphs != null) {
            v1 = this.glyphs[1].fontMetric;
        } else if (this.fallbackFont == null) {
            v1 = v0;
        } else {
            v1 = this.fallbackFont.getBaselinePosition();
        }

        return v1;
    }

    public int getHeight() {
        short v0 = 0;
        int v1;

        if (this.glyphs != null) {
            v1 = this.glyphs[0].fontMetric;
        } else if (this.fallbackFont == null) {
            v1 = v0;
        } else {
            v1 = this.fallbackFont.getHeight();
        }

        return v1;
    }

    // $SF: renamed from: b
    public int charWidth(char ch) {
        this.ensureScratchCapacity(1);
        scratchChars[0] = ch;
        return this.charsWidth(scratchChars, 0, 1);
    }

    // $SF: renamed from: a
    public int stringWidth(String text, int offset, int length) {
        this.copyStringChars(text, offset, length);
        return this.charsWidth(scratchChars, 0, length);
    }

    // $SF: renamed from: a
    public int charsWidth(char[] chars, int offset, int length) {
        int v0 = 0;
        if (this.glyphs != null) {
            int v1 = length + offset;
            for (; offset < v1; offset++) {
                SpriteFrame v2 = this.getGlyph(chars[offset]);
                v0 += v2 == null ? this.glyphs[2].fontMetric : v2.advanceWidth;
            }

            return v0;
        }

        if (length != 0 && this.fallbackFont != null) {
            v0 = this.fallbackFont.charsWidth(chars, offset, length);
        }
        return v0;
    }

    // $SF: renamed from: a
    private int getCharOffset(char[] chars, int index) {
        short v0 = 0;
        if (this.glyphs == null || index >= chars.length) {
            return v0;
        }
        SpriteFrame v1 = this.getGlyph(chars[index]);
        if (v1 != null) {
            v0 = v1.offsetX;
        }
        return v0;
    }

    // $SF: renamed from: a
    private int measureChars(char[] chars, int offset, int length, int initialOffset) {
        if (this.glyphs == null) {
            return this.charsWidth(chars, offset, length);
        }

        int v0 = length + offset;
        int v1 = 0;
        int v2 = 0;

        for (; offset < v0; offset++) {
            SpriteFrame v3 = this.getGlyph(chars[offset]);
            if (v3 != null) {
                v1 = v2 + (v3.offsetX + v3.width);
                v2 += v3.advanceWidth;
            } else {
                v2 += this.glyphs[2].fontMetric;
            }
        }

        if (initialOffset < 0) {
            v1 -= initialOffset;
        }
        return v1;
    }

    // $SF: renamed from: a
    public void drawString(Graphics g, String text, int x, int y, int anchor) {
        int v0 = text.length();
        this.copyStringChars(text, 0, v0);
        this.drawChars(g, scratchChars, 0, v0, x, y, anchor);
    }

    // $SF: renamed from: a
    public void drawString(Graphics g, StringBuffer text, int x, int y, int anchor) {
        int v0 = text.length();
        this.copyBufferChars(text, 0, v0);
        this.drawChars(g, scratchChars, 0, v0, x, y, anchor);
    }

    // $SF: renamed from: a
    public void drawChars(Graphics g, char[] chars, int offset, int length, int x, int y, int anchor) {
        int v0 = this.glyphs == null ? 0 : this.transform;
        boolean v1 = SpriteFrame.isQuarterTurn(v0);
        boolean v2 = v0 == 3 || v0 == 6;
        int v3 = 0;

        if ((anchor & 0x40) != 0) {
            v3 = this.getBaselinePosition();
        } else if ((anchor & 0x20) != 0) {
            v3 = this.getHeight();
        }

        if (v0 == 3) {
            y += v3;
        } else if (v0 == 5) {
            x += v3;
        } else if (v0 == 6) {
            x -= v3;
        } else {
            y -= v3;
        }

        if ((anchor & 9) != 0) {
            int v4 = this.measureChars(chars, offset, length, this.getCharOffset(chars, offset));
            int v5 = v4 >> (anchor & 1);

            if (v2) {
                v5 = -(v5 + (v4 & (anchor & 1)));
            }
            if (v1) {
                y -= v5;
            } else {
                x -= v5;
            }
        }

        if (this.glyphs != null) {
            int v6 = length + offset;
            for (; offset < v6; offset++) {
                SpriteFrame v7 = this.getGlyph(chars[offset]);
                short v8;

                if (v7 != null) {
                    v7.draw(g, x, y, v0);
                    v8 = v7.advanceWidth;
                } else {
                    v8 = this.glyphs[2].fontMetric;
                }

                int v9 = v2 ? -v8 : (int) v8;
                if (v1) {
                    y += v9;
                } else {
                    x += v9;
                }
            }

            return;
        }

        if (length != 0 && this.fallbackFont != null) {
            if (g.getFont() != this.fallbackFont) {
                g.setFont(this.fallbackFont);
            }
            int v10 = 0;
            if (this.colorOverrideEnabled) {
                v10 = g.getColor() & 0xffffff;
                if (v10 != this.textColor) {
                    g.setColor(this.textColor);
                }
            }

            g.drawChars(chars, offset, length, x, y, Graphics.LEFT | Graphics.TOP);
            if (this.colorOverrideEnabled && v10 != this.textColor) {
                g.setColor(v10);
            }
        }
    }

    // $SF: renamed from: ak
    private void ensureScratchCapacity(int length) {
        if (scratchChars == null || scratchChars.length < length) {
            scratchChars = new char[length];
        }
    }

    // $SF: renamed from: b
    private void copyStringChars(String text, int offset, int length) {
        this.ensureScratchCapacity(length);
        text.getChars(offset, offset + length, scratchChars, 0);
    }

    // $SF: renamed from: a
    private void copyBufferChars(StringBuffer text, int offset, int length) {
        this.ensureScratchCapacity(length);
        text.getChars(offset, offset + length, scratchChars, 0);
    }
}

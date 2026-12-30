package bioshock.game;

import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.game.Sprite;

// $SF: renamed from: ah
public final class TiledBackground {
    // $SF: renamed from: qN
    private final boolean useBackBuffer;
    // $SF: renamed from: qO
    private final int width;
    // $SF: renamed from: qP
    private final int height;
    // $SF: renamed from: qQ
    private int scrollX;
    // $SF: renamed from: qR
    private int scrollY;
    // $SF: renamed from: qS
    private Image backBuffer;
    // $SF: renamed from: qT
    private Graphics graphics;
    // $SF: renamed from: qU
    private int prevScrollX;
    // $SF: renamed from: qV
    private int prevScrollY;
    // $SF: renamed from: qW
    private boolean forceFullRedraw;
    // $SF: renamed from: qX
    private int columns;
    // $SF: renamed from: qY
    private int rows;
    // $SF: renamed from: qZ
    private short[] tiles;
    // $SF: renamed from: ra
    private char[] reservedTiles;
    // $SF: renamed from: rb
    private final boolean useExternalTileSheet;
    // $SF: renamed from: rc
    private Image tileSheet;
    // $SF: renamed from: rd
    private char[] tileSourceX;
    // $SF: renamed from: re
    private char[] tileSourceY;
    // $SF: renamed from: rf
    private int tileWidth;
    // $SF: renamed from: rg
    private int tileHeight;
    // $SF: renamed from: rh
    private boolean[] spriteFlags;
    // $SF: renamed from: ri
    private int spriteCount;
    // $SF: renamed from: rj
    private Renderable[] sprites;
    // $SF: renamed from: rk
    private int[] spritePositions;
    // $SF: renamed from: rl
    private int[] spriteSortKeys;
    // $SF: renamed from: rm
    private int maxSpriteExtent;
    // $SF: renamed from: rn
    private boolean spritesNeedSorting;
    // $SF: renamed from: ro
    private boolean sortSpritesVertically;
    // $SF: renamed from: rp
    private int[] visibleSprites;
    // $SF: renamed from: rq
    private boolean skipDrawing;

    // $SF: renamed from: B
    public static TiledBackground create(int width, int height) {
        return new TiledBackground(true, false, width, height);
    }

    private TiledBackground(boolean useBackBuffer, boolean useExternalTileSheet, int width, int height) {
        this.useBackBuffer = useBackBuffer;
        this.width = width;
        this.height = height;

        if (useBackBuffer && this.backBuffer == null) {
            this.backBuffer = Image.createImage(width, height);
            this.graphics = this.backBuffer.getGraphics();
        }

        this.useExternalTileSheet = useExternalTileSheet;
    }

    // $SF: renamed from: C
    public void setScroll(int x, int y) {
        this.scrollX = x;
        this.scrollY = y;
    }

    // $SF: renamed from: m
    public void paint(Graphics g) {
        if (this.useBackBuffer) {
            this.paintBackBuffer(g);
        }
    }

    // $SF: renamed from: n
    private void paintBackBuffer(Graphics g) {
        this.updateBackBuffer();
        this.drawBackBuffer(g);
    }

    // $SF: renamed from: o
    private void drawBackBuffer(Graphics g) {
        int v0 = this.scrollX % this.width;
        int v1 = this.scrollY % this.height;

        if (v0 == 0) {
            if (v1 == 0) {
                AppCanvas.drawImageRegion(this.backBuffer, 0, 0, this.width, this.height, g, 0, 0);
            } else {
                int v2 = this.height - v1;
                AppCanvas.drawImageRegion(this.backBuffer, 0, v1, this.width, v2, g, 0, 0);
                AppCanvas.drawImageRegion(this.backBuffer, 0, 0, this.width, v1, g, 0, v2);
            }
        } else if (v1 == 0) {
            int v3 = this.width - v0;
            AppCanvas.drawImageRegion(this.backBuffer, v0, 0, v3, this.height, g, 0, 0);
            AppCanvas.drawImageRegion(this.backBuffer, 0, 0, v0, this.height, g, v3, 0);
        } else {
            int v4 = this.height - v1;
            int v5 = this.width - v0;

            AppCanvas.drawImageRegion(this.backBuffer, v0, v1, v5, v4, g, 0, 0);
            AppCanvas.drawImageRegion(this.backBuffer, 0, v1, v0, v4, g, v5, 0);
            AppCanvas.drawImageRegion(this.backBuffer, v0, 0, v5, v1, g, 0, v4);
            AppCanvas.drawImageRegion(this.backBuffer, 0, 0, v0, v1, g, v5, v4);
        }
    }

    // $SF: renamed from: cQ
    private void updateBackBuffer() {
        if (this.forceFullRedraw) {
            this.forceFullRedraw = false;
            this.prevScrollX = this.scrollX - this.width;
            this.prevScrollY = this.scrollY - this.height;
        }

        if (this.prevScrollX == this.scrollX && this.prevScrollY == this.scrollY) {
            return;
        }

        int v0 = this.scrollX;
        int v1 = Math.min(this.width, Math.abs(this.prevScrollX - this.scrollX));

        if (this.prevScrollX < this.scrollX) {
            v0 += this.width - v1;
        }
        this.prevScrollX = this.scrollX;

        int v2 = this.scrollY;
        int v3 = Math.min(this.height, Math.abs(this.prevScrollY - this.scrollY));

        if (this.prevScrollY < this.scrollY) {
            v2 += this.height - v3;
        }
        this.prevScrollY = this.scrollY;

        if (v1 == this.width && v3 == this.height) {
            this.updateRegion(this.scrollX, this.scrollY, v1, v3);
        } else {
            if (v1 > 0) {
                this.updateRegion(v0, this.scrollY, v1, this.height);
            }
            if (v3 > 0) {
                this.updateRegion(this.scrollX, v2, this.width, v3);
            }
        }
    }

    // $SF: renamed from: h
    private void updateRegion(int worldX, int worldY, int regionWidth, int regionHeight) {
        int v0 = worldX % this.width;
        int v1 = worldY % this.height;
        int v2 = v0 + regionWidth - this.width;
        int v3 = v1 + regionHeight - this.height;

        if (v2 <= 0) {
            if (v3 <= 0) {
                this.drawRegion(this.graphics, worldX, worldY, v0, v1, regionWidth, regionHeight);
            } else {
                int v4 = regionHeight - v3;
                this.drawRegion(this.graphics, worldX, worldY, v0, v1, regionWidth, v4);
                this.drawRegion(this.graphics, worldX, worldY + v4, v0, 0, regionWidth, v3);
            }
        } else {
            int v5 = regionWidth - v2;
            if (v3 <= 0) {
                this.drawRegion(this.graphics, worldX, worldY, v0, v1, v5, regionHeight);
                this.drawRegion(this.graphics, worldX + v5, worldY, 0, v1, v2, regionHeight);
            } else {
                int v6 = regionHeight - v3;
                this.drawRegion(this.graphics, worldX, worldY, v0, v1, v5, v6);
                int v7 = worldY + v6;
                this.drawRegion(this.graphics, worldX, v7, v0, 0, v5, v3);
                int v8 = worldX + v5;
                this.drawRegion(this.graphics, v8, v7, 0, 0, v2, v3);
                this.drawRegion(this.graphics, v8, v7 - v6, 0, v1, v2, v6);
            }
        }
    }

    // $SF: renamed from: a
    private void drawRegion(
        Graphics g,
        int worldX,
        int worldY,
        int bufferX,
        int bufferY,
        int regionWidth,
        int regionHeight
    ) {
        if (this.skipDrawing) {
            return;
        }
        if (this.tiles != null) {
            this.drawTiles(g, worldX, worldY, bufferX, bufferY, regionWidth, regionHeight);
        }
        if (this.spriteCount > 0) {
            this.drawSprites(worldX, worldY, bufferX, bufferY, regionWidth, regionHeight, g);
        }
    }

    // $SF: renamed from: b
    private void drawTiles(
        Graphics g,
        int worldX,
        int worldY,
        int bufferX,
        int bufferY,
        int regionWidth,
        int regionHeight
    ) {
        int v0 = (worldX + regionWidth - 1) / this.tileWidth;
        int v1 = v0 - worldX / this.tileWidth;
        int v2 = (worldY + regionHeight - 1) / this.tileHeight;

        v0 += v2 * this.columns;
        v2 -= worldY / this.tileHeight;

        int v3 = worldX % this.tileWidth;
        int v4 = worldY % this.tileHeight;
        int v5 = -(v3 + regionWidth) % this.tileWidth;

        if (v5 < 0) {
            v5 += this.tileWidth;
        }
        int v6 = -(v4 + regionHeight) % this.tileHeight;
        if (v6 < 0) {
            v6 += this.tileHeight;
        }

        int v7 = bufferX - v3 + this.tileWidth * v1;
        int v8 = bufferY - v4 + this.tileHeight * v2;

        for (int i = v2; i >= 0; i--) {
            for (int j = v1; j >= 0; j--) {
                int v9 = this.tiles[v0--] & 0xfff;
                if (v9 > 0) {
                    v9--;

                    int v10 = j == 0 ? v3 : 0;
                    int v11 = j == v1 ? v5 : 0;
                    int v12 = i == 0 ? v4 : 0;
                    int v13 = i == v2 ? v6 : 0;

                    if (!this.useExternalTileSheet) {
                        g.drawRegion(
                            this.tileSheet,
                            this.tileSourceX[v9] + v10,
                            this.tileSourceY[v9] + v12,
                            this.tileWidth - v10 - v11,
                            this.tileHeight - v12 - v13,
                            Sprite.TRANS_NONE,
                            v7 + v10,
                            v8 + v12,
                            Graphics.LEFT | Graphics.TOP
                        );
                    }
                }

                v7 -= this.tileWidth;
            }

            v0 += 1 + v1 - this.columns;
            v7 += this.tileWidth * (v1 + 1);
            v8 -= this.tileHeight;
        }
    }

    // $SF: renamed from: a
    public void initTiles(int columns, int rows, Image sheet, int tileWidth, int tileHeight) {
        this.clear();
        this.columns = columns;
        this.rows = rows;
        this.tiles = new short[columns * rows];
        this.reservedTiles = new char[0];
        this.tileWidth = tileWidth;
        this.tileHeight = tileHeight;

        int v0 = sheet.getWidth();
        int v1 = sheet.getHeight();
        int v2 = v0 / this.tileWidth * (v1 / this.tileHeight);

        v0 -= this.tileWidth;
        v1 -= this.tileHeight;

        if (!this.useExternalTileSheet) {
            this.tileSheet = sheet;
            this.tileSourceX = new char[v2];
            this.tileSourceY = new char[v2];
            int v3 = 0;
            for (int i = 0; i <= v1; i += this.tileHeight) {
                int v4 = 0;
                while (v4 <= v0) {
                    this.tileSourceX[v3] = (char) v4;
                    this.tileSourceY[v3] = (char) i;
                    v4 += this.tileWidth;
                    v3++;
                }
            }
        }

        this.spriteFlags = new boolean[0];
    }

    // $SF: renamed from: cR
    public void clear() {
        this.tiles = null;

        if (!this.useExternalTileSheet) {
            this.tileSheet = null;
            this.tileSourceX = null;
            this.tileSourceY = null;
        }

        this.spriteFlags = null;
    }

    // $SF: renamed from: i
    public void setTile(int column, int row, int tileId) {
        this.tiles[row * this.columns + column] = (short) tileId;
        this.forceFullRedraw = true;
    }

    // $SF: renamed from: D
    public int getTile(int column, int row) {
        return this.tiles[row * this.columns + column];
    }

    // $SF: renamed from: g
    public void initSprites(int count, boolean vertical) {
        this.spriteCount = 0;
        this.sprites = null;
        this.spritePositions = null;
        this.spriteSortKeys = null;
        this.maxSpriteExtent = 0;
        this.spritesNeedSorting = true;
        this.visibleSprites = null;
        this.forceFullRedraw = true;
        if (count <= 0) {
            return;
        }
        this.sortSpritesVertically = vertical;
        this.sprites = new Renderable[count];
        this.spritePositions = new int[count];
        this.spriteSortKeys = new int[count];
        this.visibleSprites = new int[count];
    }

    // $SF: renamed from: a
    public void addSprite(Renderable sprite, int x, int y, int transform) {
        this.sprites[this.spriteCount] = sprite;

        int v0 = x + sprite.getOffsetX(transform);
        int v1 = y + sprite.getOffsetY(transform);

        this.spritePositions[this.spriteCount] = (v0 << 17) | (v1 << 17 >>> 15) | transform;
        this.spriteSortKeys[this.spriteCount] = ((this.sortSpritesVertically ? v1 : v0) << 16) | this.spriteCount;
        this.maxSpriteExtent = Math.max(
            this.maxSpriteExtent,
            this.sortSpritesVertically ? sprite.getHeight(transform) : sprite.getWidth(transform)
        );
        this.spriteCount++;
    }

    // $SF: renamed from: a
    private void drawSprites(
        int worldX,
        int worldY,
        int bufferX,
        int bufferY,
        int regionWidth,
        int regionHeight,
        Graphics g
    ) {
        int v0 = g.getClipX();
        int v1 = g.getClipY();
        int v2 = g.getClipWidth();
        int v3 = g.getClipHeight();

        g.setClip(bufferX, bufferY, regionWidth, regionHeight);

        if (this.spritesNeedSorting) {
            AppCanvas.sortIntArray(this.spriteSortKeys, this.spriteCount);
            this.spritesNeedSorting = false;
        }

        int v4 = regionWidth + worldX;
        int v5 = regionHeight + worldY;
        int v6 = this.sortSpritesVertically ? v5 : v4;
        int v7 = ((this.sortSpritesVertically ? worldY : worldX) - this.maxSpriteExtent) << 16;
        int v8 = AppCanvas.binarySearch(this.spriteSortKeys, this.spriteCount - 1, v7);
        int v9 = 0;

        for (; v8 < this.spriteCount; v8++) {
            int v10 = this.spriteSortKeys[v8];
            if (v10 >> 16 >= v6) {
                break;
            }
            v10 &= 0xffff;

            int v11 = this.spritePositions[v10];
            int v12 = v11 >> 17;

            v11 = (short) (v11 >> 1) >> 1;
            if (v12 >= v4 || v11 >= v5) {
                continue;
            }

            Renderable v13 = this.sprites[v10];
            int v14 = this.spritePositions[v10] & 3;

            if (worldX < v12 + v13.getWidth(v14) && worldY < v11 + v13.getHeight(v14)) {
                this.visibleSprites[v9] = v10;
                v9++;
            }
        }

        AppCanvas.sortIntArray(this.visibleSprites, v9);

        int v15 = worldX - bufferX;
        int v16 = worldY - bufferY;

        for (int i = 0; i < v9; i++) {
            int v17 = this.visibleSprites[i];
            Renderable v18 = this.sprites[v17];
            int v19 = this.spritePositions[v17];
            int v20 = v19 & 3;

            v18.draw(
                g,
                (v19 >> 17) - v18.getOffsetX(v20) - v15,
                ((short) (v19 >> 1) >> 1) - v18.getOffsetY(v20) - v16,
                v20
            );
        }

        g.setClip(v0, v1, v2, v3);
    }
}

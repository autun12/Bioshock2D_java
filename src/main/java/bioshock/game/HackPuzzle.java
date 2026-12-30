package bioshock.game;

import javax.microedition.lcdui.Graphics;

// $SF: renamed from: j
public class HackPuzzle implements SineTable, SpriteSizeTable, TileLinkTable, DirectionsAndOffsets, ShapeOffsets, ActorSizeTable, ActorStats {
    // $SF: renamed from: ky
    public GameCanvas game;
    // $SF: renamed from: kz
    public SpriteFrame[] spriteFrames;
    // $SF: renamed from: kA
    public Room room;
    // $SF: renamed from: kB
    public static int[][] cells;
    // $SF: renamed from: kC
    public static byte[][] flowStates;
    // $SF: renamed from: kD
    public static byte[] remainingTileCounts;
    // $SF: renamed from: kE
    public static int heldTile;
    // $SF: renamed from: kF
    public byte difficulty;
    // $SF: renamed from: kG
    public byte maxTileType;
    // $SF: renamed from: kH
    public byte[] shufflePool;
    // $SF: renamed from: kI
    public int remainingCells;
    public int index;
    // $SF: renamed from: kJ
    public byte tileTypeIndex;
    // $SF: renamed from: kK
    public byte entrySide;
    // $SF: renamed from: kL
    public byte entryLane;
    // $SF: renamed from: kM
    public byte exitSide;
    // $SF: renamed from: kN
    public byte exitLane;
    // $SF: renamed from: kO
    public byte flowRow;
    // $SF: renamed from: kP
    public byte flowColumn;
    // $SF: renamed from: kQ
    public int flowProgress;
    // $SF: renamed from: kR
    public int flowStartTimer;
    // $SF: renamed from: kS
    public int flowPressure;
    // $SF: renamed from: kT
    public int cursorRow;
    // $SF: renamed from: kU
    public int cursorColumn;
    // $SF: renamed from: kV
    public byte flowDirection;
    // $SF: renamed from: kW
    public byte flowFailed;
    // $SF: renamed from: kX
    public byte failureFrame;
    // $SF: renamed from: kY
    public int failureFrameTimer;
    // $SF: renamed from: kZ
    public int flowTileType;
    // $SF: renamed from: la
    public byte fastFlow;
    // $SF: renamed from: lb
    public int[] blockedTileData;

    public HackPuzzle(GameCanvas canvas) {
        this.difficulty = 0;
        this.maxTileType = 5;
        this.remainingCells = 36;
        this.index = -1;
        this.tileTypeIndex = 0;
        this.entrySide = 0;
        this.entryLane = 0;
        this.exitSide = 0;
        this.exitLane = 0;
        this.flowRow = 0;
        this.flowColumn = 0;
        this.flowProgress = 0;
        this.flowStartTimer = 0;
        this.flowPressure = 0;
        this.cursorRow = 0;
        this.cursorColumn = 0;
        this.flowDirection = 0;
        this.flowFailed = 0;
        this.failureFrame = 0;
        this.failureFrameTimer = 0;
        this.flowTileType = 0;
        this.fastFlow = 0;
        this.blockedTileData = new int[4];
        this.spriteFrames = ResourceLoader.loadFrames(7170);
        this.game = canvas;
        this.room = canvas.room;
    }

    // $SF: renamed from: bq
    public void reset() {
        this.remainingCells = 36;
        this.index = -1;
        this.entrySide = 0;
        this.entryLane = 0;
        this.exitSide = 0;
        this.exitLane = 0;
        this.flowRow = 0;
        this.flowColumn = 0;
        this.flowProgress = 0;
        this.flowStartTimer = 0;
        this.flowPressure = 0;
        this.cursorRow = 0;
        this.cursorColumn = 0;
        this.flowDirection = 0;
        this.flowFailed = 0;
        this.failureFrame = 0;
        this.failureFrameTimer = 0;
        this.flowTileType = 0;
        this.fastFlow = 0;
        cells = new int[6][6];
        flowStates = new byte[6][6];
        this.shufflePool = new byte[36];
        for (byte i = 0; i < this.shufflePool.length; i++) {
            this.shufflePool[i] = i;
        }
        heldTile = 0;

        if (this.difficulty == 0) {
            this.maxTileType = 5;
            remainingTileCounts = new byte[] { 6, 6, 6, 6, 6, 6 };
        } else if (this.difficulty == 1) {
            this.maxTileType = 7;
            remainingTileCounts = new byte[] { 4, 4, 4, 4, 5, 5, 5, 5 };
        } else if (this.difficulty == 2) {
            this.maxTileType = 11;
            remainingTileCounts = new byte[] { 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 };
        }

        this.tileTypeIndex = (byte) (remainingTileCounts.length - 1);
        if (this.game.spriteGroups == null) {
            this.game.spriteGroups = new SpriteFrame[23][];
        }
        if (this.game.spriteGroups[1] == null) {
            this.game.spriteGroups[1] = ResourceLoader.loadFrames(7171);
        }
        this.game.loadResource(7168);
        this.game.setAnimation(6, 7168, 0);
        if (this.game.hackTutorialCompleted == 0) {
            this.setFixedBoard();
        } else {
            this.generateBoard();
        }
    }

    // $SF: renamed from: br
    public void setFixedBoard() {
        this.generateBoard();

        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 6; j++) {
                flowStates[i][j] = 0;
            }
        }

        cells[0][0] = HackCell.HIDDEN_ELBOW_RIGHT_BOTTOM;
        cells[0][1] = HackCell.HIDDEN_VERTICAL;
        cells[0][2] = HackCell.HIDDEN_ELBOW_LEFT_BOTTOM;
        cells[0][3] = HackCell.HIDDEN_ELBOW_RIGHT_BOTTOM;
        cells[0][4] = HackCell.HIDDEN_ELBOW_LEFT_BOTTOM;
        cells[0][5] = HackCell.HIDDEN_ELBOW_RIGHT_TOP;
        cells[1][0] = HackCell.HIDDEN_ELBOW_RIGHT_TOP;
        cells[1][1] = HackCell.HIDDEN_ELBOW_LEFT_BOTTOM;
        cells[1][2] = HackCell.HIDDEN_VERTICAL;
        cells[1][3] = HackCell.HIDDEN_ELBOW_LEFT_BOTTOM;
        cells[1][4] = HackCell.HIDDEN_ELBOW_RIGHT_BOTTOM;
        cells[1][5] = HackCell.HIDDEN_ELBOW_LEFT_BOTTOM;
        cells[2][0] = HackCell.HIDDEN_ELBOW_LEFT_TOP;
        cells[2][1] = HackCell.HIDDEN_ELBOW_RIGHT_BOTTOM;
        cells[2][2] = HackCell.HIDDEN_ELBOW_LEFT_TOP;
        cells[2][3] = HackCell.HIDDEN_ELBOW_RIGHT_TOP;
        cells[2][4] = HackCell.HIDDEN_ELBOW_RIGHT_TOP;
        cells[2][5] = HackCell.HIDDEN_VERTICAL;
        cells[3][0] = HackCell.HORIZONTAL;
        cells[3][1] = HackCell.ELBOW_LEFT_BOTTOM;
        cells[3][2] = HackCell.HIDDEN_HORIZONTAL;
        cells[3][3] = HackCell.HIDDEN_ELBOW_RIGHT_BOTTOM;
        cells[3][4] = HackCell.HIDDEN_VERTICAL;
        cells[3][5] = HackCell.HIDDEN_ELBOW_LEFT_BOTTOM;
        cells[4][0] = HackCell.HIDDEN_HORIZONTAL;
        cells[4][1] = HackCell.VERTICAL;
        cells[4][2] = HackCell.HIDDEN_VERTICAL;
        cells[4][3] = HackCell.HIDDEN_ELBOW_RIGHT_TOP;
        cells[4][4] = HackCell.HIDDEN_ELBOW_LEFT_TOP;
        cells[4][5] = HackCell.HIDDEN_ELBOW_RIGHT_BOTTOM;
        cells[5][0] = HackCell.HORIZONTAL;
        cells[5][1] = HackCell.ELBOW_LEFT_TOP;
        cells[5][2] = HackCell.HIDDEN_ELBOW_LEFT_TOP;
        cells[5][3] = HackCell.HIDDEN_ELBOW_LEFT_BOTTOM;
        cells[5][4] = HackCell.HIDDEN_ELBOW_RIGHT_BOTTOM;
        cells[5][5] = HackCell.HIDDEN_ELBOW_RIGHT_TOP;
        this.entrySide = 0;
        this.exitSide = 3;
        this.entryLane = 3;
        this.exitLane = 3;
        this.flowDirection = 0;
        this.flowRow = 3;
        this.flowColumn = 0;
        this.difficulty = 0;
        heldTile = 2;
    }

    // $SF: renamed from: bs
    public void placeRandomTile() {
        byte v0 = this.game.nextRandomByte(0, this.remainingCells - 1);
        byte v1 = this.shufflePool[v0];
        byte v2 = this.tileTypeIndex;
        byte v3;

        if (remainingTileCounts[this.tileTypeIndex] > 0) {
            v3 = this.tileTypeIndex;
        } else {
            this.tileTypeIndex--;
            v3 = this.tileTypeIndex;
        }

        remainingTileCounts[this.tileTypeIndex]--;
        cells[v1 / 6][v1 % 6] = v3;
        if (v0 != this.remainingCells - 1) {
            this.shufflePool[v0] = this.shufflePool[this.remainingCells - 1];
        }
        this.remainingCells--;
    }

    // $SF: renamed from: bt
    public void generateBoard() {
        for (int i = 0; i < 36; i++) {
            this.placeRandomTile();
        }

        for (int j = 0; j < 6; j++) {
            for (int k = 0; k < 6; k++) {
                if (cells[j][k] == HackCell.BLOCKED_A && this.blockedTileData[0] == 0) {
                    this.blockedTileData[0] = j * 6 + k;
                } else if (cells[j][k] == HackCell.BLOCKED_A && this.blockedTileData[0] != 0) {
                    this.blockedTileData[1] = j * 6 + k;
                } else if (cells[j][k] == HackCell.BLOCKED_B && this.blockedTileData[2] == 0) {
                    this.blockedTileData[2] = j * 6 + k;
                } else if (cells[j][k] == HackCell.BLOCKED_B && this.blockedTileData[2] != 0) {
                    this.blockedTileData[3] = j * 6 + k;
                }

                cells[j][k] += 2000;
                flowStates[j][k] = 0;
            }
        }

        this.shufflePool = new byte[4];
        for (byte index2 = 0; index2 < this.shufflePool.length; index2++) {
            this.shufflePool[index2] = index2;
        }
        byte v0 = this.game.nextRandomByte(0, 3);
        this.entrySide = this.shufflePool[v0];
        this.shufflePool[v0] = this.shufflePool[this.shufflePool.length - 1];
        byte v1 = this.game.nextRandomByte(0, 2);
        this.exitSide = this.shufflePool[v1];
        this.shufflePool = new byte[6];
        for (byte index3 = 0; index3 < this.shufflePool.length; index3++) {
            this.shufflePool[index3] = index3;
        }
        byte v2 = this.game.nextRandomByte(0, 5);
        this.entryLane = this.shufflePool[v2];
        this.shufflePool[v2] = this.shufflePool[this.shufflePool.length - 1];
        byte v3 = this.game.nextRandomByte(0, 4);
        this.exitLane = this.shufflePool[v3];
        this.flowDirection = this.entrySide;

        if (this.entrySide == 0) {
            this.flowRow = this.entryLane;
            this.flowColumn = 0;
        } else if (this.entrySide == 1) {
            this.flowRow = this.entryLane;
            this.flowColumn = 5;
        } else if (this.entrySide == 2) {
            this.flowRow = 0;
            this.flowColumn = this.entryLane;
        } else if (this.entrySide == 3) {
            this.flowRow = 5;
            this.flowColumn = this.entryLane;
        }

        int v4 = 1;
        if (this.entrySide == 0) {
            cells[this.flowRow][this.flowColumn] = this.game.nextRandomByte(1, 3);
        } else if (this.entrySide == 1) {
            byte v5 = this.game.nextRandomByte(1, 3);
            cells[this.flowRow][this.flowColumn] =
                v5 == 1 ? HackCell.HORIZONTAL : v5 == 2 ? HackCell.ELBOW_RIGHT_TOP : HackCell.ELBOW_RIGHT_BOTTOM;
        } else if (this.entrySide == 2) {
            byte v6 = this.game.nextRandomByte(1, 3);
            cells[this.flowRow][this.flowColumn] =
                v6 == 1 ? HackCell.VERTICAL : v6 == 2 ? HackCell.ELBOW_LEFT_TOP : HackCell.ELBOW_RIGHT_TOP;
        } else if (this.entrySide == 3) {
            byte v7 = this.game.nextRandomByte(1, 3);
            cells[this.flowRow][this.flowColumn] =
                v7 == 1 ? HackCell.VERTICAL : v7 == 2 ? HackCell.ELBOW_LEFT_BOTTOM : HackCell.ELBOW_RIGHT_BOTTOM;
        }

        if (this.exitSide == 0) {
            cells[this.exitLane][0] = 2000 + this.game.nextRandomByte(0, 5);
        } else if (this.exitSide == 1) {
            cells[this.exitLane][5] = 2000 + this.game.nextRandomByte(0, 5);
        } else if (this.exitSide == 2) {
            cells[0][this.exitLane] = 2000 + this.game.nextRandomByte(0, 5);
        } else if (this.exitSide == 3) {
            cells[5][this.exitLane] = 2000 + this.game.nextRandomByte(0, 5);
        }

        for (int index4 = this.flowRow - 1; index4 > 0; index4--) {
            if ((this.difficulty == 0 && v4 < 5)
                    || (this.difficulty == 1 && v4 < 4)
                    || (this.difficulty == 2 && v4 < 3)) {
                byte v8 = this.game.nextRandomByte(0, 5);
                cells[index4][v8] -= 2000;
                v4++;
            }
        }

        for (int index5 = this.flowRow + 1; index5 < 6; index5++) {
            if ((this.difficulty == 0 && v4 < 5)
                    || (this.difficulty == 1 && v4 < 4)
                    || (this.difficulty == 2 && v4 < 3)) {
                byte v9 = this.game.nextRandomByte(0, 5);
                cells[index5][v9] -= 2000;
                v4++;
            }
        }

        if (this.game.hasUpgrade(2, 10)) {
            this.blockedTileData[2] = 2000 + this.game.nextRandomByte(0, 5);
        }

        if (this.game.hasUpgrade(2, 11)) {
            this.blockedTileData[0] = 2000 + this.game.nextRandomByte(0, 5);
            this.blockedTileData[2] = 2000 + this.game.nextRandomByte(0, 5);
        }

        heldTile = this.game.nextRandomByte(0, this.maxTileType);
        if (heldTile == 10 || heldTile == 11) {
            heldTile = 0;
        }
    }

    // $SF: renamed from: bu
    public void updateInput() {
        if (this.game.isActionDown((byte) 2)) {
            if (this.cursorColumn > 0) {
                this.cursorColumn--;
            } else {
                this.cursorColumn = 0;
            }
        } else if (this.game.isActionDown((byte) 5)) {
            if (this.cursorColumn < 5) {
                this.cursorColumn++;
            } else {
                this.cursorColumn = 5;
            }
        } else if (this.game.isActionDown((byte) 1)) {
            if (this.cursorRow > 0) {
                this.cursorRow--;
            } else {
                this.cursorRow = 0;
            }
        } else if (this.game.isActionDown((byte) 6)) {
            if (this.cursorRow < 5) {
                this.cursorRow++;
            } else {
                this.cursorRow = 5;
            }
        } else if (this.game.isActionDown((byte) 27)) {
            if (this.flowStartTimer >= 350 && this.fastFlow == 0) {
                this.fastFlow = 1;
            }
        } else if (this.game.isActionDown((byte) 29)) {
            this.game.state = 51;
            this.game.restoreState64OnBack = true;
        } else if (this.game.isActionDown((byte) 21) || this.game.isActionDown((byte) 8)) {
            if (cells[this.cursorRow][this.cursorColumn] >= HackCell.HIDDEN_VERTICAL) {
                cells[this.cursorRow][this.cursorColumn] -= 2000;
                this.game.playSound(15);
            } else if (cells[this.cursorRow][this.cursorColumn] != HackCell.BLOCKED_A
                    && cells[this.cursorRow][this.cursorColumn] != HackCell.BLOCKED_B
                    && flowStates[this.cursorRow][this.cursorColumn] == 0) {
                int v0 = cells[this.cursorRow][this.cursorColumn];
                cells[this.cursorRow][this.cursorColumn] = heldTile;
                heldTile = v0;
                this.game.playSound(15);
            }
        }

        this.game.clearKeyStates();
    }

    // $SF: renamed from: j
    public void paint(Graphics g) {
        this.game.drawAnimationFrame(g, this.game.spriteGroups[1], 7168, 1, this.game.introEffectSpriteX, 0, 0);

        if (cells[this.cursorRow][this.cursorColumn] >= HackCell.HIDDEN_VERTICAL
                || cells[this.cursorRow][this.cursorColumn] == HackCell.BLOCKED_A
                || cells[this.cursorRow][this.cursorColumn] == HackCell.BLOCKED_B) {
            g.setColor(255, 255, 255);
            g.drawRect(241 + this.cursorColumn * 26, 48 + this.cursorRow * 26, 26, 26);
        }

        int v0 = 0;
        if (cells[this.cursorRow][this.cursorColumn] >= HackCell.HIDDEN_VERTICAL) {
            v0 = 151;
        } else {
            switch (cells[this.cursorRow][this.cursorColumn]) {
                case HackCell.VERTICAL:
                case HackCell.HORIZONTAL:
                    v0 = 145;
                    break;
                case HackCell.ELBOW_LEFT_TOP:
                case HackCell.ELBOW_LEFT_BOTTOM:
                case HackCell.ELBOW_RIGHT_TOP:
                case HackCell.ELBOW_RIGHT_BOTTOM:
                    v0 = 146;
                    break;
                case HackCell.VERTICAL_BONUS:
                case HackCell.HORIZONTAL_BONUS:
                    v0 = 147;
                    break;
                case HackCell.VERTICAL_PENALTY:
                case HackCell.HORIZONTAL_PENALTY:
                    v0 = 148;
                    break;
                case HackCell.BLOCKED_A:
                    v0 = 149;
                    break;
                case HackCell.BLOCKED_B:
                    v0 = 150;
                    break;
            }
        }

        if (v0 != 0) {
            this.game.drawScrolledWrappedText(g, v0, 120, 5, 232, 290);
        }

        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 6; j++) {
                if (cells[i][j] >= HackCell.HIDDEN_VERTICAL) {
                    this.game.drawAnimationFrame(g, this.game.spriteGroups[1], 7168, 0, 254 + j * 26, 61 + i * 26, 0);
                    continue;
                }

                if (cells[i][j] != HackCell.BLOCKED_A && cells[i][j] != HackCell.BLOCKED_B) {
                    this.game.drawAnimationFrame(
                        g,
                        this.game.spriteGroups[1],
                        7168,
                        3 + cells[i][j] * 2,
                        254 + j * 26,
                        61 + i * 26,
                        0
                    );
                }
                g.setColor(138, 242, 207);
                if (flowStates[i][j] == 2) {
                    g.fillRect(242 + j * 26, 49 + i * 26, 24, 24);
                }

                if (this.flowFailed == 1) {
                    this.game.drawAnimationFrame(
                        g,
                        this.game.spriteGroups[1],
                        7168,
                        25 + this.failureFrame,
                        254 + this.flowColumn * 26,
                        61 + this.flowRow * 26,
                        0
                    );

                    if (this.failureFrameTimer > 10) {
                        this.failureFrameTimer = 0;

                        if (this.failureFrame < 3) {
                            this.failureFrame++;
                        } else {
                            this.failureFrame = 0;
                            this.flowFailed = 0;
                            if (this.game.frontInteractableIndex >= 0
                                    && this.room.entities[this.game.frontInteractableIndex][34] != 2
                                    && this.room.entities[this.game.frontInteractableIndex][EntitySlot.TYPE] >= 13) {
                                this.room.setEntityState(this.game.frontInteractableIndex, 4);
                            }
                            this.game.state = 65;
                        }
                    } else {
                        this.failureFrameTimer++;
                    }
                } else if (i == this.flowRow && j == this.flowColumn) {
                    if (this.flowStartTimer < 350) {
                        this.flowStartTimer++;

                        if (this.flowStartTimer == 349) {
                            if (cells[this.flowRow][this.flowColumn] > HackCell.HIDDEN_VERTICAL
                                    || TileLinkTable.TILE_LINKS[cells[this.flowRow][this.flowColumn]][
                                        this.flowDirection
                                    ] == -1) {
                                this.flowFailed = 1;
                            }
                            flowStates[this.flowRow][this.flowColumn] = 1;
                        }
                    } else {
                        this.flowTileType = cells[this.flowRow][this.flowColumn];

                        if (this.fastFlow == 0 && this.flowPressure > 30) {
                            this.flowPressure = 0;
                            this.flowProgress += this.difficulty == 0 ? 1 : 2;
                        } else if (this.fastFlow == 1) {
                            this.flowPressure = 0;
                            this.flowProgress += 4;
                        } else {
                            this.flowPressure += 2;
                        }

                        if (this.flowProgress > 24) {
                            this.flowProgress = 24;
                        }

                        switch (this.flowTileType) {
                            case 0:
                            case 6:
                            case 8:
                                if (this.flowTileType == 8) {
                                    this.flowPressure -= this.difficulty != 0 ? 1 : 0;
                                } else if (this.flowTileType == 6) {
                                    this.flowPressure += this.difficulty == 0 ? 1 : 2;
                                }

                                switch (this.flowDirection) {
                                    case 2:
                                        g.fillRect(
                                            242 + this.flowColumn * 26,
                                            49 + this.flowRow * 26,
                                            24,
                                            this.flowProgress
                                        );
                                        break;
                                    case 3:
                                        g.fillRect(
                                            242 + this.flowColumn * 26,
                                            49 + this.flowRow * 26 + 25 - this.flowProgress,
                                            24,
                                            this.flowProgress
                                        );
                                        break;
                                }
                                break;
                            case 1:
                            case 7:
                            case 9:
                                if (this.flowTileType == 9) {
                                    this.flowPressure -= this.difficulty != 0 ? 1 : 0;
                                } else if (this.flowTileType == 7) {
                                    this.flowPressure += this.difficulty == 0 ? 1 : 2;
                                }

                                switch (this.flowDirection) {
                                    case 0:
                                        g.fillRect(
                                            242 + this.flowColumn * 26,
                                            49 + this.flowRow * 26,
                                            this.flowProgress,
                                            24
                                        );
                                        break;
                                    case 1:
                                        g.fillRect(
                                            242 + this.flowColumn * 26 + 25 - this.flowProgress,
                                            49 + this.flowRow * 26,
                                            this.flowProgress,
                                            24
                                        );
                                        break;
                                }
                                break;
                            case 2:
                                switch (this.flowDirection) {
                                    case 0:
                                        this.game.drawAnimationFrame(
                                            g,
                                            this.game.spriteGroups[1],
                                            7168,
                                            70 + this.flowProgress * 10 / 26,
                                            254 + this.flowColumn * 26,
                                            61 + this.flowRow * 26,
                                            0
                                        );
                                        break;
                                    case 2:
                                        this.game.drawAnimationFrame(
                                            g,
                                            this.game.spriteGroups[1],
                                            7168,
                                            80 + this.flowProgress * 10 / 26,
                                            254 + this.flowColumn * 26,
                                            61 + this.flowRow * 26,
                                            2
                                        );
                                        break;
                                }
                                break;
                            case 3:
                                switch (this.flowDirection) {
                                    case 0:
                                        this.game.drawAnimationFrame(
                                            g,
                                            this.game.spriteGroups[1],
                                            7168,
                                            50 + this.flowProgress * 10 / 26,
                                            254 + this.flowColumn * 26,
                                            61 + this.flowRow * 26,
                                            0
                                        );
                                        break;
                                    case 3:
                                        this.game.drawAnimationFrame(
                                            g,
                                            this.game.spriteGroups[1],
                                            7168,
                                            60 + this.flowProgress * 10 / 26,
                                            254 + this.flowColumn * 26,
                                            61 + this.flowRow * 26,
                                            2
                                        );
                                        break;
                                }
                                break;
                            case 4:
                                switch (this.flowDirection) {
                                    case 1:
                                        this.game.drawAnimationFrame(
                                            g,
                                            this.game.spriteGroups[1],
                                            7168,
                                            70 + this.flowProgress * 10 / 26,
                                            254 + this.flowColumn * 26,
                                            61 + this.flowRow * 26,
                                            2
                                        );
                                        break;
                                    case 2:
                                        this.game.drawAnimationFrame(
                                            g,
                                            this.game.spriteGroups[1],
                                            7168,
                                            80 + this.flowProgress * 10 / 26,
                                            254 + this.flowColumn * 26,
                                            61 + this.flowRow * 26,
                                            0
                                        );
                                        break;
                                }
                                break;
                            case 5:
                                switch (this.flowDirection) {
                                    case 1:
                                        this.game.drawAnimationFrame(
                                            g,
                                            this.game.spriteGroups[1],
                                            7168,
                                            50 + this.flowProgress * 10 / 26,
                                            254 + this.flowColumn * 26,
                                            61 + this.flowRow * 26,
                                            2
                                        );
                                        break;
                                    case 3:
                                        this.game.drawAnimationFrame(
                                            g,
                                            this.game.spriteGroups[1],
                                            7168,
                                            60 + this.flowProgress * 10 / 26,
                                            254 + this.flowColumn * 26,
                                            61 + this.flowRow * 26,
                                            0
                                        );
                                        break;
                                }
                                break;
                        }

                        if (this.flowProgress >= 24) {
                            this.flowProgress = 0;
                            flowStates[this.flowRow][this.flowColumn] = 2;
                            this.flowDirection = TileLinkTable.TILE_LINKS[this.flowTileType][this.flowDirection];

                            switch (this.flowDirection) {
                                case 0:
                                    this.flowColumn++;
                                    break;
                                case 1:
                                    this.flowColumn--;
                                    break;
                                case 2:
                                    this.flowRow++;
                                    break;
                                case 3:
                                    this.flowRow--;
                                    break;
                            }

                            if ((this.exitSide == 0 && this.flowColumn == -1 && this.exitLane == this.flowRow)
                                    || (this.exitSide == 1 && this.flowColumn == 6 && this.exitLane == this.flowRow)
                                    || (this.exitSide == 2 && this.flowRow == -1 && this.exitLane == this.flowColumn)
                                    || (this.exitSide == 3 && this.flowRow == 6 && this.exitLane == this.flowColumn)) {
                                this.game.state = 66;
                            } else if (this.flowRow >= 6
                                    || this.flowColumn >= 6
                                    || this.flowRow < 0
                                    || this.flowColumn < 0
                                    || cells[this.flowRow][this.flowColumn] >= HackCell.HIDDEN_VERTICAL
                                    || TileLinkTable.TILE_LINKS[cells[this.flowRow][this.flowColumn]][
                                        this.flowDirection
                                    ] == -1) {
                                this.flowFailed = 1;
                            } else {
                                flowStates[this.flowRow][this.flowColumn] = 1;
                                this.flowTileType = cells[this.flowRow][this.flowColumn];
                            }

                            if (this.game.state == 66) {
                                this.completeHack();
                            }
                        }
                    }
                }

                if (cells[i][j] != HackCell.BLOCKED_A && cells[i][j] != HackCell.BLOCKED_B) {
                    this.game.drawAnimationFrame(
                        g,
                        this.game.spriteGroups[1],
                        7168,
                        this.cursorRow != i || this.cursorColumn != j ? 2 + cells[i][j] * 2 : 30 + cells[i][j],
                        254 + j * 26,
                        61 + i * 26,
                        0
                    );
                } else {
                    this.game.drawAnimationFrame(
                        g,
                        this.game.spriteGroups[1],
                        7168,
                        2 + cells[i][j] * 2,
                        254 + j * 26,
                        61 + i * 26,
                        0
                    );
                }
            }
        }

        this.game.drawAnimationFrame(
            g,
            this.game.spriteGroups[1],
            7168,
            2 + heldTile * 2,
            56 + this.game.introEffectSpriteX,
            259,
            0
        );
        this.game.drawAnimationFrame(
            g,
            this.game.spriteGroups[1],
            7168,
            3 + heldTile * 2,
            56 + this.game.introEffectSpriteX,
            259,
            0
        );
        if (this.entrySide < 2) {
            this.game.drawAnimationFrame(
                g,
                this.game.spriteGroups[1],
                7168,
                40 + this.entrySide,
                26 + this.entrySide * 169 + this.game.introEffectSpriteX,
                44 + this.entryLane * 26,
                0
            );
        } else {
            this.game.drawAnimationFrame(
                g,
                this.game.spriteGroups[1],
                7168,
                40 + this.entrySide,
                38 + this.entryLane * 26 + this.game.introEffectSpriteX,
                34 + (this.entrySide - 2) * 169,
                0
            );
        }
        if (this.exitSide < 2) {
            this.game.drawAnimationFrame(
                g,
                this.game.spriteGroups[1],
                7168,
                44 + this.exitSide,
                26 + this.exitSide * 172 + this.game.introEffectSpriteX,
                44 + this.exitLane * 26,
                0
            );
        } else {
            this.game.drawAnimationFrame(
                g,
                this.game.spriteGroups[1],
                7168,
                44 + this.exitSide,
                47 + this.exitLane * 26 + this.game.introEffectSpriteX,
                32 + (this.exitSide - 2) * 172,
                0
            );
        }
        this.game.drawAnimationFrame(
            g,
            this.game.spriteGroups[1],
            7168,
            48 + ((this.flowProgress >> 1) & 1),
            5,
            340,
            0
        );
    }

    // $SF: renamed from: bv
    public void completeHack() {
        this.game.hackTutorialCompleted = 1;
        this.game.overlappingTargetEntityIndex = -1;
        this.game.clearTargetSelection();
        this.game.loadOrSaveSettings((byte) 1);

        if (this.game.hasUpgrade(1, 8)) {
            this.game.increaseEve(5);
            this.game.increaseHealth(5);
        }

        if (this.game.interactionReturnMode == 0) {
            this.game.entityGrid[this.game.touchedEntityIndex][6] = -100;
            this.game.state = 66;
        } else if (this.game.interactionReturnMode == 1) {
            this.game.state = 66;
            this.game.lastPromptEntityKind = -1;
            this.game.entityGrid[this.game.touchedEntityIndex][5] = 31;
        } else if (this.game.interactionReturnMode == 2) {
            this.game.state = 66;
            if (this.game.hackedEntityIndex == this.game.frontInteractableIndex) {
                this.game.hackedEntityIndex = -1;
            }

            switch (this.room.entities[this.game.frontInteractableIndex][EntitySlot.TYPE]) {
                case 13:
                case 14:
                case 15:
                case 16:
                case 17:
                case 18:
                case 19:
                case 20:
                    this.room.entities[this.game.frontInteractableIndex][EntitySlot.STATE] = 5;
                    this.game.setEntityAnimation(
                        this.game.frontInteractableIndex,
                        this.game.getEntityStateAnimationIndex(this.game.frontInteractableIndex)
                    );
                    this.room.entities[this.game.frontInteractableIndex][34] = 1;
                    break;
                case 21:
                case 22:
                case 23:
                case 24:
                case 25:
                case 26:
                    this.room.entities[this.game.frontInteractableIndex][EntitySlot.STATE] = 7;
                    this.room.entities[this.game.frontInteractableIndex][34] = 1;
                    break;
                case 27:
                    if (GameCanvas.firstSecurityBotIndex == -1) {
                        GameCanvas.firstSecurityBotIndex = this.game.frontInteractableIndex;
                    } else if (GameCanvas.secondSecurityBotIndex == -1) {
                        GameCanvas.secondSecurityBotIndex = this.game.frontInteractableIndex;
                    }

                    GameCanvas.hackedSecurityBotCount++;

                    if (this.game.previousEntityState[this.game.frontInteractableIndex] == 8
                            || this.game.previousEntityState[this.game.frontInteractableIndex] == 9) {
                        GameCanvas.secondMachineBotCount--;
                    } else if (this.game.frontInteractableIndex != this.game.initialSecurityBotIndex) {
                        GameCanvas.firstMachineBotCount--;
                    }

                    this.game.setEntityAnimation(this.game.frontInteractableIndex, 1);
                    this.room.setEntityState(this.game.frontInteractableIndex, 6);
                    this.room.entities[this.game.frontInteractableIndex][34] = 1;
                    break;
            }

            this.game.frontInteractableIndex = -1;
            this.game.clearTargetSelection();
        }
    }
}

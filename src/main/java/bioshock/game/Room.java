package bioshock.game;

import javax.microedition.lcdui.Graphics;

// $SF: renamed from: aa
public class Room implements SineTable, SpriteSizeTable, DirectionsAndOffsets, ShapeOffsets, ActorStats {
    // $SF: renamed from: ky
    public GameCanvas game;
    // $SF: renamed from: nW
    public byte scriptedSceneCount;
    // $SF: renamed from: nX
    public boolean scriptedSceneActive;
    // $SF: renamed from: nY
    public byte scriptedScenePhase;
    // $SF: renamed from: nZ
    public int[] sideEdge1X1;
    // $SF: renamed from: oa
    public int[] sideEdge1X2;
    // $SF: renamed from: ob
    public int[] sideEdge2X1;
    // $SF: renamed from: oc
    public int[] sideEdge2X2;
    // $SF: renamed from: od
    public int[] sideEdge1Y1;
    // $SF: renamed from: oe
    public int[] sideEdge1Y2;
    // $SF: renamed from: of
    public int[] sideEdge2Y1;
    // $SF: renamed from: og
    public int[] sideEdge2Y2;
    // $SF: renamed from: oh
    public int[] edgeBoxX1;
    // $SF: renamed from: oi
    public int[] edgeBoxY1;
    // $SF: renamed from: oj
    public int[] edgeBoxX2;
    // $SF: renamed from: ok
    public int[] edgeBoxY2;
    // $SF: renamed from: ol
    public int[] stateEdgeX1;
    // $SF: renamed from: om
    public int[] stateEdgeY1;
    // $SF: renamed from: on
    public int[] stateEdgeX2;
    // $SF: renamed from: oo
    public int[] stateEdgeY2;
    // $SF: renamed from: op
    public int[] edgeX1;
    // $SF: renamed from: oq
    public int[] edgeY1;
    // $SF: renamed from: or
    public int[] edgeX2;
    // $SF: renamed from: os
    public int[] edgeY2;
    // $SF: renamed from: ot
    public int[] previousAnimationFrame;
    // $SF: renamed from: ou
    public int[] currentAnimationFrame;
    // $SF: renamed from: ov
    public short[][] zoneRecords;
    // $SF: renamed from: ow
    public byte[] zoneEntityIndices;
    // $SF: renamed from: ox
    public byte[] zoneRecordIndices;
    // $SF: renamed from: oy
    public byte[] zoneEntityKinds;
    // $SF: renamed from: oz
    public byte currentZoneSlot;
    // $SF: renamed from: oA
    public static short[][] entityWaypoints;
    // $SF: renamed from: oB
    public int[] previousEffectFrame;
    // $SF: renamed from: oC
    public int[] currentEffectFrame;
    // $SF: renamed from: oD
    public int specialEntity;
    // $SF: renamed from: oE
    public int activeEntity;
    // $SF: renamed from: oF
    public int animationId;
    // $SF: renamed from: oG
    public byte escapeStage;
    // $SF: renamed from: oH
    public short[][] entities;
    // $SF: renamed from: oI
    public int zoneRecordCount;
    // $SF: renamed from: oJ
    public int exitDistanceX;
    // $SF: renamed from: oK
    public int exitDistanceY;
    // $SF: renamed from: oL
    public boolean triggerZoneReached;
    // $SF: renamed from: oM
    public byte introPanTimer;
    // $SF: renamed from: oN
    public int introPanFrame;
    // $SF: renamed from: oO
    public int flickerCounter;
    // $SF: renamed from: oP
    public int verticalCameraOffset;
    // $SF: renamed from: oQ
    public int fixedCameraX;
    // $SF: renamed from: oR
    public int fixedCameraY;
    // $SF: renamed from: oS
    public int overlayLeft;
    // $SF: renamed from: oT
    public int overlayRightMargin;
    // $SF: renamed from: oU
    public int overlayTopMargin;
    // $SF: renamed from: oV
    public int overlayRight;
    // $SF: renamed from: oW
    public int overlayTop;
    // $SF: renamed from: oX
    public int objectX;
    // $SF: renamed from: oY
    public int objectY;
    // $SF: renamed from: oZ
    public int objectFlags;
    // $SF: renamed from: pa
    public int flickerDuration;
    // $SF: renamed from: pb
    public int zone1Timer;
    // $SF: renamed from: pc
    public boolean playerHitObject;
    // $SF: renamed from: pd
    public int zoneType3Slot;
    // $SF: renamed from: pe
    public int zoneType4Slot;

    public Room(GameCanvas canvas) {
        this.scriptedSceneCount = -1;
        this.scriptedScenePhase = 0;
        this.currentZoneSlot = 0;
        this.animationId = -1;
        this.escapeStage = 0;
        this.zoneRecordCount = -1;
        this.introPanTimer = 0;
        this.verticalCameraOffset = 120;
        this.fixedCameraX = 2364;
        this.fixedCameraY = 236;
        this.overlayLeft = this.fixedCameraX - 20;
        this.overlayRightMargin = 107;
        this.overlayTopMargin = 67;
        this.overlayRight = this.fixedCameraX + 661 - this.overlayRightMargin;
        this.overlayTop = this.fixedCameraY - this.overlayTopMargin;
        this.flickerDuration = 0;
        this.zone1Timer = 0;
        this.zoneType3Slot = -1;
        this.zoneType4Slot = -1;
        this.game = canvas;
    }

    // $SF: renamed from: al
    public boolean entitySeesPlayer(int entityIndex) {
        if ((this.scriptedSceneActive && this.entities[this.activeEntity][EntitySlot.STATE] == 32)
                || (!this.scriptedSceneActive && (this.game.viewMode == 11 || this.game.viewMode == 12))) {
            return false;
        }

        boolean v0 = false;
        int v1 = 0;
        int v2 = 0;
        int v3 = this.game.playerBounds[0] + this.game.playerBounds[2] / 2;
        int v4 = this.game.playerBounds[1] + this.game.playerBounds[3] / 2;

        if (this.entities[entityIndex][EntitySlot.TYPE] == 10
                || this.entities[entityIndex][EntitySlot.TYPE] == 11) {
            v1 = 25;
            v2 = -32;
        } else if (this.entities[entityIndex][EntitySlot.TYPE] > 0
                && this.entities[entityIndex][EntitySlot.TYPE] < 8) {
            if (this.entities[entityIndex][EntitySlot.TYPE] == 1
                    || this.entities[entityIndex][EntitySlot.TYPE] == 3
                    || this.entities[entityIndex][EntitySlot.TYPE] == 5) {
                v1 = ShapeOffsets.POINT_OFFSETS_TYPE_1_3_5[this.entities[entityIndex][EntitySlot.DIRECTION]][
                    PointSlot.X
                ];
                v2 = ShapeOffsets.POINT_OFFSETS_TYPE_1_3_5[this.entities[entityIndex][EntitySlot.DIRECTION]][
                    PointSlot.Y
                ];
            } else {
                v1 = ShapeOffsets.POINT_OFFSETS_TYPE_2_4_6_7[this.entities[entityIndex][EntitySlot.DIRECTION]][
                    PointSlot.X
                ];
                v2 = ShapeOffsets.POINT_OFFSETS_TYPE_2_4_6_7[this.entities[entityIndex][EntitySlot.DIRECTION]][
                    PointSlot.Y
                ];
            }
        } else if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
            v1 = ShapeOffsets.POINT_OFFSETS_TYPE_8[this.entities[entityIndex][EntitySlot.DIRECTION]][PointSlot.X];
            v2 = ShapeOffsets.POINT_OFFSETS_TYPE_8[this.entities[entityIndex][EntitySlot.DIRECTION]][PointSlot.Y];
        }

        if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
            v3 = this.game.playerX >> 8;
            v4 = this.game.playerY >> 8;
        } else if (this.entities[entityIndex][EntitySlot.TYPE] > 0
                || this.entities[entityIndex][EntitySlot.TYPE] <= 9) {
            v3 = this.game.playerCenterX;
            v4 = (this.game.playerY >> 8) - 10;
        }

        if (this.entities[entityIndex][EntitySlot.TYPE] <= 0) {
            this.entities[entityIndex][EntitySlot.ANGLE] = (short) this.game.calculateAngleBetweenPoints(
                this.game.playerX >> 8,
                this.game.playerY >> 8,
                this.entities[entityIndex][EntitySlot.X] + v1,
                this.entities[entityIndex][EntitySlot.Y] + v2,
                1
            );
        } else if (this.entities[entityIndex][EntitySlot.TYPE] > 0
                && this.entities[entityIndex][EntitySlot.TYPE] < 8) {
            this.entities[entityIndex][EntitySlot.ANGLE] = (short) this.game.calculateAngleBetweenPoints(
                this.game.playerCenterX,
                this.game.playerCenterY,
                this.entities[entityIndex][EntitySlot.X] + v1,
                this.entities[entityIndex][EntitySlot.Y] + v2,
                1
            );
        } else {
            this.entities[entityIndex][EntitySlot.ANGLE] = (short) this.game.calculateAngleBetweenPoints(
                this.game.playerCenterX,
                this.game.playerCenterY,
                this.entities[entityIndex][EntitySlot.X] + v1,
                this.entities[entityIndex][EntitySlot.Y] + v2,
                1
            );
        }

        switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
            case 0:
                if (this.entities[entityIndex][EntitySlot.ANGLE] <= 135
                        && this.entities[entityIndex][EntitySlot.ANGLE] >= 45
                        && !this.game.isPathBlocked(
                            this.entities[entityIndex][EntitySlot.X] + v1,
                            this.entities[entityIndex][EntitySlot.Y] + v2,
                            v3,
                            v4,
                            4,
                            1
                        )) {
                    v0 = true;
                }
                return v0;
            case 1:
                if ((this.entities[entityIndex][EntitySlot.ANGLE] >= 45
                        || this.entities[entityIndex][EntitySlot.ANGLE] < 0)
                        && (this.entities[entityIndex][EntitySlot.ANGLE] > 360
                                || this.entities[entityIndex][EntitySlot.ANGLE] <= 315)) {
                    return v0;
                }
                if (!this.game.isPathBlocked(
                    this.entities[entityIndex][EntitySlot.X] + v1,
                    this.entities[entityIndex][EntitySlot.Y] + v2,
                    v3,
                    v4,
                    4,
                    1
                )) {
                    v0 = true;
                }
                return v0;
            case 2:
                if (this.entities[entityIndex][EntitySlot.ANGLE] >= 225
                        && this.entities[entityIndex][EntitySlot.ANGLE] <= 315
                        && !this.game.isPathBlocked(
                            this.entities[entityIndex][EntitySlot.X] + v1,
                            this.entities[entityIndex][EntitySlot.Y] + v2,
                            v3,
                            v4,
                            4,
                            1
                        )) {
                    v0 = true;
                }
                return v0;
            case 3:
                if (this.entities[entityIndex][EntitySlot.ANGLE] > 135
                        && this.entities[entityIndex][EntitySlot.ANGLE] < 225
                        && !this.game.isPathBlocked(
                            this.entities[entityIndex][EntitySlot.X] + v1,
                            this.entities[entityIndex][EntitySlot.Y] + v2,
                            v3,
                            v4,
                            4,
                            1
                        )) {
                    v0 = true;
                }
                return v0;
            default:
                return v0;
        }
    }

    // $SF: renamed from: am
    public void updateEntity(int entityIndex) {
        if (this.entities[entityIndex][EntitySlot.STATE] < 0
                || this.entities[entityIndex][EntitySlot.MODE] == -1
                || this.entities[entityIndex][EntitySlot.FLAG] != 0) {
            return;
        }
        if ((this.entities[entityIndex][EntitySlot.STATE] == 4
                || this.entities[entityIndex][EntitySlot.STATE] == 7
                || this.entities[entityIndex][EntitySlot.STATE] == 9
                || this.entities[entityIndex][EntitySlot.STATE] == 3
                || this.entities[entityIndex][EntitySlot.STATE] == 6)
                && !this.scriptedSceneActive) {
            this.updateFrontEdgeBox(entityIndex);
        }
        if (this.entities[entityIndex][EntitySlot.STATE] >= 12
                && this.entities[entityIndex][EntitySlot.STATE] <= 23
                && !this.scriptedSceneActive) {
            this.updateStateEdge(entityIndex);
        }
        if (this.entities[entityIndex][EntitySlot.STATE] == 5
                || this.entities[entityIndex][EntitySlot.STATE] == 11) {
            this.updateDirectionStateEdge(entityIndex);
        }
        this.game.updateAnimation(100 + entityIndex, this.game.frameTime);

        int v0 = 0;
        int v1 = 0;

        if (this.entities[entityIndex][EntitySlot.STATE] != 10
                && this.entities[entityIndex][EntitySlot.STATE] != 11
                && this.entities[entityIndex][EntitySlot.STATE] != 28
                && this.entities[entityIndex][EntitySlot.STATE] != 31
                && this.entities[entityIndex][EntitySlot.STATE] != 32
                && this.entities[entityIndex][EntitySlot.STATE] != 34) {
            v0 = this.game.getAnchoredX(0);
            v1 = this.game.getAnchoredY(0);
            this.entities[entityIndex][EntitySlot.X] += v0;
            this.entities[entityIndex][EntitySlot.Y] += v1;

            if (this.entities[entityIndex][EntitySlot.STATE] == 9) {
                if (this.entities[entityIndex][EntitySlot.DIRECTION] == 0
                        || this.entities[entityIndex][EntitySlot.DIRECTION] == 2) {
                    this.entities[entityIndex][29] += v1;
                    this.entities[entityIndex][31] += v1;
                } else {
                    this.entities[entityIndex][28] += v0;
                    this.entities[entityIndex][30] += v0;
                }
            }

            if (this.entities[entityIndex][EntitySlot.STATE] == 7) {
                if (this.entities[entityIndex][EntitySlot.DIRECTION] == 0
                        || this.entities[entityIndex][EntitySlot.DIRECTION] == 2) {
                    this.entities[entityIndex][EntitySlot.BOX_TOP] += v1;
                    this.entities[entityIndex][EntitySlot.BOX_BOTTOM] += v1;
                } else {
                    this.entities[entityIndex][EntitySlot.BOX_LEFT] += v0;
                    this.entities[entityIndex][EntitySlot.BOX_RIGHT] += v0;
                }
            }

            if (this.entities[entityIndex][EntitySlot.STATE] == 3) {
                if (this.entities[entityIndex][EntitySlot.DIRECTION] == 3
                        || this.entities[entityIndex][EntitySlot.DIRECTION] == 1) {
                    this.entities[entityIndex][10] += v0;
                } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 0
                        || this.entities[entityIndex][EntitySlot.DIRECTION] == 2) {
                    this.entities[entityIndex][10] += v1;
                }
            }
        }

        if (this.escapeStage != 0
                && (this.entities[entityIndex][EntitySlot.KIND] == 27
                        || this.entities[entityIndex][EntitySlot.KIND] == 30)
                && this.entities[entityIndex][EntitySlot.STATE] != 36
                && this.entities[entityIndex][EntitySlot.BOX_LEFT] == -10) {
            this.entities[entityIndex][EntitySlot.BOX_LEFT] = -11;
            this.exitDistanceX = Math.abs(this.game.exitZones[19][0] - this.entities[entityIndex][EntitySlot.X]);
            this.exitDistanceY = Math.abs(this.game.exitZones[19][1] - this.entities[entityIndex][EntitySlot.Y]);
            this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
            this.setEntityState(entityIndex, 36);
            this.entities[entityIndex][10] = 0;
            this.game.setAnimation(
                100 + entityIndex,
                this.getEntityResourceId(entityIndex),
                16 + this.entities[entityIndex][EntitySlot.DIRECTION] + this.getEntityAnimationOffset(entityIndex)
            );
        }

        if (!this.scriptedSceneActive
                && this.entities[entityIndex][EntitySlot.STATE] != 0
                && this.entities[entityIndex][EntitySlot.MODE] != 1
                && this.shouldBounceBack(entityIndex)) {
            this.entities[entityIndex][EntitySlot.X] -= v0;
            this.entities[entityIndex][EntitySlot.Y] -= v1;

            if (this.entities[entityIndex][EntitySlot.DIRECTION] == 3) {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
            } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 1) {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
            } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 0) {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
            } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 2) {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
            }

            this.entities[entityIndex][10] = 0;
            this.entities[entityIndex][EntitySlot.FRAME] = 0;
            this.game.setAnimation(
                100 + entityIndex,
                this.getEntityResourceId(entityIndex),
                16 + this.entities[entityIndex][EntitySlot.DIRECTION] + this.getEntityAnimationOffset(entityIndex)
            );
            this.entities[entityIndex][EntitySlot.STATE] = 3;
        }

        switch (this.entities[entityIndex][EntitySlot.STATE]) {
            case 0:
                if (!this.scriptedSceneActive) {
                    int v2 = 0;
                    if (this.game.previousEntityState[entityIndex] != 27) {
                        this.currentAnimationFrame[entityIndex] = this.game.getCurrentFrameIndex(100 + entityIndex);

                        if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                            v2 = 98 + this.entities[entityIndex][EntitySlot.DIRECTION];
                        } else if (this.entities[entityIndex][EntitySlot.TYPE] > 0
                                && this.entities[entityIndex][EntitySlot.TYPE] < 8) {
                            v2 = 106 + this.entities[entityIndex][EntitySlot.DIRECTION];
                        } else {
                            v2 = 102 + this.entities[entityIndex][EntitySlot.DIRECTION];
                        }

                        if (this.currentAnimationFrame[entityIndex] != this.previousAnimationFrame[entityIndex]) {
                            if (this.currentAnimationFrame[entityIndex] == 0) {
                                this.game.setAnimation(350 + entityIndex, 9217, v2);
                                this.game.spawnEntityEffectWithFrame(
                                    37,
                                    this.entities[entityIndex][EntitySlot.X] << 8,
                                    this.entities[entityIndex][EntitySlot.Y] << 8,
                                    350 + entityIndex,
                                    entityIndex,
                                    v2
                                );
                            }

                            this.previousAnimationFrame[entityIndex] = this.currentAnimationFrame[entityIndex];
                        }
                    }

                    if ((this.entities[entityIndex][EntitySlot.TYPE] == 8
                            || this.entities[entityIndex][EntitySlot.TYPE] == 9)
                            && this.currentAnimationFrame[entityIndex] != this.previousAnimationFrame[entityIndex]) {
                        if (this.currentAnimationFrame[entityIndex] == 4) {
                            this.game.setAnimation(91 + entityIndex, 9217, v2);
                            this.game.spawnEntityEffectWithFrame(
                                36,
                                this.entities[entityIndex][EntitySlot.X] << 8,
                                this.entities[entityIndex][EntitySlot.Y] << 8,
                                91 + entityIndex,
                                entityIndex,
                                v2
                            );
                        }

                        this.previousAnimationFrame[entityIndex] = this.currentAnimationFrame[entityIndex];
                    }

                    if (this.entities[entityIndex][EntitySlot.MODE] == 6
                            || this.entities[entityIndex][EntitySlot.MODE] == 8) {
                        this.entities[entityIndex][EntitySlot.MODE] = 101;
                        this.currentZoneSlot = (byte) this.entities[entityIndex][35];

                        if (this.zoneEntityKinds[this.currentZoneSlot]
                            < this.zoneRecords[this.zoneRecordIndices[this.currentZoneSlot]][5]
                                + this.zoneRecords[this.zoneRecordIndices[this.currentZoneSlot]][6] - 1) {
                            this.zoneEntityKinds[this.currentZoneSlot]++;
                            this.zoneEntityIndices[this.currentZoneSlot] =
                                (byte) this.getEntityIndexByKind(this.zoneEntityKinds[this.currentZoneSlot]);
                            this.entities[this.zoneEntityIndices[this.currentZoneSlot]][EntitySlot.FLAG] = 0;
                            this.entities[this.zoneEntityIndices[this.currentZoneSlot]][EntitySlot.FRAME] = 0;

                            int v3 = (this.game.playerX >> 8)
                                - this.entities[this.zoneEntityIndices[this.currentZoneSlot]][EntitySlot.X];
                            int v4 = (this.game.playerY >> 8)
                                - this.entities[this.zoneEntityIndices[this.currentZoneSlot]][EntitySlot.Y];

                            this.entities[this.zoneEntityIndices[this.currentZoneSlot]][EntitySlot.SCREEN_X] =
                                (short) (v3
                                    + this.entities[this.zoneEntityIndices[this.currentZoneSlot]][EntitySlot.X]);
                            this.entities[this.zoneEntityIndices[this.currentZoneSlot]][EntitySlot.SCREEN_Y] =
                                (short) (v4
                                    + this.entities[this.zoneEntityIndices[this.currentZoneSlot]][EntitySlot.Y]);
                            this.entities[this.zoneEntityIndices[this.currentZoneSlot]][EntitySlot.TARGET_X] =
                                this.entities[this.zoneEntityIndices[this.currentZoneSlot]][EntitySlot.X];
                            this.entities[this.zoneEntityIndices[this.currentZoneSlot]][EntitySlot.TARGET_Y] =
                                this.entities[this.zoneEntityIndices[this.currentZoneSlot]][EntitySlot.Y];
                            this.entities[this.zoneEntityIndices[this.currentZoneSlot]][23] =
                                this.entities[this.zoneEntityIndices[this.currentZoneSlot]][EntitySlot.DIRECTION];

                            if (this.entities[this.zoneEntityIndices[this.currentZoneSlot]][EntitySlot.TYPE] == 0) {
                                this.setEntityState(this.zoneEntityIndices[this.currentZoneSlot], 4);
                                this.game.setAnimation(
                                    100 + this.zoneEntityIndices[this.currentZoneSlot],
                                    this.getEntityResourceId(this.zoneEntityIndices[this.currentZoneSlot]),
                                    16
                                        + this.entities[this.zoneEntityIndices[this.currentZoneSlot]][
                                            EntitySlot.DIRECTION
                                        ]
                                        + this.getEntityAnimationOffset(this.zoneEntityIndices[this.currentZoneSlot])
                                );
                            } else if (this.entities[this.zoneEntityIndices[this.currentZoneSlot]][EntitySlot.MODE]
                                == 6) {
                                this.setEntityState(this.zoneEntityIndices[this.currentZoneSlot], 2);
                                this.game.setAnimation(
                                    100 + this.zoneEntityIndices[this.currentZoneSlot],
                                    this.getEntityResourceId(this.zoneEntityIndices[this.currentZoneSlot]),
                                    this.entities[this.zoneEntityIndices[this.currentZoneSlot]][EntitySlot.DIRECTION]
                                        + this.getEntityAnimationOffset(this.zoneEntityIndices[this.currentZoneSlot])
                                );
                            } else if (this.entities[this.zoneEntityIndices[this.currentZoneSlot]][EntitySlot.MODE]
                                == 8) {
                                this.setEntityState(this.zoneEntityIndices[this.currentZoneSlot], 1);
                                this.game.setAnimation(
                                    100 + this.zoneEntityIndices[this.currentZoneSlot],
                                    this.getEntityResourceId(this.zoneEntityIndices[this.currentZoneSlot]),
                                    4
                                        + this.entities[this.zoneEntityIndices[this.currentZoneSlot]][
                                            EntitySlot.DIRECTION
                                        ]
                                        + this.getEntityAnimationOffset(this.zoneEntityIndices[this.currentZoneSlot])
                                );
                            }
                        } else {
                            this.zoneRecords[this.zoneRecordIndices[this.currentZoneSlot]][4] = -100;

                            if (this.game.level == 2) {
                                if (this.zoneRecords[3][4] == -100 && this.zoneRecords[4][4] == -100) {
                                    this.game.levelEffectActive = false;
                                }
                            } else if (this.game.level == 1 && this.zoneRecordIndices[this.currentZoneSlot] == 0) {
                                this.game.openScriptPopup(4, 15);
                            } else if (this.game.level == 1 && this.zoneRecordIndices[this.currentZoneSlot] == 1) {
                                this.game.tutorialHintId = 109;
                            }
                        }
                    } else if (this.entities[entityIndex][EntitySlot.MODE] == 7) {
                        if (this.game.getAnimationElapsedTime(100 + entityIndex)
                            < this.getEntityActionDuration(entityIndex)) {
                            break;
                        }
                        int v5 = this.getEntityIndexByKind(27);
                        if (this.escapeStage == 0 && this.entities[entityIndex][EntitySlot.FRAME]++ >= 20) {
                            this.setEntityState(entityIndex, 37);
                            this.entities[v5][5] = 200;
                            this.game.setAnimation(
                                100 + v5,
                                this.getEntityResourceId(v5),
                                46 + this.entities[v5][EntitySlot.DIRECTION] + this.getEntityAnimationOffset(v5)
                            );
                        }
                    } else if (this.entities[entityIndex][7] == -1
                            && this.entities[entityIndex][8] == -1
                            && this.entities[entityIndex][9] == -1
                            && this.entities[entityIndex][23] > 50
                            && (this.entities[entityIndex][7] == -1
                                    || this.entities[entityIndex][8] == -1
                                    || this.entities[entityIndex][9] == -1)) {
                        this.entities[entityIndex][23] = 0;
                    }
                } else {
                    this.game.textOpen = false;
                    if (this.entities[this.activeEntity][EntitySlot.FRAME] != 30) {
                        break;
                    }
                    this.introPanFrame = 145;
                    this.entities[this.specialEntity][10] = 50;
                    this.setEntityState(this.specialEntity, 35);
                    this.entities[this.specialEntity][EntitySlot.DIRECTION] = 2;
                    this.game.setAnimation(
                        100 + this.specialEntity,
                        this.getEntityResourceId(this.specialEntity),
                        50 + this.getEntityAnimationOffset(entityIndex)
                    );
                }
                break;
            case 1:
                this.checkEntityArrival(entityIndex);
                if (this.getDistance(
                    this.entities[entityIndex][EntitySlot.X],
                    this.entities[entityIndex][EntitySlot.Y],
                    this.game.playerX >> 8,
                    this.game.playerY >> 8
                ) > 720L
                        || ((!this.entitySeesPlayer(entityIndex)
                                || this.isSightBlockedByObject(entityIndex)
                                || !this.isEntityOnScreen(entityIndex))
                                && (this.game.isPathBlocked(
                                    this.entities[entityIndex][EntitySlot.X],
                                    this.entities[entityIndex][EntitySlot.Y],
                                    this.game.playerCenterX,
                                    this.game.playerCenterY,
                                    4,
                                    1
                                )
                                        || this.game.isPathBlocked(
                                            this.entities[entityIndex][EntitySlot.X],
                                            this.entities[entityIndex][EntitySlot.Y],
                                            this.game.playerCenterX,
                                            (this.game.playerY >> 8) - 10,
                                            4,
                                            1
                                        )
                                        || this.entitySeesPlayer(entityIndex)
                                        || this.isSightBlockedByObject(entityIndex)
                                        || this.getDistance(
                                            this.entities[entityIndex][EntitySlot.X],
                                            this.entities[entityIndex][EntitySlot.Y],
                                            this.game.playerX >> 8,
                                            this.game.playerY >> 8
                                        ) > 60L))) {
                    break;
                }

                if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                        && this.entities[entityIndex][EntitySlot.TYPE] <= 9) {
                    this.setEntityState(entityIndex, 5);
                    this.previousAnimationFrame[entityIndex] = -1;
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        this.entities[entityIndex][EntitySlot.DIRECTION] + this.getEntityAnimationOffset(entityIndex)
                    );
                } else {
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        16 + this.entities[entityIndex][EntitySlot.DIRECTION]
                            + this.getEntityAnimationOffset(entityIndex)
                    );
                    this.setEntityState(entityIndex, 4);
                    this.entities[entityIndex][EntitySlot.FRAME] = 0;
                }

                int v6 = (this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X];
                int v7 = (this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y];

                this.entities[entityIndex][EntitySlot.SCREEN_X] =
                    (short) (v6 + this.entities[entityIndex][EntitySlot.X]);
                this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                    (short) (v7 + this.entities[entityIndex][EntitySlot.Y]);
                this.entities[entityIndex][EntitySlot.TARGET_X] = this.entities[entityIndex][EntitySlot.X];
                this.entities[entityIndex][EntitySlot.TARGET_Y] = this.entities[entityIndex][EntitySlot.Y];
                this.entities[entityIndex][23] = this.entities[entityIndex][EntitySlot.DIRECTION];
                break;
            case 2:
                if (this.game.level == 1
                        && this.game.scriptedEncounterActive
                        && this.entities[entityIndex][EntitySlot.MODE] == 2) {
                    break;
                }

                if (this.scriptedSceneActive) {
                    if (entityIndex != this.specialEntity) {
                        break;
                    }
                    if (this.game.getCurrentFrameIndex(100 + entityIndex) == 7) {
                        this.entities[entityIndex][EntitySlot.Y] -= 40;
                    }

                    if (this.game.getAnimationElapsedTime(100 + entityIndex) >= 1000) {
                        this.setEntityState(entityIndex, 32);
                        this.scriptedSceneActive = false;
                    }
                } else if (this.entities[entityIndex][EntitySlot.MODE] == 7) {
                    if (!this.entitySeesPlayer(entityIndex) || !this.isEntityOnScreen(entityIndex)) {
                        break;
                    }
                    this.entities[entityIndex][EntitySlot.ANGLE] = (short) this.game.calculateAngleBetweenPoints(
                        (this.game.playerX >> 8) - 16,
                        this.game.playerY >> 8,
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        1
                    );

                    if (this.entities[entityIndex][EntitySlot.ANGLE] <= 135
                            && this.entities[entityIndex][EntitySlot.ANGLE] > 45) {
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
                    } else if (this.entities[entityIndex][EntitySlot.ANGLE] > 135
                            && this.entities[entityIndex][EntitySlot.ANGLE] <= 225) {
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                    } else if (this.entities[entityIndex][EntitySlot.ANGLE] > 225
                            && this.entities[entityIndex][EntitySlot.ANGLE] <= 315) {
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
                    } else if ((this.entities[entityIndex][EntitySlot.ANGLE] > 315
                            && this.entities[entityIndex][EntitySlot.ANGLE] <= 360)
                            || (this.entities[entityIndex][EntitySlot.ANGLE] > 0
                                    && this.entities[entityIndex][EntitySlot.ANGLE] <= 45)) {
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
                    }

                    this.setEntityState(entityIndex, 28);
                    this.entities[entityIndex][EntitySlot.SCREEN_X] =
                        (short) ((this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X]
                            + this.entities[entityIndex][EntitySlot.X]);
                    this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                        (short) ((this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y]
                            + this.entities[entityIndex][EntitySlot.Y]);
                    this.entities[entityIndex][EntitySlot.FRAME] = 0;
                } else if (this.getDistance(
                    this.entities[entityIndex][EntitySlot.X],
                    this.entities[entityIndex][EntitySlot.Y],
                    this.game.playerX >> 8,
                    this.game.playerY >> 8
                ) <= 720L) {
                    if ((!this.entitySeesPlayer(entityIndex)
                            || this.isSightBlockedByObject(entityIndex)
                            || !this.isEntityOnScreen(entityIndex))
                            && (this.game.isPathBlocked(
                                this.entities[entityIndex][EntitySlot.X],
                                this.entities[entityIndex][EntitySlot.Y],
                                this.game.playerCenterX,
                                this.game.playerCenterY,
                                4,
                                1
                            )
                                    || this.game.isPathBlocked(
                                        this.entities[entityIndex][EntitySlot.X],
                                        this.entities[entityIndex][EntitySlot.Y],
                                        this.game.playerCenterX,
                                        (this.game.playerY >> 8) - 10,
                                        4,
                                        1
                                    )
                                    || this.entitySeesPlayer(entityIndex)
                                    || this.isSightBlockedByObject(entityIndex)
                                    || this.getDistance(
                                        this.entities[entityIndex][EntitySlot.X],
                                        this.entities[entityIndex][EntitySlot.Y],
                                        this.game.playerX >> 8,
                                        this.game.playerY >> 8
                                    ) > 60L
                                    || !this.isEntityOnScreen(entityIndex))) {
                        break;
                    }

                    int v8 = (this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X];
                    int v9 = (this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y];

                    this.entities[entityIndex][EntitySlot.SCREEN_X] =
                        (short) (v8 + this.entities[entityIndex][EntitySlot.X]);
                    this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                        (short) (v9 + this.entities[entityIndex][EntitySlot.Y]);
                    this.entities[entityIndex][EntitySlot.TARGET_X] = this.entities[entityIndex][EntitySlot.X];
                    this.entities[entityIndex][EntitySlot.TARGET_Y] = this.entities[entityIndex][EntitySlot.Y];
                    this.entities[entityIndex][23] = this.entities[entityIndex][EntitySlot.DIRECTION];
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        16 + this.entities[entityIndex][EntitySlot.DIRECTION]
                            + this.getEntityAnimationOffset(entityIndex)
                    );
                    this.setEntityState(entityIndex, 4);
                    this.entities[entityIndex][EntitySlot.FRAME] = 0;
                    if (this.game.level == 1 && this.entities[entityIndex][EntitySlot.KIND] == 7) {
                        this.game.stopMusic();
                    }
                }
                break;
            case 3:
                if (this.scriptedSceneActive) {
                    if (this.entities[this.specialEntity][23] == -1
                            && this.hasSpeedAtLeast(this.specialEntity, 160)) {
                        this.setEntityState(this.specialEntity, 2);
                        this.entities[this.specialEntity][10] = 0;
                        this.game.setAnimation(
                            100 + this.specialEntity,
                            this.getEntityResourceId(this.specialEntity),
                            48 + this.getEntityAnimationOffset(this.specialEntity)
                        );
                    }
                } else {
                    if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                        if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                            this.onEntitySpotPlayer(entityIndex);
                        } else {
                            this.turnToFacePlayer(entityIndex);
                        }
                    }

                    if (this.hasSpeedAtLeast(entityIndex, 90)) {
                        if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                            this.setEntityState(entityIndex, 5);
                            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                                this.previousAnimationFrame[entityIndex] = -1;
                            }
                        } else {
                            this.turnToFacePlayer(entityIndex);
                        }

                        this.entities[entityIndex][10] = 0;
                    }

                    boolean v10 = false;
                    boolean v11 = false;

                    if (this.isBlockedPoint(
                        this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                        this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]
                    )
                            || this.isBlockedPoint(
                                this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                            )
                            || this.intersectsBlockingObject(
                                this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex],
                                this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                            )) {
                        v10 = true;
                    }
                    if (this.game.level == 1
                            && this.entities[this.game.encounterLeaderIndex][EntitySlot.MODE] != 2
                            && !this.game.scriptedEncounterActive
                            && this.game.previousEntityState[entityIndex] != 3
                            && this.isPlayerTouchingEntity(entityIndex)) {
                        v11 = true;
                    }

                    if (v11) {
                        this.entities[entityIndex][EntitySlot.X] -= this.game.getAnchoredX(0);
                        this.entities[entityIndex][EntitySlot.Y] -= this.game.getAnchoredY(0);

                        if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                            this.enterDirectionState(entityIndex);
                        } else {
                            this.entities[entityIndex][10] = 0;
                            this.turnAtObstacle(entityIndex);
                        }
                    }

                    if (v10) {
                        this.entities[entityIndex][EntitySlot.X] -= (3 * this.game.getAnchoredX(0)) >> 1;
                        this.entities[entityIndex][EntitySlot.Y] -= (3 * this.game.getAnchoredY(0)) >> 1;
                        this.turnAtObstacle(entityIndex);
                    }
                }
                break;
            case 4:
                boolean v12 = false;
                long v13 = this.game.playerDirection == 1
                    ? this.getDistance(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        (this.game.playerX >> 8) - 16,
                        this.game.playerY >> 8
                    )
                    : this.getDistance(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        this.game.playerX >> 8,
                        this.game.playerY >> 8
                    );

                if ((this.scriptedSceneActive
                        || (this.game.scriptedEncounterActive && this.entities[this.game.encounterLeaderIndex][EntitySlot.MODE] == 2)
                        || ((this.entities[entityIndex][EntitySlot.TYPE] == 0
                                || this.game.isPathBlocked(
                                    this.entities[entityIndex][EntitySlot.X],
                                    this.entities[entityIndex][EntitySlot.Y],
                                    this.game.playerCenterX,
                                    (this.game.playerY >> 8) - 10,
                                    4,
                                    1
                                ))
                                && (this.entities[entityIndex][EntitySlot.TYPE] != 0
                                        || this.game.isPathBlocked(
                                            this.entities[entityIndex][EntitySlot.X],
                                            this.entities[entityIndex][EntitySlot.Y],
                                            this.game.playerX >> 8,
                                            (this.game.playerY >> 8) - 10,
                                            4,
                                            1
                                        )))
                        || this.isSightBlockedByObject(entityIndex)
                        || v13 > this.getAttackRange(entityIndex)
                        || this.game.eve <= 0
                        || this.game.viewMode == 11
                        || this.game.viewMode == 12)
                        && (!this.scriptedSceneActive
                                || (this.game.scriptedEncounterActive
                                        && this.entities[this.game.encounterLeaderIndex][EntitySlot.MODE] == 2)
                                || this.game.isPathBlocked(
                                    this.entities[this.specialEntity][EntitySlot.X],
                                    this.entities[this.specialEntity][EntitySlot.Y],
                                    this.entities[this.activeEntity][EntitySlot.Y],
                                    this.entities[this.activeEntity][EntitySlot.Y],
                                    4,
                                    1
                                )
                                || this.isSightBlockedByObject(entityIndex)
                                || this.getDistance(
                                    this.entities[this.specialEntity][EntitySlot.X],
                                    this.entities[this.specialEntity][EntitySlot.Y],
                                    this.entities[this.activeEntity][EntitySlot.Y],
                                    this.entities[this.activeEntity][EntitySlot.Y]
                                ) > this.getAttackRange(entityIndex))) {
                    if ((this.isBlockedPoint(
                        this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                        this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]
                    )
                            || this.isBlockedPoint(
                                this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                            )
                            || this.intersectsBlockingObject(
                                this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex],
                                this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                            ))
                            && !this.scriptedSceneActive) {
                        v12 = true;
                    }

                    if (v12) {
                        this.entities[entityIndex][EntitySlot.BOX_LEFT] =
                            (short) (this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex]);
                        this.entities[entityIndex][EntitySlot.BOX_TOP] =
                            (short) (this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]);
                        this.entities[entityIndex][EntitySlot.BOX_RIGHT] =
                            (short) (this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex]);
                        this.entities[entityIndex][EntitySlot.BOX_BOTTOM] =
                            (short) (this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]);
                        this.entities[entityIndex][EntitySlot.X] -= (3 * this.game.getAnchoredX(0)) >> 1;
                        this.entities[entityIndex][EntitySlot.Y] -= (3 * this.game.getAnchoredY(0)) >> 1;

                        if (this.game.scriptedEncounterActive
                                && entityIndex == this.game.encounterLeaderIndex
                                && this.entities[this.game.encounterLeaderIndex][EntitySlot.MODE] == 2) {
                            this.entities[this.game.encounterLeaderIndex][EntitySlot.X] += 20;
                            this.entities[this.game.encounterLeaderIndex][EntitySlot.DIRECTION] = 2;
                            this.setEntityState(this.game.encounterLeaderIndex, 33);
                            this.game.setAnimation(
                                100 + this.game.encounterLeaderIndex,
                                this.getEntityResourceId(this.game.encounterLeaderIndex),
                                40 + this.entities[this.game.encounterLeaderIndex][EntitySlot.DIRECTION]
                                    + this.getEntityAnimationOffset(this.game.encounterLeaderIndex)
                            );
                        } else {
                            this.setEntityState(entityIndex, 7);
                            this.faceTarget(
                                entityIndex,
                                this.game.playerX >> 8,
                                this.game.playerY >> 8,
                                this.entities[entityIndex][EntitySlot.X],
                                this.entities[entityIndex][EntitySlot.Y],
                                (byte) 0
                            );
                        }
                        break;
                    }

                    this.chasePlayer(entityIndex);

                    if (this.scriptedSceneActive) {
                        this.entities[this.specialEntity][EntitySlot.SCREEN_X] =
                            (short) (this.entities[this.activeEntity][EntitySlot.X]
                                - this.entities[this.specialEntity][EntitySlot.X]
                                + this.entities[this.specialEntity][EntitySlot.X]);
                        this.entities[this.specialEntity][EntitySlot.SCREEN_Y] =
                            (short) (this.entities[this.activeEntity][EntitySlot.Y]
                                - this.entities[this.specialEntity][EntitySlot.Y]
                                + this.entities[this.specialEntity][EntitySlot.Y]);
                        break;
                    }

                    this.entities[entityIndex][EntitySlot.SCREEN_X] =
                        (short) ((this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X]
                            + this.entities[entityIndex][EntitySlot.X]);
                    this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                        (short) ((this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y]
                            + this.entities[entityIndex][EntitySlot.Y]);
                    if ((!this.game.isPathBlocked(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        this.game.playerCenterX,
                        this.game.playerCenterY,
                        4,
                        1
                    )
                            || !this.game.isPathBlocked(
                                this.entities[entityIndex][EntitySlot.X],
                                this.entities[entityIndex][EntitySlot.Y],
                                this.game.playerCenterX,
                                (this.game.playerY >> 8) - 10,
                                4,
                                1
                            ))
                            && !this.isSightBlockedByObject(entityIndex)) {
                        break;
                    }
                    this.entities[entityIndex][EntitySlot.FRAME]++;
                    if (this.entities[entityIndex][EntitySlot.FRAME] < 1000) {
                        break;
                    }
                    this.setEntityState(entityIndex, 6);

                    int v14 =
                        this.entities[entityIndex][EntitySlot.TARGET_X] - this.entities[entityIndex][EntitySlot.X];
                    int v15 =
                        this.entities[entityIndex][EntitySlot.TARGET_Y] - this.entities[entityIndex][EntitySlot.Y];

                    this.entities[entityIndex][EntitySlot.PATH_TARGET_X] = (short) (v14 + this.entities[entityIndex][EntitySlot.X]);
                    this.entities[entityIndex][EntitySlot.PATH_TARGET_Y] = (short) (v15 + this.entities[entityIndex][EntitySlot.Y]);
                    this.chooseFreeDirection(entityIndex);
                    this.entities[entityIndex][EntitySlot.FRAME] = 0;
                } else {
                    this.startAttack(entityIndex);
                }
                break;
            case 5:
                switch (this.entities[entityIndex][EntitySlot.TYPE]) {
                    case 0:
                        this.currentAnimationFrame[entityIndex] = this.game.getCurrentFrameIndex(100 + entityIndex);

                        if (this.currentAnimationFrame[entityIndex] != this.previousAnimationFrame[entityIndex]) {
                            if (this.currentAnimationFrame[entityIndex] == 3) {
                                this.game.setAnimation(93, 9217, 13 + this.entities[entityIndex][EntitySlot.DIRECTION]);
                                this.game.spawnEntityEffect(
                                    34,
                                    this.entities[entityIndex][EntitySlot.X] << 8,
                                    this.entities[entityIndex][EntitySlot.Y] << 8,
                                    93,
                                    entityIndex
                                );
                            }

                            this.previousAnimationFrame[entityIndex] = this.currentAnimationFrame[entityIndex];
                        }

                        if (!this.scriptedSceneActive) {
                            short[] v16 = new short[5];
                            this.game.getAnimationHitboxes(v16, 100 + entityIndex, 0);
                            v16[0] += this.entities[entityIndex][EntitySlot.X];
                            v16[1] += this.entities[entityIndex][EntitySlot.Y];

                            if (this.game.playerDirection == 1) {
                                if (v16[2] > 0
                                        && v16[3] > 0
                                        && AppCanvas.intersects(
                                            v16[0],
                                            v16[1],
                                            v16[2],
                                            v16[3],
                                            (this.game.playerX >> 8) - 16,
                                            (this.game.playerY >> 8) - 50,
                                            35,
                                            30
                                        )
                                        && this.game.viewMode != 3
                                        && this.game.viewMode != 4
                                        && !this.game.damageFlashActive) {
                                    this.game.receiveDamageFromEntity(15, entityIndex);
                                }
                            } else if (v16[2] > 0
                                    && v16[3] > 0
                                    && AppCanvas.intersects(
                                        v16[0],
                                        v16[1],
                                        v16[2],
                                        v16[3],
                                        (this.game.playerX >> 8) - 16,
                                        (this.game.playerY >> 8) - 50,
                                        35,
                                        30
                                    )
                                    && this.game.viewMode != 3
                                    && this.game.viewMode != 4
                                    && !this.game.damageFlashActive) {
                                this.game.receiveDamageFromEntity(15, entityIndex);
                            }
                        }

                        if (this.scriptedSceneActive) {
                            if (this.game.getCurrentFrameIndex(100 + this.specialEntity)
                                == this.getScriptedSceneTriggerFrame(this.specialEntity)
                                    && this.entities[this.activeEntity][EntitySlot.STATE] != 31) {
                                this.scriptedScenePhase++;
                                this.entities[this.activeEntity][EntitySlot.STATE] = 31;
                                this.game.setAnimation(
                                    100 + this.activeEntity,
                                    this.getEntityResourceId(this.activeEntity),
                                    44
                                );
                            }
                        } else if (this.game.getAnimationElapsedTime(100 + entityIndex)
                            >= this.getEntityActionDuration(entityIndex)) {
                            if (this.entities[entityIndex][EntitySlot.DIRECTION] == 0) {
                                boolean v17 = false;
                                for (int i = 0; i <= 48; i += this.game.tileWidth >> 1) {
                                    if (this.isBlockedPoint(
                                        this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                                        this.entities[entityIndex][EntitySlot.Y] + i
                                    )
                                            || this.isBlockedPoint(
                                                this.entities[entityIndex][EntitySlot.X]
                                                    + this.stateEdgeX2[entityIndex],
                                                this.entities[entityIndex][EntitySlot.Y] + i
                                            )
                                            || this.intersectsBlockingObject(
                                                this.entities[entityIndex][EntitySlot.X]
                                                    + this.stateEdgeX1[entityIndex],
                                                this.entities[entityIndex][EntitySlot.Y] + i,
                                                this.entities[entityIndex][EntitySlot.X]
                                                    + this.stateEdgeX2[entityIndex],
                                                this.entities[entityIndex][EntitySlot.Y] + i
                                            )) {
                                        v17 = true;
                                        break;
                                    }
                                }

                                if (v17) {
                                    this.trySideStep(entityIndex);
                                } else {
                                    this.enterDirectionState(entityIndex);
                                }
                            } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 1) {
                                boolean v18 = false;
                                for (int j = 0; j <= 48; j += this.game.tileWidth >> 1) {
                                    if (this.isBlockedPoint(
                                        this.entities[entityIndex][EntitySlot.X] - j,
                                        this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex]
                                    )
                                            || this.isBlockedPoint(
                                                this.entities[entityIndex][EntitySlot.X] - j,
                                                this.entities[entityIndex][EntitySlot.Y]
                                                    + this.stateEdgeY2[entityIndex]
                                            )
                                            || this.intersectsBlockingObject(
                                                this.entities[entityIndex][EntitySlot.X] - j,
                                                this.entities[entityIndex][EntitySlot.Y]
                                                    + this.stateEdgeY1[entityIndex],
                                                this.entities[entityIndex][EntitySlot.X] - j,
                                                this.entities[entityIndex][EntitySlot.Y]
                                                    + this.stateEdgeY2[entityIndex]
                                            )) {
                                        v18 = true;
                                        break;
                                    }
                                }

                                if (v18) {
                                    this.trySideStep(entityIndex);
                                } else {
                                    this.enterDirectionState(entityIndex);
                                }
                            } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 2) {
                                boolean v19 = false;
                                for (int k = 0; k <= 48; k += this.game.tileWidth >> 1) {
                                    if (this.isBlockedPoint(
                                        this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                                        this.entities[entityIndex][EntitySlot.Y] - k
                                    )
                                            || this.isBlockedPoint(
                                                this.entities[entityIndex][EntitySlot.X]
                                                    + this.stateEdgeX2[entityIndex],
                                                this.entities[entityIndex][EntitySlot.Y] - k
                                            )
                                            || this.intersectsBlockingObject(
                                                this.entities[entityIndex][EntitySlot.X]
                                                    + this.stateEdgeX1[entityIndex],
                                                this.entities[entityIndex][EntitySlot.Y] - k,
                                                this.entities[entityIndex][EntitySlot.X]
                                                    + this.stateEdgeX2[entityIndex],
                                                this.entities[entityIndex][EntitySlot.Y] - k
                                            )) {
                                        v19 = true;
                                        break;
                                    }
                                }

                                if (v19) {
                                    this.trySideStep(entityIndex);
                                } else {
                                    this.enterDirectionState(entityIndex);
                                }
                            } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 3) {
                                boolean v20 = false;
                                for (int index = 0; index <= 48; index += this.game.tileWidth >> 1) {
                                    if (this.isBlockedPoint(
                                        this.entities[entityIndex][EntitySlot.X] + index,
                                        this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex]
                                    )
                                            || this.isBlockedPoint(
                                                this.entities[entityIndex][EntitySlot.X] + index,
                                                this.entities[entityIndex][EntitySlot.Y]
                                                    + this.stateEdgeY2[entityIndex]
                                            )
                                            || this.intersectsBlockingObject(
                                                this.entities[entityIndex][EntitySlot.X] + index,
                                                this.entities[entityIndex][EntitySlot.Y]
                                                    + this.stateEdgeY1[entityIndex],
                                                this.entities[entityIndex][EntitySlot.X] + index,
                                                this.entities[entityIndex][EntitySlot.Y]
                                                    + this.stateEdgeY2[entityIndex]
                                            )) {
                                        v20 = true;
                                        break;
                                    }
                                }

                                if (v20) {
                                    this.trySideStep(entityIndex);
                                } else {
                                    this.enterDirectionState(entityIndex);
                                }
                            }
                        }
                        break;
                    case 1:
                    case 2:
                    case 3:
                    case 4:
                    case 5:
                    case 6:
                    case 7:
                        this.reactToPlayerInSight(entityIndex);
                        this.entities[entityIndex][EntitySlot.FRAME] = 0;
                        this.entities[entityIndex][EntitySlot.SCREEN_X] =
                            (short) ((this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X]
                                + this.entities[entityIndex][EntitySlot.X]);
                        this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                            (short) ((this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y]
                                + this.entities[entityIndex][EntitySlot.Y]);
                        this.entities[entityIndex][EntitySlot.FRAME] = 0;
                        break;
                    case 8:
                    case 9:
                        this.setEntityState(entityIndex, 28);
                        this.entities[entityIndex][EntitySlot.SCREEN_X] =
                            (short) ((this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X]
                                + this.entities[entityIndex][EntitySlot.X]);
                        this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                            (short) ((this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y]
                                + this.entities[entityIndex][EntitySlot.Y]);
                        this.entities[entityIndex][EntitySlot.FRAME] = 0;
                        break;
                }
                break;
            case 6:
                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                        )) {
                    this.entities[entityIndex][28] =
                        (short) (this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex]);
                    this.entities[entityIndex][29] =
                        (short) (this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]);
                    this.entities[entityIndex][30] =
                        (short) (this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex]);
                    this.entities[entityIndex][31] =
                        (short) (this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]);

                    if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                        this.entities[entityIndex][EntitySlot.X] -= 4 * (this.game.getAnchoredX(0) >> 1);
                        this.entities[entityIndex][EntitySlot.Y] -= 4 * (this.game.getAnchoredY(0) >> 1);
                    } else {
                        this.entities[entityIndex][EntitySlot.X] -= 3 * (this.game.getAnchoredX(0) >> 1);
                        this.entities[entityIndex][EntitySlot.Y] -= 3 * (this.game.getAnchoredY(0) >> 1);
                    }

                    this.setEntityState(entityIndex, 9);
                    if (this.isCornerBlocked(entityIndex)) {
                        this.chooseFreeDirection(entityIndex);
                    } else {
                        this.faceTarget(
                            entityIndex,
                            this.entities[entityIndex][EntitySlot.TARGET_X],
                            this.entities[entityIndex][EntitySlot.TARGET_Y],
                            this.entities[entityIndex][EntitySlot.X],
                            this.entities[entityIndex][EntitySlot.Y],
                            (byte) 0
                        );
                    }
                }

                if ((!this.entitySeesPlayer(entityIndex) || this.isSightBlockedByObject(entityIndex))
                        && (this.entitySeesPlayer(entityIndex)
                                || this.getDistance(
                                    this.entities[entityIndex][EntitySlot.X],
                                    this.entities[entityIndex][EntitySlot.Y],
                                    this.game.playerX >> 8,
                                    this.game.playerY >> 8
                                ) > 60L
                                || this.game.isPathBlocked(
                                    this.entities[entityIndex][EntitySlot.X],
                                    this.entities[entityIndex][EntitySlot.Y],
                                    this.game.playerCenterX,
                                    this.game.playerCenterY,
                                    4,
                                    1
                                )
                                || this.game.isPathBlocked(
                                    this.entities[entityIndex][EntitySlot.X],
                                    this.entities[entityIndex][EntitySlot.Y],
                                    this.game.playerCenterX,
                                    (this.game.playerY >> 8) - 10,
                                    4,
                                    1
                                )
                                || this.isSightBlockedByObject(entityIndex))) {
                    break;
                }

                int v21 = (this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X];
                int v22 = (this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y];

                this.entities[entityIndex][EntitySlot.SCREEN_X] =
                    (short) (v21 + this.entities[entityIndex][EntitySlot.X]);
                this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                    (short) (v22 + this.entities[entityIndex][EntitySlot.Y]);
                this.game.setAnimation(
                    100 + entityIndex,
                    this.getEntityResourceId(entityIndex),
                    16 + this.entities[entityIndex][EntitySlot.DIRECTION] + this.getEntityAnimationOffset(entityIndex)
                );
                this.setEntityState(entityIndex, 4);
                this.entities[entityIndex][EntitySlot.FRAME] = 0;
                break;
            case 7:
                int v23 = (this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X];
                int v24 = (this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y];

                this.entities[entityIndex][EntitySlot.SCREEN_X] =
                    (short) (v23 + this.entities[entityIndex][EntitySlot.X]);
                this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                    (short) (v24 + this.entities[entityIndex][EntitySlot.Y]);

                if (!this.entitySeesPlayer(entityIndex) || this.isSightBlockedByObject(entityIndex)) {
                    if (this.getDistance(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        this.game.playerX >> 8,
                        this.game.playerY >> 8
                    ) <= 60L
                            && !this.game.isPathBlocked(
                                this.entities[entityIndex][EntitySlot.X],
                                this.entities[entityIndex][EntitySlot.Y],
                                this.game.playerCenterX,
                                this.game.playerCenterY + 5,
                                4,
                                1
                            )
                            && !this.game.isPathBlocked(
                                this.entities[entityIndex][EntitySlot.X],
                                this.entities[entityIndex][EntitySlot.Y],
                                this.game.playerCenterX,
                                (this.game.playerY >> 8) - 10,
                                4,
                                1
                            )
                            && !this.isSightBlockedByObject(entityIndex)) {
                        int v25 = (this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X];
                        int v26 = (this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y];

                        this.entities[entityIndex][EntitySlot.SCREEN_X] =
                            (short) (v25 + this.entities[entityIndex][EntitySlot.X]);
                        this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                            (short) (v26 + this.entities[entityIndex][EntitySlot.Y]);
                        this.game.setAnimation(
                            100 + entityIndex,
                            this.getEntityResourceId(entityIndex),
                            16 + this.entities[entityIndex][EntitySlot.DIRECTION]
                                + this.getEntityAnimationOffset(entityIndex)
                        );
                        this.setEntityState(entityIndex, 4);
                        this.entities[entityIndex][EntitySlot.FRAME] = 0;
                    } else if (this.entities[entityIndex][EntitySlot.FRAME] >= 1000) {
                        this.setEntityState(entityIndex, 6);

                        int v27 =
                            this.entities[entityIndex][EntitySlot.TARGET_X] - this.entities[entityIndex][EntitySlot.X];
                        int v28 =
                            this.entities[entityIndex][EntitySlot.TARGET_Y] - this.entities[entityIndex][EntitySlot.Y];

                        this.entities[entityIndex][EntitySlot.PATH_TARGET_X] = (short) (v27 + this.entities[entityIndex][EntitySlot.X]);
                        this.entities[entityIndex][EntitySlot.PATH_TARGET_Y] = (short) (v28 + this.entities[entityIndex][EntitySlot.Y]);
                        this.chooseFreeDirection(entityIndex);
                        this.entities[entityIndex][EntitySlot.FRAME]++;
                    }
                } else if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                    this.entities[entityIndex][EntitySlot.FRAME] = 0;

                    if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                            || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
                        int v29 = (this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X];
                        int v30 = (this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y];

                        this.entities[entityIndex][EntitySlot.SCREEN_X] =
                            (short) (v29 + this.entities[entityIndex][EntitySlot.X]);
                        this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                            (short) (v30 + this.entities[entityIndex][EntitySlot.Y]);
                        this.game.setAnimation(
                            100 + entityIndex,
                            this.getEntityResourceId(entityIndex),
                            16 + this.entities[entityIndex][EntitySlot.DIRECTION]
                                + this.getEntityAnimationOffset(entityIndex)
                        );
                        this.setEntityState(entityIndex, 4);
                    } else if (!this.scriptedSceneActive) {
                        if ((this.getDistance(
                            this.entities[entityIndex][EntitySlot.X],
                            this.entities[entityIndex][EntitySlot.Y],
                            this.game.playerX >> 8,
                            this.game.playerY >> 8
                        ) <= this.getAttackRange(entityIndex)
                                && this.entities[entityIndex][EntitySlot.TYPE] == 0)
                                || (this.getDistance(
                                    this.entities[entityIndex][EntitySlot.X],
                                    this.entities[entityIndex][EntitySlot.Y],
                                    this.game.playerX >> 8,
                                    this.game.playerY >> 8
                                ) <= 35L
                                        && this.entities[entityIndex][EntitySlot.TYPE] > 0)) {
                            this.startAttack(entityIndex);
                            break;
                        } else if (this.entities[entityIndex][EntitySlot.TYPE] > 0
                                && this.isEntityOnScreen(entityIndex)) {
                            this.reactToPlayerInSight(entityIndex);
                        } else {
                            this.game.setAnimation(
                                100 + entityIndex,
                                this.getEntityResourceId(entityIndex),
                                16 + this.entities[entityIndex][EntitySlot.DIRECTION]
                                    + this.getEntityAnimationOffset(entityIndex)
                            );
                            this.setEntityState(entityIndex, 4);
                        }
                    }
                }

                if ((this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                        ))
                        && (this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.BOX_LEFT],
                            this.entities[entityIndex][EntitySlot.BOX_TOP]
                        )
                                || this.isBlockedPoint(
                                    this.entities[entityIndex][EntitySlot.BOX_RIGHT],
                                    this.entities[entityIndex][EntitySlot.BOX_BOTTOM]
                                )
                                || this.intersectsBlockingObject(
                                    this.entities[entityIndex][EntitySlot.BOX_LEFT],
                                    this.entities[entityIndex][EntitySlot.BOX_TOP],
                                    this.entities[entityIndex][EntitySlot.BOX_RIGHT],
                                    this.entities[entityIndex][EntitySlot.BOX_BOTTOM]
                                ))) {
                    int v31 =
                        this.entities[entityIndex][EntitySlot.TARGET_X] - this.entities[entityIndex][EntitySlot.X];
                    int v32 =
                        this.entities[entityIndex][EntitySlot.TARGET_Y] - this.entities[entityIndex][EntitySlot.Y];

                    this.entities[entityIndex][EntitySlot.BOX_LEFT] = 0;
                    this.entities[entityIndex][EntitySlot.BOX_TOP] = 0;
                    this.entities[entityIndex][EntitySlot.BOX_RIGHT] = 0;
                    this.entities[entityIndex][EntitySlot.BOX_BOTTOM] = 0;
                    this.entities[entityIndex][EntitySlot.PATH_TARGET_X] = (short) (v31 + this.entities[entityIndex][EntitySlot.X]);
                    this.entities[entityIndex][EntitySlot.PATH_TARGET_Y] = (short) (v32 + this.entities[entityIndex][EntitySlot.Y]);
                    this.entities[entityIndex][EntitySlot.FRAME] = 0;
                    this.entities[entityIndex][EntitySlot.X] -= 3 * (this.game.getAnchoredX(0) >> 1);
                    this.entities[entityIndex][EntitySlot.Y] -= 3 * (this.game.getAnchoredY(0) >> 1);
                    this.chooseFreeDirection(entityIndex);
                    this.setEntityState(entityIndex, 6);
                    break;
                }

                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                        )) {
                    this.entities[entityIndex][EntitySlot.BOX_LEFT] =
                        (short) (this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex]);
                    this.entities[entityIndex][EntitySlot.BOX_TOP] =
                        (short) (this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]);
                    this.entities[entityIndex][EntitySlot.BOX_RIGHT] =
                        (short) (this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex]);
                    this.entities[entityIndex][EntitySlot.BOX_BOTTOM] =
                        (short) (this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]);
                    this.entities[entityIndex][EntitySlot.X] -= 3 * (this.game.getAnchoredX(0) >> 1);
                    this.entities[entityIndex][EntitySlot.Y] -= 3 * (this.game.getAnchoredY(0) >> 1);
                    this.setEntityState(entityIndex, 7);
                    this.faceTarget(
                        entityIndex,
                        this.game.playerX >> 8,
                        this.game.playerY >> 8,
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        (byte) 0
                    );
                } else if (!this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.BOX_LEFT],
                    this.entities[entityIndex][EntitySlot.BOX_TOP]
                )
                        && !this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.BOX_RIGHT],
                            this.entities[entityIndex][EntitySlot.BOX_BOTTOM]
                        )
                        && !this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.BOX_LEFT],
                            this.entities[entityIndex][EntitySlot.BOX_TOP],
                            this.entities[entityIndex][EntitySlot.BOX_RIGHT],
                            this.entities[entityIndex][EntitySlot.BOX_BOTTOM]
                        )) {
                    this.entities[entityIndex][EntitySlot.BOX_LEFT] = 0;
                    this.entities[entityIndex][EntitySlot.BOX_TOP] = 0;
                    this.entities[entityIndex][EntitySlot.BOX_RIGHT] = 0;
                    this.entities[entityIndex][EntitySlot.BOX_BOTTOM] = 0;

                    int v33 = (this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X];
                    int v34 = (this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y];

                    this.entities[entityIndex][EntitySlot.SCREEN_X] =
                        (short) (v33 + this.entities[entityIndex][EntitySlot.X]);
                    this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                        (short) (v34 + this.entities[entityIndex][EntitySlot.Y]);
                    this.faceTarget(
                        entityIndex,
                        this.game.playerX >> 8,
                        this.game.playerY >> 8,
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        (byte) 1
                    );
                    this.setEntityState(entityIndex, 4);
                    break;
                }

                if (this.game.playerDirection == 1) {
                    this.entities[entityIndex][EntitySlot.ANGLE] = (short) this.game.calculateAngleBetweenPoints(
                        (this.game.playerX >> 8) - 16,
                        this.game.playerY >> 8,
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        1
                    );
                } else {
                    this.entities[entityIndex][EntitySlot.ANGLE] = (short) this.game.calculateAngleBetweenPoints(
                        this.game.playerX >> 8,
                        this.game.playerY >> 8,
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        1
                    );
                }

                if (this.getDistance(
                    this.entities[entityIndex][EntitySlot.X],
                    this.entities[entityIndex][EntitySlot.Y],
                    this.game.playerX >> 8,
                    this.game.playerY >> 8
                ) <= this.getAttackRange(entityIndex)
                        && this.game.eve > 0) {
                    int v35 = -1;
                    this.setEntityState(entityIndex, 5);
                    if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                        this.previousAnimationFrame[entityIndex] = -1;
                    }

                    if (this.entities[entityIndex][EntitySlot.ANGLE] <= 135
                            && this.entities[entityIndex][EntitySlot.ANGLE] > 45) {
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
                        v35 = 28 + this.getEntityAnimationOffset(entityIndex);
                    } else if (this.entities[entityIndex][EntitySlot.ANGLE] <= 225
                            && this.entities[entityIndex][EntitySlot.ANGLE] > 135) {
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                        v35 = 31 + this.getEntityAnimationOffset(entityIndex);
                    } else if (this.entities[entityIndex][EntitySlot.ANGLE] <= 315
                            && this.entities[entityIndex][EntitySlot.ANGLE] > 225) {
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
                        v35 = 30 + this.getEntityAnimationOffset(entityIndex);
                    } else if ((this.entities[entityIndex][EntitySlot.ANGLE] <= 45
                            && this.entities[entityIndex][EntitySlot.ANGLE] >= 0)
                            || (this.entities[entityIndex][EntitySlot.ANGLE] > 315
                                    && this.entities[entityIndex][EntitySlot.ANGLE] <= 360)) {
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
                        v35 = 29 + this.getEntityAnimationOffset(entityIndex);
                    }

                    this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v35);
                } else if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                    if ((this.game.playerDirection != 1
                            || this.game.isPathBlocked(
                                this.entities[entityIndex][EntitySlot.X],
                                this.entities[entityIndex][EntitySlot.Y],
                                this.game.playerCenterX,
                                this.game.playerCenterY,
                                4,
                                1
                            )
                            || this.game.isPathBlocked(
                                this.entities[entityIndex][EntitySlot.X],
                                this.entities[entityIndex][EntitySlot.Y],
                                this.game.playerCenterX,
                                (this.game.playerY >> 8) - 10,
                                4,
                                1
                            )
                            || this.isSightBlockedByObject(entityIndex))
                            && (this.game.playerDirection == 1
                                    || this.game.isPathBlocked(
                                        this.entities[entityIndex][EntitySlot.X],
                                        this.entities[entityIndex][EntitySlot.Y],
                                        this.game.playerCenterX,
                                        this.game.playerCenterY,
                                        4,
                                        1
                                    )
                                    || this.game.isPathBlocked(
                                        this.entities[entityIndex][EntitySlot.X],
                                        this.entities[entityIndex][EntitySlot.Y],
                                        this.game.playerCenterX,
                                        (this.game.playerY >> 8) - 10,
                                        4,
                                        1
                                    )
                                    || this.isSightBlockedByObject(entityIndex))) {
                        break;
                    }

                    if (this.game.eve > 0 && this.tryLungeAttack(entityIndex)) {
                        this.previousAnimationFrame[entityIndex] = -1;
                        this.setEntityState(entityIndex, 10);
                    }
                }
                break;
            case 8:
                this.currentAnimationFrame[entityIndex] = this.game.getCurrentFrameIndex(100 + entityIndex);
                int v36;
                if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                    v36 = 98 + this.entities[entityIndex][EntitySlot.DIRECTION];
                } else if (this.entities[entityIndex][EntitySlot.TYPE] > 0
                        && this.entities[entityIndex][EntitySlot.TYPE] < 8) {
                    v36 = 106 + this.entities[entityIndex][EntitySlot.DIRECTION];
                } else {
                    v36 = 102 + this.entities[entityIndex][EntitySlot.DIRECTION];
                }

                if (this.currentAnimationFrame[entityIndex] != this.previousAnimationFrame[entityIndex]) {
                    if (this.currentAnimationFrame[entityIndex] == 0) {
                        this.game.setAnimation(350 + entityIndex, 9217, v36);
                        this.game.spawnEntityEffectWithFrame(
                            37,
                            this.entities[entityIndex][EntitySlot.X] << 8,
                            this.entities[entityIndex][EntitySlot.Y] << 8,
                            350 + entityIndex,
                            entityIndex,
                            v36
                        );
                    }

                    this.previousAnimationFrame[entityIndex] = this.currentAnimationFrame[entityIndex];
                }

                if ((this.entities[entityIndex][EntitySlot.TYPE] == 8
                        || this.entities[entityIndex][EntitySlot.TYPE] == 9)
                        && this.currentAnimationFrame[entityIndex] != this.previousAnimationFrame[entityIndex]) {
                    if (this.currentAnimationFrame[entityIndex] == 0) {
                        this.game.setAnimation(
                            400 + entityIndex,
                            9217,
                            33 + this.entities[entityIndex][EntitySlot.DIRECTION]
                        );
                        this.game.spawnEntityEffectWithFrame(
                            35,
                            this.entities[entityIndex][EntitySlot.X] << 8,
                            this.entities[entityIndex][EntitySlot.Y] << 8,
                            400 + entityIndex,
                            entityIndex,
                            v36
                        );
                    }

                    this.previousAnimationFrame[entityIndex] = this.currentAnimationFrame[entityIndex];
                }

                if (this.game.getAnimationElapsedTime(100 + entityIndex) < this.getEntityActionDuration(entityIndex)) {
                    break;
                }

                if (this.entities[entityIndex][EntitySlot.MODE] == 7) {
                    if (this.escapeStage == 0) {
                        this.entities[entityIndex][EntitySlot.ANGLE] = (short) this.game.calculateAngleBetweenPoints(
                            (this.game.playerX >> 8) - 16,
                            this.game.playerY >> 8,
                            this.entities[entityIndex][EntitySlot.X],
                            this.entities[entityIndex][EntitySlot.Y],
                            1
                        );

                        if (this.entities[entityIndex][EntitySlot.ANGLE] <= 135
                                && this.entities[entityIndex][EntitySlot.ANGLE] > 45) {
                            this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
                        } else if (this.entities[entityIndex][EntitySlot.ANGLE] > 135
                                && this.entities[entityIndex][EntitySlot.ANGLE] <= 225) {
                            this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                        } else if (this.entities[entityIndex][EntitySlot.ANGLE] > 225
                                && this.entities[entityIndex][EntitySlot.ANGLE] <= 315) {
                            this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
                        } else if ((this.entities[entityIndex][EntitySlot.ANGLE] > 315
                                && this.entities[entityIndex][EntitySlot.ANGLE] <= 360)
                                || (this.entities[entityIndex][EntitySlot.ANGLE] > 0
                                        && this.entities[entityIndex][EntitySlot.ANGLE] <= 45)) {
                            this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
                        }

                        this.setEntityState(entityIndex, 28);
                        this.entities[entityIndex][EntitySlot.SCREEN_X] =
                            (short) ((this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X]
                                + this.entities[entityIndex][EntitySlot.X]);
                        this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                            (short) ((this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y]
                                + this.entities[entityIndex][EntitySlot.Y]);
                        this.entities[entityIndex][EntitySlot.FRAME] = 0;
                    } else if (this.entities[entityIndex][EntitySlot.BOX_LEFT] == -11
                            && Math.abs(this.entities[entityIndex][10]) < this.exitDistanceY) {
                        this.entities[entityIndex][EntitySlot.STATE] = 36;
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
                        this.game.setAnimation(
                            100 + entityIndex,
                            this.getEntityResourceId(entityIndex),
                            16 + this.getEntityAnimationOffset(entityIndex)
                                + this.entities[entityIndex][EntitySlot.DIRECTION]
                        );
                    } else if (this.entities[entityIndex][EntitySlot.BOX_LEFT] == -11
                            && Math.abs(this.entities[entityIndex][10]) >= this.exitDistanceY) {
                        this.entities[entityIndex][EntitySlot.BOX_LEFT] = -12;
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                        this.entities[entityIndex][EntitySlot.STATE] = 36;
                        this.game.setAnimation(
                            100 + entityIndex,
                            this.getEntityResourceId(entityIndex),
                            16 + this.getEntityAnimationOffset(entityIndex)
                                + this.entities[entityIndex][EntitySlot.DIRECTION]
                        );
                        this.entities[entityIndex][10] = 0;
                    } else if (this.entities[entityIndex][EntitySlot.BOX_LEFT] == -12) {
                        this.entities[entityIndex][EntitySlot.STATE] = 36;
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                        this.game.setAnimation(
                            100 + entityIndex,
                            this.getEntityResourceId(entityIndex),
                            16 + this.getEntityAnimationOffset(entityIndex)
                                + this.entities[entityIndex][EntitySlot.DIRECTION]
                        );
                    }
                } else if (this.entities[entityIndex][EntitySlot.MODE] == 2 && this.game.scriptedEncounterActive) {
                    this.setEntityState(entityIndex, 2);
                } else {
                    long v37 = this.game.playerDirection == 1
                        ? this.getDistance(
                            this.entities[entityIndex][EntitySlot.X],
                            this.entities[entityIndex][EntitySlot.Y],
                            (this.game.playerX >> 8) - 16,
                            this.game.playerY >> 8
                        )
                        : this.getDistance(
                            this.entities[entityIndex][EntitySlot.X],
                            this.entities[entityIndex][EntitySlot.Y],
                            this.game.playerX >> 8,
                            this.game.playerY >> 8
                        );
                    if (!this.scriptedSceneActive
                            && ((this.entities[entityIndex][EntitySlot.TYPE] != 0
                                    && !this.game.isPathBlocked(
                                        this.entities[entityIndex][EntitySlot.X],
                                        this.entities[entityIndex][EntitySlot.Y],
                                        this.game.playerCenterX,
                                        (this.game.playerY >> 8) - 10,
                                        4,
                                        1
                                    ))
                                    || (this.entities[entityIndex][EntitySlot.TYPE] == 0
                                            && !this.game.isPathBlocked(
                                                this.entities[entityIndex][EntitySlot.X],
                                                this.entities[entityIndex][EntitySlot.Y],
                                                this.game.playerX >> 8,
                                                (this.game.playerY >> 8) - 10,
                                                4,
                                                1
                                            )))
                            && !this.isSightBlockedByObject(entityIndex)
                            && v37 <= this.getAttackRange(entityIndex)
                            && this.game.eve > 0) {
                        this.startAttack(entityIndex);
                        break;
                    }

                    if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                            || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
                        this.entities[entityIndex][10] = 0;
                        this.turnAtObstacle(entityIndex);
                    } else {
                        this.setEntityState(entityIndex, 4);

                        int v38 = (this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X];
                        int v39 = (this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y];

                        this.entities[entityIndex][EntitySlot.SCREEN_X] =
                            (short) (v38 + this.entities[entityIndex][EntitySlot.X]);
                        this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                            (short) (v39 + this.entities[entityIndex][EntitySlot.Y]);
                        this.faceTarget(
                            entityIndex,
                            this.game.playerX >> 8,
                            this.game.playerY >> 8,
                            this.entities[entityIndex][EntitySlot.X],
                            this.entities[entityIndex][EntitySlot.Y],
                            (byte) 1
                        );
                    }
                }
                break;
            case 9:
                int v40 = this.entities[entityIndex][EntitySlot.TARGET_X] - this.entities[entityIndex][EntitySlot.X];
                int v41 = this.entities[entityIndex][EntitySlot.TARGET_Y] - this.entities[entityIndex][EntitySlot.Y];

                this.entities[entityIndex][EntitySlot.PATH_TARGET_X] = (short) (v40 + this.entities[entityIndex][EntitySlot.X]);
                this.entities[entityIndex][EntitySlot.PATH_TARGET_Y] = (short) (v41 + this.entities[entityIndex][EntitySlot.Y]);

                if ((!this.entitySeesPlayer(entityIndex) || this.isSightBlockedByObject(entityIndex))
                        && (this.game.isPathBlocked(
                            this.entities[entityIndex][EntitySlot.X],
                            this.entities[entityIndex][EntitySlot.Y],
                            this.game.playerCenterX,
                            this.game.playerCenterY,
                            4,
                            1
                        )
                                || this.game.isPathBlocked(
                                    this.entities[entityIndex][EntitySlot.X],
                                    this.entities[entityIndex][EntitySlot.Y],
                                    this.game.playerCenterX,
                                    (this.game.playerY >> 8) - 10,
                                    4,
                                    1
                                )
                                || this.entitySeesPlayer(entityIndex)
                                || this.isSightBlockedByObject(entityIndex)
                                || this.getDistance(
                                    this.entities[entityIndex][EntitySlot.X],
                                    this.entities[entityIndex][EntitySlot.Y],
                                    this.game.playerX >> 8,
                                    this.game.playerY >> 8
                                ) > 60L)) {
                    if (this.isBlockedPoint(
                        this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                        this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]
                    )
                            || this.isBlockedPoint(
                                this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                            )
                            || this.intersectsBlockingObject(
                                this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex],
                                this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                            )) {
                        this.entities[entityIndex][28] =
                            (short) (this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex]);
                        this.entities[entityIndex][29] =
                            (short) (this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]);
                        this.entities[entityIndex][30] =
                            (short) (this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex]);
                        this.entities[entityIndex][31] =
                            (short) (this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]);

                        if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                            this.entities[entityIndex][EntitySlot.X] -= 4 * (this.game.getAnchoredX(0) >> 1);
                            this.entities[entityIndex][EntitySlot.Y] -= 4 * (this.game.getAnchoredY(0) >> 1);
                        } else {
                            this.entities[entityIndex][EntitySlot.X] -= 3 * (this.game.getAnchoredX(0) >> 1);
                            this.entities[entityIndex][EntitySlot.Y] -= 3 * (this.game.getAnchoredY(0) >> 1);
                        }

                        if (this.isCornerBlocked(entityIndex)) {
                            this.chooseFreeDirection(entityIndex);
                        } else {
                            this.faceTarget(
                                entityIndex,
                                this.entities[entityIndex][EntitySlot.TARGET_X],
                                this.entities[entityIndex][EntitySlot.TARGET_Y],
                                this.entities[entityIndex][EntitySlot.X],
                                this.entities[entityIndex][EntitySlot.Y],
                                (byte) 0
                            );
                        }
                        this.setEntityState(entityIndex, 9);
                        break;
                    }

                    if (this.isBlockedPoint(this.entities[entityIndex][28], this.entities[entityIndex][29])
                            || this.isBlockedPoint(this.entities[entityIndex][30], this.entities[entityIndex][31])
                            || this.intersectsBlockingObject(
                                this.entities[entityIndex][28],
                                this.entities[entityIndex][29],
                                this.entities[entityIndex][30],
                                this.entities[entityIndex][31]
                            )) {
                        break;
                    }
                    this.entities[entityIndex][28] = 0;
                    this.entities[entityIndex][29] = 0;
                    this.entities[entityIndex][30] = 0;
                    this.entities[entityIndex][31] = 0;
                    this.faceTarget(
                        entityIndex,
                        this.entities[entityIndex][EntitySlot.TARGET_X],
                        this.entities[entityIndex][EntitySlot.TARGET_Y],
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        (byte) 0
                    );
                    this.setEntityState(entityIndex, 6);
                    break;
                }

                int v42 = (this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X];
                int v43 = (this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y];

                this.entities[entityIndex][EntitySlot.SCREEN_X] =
                    (short) (v42 + this.entities[entityIndex][EntitySlot.X]);
                this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                    (short) (v43 + this.entities[entityIndex][EntitySlot.Y]);
                this.game.setAnimation(
                    100 + entityIndex,
                    this.getEntityResourceId(entityIndex),
                    16 + this.entities[entityIndex][EntitySlot.DIRECTION] + this.getEntityAnimationOffset(entityIndex)
                );
                this.setEntityState(entityIndex, 4);
                this.entities[entityIndex][EntitySlot.FRAME] = 0;
                break;
            case 10:
                short[] v44 = new short[5];
                this.game.getAnimationHitboxes(v44, 100 + entityIndex, 0);
                v44[0] += this.entities[entityIndex][EntitySlot.X];
                v44[1] += this.entities[entityIndex][EntitySlot.Y];

                if (this.game.playerDirection == 1) {
                    if (v44[2] > 0
                            && v44[3] > 0
                            && AppCanvas.intersects(
                                v44[0],
                                v44[1],
                                v44[2],
                                v44[3],
                                (this.game.playerX >> 8) - 16,
                                (this.game.playerY >> 8) - 50,
                                35,
                                30
                            )
                            && this.game.viewMode != 3
                            && !this.game.damageFlashActive
                            && this.game.viewMode != 4) {
                        this.game.receiveDamageFromEntity(15, entityIndex);
                    }
                } else if (v44[2] > 0
                        && v44[3] > 0
                        && AppCanvas.intersects(
                            v44[0],
                            v44[1],
                            v44[2],
                            v44[3],
                            (this.game.playerX >> 8) - 16,
                            (this.game.playerY >> 8) - 50,
                            35,
                            30
                        )
                        && this.game.viewMode != 3
                        && this.game.viewMode != 4
                        && !this.game.damageFlashActive) {
                    this.game.receiveDamageFromEntity(15, entityIndex);
                }

                this.currentAnimationFrame[entityIndex] = this.game.getCurrentFrameIndex(100 + entityIndex);

                if (this.currentAnimationFrame[entityIndex] != this.previousAnimationFrame[entityIndex]) {
                    if (this.currentAnimationFrame[entityIndex] == 3) {
                        this.game.setAnimation(94, 9217, 17 + this.entities[entityIndex][EntitySlot.DIRECTION]);
                        this.game.spawnEntityEffect(
                            33,
                            this.entities[entityIndex][EntitySlot.X] << 8,
                            this.entities[entityIndex][EntitySlot.Y] << 8,
                            94,
                            entityIndex
                        );
                    }

                    if (!this.scriptedSceneActive) {
                        if (this.currentAnimationFrame[entityIndex] < 4) {
                            this.entities[entityIndex][EntitySlot.X] += this.game.cosScaled(
                                this.entities[entityIndex][10],
                                this.entities[entityIndex][EntitySlot.ANGLE]
                            );
                            this.entities[entityIndex][EntitySlot.Y] += this.game.calculateNegativeSineComponent(
                                this.entities[entityIndex][10],
                                this.entities[entityIndex][EntitySlot.ANGLE]
                            );
                        }
                    } else if (this.entities[this.activeEntity][EntitySlot.STATE] != 0) {
                        this.entities[this.specialEntity][EntitySlot.X] += this.game.cosScaled(
                            this.entities[this.specialEntity][10],
                            this.entities[this.specialEntity][EntitySlot.ANGLE]
                        );
                        this.entities[this.specialEntity][EntitySlot.Y] += this.game.calculateNegativeSineComponent(
                            this.entities[this.specialEntity][10],
                            this.entities[this.specialEntity][EntitySlot.ANGLE]
                        );

                        if (this.game.getCurrentFrameIndex(100 + this.specialEntity)
                            == this.getScriptedMoveTriggerFrame(this.specialEntity)) {
                            this.scriptedScenePhase++;
                            this.entities[this.activeEntity][EntitySlot.STATE] = 31;
                            this.game.setAnimation(
                                100 + this.activeEntity,
                                this.getEntityResourceId(this.activeEntity),
                                44
                            );
                        }
                    }

                    this.previousAnimationFrame[entityIndex] = this.currentAnimationFrame[entityIndex];
                }

                if ((this.scriptedSceneActive
                        || this.game.getAnimationElapsedTime(100 + entityIndex)
                            < this.getEntityActionDuration(entityIndex))
                        && (!this.scriptedSceneActive
                                || this.game.getAnimationElapsedTime(100 + this.specialEntity)
                                    < this.getEntityActionDuration(this.specialEntity))) {
                    break;
                }

                if (!this.scriptedSceneActive) {
                    this.setEntityState(entityIndex, 11);
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        44 + this.entities[entityIndex][EntitySlot.DIRECTION]
                            + this.getEntityAnimationOffset(entityIndex)
                    );
                } else {
                    this.setEntityState(this.specialEntity, 11);
                    this.game.setAnimation(
                        100 + this.specialEntity,
                        this.getEntityResourceId(this.specialEntity),
                        44 + this.entities[this.specialEntity][EntitySlot.DIRECTION]
                            + this.getEntityAnimationOffset(entityIndex)
                    );
                }
                break;
            case 11:
                if (this.scriptedSceneActive) {
                    break;
                }

                if (this.entities[entityIndex][EntitySlot.DIRECTION] == 0) {
                    if (this.game.getAnimationElapsedTime(100 + entityIndex) < 60) {
                        break;
                    }

                    if (this.game.nextRandomByte(1, 2) == 1) {
                        this.startAttack(entityIndex);
                        break;
                    }

                    boolean v45 = false;
                    for (int index2 = 0; index2 <= 48; index2 += this.game.tileWidth >> 1) {
                        if (this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + index2
                        )
                                || this.isBlockedPoint(
                                    this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                                    this.entities[entityIndex][EntitySlot.Y] + index2
                                )
                                || this.intersectsBlockingObject(
                                    this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                                    this.entities[entityIndex][EntitySlot.Y] + index2,
                                    this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                                    this.entities[entityIndex][EntitySlot.Y] + index2
                                )) {
                            v45 = true;
                            break;
                        }
                    }

                    if (v45) {
                        this.trySideStep(entityIndex);
                    } else {
                        this.enterDirectionState(entityIndex);
                    }
                } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 2) {
                    if (this.game.getAnimationElapsedTime(100 + entityIndex) < 60) {
                        break;
                    }

                    if (this.game.nextRandomByte(1, 2) == 1) {
                        this.startAttack(entityIndex);
                        break;
                    }

                    boolean v46 = false;
                    for (int index3 = 0; index3 <= 48; index3 += this.game.tileWidth >> 1) {
                        if (this.entities[entityIndex][EntitySlot.TYPE] == 0
                                && (this.isBlockedPoint(
                                    this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                                    this.entities[entityIndex][EntitySlot.Y] - index3 + this.stateEdgeY1[entityIndex]
                                )
                                        || this.isBlockedPoint(
                                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                                            this.entities[entityIndex][EntitySlot.Y] - index3
                                                + this.stateEdgeY2[entityIndex]
                                        )
                                        || this.intersectsBlockingObject(
                                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                                            this.entities[entityIndex][EntitySlot.Y] - index3
                                                + this.stateEdgeY1[entityIndex],
                                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                            this.entities[entityIndex][EntitySlot.Y] - index3
                                                + this.stateEdgeY2[entityIndex]
                                        ))) {
                            v46 = true;
                            break;
                        }
                    }

                    if (v46) {
                        this.trySideStep(entityIndex);
                    } else {
                        this.enterDirectionState(entityIndex);
                    }
                } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 3) {
                    if (this.game.getAnimationElapsedTime(100 + entityIndex) < 60) {
                        break;
                    }

                    if (this.game.nextRandomByte(1, 2) == 1) {
                        this.entities[entityIndex][EntitySlot.X] += 17;
                        this.startAttack(entityIndex);
                        break;
                    }

                    boolean v47 = false;
                    for (int index4 = 0; index4 <= 48; index4 += this.game.tileWidth >> 1) {
                        if (this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + index4 + this.stateEdgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex]
                        )
                                || this.isBlockedPoint(
                                    this.entities[entityIndex][EntitySlot.X] + index4 + this.stateEdgeX2[entityIndex],
                                    this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                                )
                                || this.intersectsBlockingObject(
                                    this.entities[entityIndex][EntitySlot.X] + index4 + this.stateEdgeX1[entityIndex],
                                    this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                                    this.entities[entityIndex][EntitySlot.X] + index4 + this.stateEdgeX2[entityIndex],
                                    this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                                )) {
                            v47 = true;
                            break;
                        }
                    }

                    if (v47) {
                        this.trySideStep(entityIndex);
                    } else {
                        this.entities[entityIndex][EntitySlot.X] += 17;
                        this.enterDirectionState(entityIndex);
                    }
                } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 1
                        && this.game.getAnimationElapsedTime(100 + entityIndex) >= 60) {
                    if (this.game.nextRandomByte(1, 2) == 1) {
                        this.startAttack(entityIndex);
                        break;
                    }

                    boolean v48 = false;
                    for (int index5 = 0; index5 <= 48; index5 += this.game.tileWidth >> 1) {
                        if (this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] - index5,
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex]
                        )
                                || this.isBlockedPoint(
                                    this.entities[entityIndex][EntitySlot.X] - index5,
                                    this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                                )
                                || this.intersectsBlockingObject(
                                    this.entities[entityIndex][EntitySlot.X] - index5,
                                    this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                                    this.entities[entityIndex][EntitySlot.X] - index5,
                                    this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                                )) {
                            v48 = true;
                            break;
                        }
                    }

                    if (v48) {
                        this.trySideStep(entityIndex);
                    } else {
                        this.enterDirectionState(entityIndex);
                    }
                }
                break;
            case 12:
                boolean v49 = false;
                boolean v50 = false;

                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )
                        || this.overlapsPlayerBounds(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                            entityIndex
                        )
                        || this.overlapsPlayerBounds(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex],
                            entityIndex
                        )) {
                    v50 = true;
                }

                if (v50) {
                    this.entities[entityIndex][EntitySlot.X] -= this.game.getAnchoredX(0);
                    this.entities[entityIndex][EntitySlot.Y] -= this.game.getAnchoredY(0);

                    if (this.getDistance(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        this.game.playerX >> 8,
                        this.game.playerY >> 8
                    ) <= 720L) {
                        if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                            if (this.canAttackPlayer(entityIndex) && this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                                this.startAttack(entityIndex);
                                break;
                            }

                            int v51 = (this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X];
                            int v52 = (this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y];

                            this.entities[entityIndex][EntitySlot.SCREEN_X] =
                                (short) (v51 + this.entities[entityIndex][EntitySlot.X]);
                            this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                                (short) (v52 + this.entities[entityIndex][EntitySlot.Y]);
                            this.setEntityState(entityIndex, 4);
                            this.game.setAnimation(
                                100 + entityIndex,
                                this.getEntityResourceId(entityIndex),
                                4 + this.entities[entityIndex][EntitySlot.DIRECTION]
                                    + this.getEntityAnimationOffset(entityIndex)
                            );
                        } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                                && this.entities[entityIndex][EntitySlot.TYPE] <= 9) {
                            this.entities[entityIndex][10] = 0;
                            this.turnAtObstacle(entityIndex);
                        } else if (this.canAttackPlayer(entityIndex)
                                && this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                            this.startAttack(entityIndex);
                        } else {
                            this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
                            this.entities[entityIndex][10] = 0;
                            this.setEntityState(entityIndex, 3);
                            this.game.setAnimation(
                                100 + entityIndex,
                                this.getEntityResourceId(entityIndex),
                                16 + this.getEntityAnimationOffset(entityIndex)
                            );
                        }
                        break;
                    }
                }

                if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                        && this.entities[entityIndex][EntitySlot.TYPE] <= 7
                        && this.isPlayerTouchingEntity(entityIndex)) {
                    this.turnToFacePlayer(entityIndex);
                    break;
                }

                if (this.game.getAnimationElapsedTime(100 + entityIndex) < this.getEntityStateDuration(entityIndex)) {
                    break;
                }
                byte v53 = this.game.nextRandomByte(1, 2);
                if (v53 == 1) {
                    byte v54 = this.game.nextRandomByte(1, 3);
                    if (v54 == 1) {
                        this.setEntityState(entityIndex, 12);
                        int v55 = 15 + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v55);
                    } else if (v54 == 2) {
                        this.setEntityState(entityIndex, 13);
                        int v56 = 14 + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v56);
                    } else if (v54 == 3) {
                        int v57 = 0;
                        while (v57 <= 48) {
                            if ((this.entities[entityIndex][EntitySlot.TYPE] == 0
                                    && (this.isBlockedPoint(
                                        this.entities[entityIndex][EntitySlot.X] + v57
                                            + ShapeOffsets.EDGE_LINES_12_A[8][LineSlot.X1],
                                        this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]
                                    )
                                            || this.isBlockedPoint(
                                                this.entities[entityIndex][EntitySlot.X] + v57
                                                    + ShapeOffsets.EDGE_LINES_12_A[8][LineSlot.X1],
                                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                                            )
                                            || this.intersectsBlockingObject(
                                                this.entities[entityIndex][EntitySlot.X] + v57
                                                    + ShapeOffsets.EDGE_LINES_12_A[8][LineSlot.X1],
                                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex],
                                                this.entities[entityIndex][EntitySlot.X] + v57
                                                    + ShapeOffsets.EDGE_LINES_12_A[8][LineSlot.X1],
                                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                                            )))
                                    || ((this.entities[entityIndex][EntitySlot.TYPE] == 8
                                            || this.entities[entityIndex][EntitySlot.TYPE] == 9)
                                            && (this.isBlockedPoint(
                                                this.entities[entityIndex][EntitySlot.X] + v57
                                                    + ShapeOffsets.EDGE_LINES_12_B[8][LineSlot.X1],
                                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]
                                            )
                                                    || this.isBlockedPoint(
                                                        this.entities[entityIndex][EntitySlot.X] + v57
                                                            + ShapeOffsets.EDGE_LINES_12_B[8][LineSlot.X1],
                                                        this.entities[entityIndex][EntitySlot.Y]
                                                            + this.edgeBoxY2[entityIndex]
                                                    )
                                                    || this.intersectsBlockingObject(
                                                        this.entities[entityIndex][EntitySlot.X] + v57
                                                            + ShapeOffsets.EDGE_LINES_12_B[8][LineSlot.X1],
                                                        this.entities[entityIndex][EntitySlot.Y]
                                                            + this.edgeBoxY1[entityIndex],
                                                        this.entities[entityIndex][EntitySlot.X] + v57
                                                            + ShapeOffsets.EDGE_LINES_12_B[8][LineSlot.X1],
                                                        this.entities[entityIndex][EntitySlot.Y]
                                                            + this.edgeBoxY2[entityIndex]
                                                    )))
                                    || (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                                            && this.entities[entityIndex][EntitySlot.TYPE] <= 7
                                            && (this.isBlockedPoint(
                                                this.entities[entityIndex][EntitySlot.X] + v57
                                                    + ShapeOffsets.EDGE_LINES_12_C[8][LineSlot.X1],
                                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]
                                            )
                                                    || this.isBlockedPoint(
                                                        this.entities[entityIndex][EntitySlot.X] + v57
                                                            + ShapeOffsets.EDGE_LINES_12_C[8][LineSlot.X1],
                                                        this.entities[entityIndex][EntitySlot.Y]
                                                            + this.edgeBoxY2[entityIndex]
                                                    )
                                                    || this.intersectsBlockingObject(
                                                        this.entities[entityIndex][EntitySlot.X] + v57
                                                            + ShapeOffsets.EDGE_LINES_12_C[8][LineSlot.X1],
                                                        this.entities[entityIndex][EntitySlot.Y]
                                                            + this.edgeBoxY1[entityIndex],
                                                        this.entities[entityIndex][EntitySlot.X] + v57
                                                            + ShapeOffsets.EDGE_LINES_12_C[8][LineSlot.X1],
                                                        this.entities[entityIndex][EntitySlot.Y]
                                                            + this.edgeBoxY2[entityIndex]
                                                    )))) {
                                this.entities[entityIndex][EntitySlot.X] -= this.game.getAnchoredX(0);
                                this.entities[entityIndex][EntitySlot.Y] -= this.game.getAnchoredY(0);
                                v49 = true;
                                break;
                            } else {
                                v57 += this.game.tileWidth >> 1;
                            }
                        }

                        if (v49) {
                            v53 = 2;
                        } else {
                            this.setEntityState(entityIndex, 20);
                            int v58 = 27 + this.getEntityAnimationOffset(entityIndex);
                            this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v58);
                        }
                    }
                }

                if (v53 == 2) {
                    if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                        this.onEntitySpotPlayer(entityIndex);
                    } else {
                        this.turnToFacePlayer(entityIndex);
                    }
                }
                break;
            case 13:
                boolean v59 = false;
                boolean v60 = false;

                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )
                        || this.overlapsPlayerBounds(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                            entityIndex
                        )
                        || this.overlapsPlayerBounds(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex],
                            entityIndex
                        )) {
                    v60 = true;
                }

                if (v60) {
                    this.entities[entityIndex][EntitySlot.X] -= this.game.getAnchoredX(0);
                    this.entities[entityIndex][EntitySlot.Y] -= this.game.getAnchoredY(0);

                    if (this.getDistance(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        this.game.playerX >> 8,
                        this.game.playerY >> 8
                    ) <= 720L) {
                        if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                            int v61 = (this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X];
                            int v62 = (this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y];

                            this.entities[entityIndex][EntitySlot.SCREEN_X] =
                                (short) (v61 + this.entities[entityIndex][EntitySlot.X]);
                            this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                                (short) (v62 + this.entities[entityIndex][EntitySlot.Y]);
                            this.setEntityState(entityIndex, 4);
                            this.game.setAnimation(
                                100 + entityIndex,
                                this.getEntityResourceId(entityIndex),
                                4 + this.entities[entityIndex][EntitySlot.DIRECTION]
                                    + this.getEntityAnimationOffset(entityIndex)
                            );
                        } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                                && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                            this.entities[entityIndex][10] = 0;
                            this.turnAtObstacle(entityIndex);
                        } else if (this.canAttackPlayer(entityIndex)
                                && this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                            this.startAttack(entityIndex);
                        } else {
                            this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
                            this.entities[entityIndex][10] = 0;
                            this.setEntityState(entityIndex, 3);
                            this.game.setAnimation(
                                100 + entityIndex,
                                this.getEntityResourceId(entityIndex),
                                18 + this.getEntityAnimationOffset(entityIndex)
                            );
                        }
                        break;
                    }
                }

                if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                        && this.entities[entityIndex][EntitySlot.TYPE] <= 7
                        && this.isPlayerTouchingEntity(entityIndex)) {
                    this.turnToFacePlayer(entityIndex);
                    break;
                }

                if (this.game.getAnimationElapsedTime(100 + entityIndex) < this.getEntityStateDuration(entityIndex)) {
                    break;
                }
                byte v63 = this.game.nextRandomByte(1, 2);
                if (v63 == 1) {
                    byte v64 = this.game.nextRandomByte(1, 3);
                    if (v64 == 1) {
                        this.setEntityState(entityIndex, 12);
                        int v65 = 15 + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v65);
                    } else if (v64 == 2) {
                        this.setEntityState(entityIndex, 13);
                        int v66 = 14 + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v66);
                    } else if (v64 == 3) {
                        int v67 = 0;
                        while (v67 <= 48) {
                            if ((this.entities[entityIndex][EntitySlot.TYPE] == 0
                                    && (this.isBlockedPoint(
                                        this.entities[entityIndex][EntitySlot.X] + v67
                                            + ShapeOffsets.EDGE_LINES_12_A[8][LineSlot.X1],
                                        this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]
                                    )
                                            || this.isBlockedPoint(
                                                this.entities[entityIndex][EntitySlot.X] + v67
                                                    + ShapeOffsets.EDGE_LINES_12_A[8][LineSlot.X1],
                                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                                            )
                                            || this.intersectsBlockingObject(
                                                this.entities[entityIndex][EntitySlot.X] + v67
                                                    + ShapeOffsets.EDGE_LINES_12_A[8][LineSlot.X1],
                                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex],
                                                this.entities[entityIndex][EntitySlot.X] + v67
                                                    + ShapeOffsets.EDGE_LINES_12_A[8][LineSlot.X1],
                                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                                            )))
                                    || ((this.entities[entityIndex][EntitySlot.TYPE] == 8
                                            || this.entities[entityIndex][EntitySlot.TYPE] == 9)
                                            && (this.isBlockedPoint(
                                                this.entities[entityIndex][EntitySlot.X] + v67
                                                    + ShapeOffsets.EDGE_LINES_12_B[8][LineSlot.X1],
                                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]
                                            )
                                                    || this.isBlockedPoint(
                                                        this.entities[entityIndex][EntitySlot.X] + v67
                                                            + ShapeOffsets.EDGE_LINES_12_B[8][LineSlot.X1],
                                                        this.entities[entityIndex][EntitySlot.Y]
                                                            + this.edgeBoxY2[entityIndex]
                                                    )
                                                    || this.intersectsBlockingObject(
                                                        this.entities[entityIndex][EntitySlot.X] + v67
                                                            + ShapeOffsets.EDGE_LINES_12_B[8][LineSlot.X1],
                                                        this.entities[entityIndex][EntitySlot.Y]
                                                            + this.edgeBoxY1[entityIndex],
                                                        this.entities[entityIndex][EntitySlot.X] + v67
                                                            + ShapeOffsets.EDGE_LINES_12_B[8][LineSlot.X1],
                                                        this.entities[entityIndex][EntitySlot.Y]
                                                            + this.edgeBoxY2[entityIndex]
                                                    )))
                                    || (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                                            && this.entities[entityIndex][EntitySlot.TYPE] <= 7
                                            && (this.isBlockedPoint(
                                                this.entities[entityIndex][EntitySlot.X] + v67
                                                    + ShapeOffsets.EDGE_LINES_12_C[8][LineSlot.X1],
                                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]
                                            )
                                                    || this.isBlockedPoint(
                                                        this.entities[entityIndex][EntitySlot.X] + v67
                                                            + ShapeOffsets.EDGE_LINES_12_C[8][LineSlot.X1],
                                                        this.entities[entityIndex][EntitySlot.Y]
                                                            + this.edgeBoxY2[entityIndex]
                                                    )
                                                    || this.intersectsBlockingObject(
                                                        this.entities[entityIndex][EntitySlot.X] + v67
                                                            + ShapeOffsets.EDGE_LINES_12_C[8][LineSlot.X1],
                                                        this.entities[entityIndex][EntitySlot.Y]
                                                            + this.edgeBoxY1[entityIndex],
                                                        this.entities[entityIndex][EntitySlot.X] + v67
                                                            + ShapeOffsets.EDGE_LINES_12_C[8][LineSlot.X1],
                                                        this.entities[entityIndex][EntitySlot.Y]
                                                            + this.edgeBoxY2[entityIndex]
                                                    )))) {
                                this.entities[entityIndex][EntitySlot.X] -= this.game.getAnchoredX(0);
                                this.entities[entityIndex][EntitySlot.Y] -= this.game.getAnchoredY(0);
                                v59 = true;
                                break;
                            } else {
                                v67 += this.game.tileWidth >> 1;
                            }
                        }

                        if (v59) {
                            v63 = 2;
                        } else {
                            this.setEntityState(entityIndex, 20);
                            int v68 = 27 + this.getEntityAnimationOffset(entityIndex);
                            this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v68);
                        }
                    }
                }

                if (v63 == 2) {
                    if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                        this.onEntitySpotPlayer(entityIndex);
                    } else {
                        this.turnToFacePlayer(entityIndex);
                    }
                }
                break;
            case 14:
                boolean v69 = false;
                boolean v70 = false;

                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )
                        || this.overlapsPlayerBounds(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                            entityIndex
                        )
                        || this.overlapsPlayerBounds(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex],
                            entityIndex
                        )) {
                    v70 = true;
                }

                if (v70) {
                    this.entities[entityIndex][EntitySlot.X] -= this.game.getAnchoredX(0);
                    this.entities[entityIndex][EntitySlot.Y] -= this.game.getAnchoredY(0);

                    if (this.getDistance(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        this.game.playerX >> 8,
                        this.game.playerY >> 8
                    ) <= 720L) {
                        if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                            int v71 = (this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X];
                            int v72 = (this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y];

                            this.entities[entityIndex][EntitySlot.SCREEN_X] =
                                (short) (v71 + this.entities[entityIndex][EntitySlot.X]);
                            this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                                (short) (v72 + this.entities[entityIndex][EntitySlot.Y]);
                            this.setEntityState(entityIndex, 4);
                            this.game.setAnimation(
                                100 + entityIndex,
                                this.getEntityResourceId(entityIndex),
                                4 + this.entities[entityIndex][EntitySlot.DIRECTION]
                                    + this.getEntityAnimationOffset(entityIndex)
                            );
                        } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                                && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                            this.entities[entityIndex][10] = 0;
                            this.turnAtObstacle(entityIndex);
                        } else if (this.canAttackPlayer(entityIndex)
                                && this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                            this.startAttack(entityIndex);
                        } else {
                            this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
                            this.entities[entityIndex][10] = 0;
                            this.setEntityState(entityIndex, 3);
                            this.game.setAnimation(
                                100 + entityIndex,
                                this.getEntityResourceId(entityIndex),
                                16 + this.getEntityAnimationOffset(entityIndex)
                            );
                        }
                        break;
                    }
                }

                if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                        && this.entities[entityIndex][EntitySlot.TYPE] <= 7
                        && this.isPlayerTouchingEntity(entityIndex)) {
                    this.turnToFacePlayer(entityIndex);
                    break;
                }

                if (this.game.getAnimationElapsedTime(100 + entityIndex) < this.getEntityStateDuration(entityIndex)) {
                    break;
                }
                byte v73 = this.game.nextRandomByte(1, 2);
                if (v73 == 1) {
                    byte v74 = this.game.nextRandomByte(1, 3);
                    if (v74 == 1) {
                        this.setEntityState(entityIndex, 14);
                        int v75 = 11 + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v75);
                    } else if (v74 == 2) {
                        this.setEntityState(entityIndex, 15);
                        int v76 = 10 + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v76);
                    } else if (v74 == 3) {
                        for (int index6 = 0; index6 <= 48; index6 += this.game.tileWidth >> 1) {
                            if (this.isBlockedPoint(
                                this.entities[entityIndex][EntitySlot.X] - index6,
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]
                            )
                                    || this.isBlockedPoint(
                                        this.entities[entityIndex][EntitySlot.X] - index6,
                                        this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                                    )
                                    || this.intersectsBlockingObject(
                                        this.entities[entityIndex][EntitySlot.X] - index6,
                                        this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex],
                                        this.entities[entityIndex][EntitySlot.X] - index6,
                                        this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                                    )) {
                                this.entities[entityIndex][EntitySlot.X] -= this.game.getAnchoredX(0);
                                this.entities[entityIndex][EntitySlot.Y] -= this.game.getAnchoredY(0);
                                v69 = true;
                            }
                        }

                        if (v69) {
                            v73 = 2;
                        } else {
                            this.setEntityState(entityIndex, 21);
                            int v77 = 25 + this.getEntityAnimationOffset(entityIndex);
                            this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v77);
                        }
                    }
                }

                if (v73 == 2) {
                    if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                        this.onEntitySpotPlayer(entityIndex);
                    } else {
                        this.turnToFacePlayer(entityIndex);
                    }
                }
                break;
            case 15:
                boolean v78 = false;
                boolean v79 = false;

                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )
                        || this.overlapsPlayerBounds(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                            entityIndex
                        )
                        || this.overlapsPlayerBounds(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex],
                            entityIndex
                        )) {
                    v79 = true;
                }

                if (v79) {
                    this.entities[entityIndex][EntitySlot.X] -= this.game.getAnchoredX(0);
                    this.entities[entityIndex][EntitySlot.Y] -= this.game.getAnchoredY(0);

                    if (this.getDistance(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        this.game.playerX >> 8,
                        this.game.playerY >> 8
                    ) <= 720L) {
                        if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                            int v80 = (this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X];
                            int v81 = (this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y];

                            this.entities[entityIndex][EntitySlot.SCREEN_X] =
                                (short) (v80 + this.entities[entityIndex][EntitySlot.X]);
                            this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                                (short) (v81 + this.entities[entityIndex][EntitySlot.Y]);
                            this.setEntityState(entityIndex, 4);
                            this.game.setAnimation(
                                100 + entityIndex,
                                this.getEntityResourceId(entityIndex),
                                4 + this.entities[entityIndex][EntitySlot.DIRECTION]
                                    + this.getEntityAnimationOffset(entityIndex)
                            );
                        } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                                && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                            this.entities[entityIndex][10] = 0;
                            this.turnAtObstacle(entityIndex);
                        } else if (this.canAttackPlayer(entityIndex)
                                && this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                            this.startAttack(entityIndex);
                        } else {
                            this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
                            this.entities[entityIndex][10] = 0;
                            this.setEntityState(entityIndex, 3);
                            this.game.setAnimation(
                                100 + entityIndex,
                                this.getEntityResourceId(entityIndex),
                                18 + this.getEntityAnimationOffset(entityIndex)
                            );
                        }
                        break;
                    }
                }

                if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                        && this.entities[entityIndex][EntitySlot.TYPE] <= 7
                        && this.isPlayerTouchingEntity(entityIndex)) {
                    this.turnToFacePlayer(entityIndex);
                    break;
                }

                if (this.game.getAnimationElapsedTime(100 + entityIndex) < this.getEntityStateDuration(entityIndex)) {
                    break;
                }
                byte v82 = this.game.nextRandomByte(1, 2);
                if (v82 == 1) {
                    byte v83 = this.game.nextRandomByte(1, 3);
                    if (v83 == 1) {
                        this.setEntityState(entityIndex, 14);
                        int v84 = 11 + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v84);
                    } else if (v83 == 2) {
                        this.setEntityState(entityIndex, 15);
                        int v85 = 10 + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v85);
                    } else if (v83 == 3) {
                        for (int index7 = 0; index7 <= 48; index7 += this.game.tileWidth >> 1) {
                            if (this.isBlockedPoint(
                                this.entities[entityIndex][EntitySlot.X] - index7,
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]
                            )
                                    || this.isBlockedPoint(
                                        this.entities[entityIndex][EntitySlot.X] - index7,
                                        this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                                    )
                                    || this.intersectsBlockingObject(
                                        this.entities[entityIndex][EntitySlot.X] - index7,
                                        this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex],
                                        this.entities[entityIndex][EntitySlot.X] - index7,
                                        this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                                    )) {
                                this.entities[entityIndex][EntitySlot.X] -= this.game.getAnchoredX(0);
                                this.entities[entityIndex][EntitySlot.Y] -= this.game.getAnchoredY(0);
                                v78 = true;
                                break;
                            }
                        }

                        if (v78) {
                            v82 = 2;
                        } else {
                            this.setEntityState(entityIndex, 21);
                            int v86 = 25 + this.getEntityAnimationOffset(entityIndex);
                            this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v86);
                        }
                    }
                }

                if (v82 == 2) {
                    if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                        this.onEntitySpotPlayer(entityIndex);
                    } else {
                        this.turnToFacePlayer(entityIndex);
                    }
                }
                break;
            case 16:
                boolean v87 = false;
                boolean v88 = false;

                if (this.entities[entityIndex][EntitySlot.MODE] != 7) {
                    if (this.isBlockedPoint(
                        this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                        this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex]
                    )
                            || this.isBlockedPoint(
                                this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                            )
                            || this.intersectsBlockingObject(
                                this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                                this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                            )
                            || this.overlapsPlayerBounds(
                                this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                                entityIndex
                            )
                            || this.overlapsPlayerBounds(
                                this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex],
                                entityIndex
                            )) {
                        v88 = true;
                    }

                    if (v88) {
                        this.entities[entityIndex][EntitySlot.X] -= this.game.getAnchoredX(0);
                        this.entities[entityIndex][EntitySlot.Y] -= this.game.getAnchoredY(0);

                        if (this.getDistance(
                            this.entities[entityIndex][EntitySlot.X],
                            this.entities[entityIndex][EntitySlot.Y],
                            this.game.playerX >> 8,
                            this.game.playerY >> 8
                        ) <= 720L) {
                            if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                                int v89 = (this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X];
                                int v90 = (this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y];

                                this.entities[entityIndex][EntitySlot.SCREEN_X] =
                                    (short) (v89 + this.entities[entityIndex][EntitySlot.X]);
                                this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                                    (short) (v90 + this.entities[entityIndex][EntitySlot.Y]);
                                this.setEntityState(entityIndex, 4);
                                this.game.setAnimation(
                                    100 + entityIndex,
                                    this.getEntityResourceId(entityIndex),
                                    4 + this.entities[entityIndex][EntitySlot.DIRECTION]
                                        + this.getEntityAnimationOffset(entityIndex)
                                );
                            } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                                    && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                                this.entities[entityIndex][10] = 0;
                                this.turnAtObstacle(entityIndex);
                            } else if (this.canAttackPlayer(entityIndex)
                                    && this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                                this.startAttack(entityIndex);
                            } else {
                                this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                                this.entities[entityIndex][10] = 0;
                                this.setEntityState(entityIndex, 3);
                                this.game.setAnimation(
                                    100 + entityIndex,
                                    this.getEntityResourceId(entityIndex),
                                    19 + this.getEntityAnimationOffset(entityIndex)
                                );
                            }
                            break;
                        }
                    }

                    if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                            && this.entities[entityIndex][EntitySlot.TYPE] <= 7
                            && this.isPlayerTouchingEntity(entityIndex)) {
                        this.turnToFacePlayer(entityIndex);
                        break;
                    }
                }

                if (this.entities[entityIndex][EntitySlot.MODE] == 7
                        && this.entities[entityIndex][EntitySlot.X]
                            >= entityWaypoints[this.entities[entityIndex][EntitySlot.KIND]][0]
                        && this.game.getAnimationElapsedTime(100 + entityIndex)
                            < this.getEntityStateDuration(entityIndex)) {
                    if (this.entitySeesPlayer(entityIndex)
                            && !this.isSightBlockedByObject(entityIndex)
                            && this.entities[entityIndex][EntitySlot.DIRECTION] == 0) {
                        this.setEntityState(entityIndex, 28);
                        this.entities[entityIndex][EntitySlot.SCREEN_X] =
                            (short) ((this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X]
                                + this.entities[entityIndex][EntitySlot.X]);
                        this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                            (short) ((this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y]
                                + this.entities[entityIndex][EntitySlot.Y]);
                        this.entities[entityIndex][EntitySlot.FRAME] = 0;
                    } else {
                        this.entities[entityIndex][EntitySlot.ANGLE] = (short) this.game.calculateAngleBetweenPoints(
                            (this.game.playerX >> 8) - 16,
                            this.game.playerY >> 8,
                            this.entities[entityIndex][EntitySlot.X],
                            this.entities[entityIndex][EntitySlot.Y],
                            1
                        );

                        if (this.entities[entityIndex][EntitySlot.ANGLE] <= 135
                                && this.entities[entityIndex][EntitySlot.ANGLE] > 45) {
                            this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
                        } else if (this.entities[entityIndex][EntitySlot.ANGLE] > 135
                                && this.entities[entityIndex][EntitySlot.ANGLE] <= 225) {
                            this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                        } else if (this.entities[entityIndex][EntitySlot.ANGLE] > 225
                                && this.entities[entityIndex][EntitySlot.ANGLE] <= 315) {
                            this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
                        } else if ((this.entities[entityIndex][EntitySlot.ANGLE] > 315
                                && this.entities[entityIndex][EntitySlot.ANGLE] <= 360)
                                || (this.entities[entityIndex][EntitySlot.ANGLE] > 0
                                        && this.entities[entityIndex][EntitySlot.ANGLE] <= 45)) {
                            this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
                        }

                        this.setEntityState(entityIndex, 28);
                        this.entities[entityIndex][EntitySlot.SCREEN_X] =
                            (short) ((this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X]
                                + this.entities[entityIndex][EntitySlot.X]);
                        this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                            (short) ((this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y]
                                + this.entities[entityIndex][EntitySlot.Y]);
                        this.entities[entityIndex][EntitySlot.FRAME] = 0;
                    }
                }

                if (this.game.getAnimationElapsedTime(100 + entityIndex) < this.getEntityStateDuration(entityIndex)) {
                    break;
                }

                if (this.entities[entityIndex][EntitySlot.MODE] == 7) {
                    this.entities[entityIndex][EntitySlot.ANGLE] = (short) this.game.calculateAngleBetweenPoints(
                        (this.game.playerX >> 8) - 16,
                        this.game.playerY >> 8,
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        1
                    );

                    if (this.entities[entityIndex][EntitySlot.ANGLE] <= 135
                            && this.entities[entityIndex][EntitySlot.ANGLE] > 45) {
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
                    } else if (this.entities[entityIndex][EntitySlot.ANGLE] > 135
                            && this.entities[entityIndex][EntitySlot.ANGLE] <= 225) {
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                    } else if (this.entities[entityIndex][EntitySlot.ANGLE] > 225
                            && this.entities[entityIndex][EntitySlot.ANGLE] <= 315) {
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
                    } else if ((this.entities[entityIndex][EntitySlot.ANGLE] > 315
                            && this.entities[entityIndex][EntitySlot.ANGLE] <= 360)
                            || (this.entities[entityIndex][EntitySlot.ANGLE] > 0
                                    && this.entities[entityIndex][EntitySlot.ANGLE] <= 45)) {
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
                    }

                    this.setEntityState(entityIndex, 28);
                    this.entities[entityIndex][EntitySlot.SCREEN_X] =
                        (short) ((this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X]
                            + this.entities[entityIndex][EntitySlot.X]);
                    this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                        (short) ((this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y]
                            + this.entities[entityIndex][EntitySlot.Y]);
                    this.entities[entityIndex][EntitySlot.FRAME] = 0;
                } else {
                    byte v91 = this.game.nextRandomByte(1, 2);
                    if (v91 == 1) {
                        byte v92 = this.game.nextRandomByte(1, 3);
                        if (v92 == 1) {
                            this.setEntityState(entityIndex, 16);
                            int v93 = 8 + this.getEntityAnimationOffset(entityIndex);
                            this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v93);
                        } else if (v92 == 2) {
                            this.setEntityState(entityIndex, 17);
                            int v94 = 9 + this.getEntityAnimationOffset(entityIndex);
                            this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v94);
                        } else if (v92 == 3) {
                            for (int index8 = 0; index8 <= 48; index8 += this.game.tileWidth >> 1) {
                                if (this.isBlockedPoint(
                                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                                    this.entities[entityIndex][EntitySlot.Y] + index8
                                )
                                        || this.isBlockedPoint(
                                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                            this.entities[entityIndex][EntitySlot.Y] + index8
                                        )
                                        || this.intersectsBlockingObject(
                                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                                            this.entities[entityIndex][EntitySlot.Y] + index8,
                                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                            this.entities[entityIndex][EntitySlot.Y] + index8
                                        )) {
                                    this.entities[entityIndex][EntitySlot.X] -= this.game.getAnchoredX(0);
                                    this.entities[entityIndex][EntitySlot.Y] -= this.game.getAnchoredY(0);
                                    v87 = true;
                                    break;
                                }
                            }

                            if (v87) {
                                v91 = 2;
                            } else {
                                this.setEntityState(entityIndex, 22);
                                int v95 = 24 + this.getEntityAnimationOffset(entityIndex);
                                this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v95);
                            }
                        }
                    }

                    if (v91 == 2) {
                        if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                            this.onEntitySpotPlayer(entityIndex);
                        } else {
                            this.turnToFacePlayer(entityIndex);
                        }
                    }
                }
                break;
            case 17:
                boolean v96 = false;
                boolean v97 = false;

                if (this.entities[entityIndex][EntitySlot.MODE] != 7) {
                    if (this.isBlockedPoint(
                        this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                        this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex]
                    )
                            || this.isBlockedPoint(
                                this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                            )
                            || this.intersectsBlockingObject(
                                this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                                this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                            )
                            || this.overlapsPlayerBounds(
                                this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                                entityIndex
                            )
                            || this.overlapsPlayerBounds(
                                this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex],
                                entityIndex
                            )) {
                        v97 = true;
                    }

                    if (v97) {
                        this.entities[entityIndex][EntitySlot.X] -= this.game.getAnchoredX(0);
                        this.entities[entityIndex][EntitySlot.Y] -= this.game.getAnchoredY(0);

                        if (this.getDistance(
                            this.entities[entityIndex][EntitySlot.X],
                            this.entities[entityIndex][EntitySlot.Y],
                            this.game.playerX >> 8,
                            this.game.playerY >> 8
                        ) <= 720L) {
                            if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                                int v98 = (this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X];
                                int v99 = (this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y];

                                this.entities[entityIndex][EntitySlot.SCREEN_X] =
                                    (short) (v98 + this.entities[entityIndex][EntitySlot.X]);
                                this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                                    (short) (v99 + this.entities[entityIndex][EntitySlot.Y]);
                                this.setEntityState(entityIndex, 4);
                                this.game.setAnimation(
                                    100 + entityIndex,
                                    this.getEntityResourceId(entityIndex),
                                    4 + this.entities[entityIndex][EntitySlot.DIRECTION]
                                        + this.getEntityAnimationOffset(entityIndex)
                                );
                            } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                                    && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                                this.entities[entityIndex][10] = 0;
                                this.turnAtObstacle(entityIndex);
                            } else if (this.canAttackPlayer(entityIndex)
                                    && this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                                this.startAttack(entityIndex);
                            } else {
                                this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
                                this.entities[entityIndex][10] = 0;
                                this.setEntityState(entityIndex, 3);
                                this.game.setAnimation(
                                    100 + entityIndex,
                                    this.getEntityResourceId(entityIndex),
                                    17 + this.getEntityAnimationOffset(entityIndex)
                                );
                            }
                            break;
                        }
                    }

                    if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                            && this.entities[entityIndex][EntitySlot.TYPE] <= 7
                            && this.isPlayerTouchingEntity(entityIndex)) {
                        this.turnToFacePlayer(entityIndex);
                        break;
                    }
                }

                if (this.entities[entityIndex][EntitySlot.MODE] == 7) {
                    if (this.isPlayerTouchingEntity(entityIndex)) {
                        this.setEntityState(entityIndex, 16);
                        this.game.setAnimation(
                            100 + entityIndex,
                            this.getEntityResourceId(entityIndex),
                            44 + this.getEntityAnimationOffset(entityIndex)
                        );
                    }

                    if (this.entities[entityIndex][EntitySlot.X]
                        <= entityWaypoints[this.entities[entityIndex][EntitySlot.KIND]][0] - 160
                            && this.game.getAnimationElapsedTime(100 + entityIndex)
                                < this.getEntityStateDuration(entityIndex)) {
                        this.setEntityState(entityIndex, 16);
                        this.game.setAnimation(
                            100 + entityIndex,
                            this.getEntityResourceId(entityIndex),
                            44 + this.getEntityAnimationOffset(entityIndex)
                        );
                    }
                }

                if (this.game.getAnimationElapsedTime(100 + entityIndex) < this.getEntityStateDuration(entityIndex)) {
                    break;
                }

                if (this.entities[entityIndex][EntitySlot.MODE] == 7) {
                    this.setEntityState(entityIndex, 16);
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        44 + this.getEntityAnimationOffset(entityIndex)
                    );
                    break;
                }

                byte v100 = this.game.nextRandomByte(1, 2);
                if (v100 == 1) {
                    byte v101 = this.game.nextRandomByte(1, 3);
                    if (v101 == 1) {
                        this.setEntityState(entityIndex, 16);
                        int v102 = 8 + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v102);
                    } else if (v101 == 2) {
                        this.setEntityState(entityIndex, 17);
                        int v103 = 9 + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v103);
                    } else if (v101 == 3) {
                        for (int index9 = 0; index9 <= 48; index9 += this.game.tileWidth >> 1) {
                            if (this.isBlockedPoint(
                                this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] + index9
                            )
                                    || this.isBlockedPoint(
                                        this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                        this.entities[entityIndex][EntitySlot.Y] + index9
                                    )
                                    || this.intersectsBlockingObject(
                                        this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                                        this.entities[entityIndex][EntitySlot.Y] + index9,
                                        this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                        this.entities[entityIndex][EntitySlot.Y] + index9
                                    )) {
                                this.entities[entityIndex][EntitySlot.X] -= this.game.getAnchoredX(0);
                                this.entities[entityIndex][EntitySlot.Y] -= this.game.getAnchoredY(0);
                                v96 = true;
                                break;
                            }
                        }

                        if (v96) {
                            v100 = 2;
                        } else {
                            this.setEntityState(entityIndex, 22);
                            int v104 = 24 + this.getEntityAnimationOffset(entityIndex);
                            this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v104);
                        }
                    }
                }

                if (v100 == 2) {
                    if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                        this.onEntitySpotPlayer(entityIndex);
                    } else {
                        this.turnToFacePlayer(entityIndex);
                    }
                }
                break;
            case 18:
                boolean v105 = false;
                boolean v106 = false;

                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )
                        || this.overlapsPlayerBounds(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                            entityIndex
                        )
                        || this.overlapsPlayerBounds(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex],
                            entityIndex
                        )) {
                    v106 = true;
                }

                if (v106) {
                    this.entities[entityIndex][EntitySlot.X] -= this.game.getAnchoredX(0);
                    this.entities[entityIndex][EntitySlot.Y] -= this.game.getAnchoredY(0);

                    if (this.getDistance(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        this.game.playerX >> 8,
                        this.game.playerY >> 8
                    ) <= 720L) {
                        if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                            if (this.canAttackPlayer(entityIndex) && this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                                this.startAttack(entityIndex);
                                break;
                            }

                            int v107 = (this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X];
                            int v108 = (this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y];

                            this.entities[entityIndex][EntitySlot.SCREEN_X] =
                                (short) (v107 + this.entities[entityIndex][EntitySlot.X]);
                            this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                                (short) (v108 + this.entities[entityIndex][EntitySlot.Y]);
                            this.setEntityState(entityIndex, 4);
                            this.game.setAnimation(
                                100 + entityIndex,
                                this.getEntityResourceId(entityIndex),
                                4 + this.entities[entityIndex][EntitySlot.DIRECTION]
                                    + this.getEntityAnimationOffset(entityIndex)
                            );
                        } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                                && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                            this.entities[entityIndex][10] = 0;
                            this.turnAtObstacle(entityIndex);
                        } else if (this.canAttackPlayer(entityIndex)
                                && this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                            this.startAttack(entityIndex);
                        } else {
                            this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                            this.entities[entityIndex][10] = 0;
                            this.setEntityState(entityIndex, 3);
                            this.game.setAnimation(
                                100 + entityIndex,
                                this.getEntityResourceId(entityIndex),
                                19 + this.getEntityAnimationOffset(entityIndex)
                            );
                        }
                        break;
                    }
                }

                if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                        && this.entities[entityIndex][EntitySlot.TYPE] <= 7
                        && this.isPlayerTouchingEntity(entityIndex)) {
                    this.turnToFacePlayer(entityIndex);
                    break;
                }

                if (this.game.getAnimationElapsedTime(100 + entityIndex) < this.getEntityStateDuration(entityIndex)) {
                    break;
                }
                byte v109 = this.game.nextRandomByte(1, 2);
                if (v109 == 1) {
                    byte v110 = this.game.nextRandomByte(1, 3);
                    if (v110 == 1) {
                        this.setEntityState(entityIndex, 18);
                        int v111 = 12 + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v111);
                    } else if (v110 == 2) {
                        this.setEntityState(entityIndex, 19);
                        int v112 = 13 + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v112);
                    } else if (v110 == 3) {
                        int v113 = 0;
                        while (v113 <= 48) {
                            if ((this.entities[entityIndex][EntitySlot.TYPE] == 0
                                    && (this.isBlockedPoint(
                                        this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                                        this.entities[entityIndex][EntitySlot.Y] - v113
                                            + ShapeOffsets.EDGE_LINES_12_A[11][LineSlot.Y1]
                                    )
                                            || this.isBlockedPoint(
                                                this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                                this.entities[entityIndex][EntitySlot.Y] - v113
                                                    + ShapeOffsets.EDGE_LINES_12_A[11][LineSlot.Y1]
                                            )
                                            || this.intersectsBlockingObject(
                                                this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                                                this.entities[entityIndex][EntitySlot.Y] - v113
                                                    + ShapeOffsets.EDGE_LINES_12_A[11][LineSlot.Y1],
                                                this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                                this.entities[entityIndex][EntitySlot.Y] - v113
                                                    + ShapeOffsets.EDGE_LINES_12_A[11][LineSlot.Y1]
                                            )))
                                    || ((this.entities[entityIndex][EntitySlot.TYPE] == 8
                                            || this.entities[entityIndex][EntitySlot.TYPE] == 9)
                                            && (this.isBlockedPoint(
                                                this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                                                this.entities[entityIndex][EntitySlot.Y] - v113
                                                    + ShapeOffsets.EDGE_LINES_12_B[11][LineSlot.Y1]
                                            )
                                                    || this.isBlockedPoint(
                                                        this.entities[entityIndex][EntitySlot.X]
                                                            + this.edgeBoxX2[entityIndex],
                                                        this.entities[entityIndex][EntitySlot.Y] - v113
                                                            + ShapeOffsets.EDGE_LINES_12_B[11][LineSlot.Y1]
                                                    )
                                                    || this.intersectsBlockingObject(
                                                        this.entities[entityIndex][EntitySlot.X]
                                                            + this.edgeBoxX1[entityIndex],
                                                        this.entities[entityIndex][EntitySlot.Y] - v113
                                                            + ShapeOffsets.EDGE_LINES_12_B[11][LineSlot.Y1],
                                                        this.entities[entityIndex][EntitySlot.X]
                                                            + this.edgeBoxX2[entityIndex],
                                                        this.entities[entityIndex][EntitySlot.Y] - v113
                                                            + ShapeOffsets.EDGE_LINES_12_B[11][LineSlot.Y1]
                                                    )))
                                    || (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                                            && this.entities[entityIndex][EntitySlot.TYPE] <= 7
                                            && (this.isBlockedPoint(
                                                this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                                                this.entities[entityIndex][EntitySlot.Y] - v113
                                                    + ShapeOffsets.EDGE_LINES_12_C[11][LineSlot.Y1]
                                            )
                                                    || this.isBlockedPoint(
                                                        this.entities[entityIndex][EntitySlot.X]
                                                            + this.edgeBoxX2[entityIndex],
                                                        this.entities[entityIndex][EntitySlot.Y] - v113
                                                            + ShapeOffsets.EDGE_LINES_12_C[11][LineSlot.Y1]
                                                    )
                                                    || this.intersectsBlockingObject(
                                                        this.entities[entityIndex][EntitySlot.X]
                                                            + this.edgeBoxX1[entityIndex],
                                                        this.entities[entityIndex][EntitySlot.Y] - v113
                                                            + ShapeOffsets.EDGE_LINES_12_C[11][LineSlot.Y1],
                                                        this.entities[entityIndex][EntitySlot.X]
                                                            + this.edgeBoxX2[entityIndex],
                                                        this.entities[entityIndex][EntitySlot.Y] - v113
                                                            + ShapeOffsets.EDGE_LINES_12_C[11][LineSlot.Y1]
                                                    )))) {
                                this.entities[entityIndex][EntitySlot.X] -= this.game.getAnchoredX(0);
                                this.entities[entityIndex][EntitySlot.Y] -= this.game.getAnchoredY(0);
                                v105 = true;
                                break;
                            } else {
                                v113 += this.game.tileWidth >> 1;
                            }
                        }

                        if (v105) {
                            v109 = 2;
                        } else {
                            this.setEntityState(entityIndex, 23);
                            int v114 = 26 + this.getEntityAnimationOffset(entityIndex);
                            this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v114);
                        }
                    }
                }

                if (v109 == 2) {
                    if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                        this.onEntitySpotPlayer(entityIndex);
                    } else {
                        this.turnToFacePlayer(entityIndex);
                    }
                }
                break;
            case 19:
                boolean v115 = false;
                boolean v116 = false;

                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )
                        || this.overlapsPlayerBounds(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                            entityIndex
                        )
                        || this.overlapsPlayerBounds(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex],
                            entityIndex
                        )) {
                    v116 = true;
                }

                if (v116) {
                    this.entities[entityIndex][EntitySlot.X] -= this.game.getAnchoredX(0);
                    this.entities[entityIndex][EntitySlot.Y] -= this.game.getAnchoredY(0);

                    if (this.getDistance(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        this.game.playerX >> 8,
                        this.game.playerY >> 8
                    ) <= 720L) {
                        if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                            int v117 = (this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X];
                            int v118 = (this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y];

                            this.entities[entityIndex][EntitySlot.SCREEN_X] =
                                (short) (v117 + this.entities[entityIndex][EntitySlot.X]);
                            this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                                (short) (v118 + this.entities[entityIndex][EntitySlot.Y]);
                            this.setEntityState(entityIndex, 4);
                            this.game.setAnimation(
                                100 + entityIndex,
                                this.getEntityResourceId(entityIndex),
                                4 + this.entities[entityIndex][EntitySlot.DIRECTION]
                                    + this.getEntityAnimationOffset(entityIndex)
                            );
                        } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                                && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                            this.entities[entityIndex][10] = 0;
                            this.turnAtObstacle(entityIndex);
                        } else if (this.canAttackPlayer(entityIndex)
                                && this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                            this.startAttack(entityIndex);
                        } else {
                            this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
                            this.entities[entityIndex][10] = 0;
                            this.setEntityState(entityIndex, 3);
                            this.game.setAnimation(
                                100 + entityIndex,
                                this.getEntityResourceId(entityIndex),
                                17 + this.getEntityAnimationOffset(entityIndex)
                            );
                        }
                        break;
                    }
                }

                if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                        && this.entities[entityIndex][EntitySlot.TYPE] <= 7
                        && this.isPlayerTouchingEntity(entityIndex)) {
                    this.turnToFacePlayer(entityIndex);
                    break;
                }

                if (this.game.getAnimationElapsedTime(100 + entityIndex) < this.getEntityStateDuration(entityIndex)) {
                    break;
                }
                byte v119 = this.game.nextRandomByte(1, 2);
                if (v119 == 1) {
                    byte v120 = this.game.nextRandomByte(1, 3);
                    if (v120 == 1) {
                        this.setEntityState(entityIndex, 18);
                        int v121 = 12 + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v121);
                    } else if (v120 == 2) {
                        this.setEntityState(entityIndex, 19);
                        int v122 = 13 + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v122);
                    } else if (v120 == 3) {
                        int v123 = 0;
                        while (v123 <= 48) {
                            if ((this.entities[entityIndex][EntitySlot.TYPE] == 0
                                    && (this.isBlockedPoint(
                                        this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                                        this.entities[entityIndex][EntitySlot.Y] - v123
                                            + ShapeOffsets.EDGE_LINES_12_A[11][LineSlot.Y1]
                                    )
                                            || this.isBlockedPoint(
                                                this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                                this.entities[entityIndex][EntitySlot.Y] - v123
                                                    + ShapeOffsets.EDGE_LINES_12_A[11][LineSlot.Y1]
                                            )
                                            || this.intersectsBlockingObject(
                                                this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                                                this.entities[entityIndex][EntitySlot.Y] - v123
                                                    + ShapeOffsets.EDGE_LINES_12_A[11][LineSlot.Y1],
                                                this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                                this.entities[entityIndex][EntitySlot.Y] - v123
                                                    + ShapeOffsets.EDGE_LINES_12_A[11][LineSlot.Y1]
                                            )))
                                    || ((this.entities[entityIndex][EntitySlot.TYPE] == 8
                                            || this.entities[entityIndex][EntitySlot.TYPE] == 9)
                                            && (this.isBlockedPoint(
                                                this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                                                this.entities[entityIndex][EntitySlot.Y] - v123
                                                    + ShapeOffsets.EDGE_LINES_12_B[11][LineSlot.Y1]
                                            )
                                                    || this.isBlockedPoint(
                                                        this.entities[entityIndex][EntitySlot.X]
                                                            + this.edgeBoxX2[entityIndex],
                                                        this.entities[entityIndex][EntitySlot.Y] - v123
                                                            + ShapeOffsets.EDGE_LINES_12_B[11][LineSlot.Y1]
                                                    )
                                                    || this.intersectsBlockingObject(
                                                        this.entities[entityIndex][EntitySlot.X]
                                                            + this.edgeBoxX1[entityIndex],
                                                        this.entities[entityIndex][EntitySlot.Y] - v123
                                                            + ShapeOffsets.EDGE_LINES_12_B[11][LineSlot.Y1],
                                                        this.entities[entityIndex][EntitySlot.X]
                                                            + this.edgeBoxX2[entityIndex],
                                                        this.entities[entityIndex][EntitySlot.Y] - v123
                                                            + ShapeOffsets.EDGE_LINES_12_B[11][LineSlot.Y1]
                                                    )))
                                    || (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                                            && this.entities[entityIndex][EntitySlot.TYPE] <= 7
                                            && (this.isBlockedPoint(
                                                this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                                                this.entities[entityIndex][EntitySlot.Y] - v123
                                                    + ShapeOffsets.EDGE_LINES_12_C[11][LineSlot.Y1]
                                            )
                                                    || this.isBlockedPoint(
                                                        this.entities[entityIndex][EntitySlot.X]
                                                            + this.edgeBoxX2[entityIndex],
                                                        this.entities[entityIndex][EntitySlot.Y] - v123
                                                            + ShapeOffsets.EDGE_LINES_12_C[11][LineSlot.Y1]
                                                    )
                                                    || this.intersectsBlockingObject(
                                                        this.entities[entityIndex][EntitySlot.X]
                                                            + this.edgeBoxX1[entityIndex],
                                                        this.entities[entityIndex][EntitySlot.Y] - v123
                                                            + ShapeOffsets.EDGE_LINES_12_C[11][LineSlot.Y1],
                                                        this.entities[entityIndex][EntitySlot.X]
                                                            + this.edgeBoxX2[entityIndex],
                                                        this.entities[entityIndex][EntitySlot.Y] - v123
                                                            + ShapeOffsets.EDGE_LINES_12_C[11][LineSlot.Y1]
                                                    )))) {
                                this.entities[entityIndex][EntitySlot.X] -= this.game.getAnchoredX(0);
                                this.entities[entityIndex][EntitySlot.Y] -= this.game.getAnchoredY(0);
                                v115 = true;
                                break;
                            } else {
                                v123 += this.game.tileWidth >> 1;
                            }
                        }

                        if (v115) {
                            v119 = 2;
                        } else {
                            this.setEntityState(entityIndex, 23);
                            int v124 = 26 + this.getEntityAnimationOffset(entityIndex);
                            this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v124);
                        }
                    }
                }

                if (v119 == 2) {
                    if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                        this.onEntitySpotPlayer(entityIndex);
                    } else {
                        this.turnToFacePlayer(entityIndex);
                    }
                }
                break;
            case 20:
                int v125 = -1;
                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )) {
                    this.entities[entityIndex][EntitySlot.X] -= 2 * this.game.getAnchoredX(0);
                    this.entities[entityIndex][EntitySlot.Y] -= 2 * this.game.getAnchoredY(0);

                    if (this.getDistance(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        this.game.playerX >> 8,
                        this.game.playerY >> 8
                    ) <= 720L) {
                        if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                            this.onEntitySpotPlayer(entityIndex);
                        } else {
                            this.turnToFacePlayer(entityIndex);
                        }
                    }
                } else if (this.game.getAnimationElapsedTime(100 + entityIndex)
                    >= this.getEntityStateDuration(entityIndex)) {
                    byte v126 = this.game.nextRandomByte(1, 2);
                    if (v126 == 1) {
                        byte v127 = this.game.nextRandomByte(1, 2);
                        if (v127 == 1) {
                            this.setEntityState(entityIndex, 12);
                            v125 = 15 + this.getEntityAnimationOffset(entityIndex);
                        } else if (v127 == 2) {
                            this.setEntityState(entityIndex, 13);
                            v125 = 14 + this.getEntityAnimationOffset(entityIndex);
                        }

                        this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v125);
                    } else if (v126 == 2) {
                        if (this.getDistance(
                            this.entities[entityIndex][EntitySlot.X],
                            this.entities[entityIndex][EntitySlot.Y],
                            this.game.playerX >> 8,
                            this.game.playerY >> 8
                        ) <= 720L
                                && this.entitySeesPlayer(entityIndex)
                                && !this.isSightBlockedByObject(entityIndex)) {
                            this.onEntitySpotPlayer(entityIndex);
                        } else {
                            this.turnToFacePlayer(entityIndex);
                        }
                    }
                }
                break;
            case 21:
                int v128 = -1;
                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )) {
                    this.entities[entityIndex][EntitySlot.X] -= 2 * this.game.getAnchoredX(0);
                    this.entities[entityIndex][EntitySlot.Y] -= 2 * this.game.getAnchoredY(0);

                    if (this.getDistance(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        this.game.playerX >> 8,
                        this.game.playerY >> 8
                    ) <= 720L) {
                        if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                            this.onEntitySpotPlayer(entityIndex);
                        } else {
                            this.turnToFacePlayer(entityIndex);
                        }
                        break;
                    }
                }

                if (this.game.getAnimationElapsedTime(100 + entityIndex) < this.getEntityStateDuration(entityIndex)) {
                    break;
                }
                byte v129 = this.game.nextRandomByte(1, 2);
                if (v129 == 1) {
                    byte v130 = this.game.nextRandomByte(1, 2);
                    if (v130 == 1) {
                        this.setEntityState(entityIndex, 14);
                        v128 = 11 + this.getEntityAnimationOffset(entityIndex);
                    } else if (v130 == 2) {
                        this.setEntityState(entityIndex, 15);
                        v128 = 10 + this.getEntityAnimationOffset(entityIndex);
                    }

                    this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v128);
                } else if (v129 == 2) {
                    if (this.getDistance(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        this.game.playerX >> 8,
                        this.game.playerY >> 8
                    ) <= 720L
                            && this.entitySeesPlayer(entityIndex)
                            && !this.isSightBlockedByObject(entityIndex)) {
                        this.onEntitySpotPlayer(entityIndex);
                    } else {
                        this.turnToFacePlayer(entityIndex);
                    }
                }
                break;
            case 22:
                int v131 = -1;
                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )) {
                    this.entities[entityIndex][EntitySlot.X] -= 2 * this.game.getAnchoredX(0);
                    this.entities[entityIndex][EntitySlot.Y] -= 2 * this.game.getAnchoredY(0);

                    if (this.getDistance(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        this.game.playerX >> 8,
                        this.game.playerY >> 8
                    ) <= 720L) {
                        if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                            this.onEntitySpotPlayer(entityIndex);
                        } else {
                            this.turnToFacePlayer(entityIndex);
                        }
                        break;
                    }
                }

                if (this.game.getAnimationElapsedTime(100 + entityIndex) < this.getEntityStateDuration(entityIndex)) {
                    break;
                }
                byte v132 = this.game.nextRandomByte(1, 2);
                if (v132 == 1) {
                    byte v133 = this.game.nextRandomByte(1, 2);
                    if (v133 == 1) {
                        this.setEntityState(entityIndex, 16);
                        v131 = 8 + this.getEntityAnimationOffset(entityIndex);
                    } else if (v133 == 2) {
                        this.setEntityState(entityIndex, 17);
                        v131 = 9 + this.getEntityAnimationOffset(entityIndex);
                    }

                    this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v131);
                } else if (v132 == 2) {
                    if (this.getDistance(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        this.game.playerX >> 8,
                        this.game.playerY >> 8
                    ) <= 720L
                            && this.entitySeesPlayer(entityIndex)
                            && !this.isSightBlockedByObject(entityIndex)) {
                        this.onEntitySpotPlayer(entityIndex);
                    } else {
                        this.turnToFacePlayer(entityIndex);
                    }
                }
                break;
            case 23:
                int v134 = -1;
                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )) {
                    this.entities[entityIndex][EntitySlot.X] -= 2 * this.game.getAnchoredX(0);
                    this.entities[entityIndex][EntitySlot.Y] -= 2 * this.game.getAnchoredY(0);

                    if (this.getDistance(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        this.game.playerX >> 8,
                        this.game.playerY >> 8
                    ) <= 720L) {
                        if (this.entitySeesPlayer(entityIndex)) {
                            this.onEntitySpotPlayer(entityIndex);
                        } else {
                            this.turnToFacePlayer(entityIndex);
                        }
                        break;
                    }
                }

                if (this.game.getAnimationElapsedTime(100 + entityIndex) < this.getEntityStateDuration(entityIndex)) {
                    break;
                }
                byte v135 = this.game.nextRandomByte(1, 2);
                if (v135 == 1) {
                    byte v136 = this.game.nextRandomByte(1, 2);
                    if (v136 == 1) {
                        this.setEntityState(entityIndex, 18);
                        v134 = 12 + this.getEntityAnimationOffset(entityIndex);
                    } else if (v136 == 2) {
                        this.setEntityState(entityIndex, 19);
                        v134 = 13 + this.getEntityAnimationOffset(entityIndex);
                    }

                    this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v134);
                } else if (v135 == 2) {
                    if (this.getDistance(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        this.game.playerX >> 8,
                        this.game.playerY >> 8
                    ) <= 720L
                            && this.entitySeesPlayer(entityIndex)
                            && !this.isSightBlockedByObject(entityIndex)) {
                        this.onEntitySpotPlayer(entityIndex);
                    } else {
                        this.turnToFacePlayer(entityIndex);
                    }
                }
                break;
            case 24:
                boolean v137 = false;
                int v138 = 0;
                int v139 = 0;
                int v140 = 0;
                int v141 = 0;

                if (this.entities[entityIndex][EntitySlot.DIRECTION] == 0) {
                    v140 = 37;
                } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 1) {
                    v141 = -25;
                } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 2) {
                    v139 = -25;
                    v140 = 37;
                    v141 = -25;
                } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 3) {
                    v138 = 37;
                    v140 = 37;
                    v141 = -25;
                }

                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + v138,
                    this.entities[entityIndex][EntitySlot.Y] + v139
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + v140,
                            this.entities[entityIndex][EntitySlot.Y] + v141
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + v138,
                            this.entities[entityIndex][EntitySlot.Y] + v139,
                            this.entities[entityIndex][EntitySlot.X] + v140,
                            this.entities[entityIndex][EntitySlot.Y] + v141
                        )) {
                    v137 = true;
                }

                if (this.getDistance(
                    this.entities[entityIndex][EntitySlot.X],
                    this.entities[entityIndex][EntitySlot.Y],
                    this.game.playerX >> 8,
                    this.game.playerY >> 8
                ) > 720L) {
                    this.turnToFacePlayer(entityIndex);
                    break;
                }

                if (this.entities[entityIndex][EntitySlot.TYPE] == 2
                        || this.entities[entityIndex][EntitySlot.TYPE] == 4
                        || this.entities[entityIndex][EntitySlot.TYPE] == 6
                        || this.entities[entityIndex][EntitySlot.TYPE] == 7) {
                    this.currentAnimationFrame[entityIndex] = this.game.getCurrentFrameIndex(100 + entityIndex);

                    if (this.currentAnimationFrame[entityIndex] != this.previousAnimationFrame[entityIndex]) {
                        if (this.currentAnimationFrame[entityIndex] == 1
                                && this.entities[entityIndex][EntitySlot.FRAME] == 0) {
                            this.game.spawnAimedEffect(
                                21,
                                this.entities[entityIndex][EntitySlot.X]
                                    + ShapeOffsets.POINT_OFFSETS_B[this.entities[entityIndex][EntitySlot.DIRECTION]][
                                        PointSlot.X
                                    ],
                                this.entities[entityIndex][EntitySlot.Y]
                                    + ShapeOffsets.POINT_OFFSETS_B[this.entities[entityIndex][EntitySlot.DIRECTION]][
                                        PointSlot.Y
                                    ],
                                2,
                                entityIndex
                            );
                            this.game.playSound(19);
                        }

                        this.previousAnimationFrame[entityIndex] = this.currentAnimationFrame[entityIndex];
                    }
                } else if ((this.entities[entityIndex][EntitySlot.TYPE] == 1
                        || this.entities[entityIndex][EntitySlot.TYPE] == 3
                        || this.entities[entityIndex][EntitySlot.TYPE] == 5)
                        && this.game.getCurrentFrameIndex(100 + entityIndex) == 2
                        && this.entities[entityIndex][EntitySlot.FRAME] == 0) {
                    this.game.spawnAimedEffect(
                        19,
                        this.entities[entityIndex][EntitySlot.X]
                            + ShapeOffsets.POINT_OFFSETS_A[this.entities[entityIndex][EntitySlot.DIRECTION]][
                                PointSlot.X
                            ],
                        this.entities[entityIndex][EntitySlot.Y]
                            + ShapeOffsets.POINT_OFFSETS_A[this.entities[entityIndex][EntitySlot.DIRECTION]][
                                PointSlot.Y
                            ],
                        2,
                        entityIndex
                    );
                    this.entities[entityIndex][EntitySlot.FRAME] = 1;
                    this.game.playSound(18);
                }

                if (this.game.getAnimationElapsedTime(100 + entityIndex) < this.getEntityActionDuration(entityIndex)) {
                    break;
                }

                if (v137) {
                    switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
                        case 0:
                            this.entities[entityIndex][EntitySlot.Y] -= 8;
                            break;
                        case 1:
                            this.entities[entityIndex][EntitySlot.X] += 8;
                            break;
                        case 2:
                            this.entities[entityIndex][EntitySlot.Y] += 8;
                            break;
                        case 3:
                            this.entities[entityIndex][EntitySlot.X] -= 8;
                            break;
                    }
                }

                this.entities[entityIndex][EntitySlot.FRAME] = 1;
                byte v142 = this.game.nextRandomByte(0, 3);
                if (v142 == 0 || v142 == 3) {
                    this.entities[entityIndex][10] = 0;
                    this.turnAtObstacle(entityIndex);
                } else {
                    this.trySideStep(entityIndex);
                }
                break;
            case 26:
                boolean v143 = false;
                this.currentAnimationFrame[entityIndex] = this.game.getCurrentFrameIndex(100 + entityIndex);

                if ((((this.entities[entityIndex][EntitySlot.TYPE] == 1
                        || this.entities[entityIndex][EntitySlot.TYPE] == 3
                        || this.entities[entityIndex][EntitySlot.TYPE] == 5)
                        && this.currentAnimationFrame[entityIndex] == 2)
                        || ((this.entities[entityIndex][EntitySlot.TYPE] == 2
                                || this.entities[entityIndex][EntitySlot.TYPE] == 4
                                || this.entities[entityIndex][EntitySlot.TYPE] == 6
                                || this.entities[entityIndex][EntitySlot.TYPE] == 7)
                                && this.currentAnimationFrame[entityIndex] == 1))
                        && this.currentAnimationFrame[entityIndex] != this.previousAnimationFrame[entityIndex]) {
                    if (this.entities[entityIndex][EntitySlot.TYPE] == 1
                            || this.entities[entityIndex][EntitySlot.TYPE] == 3
                            || this.entities[entityIndex][EntitySlot.TYPE] == 5) {
                        this.game.setAnimation(
                            250 + entityIndex,
                            9217,
                            53 + this.entities[entityIndex][EntitySlot.DIRECTION]
                        );
                        this.game.spawnEntityEffectWithFrame(
                            30,
                            this.entities[entityIndex][EntitySlot.X] << 8,
                            this.entities[entityIndex][EntitySlot.Y] << 8,
                            250 + entityIndex,
                            entityIndex,
                            53 + this.entities[entityIndex][EntitySlot.DIRECTION]
                        );
                    } else {
                        this.game.setAnimation(
                            300 + entityIndex,
                            9217,
                            61 + this.entities[entityIndex][EntitySlot.DIRECTION]
                        );
                        this.game.spawnEntityEffectWithFrame(
                            32,
                            this.entities[entityIndex][EntitySlot.X] << 8,
                            this.entities[entityIndex][EntitySlot.Y] << 8,
                            300 + entityIndex,
                            entityIndex,
                            61 + this.entities[entityIndex][EntitySlot.DIRECTION]
                        );
                    }

                    this.previousAnimationFrame[entityIndex] = this.currentAnimationFrame[entityIndex];
                }

                int v144 = 0;
                int v145 = 0;
                int v146 = 0;
                int v147 = 0;

                if (this.entities[entityIndex][EntitySlot.DIRECTION] == 0) {
                    v146 = 37;
                } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 1) {
                    v147 = -25;
                } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 2) {
                    v145 = -25;
                    v146 = 37;
                    v147 = -25;
                } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 3) {
                    v144 = 37;
                    v146 = 37;
                    v147 = -25;
                }

                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + v144,
                    this.entities[entityIndex][EntitySlot.Y] + v145
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + v146,
                            this.entities[entityIndex][EntitySlot.Y] + v147
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + v144,
                            this.entities[entityIndex][EntitySlot.Y] + v145,
                            this.entities[entityIndex][EntitySlot.X] + v146,
                            this.entities[entityIndex][EntitySlot.Y] + v147
                        )) {
                    v143 = true;
                }
                short[] v148 = new short[5];
                this.game.getAnimationHitboxes(v148, 100 + entityIndex, 0);
                v148[0] += this.entities[entityIndex][EntitySlot.X];
                v148[1] += this.entities[entityIndex][EntitySlot.Y];

                if (this.game.playerDirection == 1) {
                    if (v148[2] > 0
                            && v148[3] > 0
                            && AppCanvas.intersects(
                                v148[0],
                                v148[1],
                                v148[2],
                                v148[3],
                                (this.game.playerX >> 8) - 16,
                                (this.game.playerY >> 8) - 50,
                                35,
                                30
                            )
                            && this.game.viewMode != 3
                            && this.game.viewMode != 4
                            && !this.game.damageFlashActive) {
                        this.game.receiveDamageFromEntity(10, entityIndex);
                    }
                } else if (v148[2] > 0
                        && v148[3] > 0
                        && AppCanvas.intersects(
                            v148[0],
                            v148[1],
                            v148[2],
                            v148[3],
                            (this.game.playerX >> 8) - 16,
                            (this.game.playerY >> 8) - 50,
                            35,
                            30
                        )
                        && this.game.viewMode != 3
                        && this.game.viewMode != 4
                        && !this.game.damageFlashActive) {
                    this.game.receiveDamageFromEntity(10, entityIndex);
                }

                if (this.game.getAnimationElapsedTime(100 + entityIndex) < this.getEntityActionDuration(entityIndex)) {
                    break;
                }

                if (v143) {
                    switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
                        case 0:
                            this.entities[entityIndex][EntitySlot.Y] -= 8;
                            break;
                        case 1:
                            this.entities[entityIndex][EntitySlot.X] += 8;
                            break;
                        case 2:
                            this.entities[entityIndex][EntitySlot.Y] += 8;
                            break;
                        case 3:
                            this.entities[entityIndex][EntitySlot.X] -= 8;
                            break;
                    }
                }

                this.turnAtObstacle(entityIndex);
                this.entities[entityIndex][10] = 0;
                break;
            case 27:
                if (this.entities[entityIndex][23] != 99) {
                    if (this.game.level == 1) {
                        if (this.entities[entityIndex][36] < 0
                                && this.entities[entityIndex][EntitySlot.STATE] != 8
                                && this.entities[entityIndex][EntitySlot.STATE] != 0
                                && this.entities[entityIndex][EntitySlot.STATE] != 32) {
                            if (this.game.getAnimationElapsedTime(100 + entityIndex)
                                >= this.getEntityActionDuration(entityIndex)) {
                                this.setEntityState(entityIndex, 27);
                                int v149 = 36 + this.entities[entityIndex][EntitySlot.DIRECTION]
                                    + this.getEntityAnimationOffset(entityIndex);
                                this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v149);
                            }
                        } else if (this.game.getAnimationElapsedTime(100 + entityIndex)
                            >= this.getEntityActionDuration(entityIndex)) {
                            if (this.entities[entityIndex][5] <= 0) {
                                this.setEntityState(entityIndex, 0);
                            } else {
                                this.turnToFacePlayer(entityIndex);
                            }
                        }
                    } else if (this.game.getAnimationElapsedTime(100 + entityIndex)
                        >= this.getEntityActionDuration(entityIndex)) {
                        if (this.entities[entityIndex][EntitySlot.MODE] == 7) {
                            if (this.escapeStage == 0) {
                                this.entities[entityIndex][EntitySlot.ANGLE] = (short) this.game.calculateAngleBetweenPoints(
                                    (this.game.playerX >> 8) - 16,
                                    this.game.playerY >> 8,
                                    this.entities[entityIndex][EntitySlot.X],
                                    this.entities[entityIndex][EntitySlot.Y],
                                    1
                                );

                                if (this.entities[entityIndex][EntitySlot.ANGLE] <= 135
                                        && this.entities[entityIndex][EntitySlot.ANGLE] > 45) {
                                    this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
                                } else if (this.entities[entityIndex][EntitySlot.ANGLE] > 135
                                        && this.entities[entityIndex][EntitySlot.ANGLE] <= 225) {
                                    this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                                } else if (this.entities[entityIndex][EntitySlot.ANGLE] > 225
                                        && this.entities[entityIndex][EntitySlot.ANGLE] <= 315) {
                                    this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
                                } else if ((this.entities[entityIndex][EntitySlot.ANGLE] > 315
                                        && this.entities[entityIndex][EntitySlot.ANGLE] <= 360)
                                        || (this.entities[entityIndex][EntitySlot.ANGLE] > 0
                                                && this.entities[entityIndex][EntitySlot.ANGLE] <= 45)) {
                                    this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
                                }

                                this.setEntityState(entityIndex, 28);
                                this.entities[entityIndex][EntitySlot.SCREEN_X] =
                                    (short) ((this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X]
                                        + this.entities[entityIndex][EntitySlot.X]);
                                this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                                    (short) ((this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y]
                                        + this.entities[entityIndex][EntitySlot.Y]);
                                this.entities[entityIndex][EntitySlot.FRAME] = 0;
                            } else if (this.entities[entityIndex][EntitySlot.BOX_LEFT] == -11
                                    && Math.abs(this.entities[entityIndex][10]) < this.exitDistanceY) {
                                this.entities[entityIndex][EntitySlot.STATE] = 36;
                                this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
                                this.game.setAnimation(
                                    100 + entityIndex,
                                    this.getEntityResourceId(entityIndex),
                                    16 + this.getEntityAnimationOffset(entityIndex)
                                        + this.entities[entityIndex][EntitySlot.DIRECTION]
                                );
                            } else if (this.entities[entityIndex][EntitySlot.BOX_LEFT] == -11
                                    && Math.abs(this.entities[entityIndex][10]) >= this.exitDistanceY) {
                                this.entities[entityIndex][EntitySlot.BOX_LEFT] = -12;
                                this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                                this.entities[entityIndex][EntitySlot.STATE] = 36;
                                this.game.setAnimation(
                                    100 + entityIndex,
                                    this.getEntityResourceId(entityIndex),
                                    16 + this.getEntityAnimationOffset(entityIndex)
                                        + this.entities[entityIndex][EntitySlot.DIRECTION]
                                );
                                this.entities[entityIndex][10] = 0;
                            } else if (this.entities[entityIndex][EntitySlot.BOX_LEFT] == -12) {
                                this.entities[entityIndex][EntitySlot.STATE] = 36;
                                this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                                this.game.setAnimation(
                                    100 + entityIndex,
                                    this.getEntityResourceId(entityIndex),
                                    16 + this.getEntityAnimationOffset(entityIndex)
                                        + this.entities[entityIndex][EntitySlot.DIRECTION]
                                );
                            }
                        } else if (this.entities[entityIndex][5] <= 0) {
                            this.setEntityState(entityIndex, 0);
                        } else {
                            this.turnToFacePlayer(entityIndex);
                        }
                    }
                } else {
                    this.setEntityState(entityIndex, 27);
                    int v150 = 36 + this.entities[entityIndex][EntitySlot.DIRECTION]
                        + this.getEntityAnimationOffset(entityIndex);
                    this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v150);
                }
                break;
            case 28:
                if (this.entities[entityIndex][EntitySlot.MODE] == 7) {
                    this.setEntityState(entityIndex, 29);
                    this.entities[entityIndex][EntitySlot.FRAME] = 0;
                    this.animationId = 40 + this.entities[entityIndex][EntitySlot.DIRECTION]
                        + this.getEntityAnimationOffset(entityIndex);
                    this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), this.animationId);
                } else if (this.getDistance(
                    this.entities[entityIndex][EntitySlot.X],
                    this.entities[entityIndex][EntitySlot.Y],
                    this.game.playerCenterX,
                    this.game.playerY >> 8
                ) <= 720L) {
                    this.setEntityState(entityIndex, 29);
                    this.entities[entityIndex][EntitySlot.FRAME] = 0;
                    this.animationId = 28 + this.entities[entityIndex][EntitySlot.DIRECTION]
                        + this.getEntityAnimationOffset(entityIndex);
                    this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), this.animationId);
                }
                break;
            case 29:
                boolean v151 = false;
                if (this.entities[entityIndex][EntitySlot.FRAME] == 0) {
                    this.entities[entityIndex][EntitySlot.ANGLE] = (short) this.game.calculateAngleBetweenPoints(
                        this.game.playerX >> 8,
                        this.game.playerY >> 8,
                        this.entities[entityIndex][EntitySlot.X]
                            + ShapeOffsets.POINT_OFFSETS_MUZZLE[this.entities[entityIndex][EntitySlot.DIRECTION]][
                                PointSlot.X
                            ],
                        this.entities[entityIndex][EntitySlot.Y]
                            + ShapeOffsets.POINT_OFFSETS_MUZZLE[this.entities[entityIndex][EntitySlot.DIRECTION]][
                                PointSlot.Y
                            ],
                        1
                    );

                    int v152 = this.entities[entityIndex][EntitySlot.X]
                        + ShapeOffsets.POINT_OFFSETS_MUZZLE[this.entities[entityIndex][EntitySlot.DIRECTION]][
                            PointSlot.X
                        ] + this.game.cosScaled(25, this.entities[entityIndex][EntitySlot.ANGLE]);
                    int v153 = this.entities[entityIndex][EntitySlot.Y]
                        + ShapeOffsets.POINT_OFFSETS_MUZZLE[this.entities[entityIndex][EntitySlot.DIRECTION]][
                            PointSlot.Y
                        ]
                        + this.game.calculateNegativeSineComponent(
                            25,
                            this.entities[entityIndex][EntitySlot.ANGLE]
                        );

                    if ((this.entities[entityIndex][EntitySlot.MODE] != 7
                            && this.game.getCurrentFrameIndex(100 + entityIndex) == 7)
                            || (this.entities[entityIndex][EntitySlot.MODE] == 7
                                    && this.game.getCurrentFrameIndex(100 + entityIndex) == 3)) {
                        this.game.spawnAimedEffect(22, v152, v153, 2, entityIndex);
                        this.entities[entityIndex][EntitySlot.FRAME] = 1;
                    }
                }

                int v154 = 0;
                int v155 = 0;
                int v156 = 0;
                int v157 = 0;

                if (this.entities[entityIndex][EntitySlot.DIRECTION] == 0) {
                    v156 = 35;
                } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 1) {
                    v157 = -20;
                } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 2) {
                    v155 = -20;
                    v156 = 35;
                    v157 = -20;
                } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 3) {
                    v154 = 35;
                    v156 = 35;
                    v157 = -20;
                }

                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + v154,
                    this.entities[entityIndex][EntitySlot.Y] + v155
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + v156,
                            this.entities[entityIndex][EntitySlot.Y] + v157
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + v154,
                            this.entities[entityIndex][EntitySlot.Y] + v155,
                            this.entities[entityIndex][EntitySlot.X] + v156,
                            this.entities[entityIndex][EntitySlot.Y] + v157
                        )) {
                    v151 = true;
                }
                if (this.game.getAnimationElapsedTime(100 + entityIndex) < this.getEntityActionDuration(entityIndex)) {
                    break;
                }

                if (this.entities[entityIndex][EntitySlot.MODE] == 7) {
                    if (!this.entitySeesPlayer(entityIndex)) {
                        this.setEntityState(entityIndex, 2);
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
                        this.game.setAnimation(
                            100 + entityIndex,
                            this.getEntityResourceId(entityIndex),
                            this.entities[entityIndex][EntitySlot.DIRECTION]
                                + this.getEntityAnimationOffset(entityIndex)
                        );
                        break;
                    }

                    this.entities[entityIndex][EntitySlot.ANGLE] = (short) this.game.calculateAngleBetweenPoints(
                        (this.game.playerX >> 8) - 16,
                        this.game.playerY >> 8,
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        1
                    );

                    if (this.entities[entityIndex][EntitySlot.ANGLE] <= 135
                            && this.entities[entityIndex][EntitySlot.ANGLE] > 45) {
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
                    } else if (this.entities[entityIndex][EntitySlot.ANGLE] > 135
                            && this.entities[entityIndex][EntitySlot.ANGLE] <= 225) {
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                    } else if (this.entities[entityIndex][EntitySlot.ANGLE] > 225
                            && this.entities[entityIndex][EntitySlot.ANGLE] <= 315) {
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
                    } else if ((this.entities[entityIndex][EntitySlot.ANGLE] > 315
                            && this.entities[entityIndex][EntitySlot.ANGLE] <= 360)
                            || (this.entities[entityIndex][EntitySlot.ANGLE] > 0
                                    && this.entities[entityIndex][EntitySlot.ANGLE] <= 45)) {
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
                    }

                    this.setEntityState(entityIndex, 28);
                    this.entities[entityIndex][EntitySlot.SCREEN_X] =
                        (short) ((this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X]
                            + this.entities[entityIndex][EntitySlot.X]);
                    this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                        (short) ((this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y]
                            + this.entities[entityIndex][EntitySlot.Y]);
                    this.entities[entityIndex][EntitySlot.FRAME] = 0;
                } else {
                    if (v151) {
                        switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
                            case 0:
                                this.entities[entityIndex][EntitySlot.Y] -= 8;
                                break;
                            case 1:
                                this.entities[entityIndex][EntitySlot.X] += 8;
                                break;
                            case 2:
                                this.entities[entityIndex][EntitySlot.Y] += 8;
                                break;
                            case 3:
                                this.entities[entityIndex][EntitySlot.X] -= 8;
                                break;
                        }
                    }

                    this.entities[entityIndex][10] = 0;
                    this.turnAtObstacle(entityIndex);
                }
                break;
            case 30:
                this.game.effectEntityData[this.entities[entityIndex][EntitySlot.FRAME]][2] +=
                    this.game.getAnchoredX(0) << 8;
                this.game.effectEntityData[this.entities[entityIndex][EntitySlot.FRAME]][3] +=
                    this.game.getAnchoredY(0) << 8;
                if (this.previousAnimationFrame[entityIndex] % 2 == 0 && this.entities[entityIndex][5] > 0) {
                    this.entities[entityIndex][5]--;
                }
                this.previousAnimationFrame[entityIndex]++;
                if (this.previousAnimationFrame[entityIndex] > 15) {
                    this.previousAnimationFrame[entityIndex] = 0;
                }
                if (this.game.getAnimationElapsedTime(100 + entityIndex) < this.getEntityActionDuration(entityIndex)) {
                    break;
                }

                if (this.entities[entityIndex][5] > 0) {
                    this.turnToFacePlayer(entityIndex);
                    break;
                }

                for (int index10 = 0; index10 < this.game.trackedObjectiveEntityIndices.length; index10++) {
                    if (this.game.trackedObjectiveEntityIndices[index10] == entityIndex) {
                        this.game.setAnimation(8000 + entityIndex, 12288, 310);
                    }
                }

                this.setEntityState(entityIndex, 0);
                if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                    this.game.playSound(29);
                } else {
                    this.game.playSound(30);
                }
                this.game.lastDefeatedEntityIndex = 0;
                int v158 =
                    20 + this.entities[entityIndex][EntitySlot.DIRECTION] + this.getEntityAnimationOffset(entityIndex);
                this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v158);
                this.entities[entityIndex][EntitySlot.FRAME] = 0;
                break;
            case 31:
                if (this.game.getAnimationElapsedTime(100 + this.activeEntity)
                    < this.getEntityActionDuration(this.activeEntity)) {
                    break;
                }

                if (this.scriptedScenePhase < 3) {
                    this.setEntityState(this.activeEntity, 2);
                    this.game.setAnimation(
                        100 + this.activeEntity,
                        this.getEntityResourceId(this.activeEntity),
                        this.getEntityAnimationOffset(entityIndex)
                    );
                    this.entities[this.specialEntity][EntitySlot.STATE] = 5;
                    this.game.setAnimation(
                        100 + this.specialEntity,
                        this.getEntityResourceId(this.specialEntity),
                        30 + this.getEntityAnimationOffset(entityIndex)
                    );
                } else if (this.entities[this.activeEntity][EntitySlot.STATE] != 0) {
                    this.entities[this.activeEntity][EntitySlot.STATE] = 0;
                    this.game.playSound(30);
                    this.entities[this.activeEntity][EntitySlot.FRAME] = 0;
                    this.game.lastDefeatedEntityIndex = 0;
                    this.game.setAnimation(100 + this.activeEntity, this.getEntityResourceId(this.activeEntity), 45);
                }
                break;
            case 32:
                if (!this.scriptedSceneActive
                        || this.entities[this.activeEntity][EntitySlot.FRAME] <= 20
                        || this.entities[this.specialEntity][EntitySlot.STATE] == 3
                        || this.entities[this.specialEntity][EntitySlot.STATE] == 2) {
                    break;
                }
                this.entities[this.specialEntity][10] = 0;
                this.entities[this.activeEntity][EntitySlot.FRAME] = 0;
                this.setEntityState(this.specialEntity, 3);
                this.entities[this.specialEntity][EntitySlot.DIRECTION] = 0;
                this.game.setAnimation(
                    100 + this.specialEntity,
                    this.getEntityResourceId(this.specialEntity),
                    16 + this.getEntityAnimationOffset(entityIndex)
                );
                break;
            case 34:
                if (this.verticalCameraOffset <= 0
                        && this.introPanTimer >= 75
                        && this.game.getAnimationElapsedTime(100 + entityIndex) >= 300
                        && this.entities[entityIndex][EntitySlot.STATE] != 4) {
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        18 + this.getEntityAnimationOffset(entityIndex)
                    );
                    this.entities[entityIndex][EntitySlot.STATE] = 4;
                }
                break;
            case 35:
                if (this.game.getAnimationElapsedTime(100 + this.specialEntity) >= 2400) {
                    this.setEntityState(this.specialEntity, 3);
                    this.entities[this.specialEntity][EntitySlot.DIRECTION] = 0;
                    this.game.setAnimation(
                        100 + this.specialEntity,
                        this.getEntityResourceId(this.specialEntity),
                        16 + this.getEntityAnimationOffset(entityIndex)
                    );
                }
                break;
            case 36:
                this.entities[entityIndex][10] += v1;
                if (this.entities[entityIndex][10] >= 192) {
                    this.setEntityState(this.getEntityIndexByKind(27), 32);
                }
                break;
            case 37:
                if (this.game.getAnimationElapsedTime(100 + entityIndex) < this.getEntityActionDuration(entityIndex)
                        || this.entities[entityIndex][EntitySlot.MODE] != 7) {
                    break;
                }

                if (this.escapeStage == 0) {
                    this.entities[entityIndex][EntitySlot.ANGLE] = (short) this.game.calculateAngleBetweenPoints(
                        (this.game.playerX >> 8) - 16,
                        this.game.playerY >> 8,
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        1
                    );

                    if (this.entities[entityIndex][EntitySlot.ANGLE] <= 135
                            && this.entities[entityIndex][EntitySlot.ANGLE] > 45) {
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
                    } else if (this.entities[entityIndex][EntitySlot.ANGLE] > 135
                            && this.entities[entityIndex][EntitySlot.ANGLE] <= 225) {
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                    } else if (this.entities[entityIndex][EntitySlot.ANGLE] > 225
                            && this.entities[entityIndex][EntitySlot.ANGLE] <= 315) {
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
                    } else if ((this.entities[entityIndex][EntitySlot.ANGLE] > 315
                            && this.entities[entityIndex][EntitySlot.ANGLE] <= 360)
                            || (this.entities[entityIndex][EntitySlot.ANGLE] > 0
                                    && this.entities[entityIndex][EntitySlot.ANGLE] <= 45)) {
                        this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
                    }

                    this.setEntityState(entityIndex, 28);
                    this.entities[entityIndex][EntitySlot.SCREEN_X] =
                        (short) ((this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X]
                            + this.entities[entityIndex][EntitySlot.X]);
                    this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                        (short) ((this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y]
                            + this.entities[entityIndex][EntitySlot.Y]);
                    this.entities[entityIndex][EntitySlot.FRAME] = 0;
                } else if (this.entities[entityIndex][EntitySlot.BOX_LEFT] == -11
                        && Math.abs(this.entities[entityIndex][10]) < this.exitDistanceY) {
                    this.entities[entityIndex][EntitySlot.STATE] = 36;
                    this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        16 + this.getEntityAnimationOffset(entityIndex)
                            + this.entities[entityIndex][EntitySlot.DIRECTION]
                    );
                } else if (this.entities[entityIndex][EntitySlot.BOX_LEFT] == -11
                        && Math.abs(this.entities[entityIndex][10]) >= this.exitDistanceY) {
                    this.entities[entityIndex][EntitySlot.BOX_LEFT] = -12;
                    this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                    this.entities[entityIndex][EntitySlot.STATE] = 36;
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        16 + this.getEntityAnimationOffset(entityIndex)
                            + this.entities[entityIndex][EntitySlot.DIRECTION]
                    );
                    this.entities[entityIndex][10] = 0;
                } else if (this.entities[entityIndex][EntitySlot.BOX_LEFT] == -12) {
                    this.entities[entityIndex][EntitySlot.STATE] = 36;
                    this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        16 + this.getEntityAnimationOffset(entityIndex)
                            + this.entities[entityIndex][EntitySlot.DIRECTION]
                    );
                }
                break;
        }

        if ((this.entities[entityIndex][EntitySlot.STATE] == 4
                || this.entities[entityIndex][EntitySlot.STATE] == 7
                || this.entities[entityIndex][EntitySlot.STATE] == 6
                || this.entities[entityIndex][EntitySlot.STATE] == 9)
                && (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                        ))) {
            this.entities[entityIndex][EntitySlot.X] -= this.game.getAnchoredX(0);
            this.entities[entityIndex][EntitySlot.Y] -= this.game.getAnchoredY(0);
        }

        if ((this.entities[entityIndex][EntitySlot.STATE] == 20
                || this.entities[entityIndex][EntitySlot.STATE] == 21
                || this.entities[entityIndex][EntitySlot.STATE] == 22
                || this.entities[entityIndex][EntitySlot.STATE] == 23)
                && (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        ))) {
            this.entities[entityIndex][EntitySlot.X] -= this.game.getAnchoredX(0);
            this.entities[entityIndex][EntitySlot.Y] -= this.game.getAnchoredY(0);
        }

        if (this.entities[entityIndex][EntitySlot.STATE] >= 12
                && this.entities[entityIndex][EntitySlot.STATE] <= 19
                && (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.stateEdgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.stateEdgeY2[entityIndex]
                        ))) {
            this.entities[entityIndex][EntitySlot.X] -= this.game.getAnchoredX(0);
            this.entities[entityIndex][EntitySlot.Y] -= this.game.getAnchoredY(0);
        }

        if (this.entities[entityIndex][EntitySlot.STATE] == 32) {
            return;
        }

        if (this.entities[entityIndex][EntitySlot.STATE] == 0) {
            if (this.scriptedSceneActive) {
                if (this.entities[entityIndex][EntitySlot.FRAME] <= 30) {
                    this.entities[entityIndex][EntitySlot.FRAME]++;
                }

                if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                    this.game.enqueueAnimationCommand(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        4,
                        100 + entityIndex,
                        0,
                        0,
                        1
                    );
                } else if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                        || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
                    this.game.enqueueAnimationCommand(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        6,
                        100 + entityIndex,
                        0,
                        0,
                        1
                    );
                } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                        && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                    this.game.enqueueAnimationCommand(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        5,
                        100 + entityIndex,
                        0,
                        0,
                        1
                    );
                }
            } else if (this.entities[entityIndex][7] == -1
                    && this.entities[entityIndex][8] == -1
                    && this.entities[entityIndex][9] == -1
                    && this.getDistance(
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y],
                        this.game.playerX >> 8,
                        this.game.playerY >> 8
                    ) >= 740L) {
                this.entities[entityIndex][EntitySlot.FRAME]++;

                if (this.entities[entityIndex][EntitySlot.FRAME] <= 20) {
                    if (this.entities[entityIndex][EntitySlot.FRAME] % 2 != 0) {
                        return;
                    }

                    if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                        this.game.enqueueSpriteCommand(
                            this.entities[entityIndex][EntitySlot.X],
                            this.entities[entityIndex][EntitySlot.Y],
                            4,
                            100 + entityIndex,
                            0,
                            0,
                            1
                        );
                    } else if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                            || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
                        this.game.enqueueSpriteCommand(
                            this.entities[entityIndex][EntitySlot.X],
                            this.entities[entityIndex][EntitySlot.Y],
                            6,
                            100 + entityIndex,
                            0,
                            0,
                            1
                        );
                    } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                            && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                        this.game.enqueueSpriteCommand(
                            this.entities[entityIndex][EntitySlot.X],
                            this.entities[entityIndex][EntitySlot.Y],
                            5,
                            100 + entityIndex,
                            0,
                            0,
                            1
                        );
                    }
                } else {
                    this.setEntityState(entityIndex, 32);
                }
            } else if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                this.game.enqueueAnimationCommand(
                    this.entities[entityIndex][EntitySlot.X],
                    this.entities[entityIndex][EntitySlot.Y],
                    4,
                    100 + entityIndex,
                    0,
                    0,
                    1
                );
            } else if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                    || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
                this.game.enqueueAnimationCommand(
                    this.entities[entityIndex][EntitySlot.X],
                    this.entities[entityIndex][EntitySlot.Y],
                    6,
                    100 + entityIndex,
                    0,
                    0,
                    1
                );
            } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                    && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                this.game.enqueueAnimationCommand(
                    this.entities[entityIndex][EntitySlot.X],
                    this.entities[entityIndex][EntitySlot.Y],
                    5,
                    100 + entityIndex,
                    0,
                    0,
                    1
                );

                for (int index11 = 0; index11 < this.game.trackedObjectiveEntityIndices.length; index11++) {
                    if (this.game.trackedObjectiveEntityIndices[index11] != entityIndex) {
                        continue;
                    }

                    int v159 = 0;
                    int v160 = 0;

                    switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
                        case 0:
                            v159 = this.entities[entityIndex][EntitySlot.X] + 24;
                            v160 = this.entities[entityIndex][EntitySlot.Y] - 50;
                            break;
                        case 1:
                            v159 = this.entities[entityIndex][EntitySlot.X] + 24;
                            v160 = this.entities[entityIndex][EntitySlot.Y] - 50;
                            break;
                        case 2:
                            v159 = this.entities[entityIndex][EntitySlot.X] + 24;
                            v160 = this.entities[entityIndex][EntitySlot.Y] - 50;
                            break;
                        case 3:
                            v159 = this.entities[entityIndex][EntitySlot.X] + 7;
                            v160 = this.entities[entityIndex][EntitySlot.Y] - 50;
                            break;
                    }

                    this.game.updateAnimation(8000 + entityIndex, this.game.frameTime);
                    this.game.enqueueRenderCommand(v159, v160, 5, 8000 + entityIndex, 0, 0, 1);
                }
            }
        } else if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
            this.game.enqueueSpriteCommand(
                this.entities[entityIndex][EntitySlot.X],
                this.entities[entityIndex][EntitySlot.Y],
                4,
                100 + entityIndex,
                0,
                0,
                1
            );
        } else if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
            this.game.enqueueSpriteCommand(
                this.entities[entityIndex][EntitySlot.X],
                this.entities[entityIndex][EntitySlot.Y],
                6,
                100 + entityIndex,
                0,
                0,
                1
            );
        } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
            this.game.enqueueSpriteCommand(
                this.entities[entityIndex][EntitySlot.X],
                this.entities[entityIndex][EntitySlot.Y],
                5,
                100 + entityIndex,
                0,
                0,
                1
            );
        }
    }

    // $SF: renamed from: an
    public void turnToFacePlayer(int entityIndex) {
        int v0 = (this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X];
        int v1 = (this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y];

        this.entities[entityIndex][EntitySlot.SCREEN_X] = (short) (v0 + this.entities[entityIndex][EntitySlot.X]);
        this.entities[entityIndex][EntitySlot.SCREEN_Y] = (short) (v1 + this.entities[entityIndex][EntitySlot.Y]);
        this.setEntityState(entityIndex, 4);

        if (this.entities[entityIndex][EntitySlot.DIRECTION] == 3
                || this.entities[entityIndex][EntitySlot.DIRECTION] == 1) {
            if (this.game.playerY >> 8 < this.entities[entityIndex][EntitySlot.Y]) {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
                this.game.setAnimation(
                    100 + entityIndex,
                    this.getEntityResourceId(entityIndex),
                    16 + this.getEntityAnimationOffset(entityIndex)
                );
            } else if (this.game.playerY >> 8 >= this.entities[entityIndex][EntitySlot.Y]) {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
                this.game.setAnimation(
                    100 + entityIndex,
                    this.getEntityResourceId(entityIndex),
                    18 + this.getEntityAnimationOffset(entityIndex)
                );
            }
        } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 0
                || this.entities[entityIndex][EntitySlot.DIRECTION] == 2) {
            if (this.game.playerX >> 8 < this.entities[entityIndex][EntitySlot.X]) {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                this.game.setAnimation(
                    100 + entityIndex,
                    this.getEntityResourceId(entityIndex),
                    19 + this.getEntityAnimationOffset(entityIndex)
                );
            } else if (this.game.playerX >> 8 >= this.entities[entityIndex][EntitySlot.X]) {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
                this.game.setAnimation(
                    100 + entityIndex,
                    this.getEntityResourceId(entityIndex),
                    17 + this.getEntityAnimationOffset(entityIndex)
                );
            }
        }
    }

    // $SF: renamed from: ao
    public void onEntitySpotPlayer(int entityIndex) {
        this.entities[entityIndex][EntitySlot.FRAME] = 0;

        if (this.entities[entityIndex][EntitySlot.TYPE] > 0) {
            if (this.isEntityOnScreen(entityIndex)) {
                if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                        && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                    this.reactToPlayerInSight(entityIndex);
                } else if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                        || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
                    this.setEntityState(entityIndex, 28);
                }

                this.entities[entityIndex][EntitySlot.SCREEN_X] =
                    (short) ((this.game.playerX >> 8) - this.entities[entityIndex][EntitySlot.X]
                        + this.entities[entityIndex][EntitySlot.X]);
                this.entities[entityIndex][EntitySlot.SCREEN_Y] =
                    (short) ((this.game.playerY >> 8) - this.entities[entityIndex][EntitySlot.Y]
                        + this.entities[entityIndex][EntitySlot.Y]);
                this.entities[entityIndex][EntitySlot.FRAME] = 0;
            } else {
                this.game.setAnimation(
                    100 + entityIndex,
                    this.getEntityResourceId(entityIndex),
                    16 + this.entities[entityIndex][EntitySlot.DIRECTION] + this.getEntityAnimationOffset(entityIndex)
                );
                this.setEntityState(entityIndex, 4);
            }
        }

        if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
            this.game.setAnimation(
                100 + entityIndex,
                this.getEntityResourceId(entityIndex),
                16 + this.entities[entityIndex][EntitySlot.DIRECTION] + this.getEntityAnimationOffset(entityIndex)
            );
            this.setEntityState(entityIndex, 4);
        }
    }

    // $SF: renamed from: ap
    public int getEntityStateDuration(int entityIndex) {
        int v0 = 0;
        if (this.entities[entityIndex][EntitySlot.STATE] == 12) {
            v0 = 500;

            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                v0 = 300;
            } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                    && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                v0 = 375;
            }
        } else if (this.entities[entityIndex][EntitySlot.STATE] == 13) {
            v0 = 500;

            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                v0 = 300;
            } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                    && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                v0 = 375;
            }
        } else if (this.entities[entityIndex][EntitySlot.STATE] == 14) {
            v0 = 500;

            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                v0 = 300;
            } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                    && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                v0 = 375;
            }
        } else if (this.entities[entityIndex][EntitySlot.STATE] == 15) {
            v0 = 500;

            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                v0 = 300;
            } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                    && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                v0 = 375;
            }
        } else if (this.entities[entityIndex][EntitySlot.STATE] == 16) {
            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                v0 = 600;
            } else {
                v0 = 500;

                if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                        && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                    v0 = 375;
                } else if (this.entities[entityIndex][EntitySlot.MODE] == 7) {
                }
            }
        } else if (this.entities[entityIndex][EntitySlot.STATE] == 17) {
            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                v0 = 600;
            } else {
                v0 = 500;

                if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                        && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                    v0 = 375;
                } else if (this.entities[entityIndex][EntitySlot.MODE] == 7) {
                }
            }
        } else if (this.entities[entityIndex][EntitySlot.STATE] == 19) {
            v0 = 500;

            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                v0 = 360;
            } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                    && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                v0 = 375;
            }
        } else if (this.entities[entityIndex][EntitySlot.STATE] == 18) {
            v0 = 500;

            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                v0 = 360;
            } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                    && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                v0 = 375;
            }
        } else if (this.entities[entityIndex][EntitySlot.STATE] == 20) {
            v0 = 800;

            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                v0 = 480;
            } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                    && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                v0 = 525;
            }
        } else if (this.entities[entityIndex][EntitySlot.STATE] == 21) {
            v0 = 420;

            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                v0 = 480;
            } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                    && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                v0 = 450;
            }
        } else if (this.entities[entityIndex][EntitySlot.STATE] == 22) {
            v0 = 420;

            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                v0 = 480;
            } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                    && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                v0 = 450;
            }
        } else if (this.entities[entityIndex][EntitySlot.STATE] == 23) {
            v0 = 420;

            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                v0 = 480;
            } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                    && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                v0 = 450;
            }
        }

        return v0;
    }

    // $SF: renamed from: f
    public long getDistance(int x1, int y1, int x2, int y2) {
        long v0 = Math.abs(x2 - x1);
        long v1 = Math.abs(y2 - y1);

        return GameCanvas.integerSqrt(v0 * v0 + v1 * v1);
    }

    // $SF: renamed from: aq
    public boolean canAttackPlayer(int entityIndex) {
        boolean v0 = false;
        long v1 = this.game.playerDirection == 1
            ? this.getDistance(
                this.entities[entityIndex][EntitySlot.X],
                this.entities[entityIndex][EntitySlot.Y],
                (this.game.playerX >> 8) - 16,
                this.game.playerY >> 8
            )
            : this.getDistance(
                this.entities[entityIndex][EntitySlot.X],
                this.entities[entityIndex][EntitySlot.Y],
                this.game.playerX >> 8,
                this.game.playerY >> 8
            );

        if (this.scriptedSceneActive
                || ((this.entities[entityIndex][EntitySlot.TYPE] == 0
                        || this.game.isPathBlocked(
                            this.entities[entityIndex][EntitySlot.X],
                            this.entities[entityIndex][EntitySlot.Y],
                            this.game.playerCenterX,
                            (this.game.playerY >> 8) - 10,
                            4,
                            1
                        ))
                        && (this.entities[entityIndex][EntitySlot.TYPE] != 0
                                || this.game.isPathBlocked(
                                    this.entities[entityIndex][EntitySlot.X],
                                    this.entities[entityIndex][EntitySlot.Y],
                                    this.game.playerX >> 8,
                                    (this.game.playerY >> 8) - 10,
                                    4,
                                    1
                                )))) {
            return v0;
        }
        if (!this.isSightBlockedByObject(entityIndex)
                && v1 <= this.getAttackRange(entityIndex)
                && this.game.eve > 0) {
            v0 = true;
        }
        return v0;
    }

    // $SF: renamed from: ar
    public void turnAtObstacle(int entityIndex) {
        this.updateFrontEdge(entityIndex);
        this.entities[entityIndex][EntitySlot.ANGLE] = (short) this.game.calculateAngleBetweenPoints(
            this.game.playerX >> 8,
            this.game.playerY >> 8,
            this.entities[entityIndex][EntitySlot.X],
            this.entities[entityIndex][EntitySlot.Y],
            1
        );
        byte v0 = this.game.nextRandomByte(1, 3);
        if (this.entities[entityIndex][EntitySlot.ANGLE] >= 135
                && this.entities[entityIndex][EntitySlot.ANGLE] < 225) {
            boolean v1 = false;
            if (v0 == 1) {
                for (int i = 0; i <= 48; i += this.game.tileWidth) {
                    if (this.isBlockedPoint(
                        this.entities[entityIndex][EntitySlot.X] + this.edgeX1[entityIndex],
                        this.entities[entityIndex][EntitySlot.Y] - i
                    )
                            || this.isBlockedPoint(
                                this.entities[entityIndex][EntitySlot.X] + this.edgeX2[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] - i
                            )
                            || this.intersectsBlockingObject(
                                this.entities[entityIndex][EntitySlot.X] + this.edgeX1[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] - i,
                                this.entities[entityIndex][EntitySlot.X] + this.edgeX2[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] - i
                            )) {
                        v1 = true;
                        break;
                    }
                }

                if (v1) {
                    v0 = 2;
                    v1 = false;
                } else {
                    this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
                    this.setEntityState(entityIndex, 3);
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        16 + this.getEntityAnimationOffset(entityIndex)
                    );
                }
            }

            if (v0 == 2) {
                for (int j = 0; j <= 48; j += this.game.tileWidth) {
                    if (this.isBlockedPoint(
                        this.entities[entityIndex][EntitySlot.X] + j,
                        this.entities[entityIndex][EntitySlot.Y] + this.edgeY1[entityIndex]
                    )
                            || this.isBlockedPoint(
                                this.entities[entityIndex][EntitySlot.X] + j,
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeY2[entityIndex]
                            )
                            || this.intersectsBlockingObject(
                                this.entities[entityIndex][EntitySlot.X] + j,
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeY1[entityIndex],
                                this.entities[entityIndex][EntitySlot.X] + j,
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeY2[entityIndex]
                            )) {
                        v1 = true;
                        break;
                    }
                }

                if (v1) {
                    v0 = 3;
                    v1 = false;
                } else {
                    this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
                    this.setEntityState(entityIndex, 3);
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        17 + this.getEntityAnimationOffset(entityIndex)
                    );
                }
            }

            if (v0 != 3) {
                return;
            }

            for (int k = 0; k <= 48; k += this.game.tileWidth) {
                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.edgeX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + k
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + k
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + k,
                            this.entities[entityIndex][EntitySlot.X] + this.edgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + k
                        )) {
                    v1 = true;
                    break;
                }
            }

            if (v1) {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 3;

                if (this.entitySeesPlayer(entityIndex)
                        && !this.isSightBlockedByObject(entityIndex)
                        && this.isEntityOnScreen(entityIndex)) {
                    if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                            || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
                        this.setEntityState(entityIndex, 29);
                        this.animationId = 28 + this.entities[entityIndex][EntitySlot.DIRECTION]
                            + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(
                            100 + entityIndex,
                            this.getEntityResourceId(entityIndex),
                            this.animationId
                        );
                    } else {
                        this.reactToPlayerInSight(entityIndex);
                    }
                } else {
                    this.turnToFacePlayer(entityIndex);
                }

                this.entities[entityIndex][EntitySlot.FRAME] = 0;
            } else {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
                this.setEntityState(entityIndex, 3);
                this.game.setAnimation(
                    100 + entityIndex,
                    this.getEntityResourceId(entityIndex),
                    18 + this.getEntityAnimationOffset(entityIndex)
                );
            }
        } else if (this.entities[entityIndex][EntitySlot.ANGLE] >= 225
                && this.entities[entityIndex][EntitySlot.ANGLE] < 315) {
            boolean v2 = false;
            if (v0 == 1) {
                for (int index = 0; index <= 48; index += this.game.tileWidth) {
                    if (this.isBlockedPoint(
                        this.entities[entityIndex][EntitySlot.X] + index,
                        this.entities[entityIndex][EntitySlot.Y] + this.edgeY1[entityIndex]
                    )
                            || this.isBlockedPoint(
                                this.entities[entityIndex][EntitySlot.X] + index,
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeY2[entityIndex]
                            )
                            || this.intersectsBlockingObject(
                                this.entities[entityIndex][EntitySlot.X] + index,
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeY1[entityIndex],
                                this.entities[entityIndex][EntitySlot.X] + index,
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeY2[entityIndex]
                            )
                            || this.overlapsPlayerBody(
                                this.entities[entityIndex][EntitySlot.X] + index,
                                this.entities[entityIndex][EntitySlot.Y],
                                entityIndex
                            )) {
                        v2 = true;
                        break;
                    }
                }

                if (v2) {
                    v0 = 2;
                    v2 = false;
                } else {
                    this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
                    this.setEntityState(entityIndex, 3);
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        17 + this.getEntityAnimationOffset(entityIndex)
                    );
                }
            }

            if (v0 == 2) {
                for (int index2 = 0; index2 <= 48; index2 += this.game.tileWidth) {
                    if (this.isBlockedPoint(
                        this.entities[entityIndex][EntitySlot.X] - index2,
                        this.entities[entityIndex][EntitySlot.Y] + this.edgeY1[entityIndex]
                    )
                            || this.isBlockedPoint(
                                this.entities[entityIndex][EntitySlot.X] - index2,
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeY2[entityIndex]
                            )
                            || this.intersectsBlockingObject(
                                this.entities[entityIndex][EntitySlot.X] - index2,
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeY1[entityIndex],
                                this.entities[entityIndex][EntitySlot.X] - index2,
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeY2[entityIndex]
                            )
                            || this.overlapsPlayerBody(
                                this.entities[entityIndex][EntitySlot.X] - index2,
                                this.entities[entityIndex][EntitySlot.Y],
                                entityIndex
                            )) {
                        v2 = true;
                        break;
                    }
                }

                if (v2) {
                    v0 = 3;
                    v2 = false;
                } else {
                    this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                    this.setEntityState(entityIndex, 3);
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        19 + this.getEntityAnimationOffset(entityIndex)
                    );
                }
            }

            if (v0 != 3) {
                return;
            }

            for (int index3 = 0; index3 <= 48; index3 += this.game.tileWidth) {
                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.edgeX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] - index3
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] - index3
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] - index3,
                            this.entities[entityIndex][EntitySlot.X] + this.edgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] - index3
                        )
                        || this.overlapsPlayerBody(
                            this.entities[entityIndex][EntitySlot.X],
                            this.entities[entityIndex][EntitySlot.Y] - index3,
                            entityIndex
                        )) {
                    v2 = true;
                    break;
                }
            }

            if (v2) {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 2;

                if (this.entitySeesPlayer(entityIndex)
                        && !this.isSightBlockedByObject(entityIndex)
                        && this.isEntityOnScreen(entityIndex)) {
                    if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                            || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
                        this.setEntityState(entityIndex, 29);
                        this.animationId = 28 + this.entities[entityIndex][EntitySlot.DIRECTION]
                            + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(
                            100 + entityIndex,
                            this.getEntityResourceId(entityIndex),
                            this.animationId
                        );
                    } else {
                        this.reactToPlayerInSight(entityIndex);
                    }
                } else {
                    this.turnToFacePlayer(entityIndex);
                }

                this.entities[entityIndex][EntitySlot.FRAME] = 0;
            } else {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
                this.setEntityState(entityIndex, 3);
                this.game.setAnimation(
                    100 + entityIndex,
                    this.getEntityResourceId(entityIndex),
                    16 + this.getEntityAnimationOffset(entityIndex)
                );
            }
        } else if (this.entities[entityIndex][EntitySlot.ANGLE] >= 45
                && this.entities[entityIndex][EntitySlot.ANGLE] < 135) {
            boolean v3 = false;
            if (v0 == 1) {
                for (int index4 = 0; index4 <= 48; index4 += this.game.tileWidth) {
                    if (this.isBlockedPoint(
                        this.entities[entityIndex][EntitySlot.X] - index4,
                        this.entities[entityIndex][EntitySlot.Y] + this.edgeY1[entityIndex]
                    )
                            || this.isBlockedPoint(
                                this.entities[entityIndex][EntitySlot.X] - index4,
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeY2[entityIndex]
                            )
                            || this.intersectsBlockingObject(
                                this.entities[entityIndex][EntitySlot.X] - index4,
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeY1[entityIndex],
                                this.entities[entityIndex][EntitySlot.X] - index4,
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeY2[entityIndex]
                            )
                            || this.overlapsPlayerBody(
                                this.entities[entityIndex][EntitySlot.X] - index4,
                                this.entities[entityIndex][EntitySlot.Y],
                                entityIndex
                            )) {
                        v3 = true;
                        break;
                    }
                }

                if (v3) {
                    v0 = 2;
                    v3 = false;
                } else {
                    this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                    this.setEntityState(entityIndex, 3);
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        19 + this.getEntityAnimationOffset(entityIndex)
                    );
                }
            }

            if (v0 == 2) {
                for (int index5 = 0; index5 <= 48; index5 += this.game.tileWidth) {
                    if (this.isBlockedPoint(
                        this.entities[entityIndex][EntitySlot.X] + index5,
                        this.entities[entityIndex][EntitySlot.Y] + this.edgeY1[entityIndex]
                    )
                            || this.isBlockedPoint(
                                this.entities[entityIndex][EntitySlot.X] + index5,
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeY2[entityIndex]
                            )
                            || this.intersectsBlockingObject(
                                this.entities[entityIndex][EntitySlot.X] + index5,
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeY1[entityIndex],
                                this.entities[entityIndex][EntitySlot.X] + index5,
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeY2[entityIndex]
                            )
                            || this.overlapsPlayerBody(
                                this.entities[entityIndex][EntitySlot.X] + index5,
                                this.entities[entityIndex][EntitySlot.Y],
                                entityIndex
                            )) {
                        v3 = true;
                        break;
                    }
                }

                if (v3) {
                    v0 = 3;
                    v3 = false;
                } else {
                    this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
                    this.setEntityState(entityIndex, 3);
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        17 + this.getEntityAnimationOffset(entityIndex)
                    );
                }
            }

            if (v0 != 3) {
                return;
            }

            for (int index6 = 0; index6 <= 48; index6 += this.game.tileWidth) {
                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.edgeX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + index6
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + index6
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + index6,
                            this.entities[entityIndex][EntitySlot.X] + this.edgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + index6
                        )
                        || this.overlapsPlayerBody(
                            this.entities[entityIndex][EntitySlot.X],
                            this.entities[entityIndex][EntitySlot.Y] + index6,
                            entityIndex
                        )) {
                    v3 = true;
                    break;
                }
            }

            if (v3) {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 0;

                if (this.entitySeesPlayer(entityIndex)
                        && !this.isSightBlockedByObject(entityIndex)
                        && this.isEntityOnScreen(entityIndex)) {
                    if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                            || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
                        this.setEntityState(entityIndex, 29);
                        this.animationId = 28 + this.entities[entityIndex][EntitySlot.DIRECTION]
                            + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(
                            100 + entityIndex,
                            this.getEntityResourceId(entityIndex),
                            this.animationId
                        );
                    } else {
                        this.reactToPlayerInSight(entityIndex);
                    }
                } else {
                    this.turnToFacePlayer(entityIndex);
                }

                this.entities[entityIndex][EntitySlot.FRAME] = 0;
            } else {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
                this.setEntityState(entityIndex, 3);
                this.game.setAnimation(
                    100 + entityIndex,
                    this.getEntityResourceId(entityIndex),
                    18 + this.getEntityAnimationOffset(entityIndex)
                );
            }
        } else {
            if ((this.entities[entityIndex][EntitySlot.ANGLE] < 0
                    || this.entities[entityIndex][EntitySlot.ANGLE] >= 45)
                    && (this.entities[entityIndex][EntitySlot.ANGLE] < 315
                            || this.entities[entityIndex][EntitySlot.ANGLE] > 360)) {
                return;
            }
            boolean v4 = false;
            if (v0 == 1) {
                for (int index7 = 0; index7 <= 48; index7 += this.game.tileWidth) {
                    if (this.isBlockedPoint(
                        this.entities[entityIndex][EntitySlot.X] - index7,
                        this.entities[entityIndex][EntitySlot.Y] + this.edgeY1[entityIndex]
                    )
                            || this.isBlockedPoint(
                                this.entities[entityIndex][EntitySlot.X] - index7,
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeY2[entityIndex]
                            )
                            || this.intersectsBlockingObject(
                                this.entities[entityIndex][EntitySlot.X] - index7,
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeY1[entityIndex],
                                this.entities[entityIndex][EntitySlot.X] - index7,
                                this.entities[entityIndex][EntitySlot.Y] + this.edgeY2[entityIndex]
                            )
                            || this.overlapsPlayerBody(
                                this.entities[entityIndex][EntitySlot.X] - index7,
                                this.entities[entityIndex][EntitySlot.Y],
                                entityIndex
                            )) {
                        v4 = true;
                        break;
                    }
                }

                if (v4) {
                    v0 = 2;
                    v4 = false;
                } else {
                    this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                    this.setEntityState(entityIndex, 3);
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        19 + this.getEntityAnimationOffset(entityIndex)
                    );
                }
            }

            if (v0 == 2) {
                for (int index8 = 0; index8 <= 48; index8 += this.game.tileWidth) {
                    if (this.isBlockedPoint(
                        this.entities[entityIndex][EntitySlot.X] + this.edgeX1[entityIndex],
                        this.entities[entityIndex][EntitySlot.Y] - index8
                    )
                            || this.isBlockedPoint(
                                this.entities[entityIndex][EntitySlot.X] + this.edgeX2[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] - index8
                            )
                            || this.intersectsBlockingObject(
                                this.entities[entityIndex][EntitySlot.X] + this.edgeX1[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] - index8,
                                this.entities[entityIndex][EntitySlot.X] + this.edgeX2[entityIndex],
                                this.entities[entityIndex][EntitySlot.Y] - index8
                            )
                            || this.overlapsPlayerBody(
                                this.entities[entityIndex][EntitySlot.X],
                                this.entities[entityIndex][EntitySlot.Y] - index8,
                                entityIndex
                            )) {
                        v4 = true;
                        break;
                    }
                }

                if (v4) {
                    v0 = 3;
                    v4 = false;
                } else {
                    this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
                    this.setEntityState(entityIndex, 3);
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        16 + this.getEntityAnimationOffset(entityIndex)
                    );
                }
            }

            if (v0 != 3) {
                return;
            }

            for (int index9 = 0; index9 <= 48; index9 += this.game.tileWidth) {
                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.edgeX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + index9
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + index9
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + index9,
                            this.entities[entityIndex][EntitySlot.X] + this.edgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + index9
                        )
                        || this.overlapsPlayerBody(
                            this.entities[entityIndex][EntitySlot.X],
                            this.entities[entityIndex][EntitySlot.Y] + index9,
                            entityIndex
                        )) {
                    v4 = true;
                    break;
                }
            }

            if (v4) {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 1;

                if (this.entitySeesPlayer(entityIndex)
                        && !this.isSightBlockedByObject(entityIndex)
                        && this.isEntityOnScreen(entityIndex)) {
                    if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                            || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
                        this.setEntityState(entityIndex, 29);
                        this.animationId = 28 + this.entities[entityIndex][EntitySlot.DIRECTION]
                            + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(
                            100 + entityIndex,
                            this.getEntityResourceId(entityIndex),
                            this.animationId
                        );
                    } else {
                        this.reactToPlayerInSight(entityIndex);
                    }
                } else {
                    this.turnToFacePlayer(entityIndex);
                }

                this.entities[entityIndex][EntitySlot.FRAME] = 0;
            } else {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
                this.setEntityState(entityIndex, 3);
                this.game.setAnimation(
                    100 + entityIndex,
                    this.getEntityResourceId(entityIndex),
                    18 + this.getEntityAnimationOffset(entityIndex)
                );
            }
        }
    }

    // $SF: renamed from: as
    public boolean shouldBounceBack(int entityIndex) {
        return false;
    }

    // $SF: renamed from: ca
    public void updateTouchedEntity() {
        short v0 = this.game.overlappingInteractableIndex;
        this.game.overlappingInteractableIndex = -1;

        for (byte i = 0; i < this.game.visibleEntityCount; i++) {
            byte v1 = this.game.visibleEntityIndices[i];
            if ((this.entities[v1][EntitySlot.TYPE] > 20 || this.entities[v1][EntitySlot.STATE] != 0)
                    && ((this.entities[v1][EntitySlot.TYPE] != 10 && this.entities[v1][EntitySlot.TYPE] != 11)
                            || this.entities[v1][EntitySlot.STATE] != 16)) {
                continue;
            }

            if (this.game.overlappingInteractableIndex != -1 && this.entities[v1][10] != -3) {
                this.entities[v1][10] = 0;
                if (this.game.level != 3
                        || (v1 != this.game.trackedObjectiveEntityIndices[0]
                                && v1 != this.game.trackedObjectiveEntityIndices[1]
                                && v1 != this.game.trackedObjectiveEntityIndices[2])) {
                    continue;
                }
            }

            int[] v2 = new int[4];
            this.game.getAnimationBounds(
                this.game.spriteGroups[SineTable.SINE_STEPS[this.entities[v1][EntitySlot.TYPE]]],
                100 + v1,
                this.entities[v1][EntitySlot.X],
                this.entities[v1][EntitySlot.Y],
                0,
                v2
            );

            if (this.game.rectanglesOverlap(
                v2[0],
                v2[1],
                v2[2],
                v2[3],
                (this.game.getPlayerBodyX() >> 8)
                    + DirectionsAndOffsets.BODY_BOXES[this.game.playerDirection][BodySlot.HIT_X],
                (this.game.playerY >> 8) + DirectionsAndOffsets.BODY_BOXES[this.game.playerDirection][BodySlot.HIT_Y],
                DirectionsAndOffsets.BODY_BOXES[this.game.playerDirection][BodySlot.HIT_WIDTH],
                DirectionsAndOffsets.BODY_BOXES[this.game.playerDirection][BodySlot.HIT_HEIGHT]
            )) {
                if (v0 != v1 && this.entities[v1][10] != -3) {
                    this.entities[v1][10] = -1;
                }
                if (this.game.overlappingInteractableIndex == -1
                        || this.game.level != 3
                        || (this.game.overlappingInteractableIndex != this.game.trackedObjectiveEntityIndices[0]
                                && this.game.overlappingInteractableIndex != this.game.trackedObjectiveEntityIndices[1]
                                && this.game.overlappingInteractableIndex != this.game.trackedObjectiveEntityIndices[2])) {
                    this.game.overlappingInteractableIndex = v1;
                }
            } else if (this.entities[v1][10] != -3) {
                this.entities[v1][10] = 0;
            }
        }

        if (this.game.overlappingInteractableIndex != -1 && this.entities[this.game.overlappingInteractableIndex][10] == 0) {
            this.entities[this.game.overlappingInteractableIndex][10] = -1;
        }
    }

    // $SF: renamed from: f
    public boolean overlapsPlayerBody(int x, int y, int entityIndex) {
        int[] v0 = new int[4];
        this.game.getAnimationBounds(
            this.game.spriteGroups[0],
            0,
            this.game.playerX >> 8,
            this.game.playerY >> 8,
            this.game.playerTransform,
            v0
        );
        return AppCanvas.intersects(x, y, 5, 5, this.game.playerX >> 8, (this.game.playerY >> 8) - 20, 35, 20);
    }

    // $SF: renamed from: g
    public boolean overlapsPlayerBounds(int x, int y, int entityIndex) {
        boolean v0 = false;
        int[] v1 = new int[4];

        this.game.getAnimationBounds(
            this.game.spriteGroups[0],
            0,
            this.game.playerX >> 8,
            this.game.playerY >> 8,
            this.game.playerTransform,
            v1
        );
        if (v1[2] > 0 && v1[3] > 0 && AppCanvas.intersects(x, y, 5, 5, v1[0], v1[1], v1[2], v1[3])) {
            v0 = true;
        }
        return v0;
    }

    // $SF: renamed from: at
    public boolean isPlayerTouchingEntity(int entityIndex) {
        boolean v0 = false;
        for (byte i = 0; i < this.game.activeEntityCount; i++) {
            byte v1 = this.game.activeEntityIndices[i];
            int[] v2 = new int[4];

            if (this.entities[v1][EntitySlot.TYPE] > 9) {
                continue;
            }
            this.game.getAnimationBounds(
                this.game.spriteGroups[SineTable.SINE_STEPS[this.entities[v1][EntitySlot.TYPE]]],
                100 + v1,
                this.entities[v1][EntitySlot.X],
                this.entities[v1][EntitySlot.Y],
                0,
                v2
            );

            if (v2[2] > 0 && v2[3] > 0) {
                if ((this.game.playerDirection != 1
                        || !AppCanvas.intersects(
                            v2[0],
                            v2[1],
                            v2[2],
                            v2[3],
                            (this.game.playerX >> 8) - 16,
                            (this.game.playerY >> 8) - 20,
                            35,
                            20
                        ))
                        && (this.game.playerDirection == 1
                                || !AppCanvas.intersects(
                                    v2[0],
                                    v2[1],
                                    v2[2],
                                    v2[3],
                                    this.game.playerX >> 8,
                                    (this.game.playerY >> 8) - 20,
                                    35,
                                    20
                                ))) {
                    continue;
                }
                return true;
            }
        }

        return v0;
    }

    // $SF: renamed from: au
    public int getEntityIndexByKind(int kind) {
        int v0 = 0;
        for (int i = 0; i < this.game.roomEntityCount; i++) {
            if ((this.entities[i][EntitySlot.TYPE] <= 9 || this.entities[i][EntitySlot.TYPE] == 12)
                    && this.entities[i][EntitySlot.KIND] == kind) {
                return i;
            }
        }

        return v0;
    }

    // $SF: renamed from: cb
    public boolean checkSpecialObjectCollision() {
        boolean v0 = false;
        short v1 = this.game.collisionObjects[4][1];
        short v2 = this.game.collisionObjects[4][2];
        int v3 = this.game.collisionObjects[4][5] << 4;

        if (v3 > 0
                && AppCanvas.intersects(
                    v1,
                    v2,
                    v3,
                    176,
                    (this.game.getPlayerBodyX() >> 8)
                        + DirectionsAndOffsets.BODY_BOXES[this.game.playerDirection][BodySlot.HIT_X],
                    (this.game.playerY >> 8)
                        + DirectionsAndOffsets.BODY_BOXES[this.game.playerDirection][BodySlot.HIT_Y],
                    DirectionsAndOffsets.BODY_BOXES[this.game.playerDirection][BodySlot.HIT_WIDTH],
                    DirectionsAndOffsets.BODY_BOXES[this.game.playerDirection][BodySlot.HIT_HEIGHT]
                )) {
            if (this.game.collisionObjects[4][4] != 2) {
                this.game.playSound(this.game.collisionObjects[4][3]);
                this.game.collisionObjects[4][4] = 2;
                this.playerHitObject = true;
                v0 = true;
            }
        } else {
            this.playerHitObject = false;
            this.game.collisionObjects[4][4] = 1;
        }

        return v0;
    }

    // $SF: renamed from: cc
    public boolean checkObjectCollisions() {
        boolean v0 = false;
        for (int i = 0; i < this.game.collisionObjects.length; i++) {
            if (this.game.collisionObjects[i][4] == 2 || (this.game.level == 2 && i == 4)) {
                continue;
            }

            short v1 = this.game.collisionObjects[i][1];
            short v2 = this.game.collisionObjects[i][2];
            int v3;
            int v4;

            if (this.game.collisionObjects[i][4] == 1) {
                v4 = this.game.collisionObjects[i][5] << 4;
                v3 = 10;
            } else {
                v3 = this.game.collisionObjects[i][5] << 4;
                v4 = 10;
            }

            if (v4 > 0
                    && v3 > 0
                    && AppCanvas.intersects(
                        v1,
                        v2,
                        v4,
                        v3,
                        (this.game.getPlayerBodyX() >> 8)
                            + DirectionsAndOffsets.BODY_BOXES[this.game.playerDirection][BodySlot.HIT_X],
                        (this.game.playerY >> 8)
                            + DirectionsAndOffsets.BODY_BOXES[this.game.playerDirection][BodySlot.HIT_Y],
                        DirectionsAndOffsets.BODY_BOXES[this.game.playerDirection][BodySlot.HIT_WIDTH],
                        DirectionsAndOffsets.BODY_BOXES[this.game.playerDirection][BodySlot.HIT_HEIGHT]
                    )) {
                this.game.collisionObjects[i][4] = 2;
                this.game.playSound(this.game.collisionObjects[i][3]);
                return true;
            }
        }

        return v0;
    }

    // $SF: renamed from: cd
    public boolean isPlayerInTriggerZone() {
        boolean v0 = AppCanvas.intersects(
            this.game.triggerZoneX,
            this.game.triggerZoneY,
            96,
            96,
            (this.game.getPlayerBodyX() >> 8)
                + DirectionsAndOffsets.BODY_BOXES[this.game.playerDirection][BodySlot.HIT_X],
            (this.game.playerY >> 8) + DirectionsAndOffsets.BODY_BOXES[this.game.playerDirection][BodySlot.HIT_Y],
            DirectionsAndOffsets.BODY_BOXES[this.game.playerDirection][BodySlot.HIT_WIDTH],
            DirectionsAndOffsets.BODY_BOXES[this.game.playerDirection][BodySlot.HIT_HEIGHT]
        );
        return v0;
    }

    // $SF: renamed from: ce
    public boolean checkZoneRecordCollisions() {
        boolean v0 = false;
        for (int i = 0; i < this.zoneRecords.length; i++) {
            if (this.zoneRecords[i][3] == 2) {
                continue;
            }

            short v1 = this.zoneRecords[i][1];
            short v2 = this.zoneRecords[i][2];
            int v3;
            int v4;

            if (this.zoneRecords[i][3] == 1) {
                v4 = this.zoneRecords[i][4] << 4;
                v3 = 10;
            } else {
                v3 = this.zoneRecords[i][4] << 4;
                v4 = 10;
            }

            if (v4 > 0
                    && v3 > 0
                    && AppCanvas.intersects(
                        v1,
                        v2,
                        v4,
                        v3,
                        (this.game.getPlayerBodyX() >> 8)
                            + DirectionsAndOffsets.BODY_BOXES[this.game.playerDirection][BodySlot.HIT_X],
                        (this.game.playerY >> 8)
                            + DirectionsAndOffsets.BODY_BOXES[this.game.playerDirection][BodySlot.HIT_Y],
                        DirectionsAndOffsets.BODY_BOXES[this.game.playerDirection][BodySlot.HIT_WIDTH],
                        DirectionsAndOffsets.BODY_BOXES[this.game.playerDirection][BodySlot.HIT_HEIGHT]
                    )) {
                this.activateZoneRecord(i);
                return true;
            }
        }

        return v0;
    }

    // $SF: renamed from: av
    public void reactToPlayerInSight(int entityIndex) {
        if (this.getDistance(
            this.entities[entityIndex][EntitySlot.X],
            this.entities[entityIndex][EntitySlot.Y],
            this.game.playerX >> 8,
            this.game.playerY >> 8
        ) <= 35L) {
            if (this.game.eve > 0) {
                this.startAttack(entityIndex);
            }
        } else {
            int v0 = -1;
            this.setEntityState(entityIndex, 24);

            if (this.entities[entityIndex][EntitySlot.TYPE] == 1
                    || this.entities[entityIndex][EntitySlot.TYPE] == 3
                    || this.entities[entityIndex][EntitySlot.TYPE] == 5) {
                int v1 =
                    28 + this.entities[entityIndex][EntitySlot.DIRECTION] + this.getEntityAnimationOffset(entityIndex);
                this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v1);
            } else if (this.entities[entityIndex][EntitySlot.TYPE] == 2
                    || this.entities[entityIndex][EntitySlot.TYPE] == 4
                    || this.entities[entityIndex][EntitySlot.TYPE] == 6
                    || this.entities[entityIndex][EntitySlot.TYPE] == 7) {
                if (this.entities[entityIndex][EntitySlot.TYPE] == 2) {
                    v0 = 74 + this.entities[entityIndex][EntitySlot.DIRECTION];
                } else if (this.entities[entityIndex][EntitySlot.TYPE] == 4) {
                    v0 = 162 + this.entities[entityIndex][EntitySlot.DIRECTION];
                } else if (this.entities[entityIndex][EntitySlot.TYPE] == 6) {
                    v0 = 250 + this.entities[entityIndex][EntitySlot.DIRECTION];
                } else if (this.entities[entityIndex][EntitySlot.TYPE] == 7) {
                    v0 = 294 + this.entities[entityIndex][EntitySlot.DIRECTION];
                }

                this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v0);
            } else if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                this.game.setAnimation(
                    100 + entityIndex,
                    this.getEntityResourceId(entityIndex),
                    16 + this.entities[entityIndex][EntitySlot.DIRECTION] + this.getEntityAnimationOffset(entityIndex)
                );
                this.setEntityState(entityIndex, 4);
            }
        }
    }

    // $SF: renamed from: aw
    public void updateDirectionStateEdge(int entityIndex) {
        short v0 = this.entities[entityIndex][EntitySlot.DIRECTION];
        int v1 = -1;

        if (v0 == 0) {
            v1 = 10;
        } else if (v0 == 1) {
            v1 = 9;
        } else if (v0 == 2) {
            v1 = 11;
        } else if (v0 == 3) {
            v1 = 8;
        }

        if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
            this.stateEdgeX1[entityIndex] = ShapeOffsets.EDGE_LINES_12_A[v1][LineSlot.X1];
            this.stateEdgeY1[entityIndex] = ShapeOffsets.EDGE_LINES_12_A[v1][LineSlot.Y1];
            this.stateEdgeX2[entityIndex] = ShapeOffsets.EDGE_LINES_12_A[v1][LineSlot.X2];
            this.stateEdgeY2[entityIndex] = ShapeOffsets.EDGE_LINES_12_A[v1][LineSlot.Y2];
        } else if (this.entities[entityIndex][EntitySlot.TYPE] > 0
                && this.entities[entityIndex][EntitySlot.TYPE] < 8) {
            this.stateEdgeX1[entityIndex] = ShapeOffsets.EDGE_LINES_12_C[v1][LineSlot.X1];
            this.stateEdgeY1[entityIndex] = ShapeOffsets.EDGE_LINES_12_C[v1][LineSlot.Y1];
            this.stateEdgeX2[entityIndex] = ShapeOffsets.EDGE_LINES_12_C[v1][LineSlot.X2];
            this.stateEdgeY2[entityIndex] = ShapeOffsets.EDGE_LINES_12_C[v1][LineSlot.Y2];
        } else if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
            this.stateEdgeX1[entityIndex] = ShapeOffsets.EDGE_LINES_12_B[v1][LineSlot.X1];
            this.stateEdgeY1[entityIndex] = ShapeOffsets.EDGE_LINES_12_B[v1][LineSlot.Y1];
            this.stateEdgeX2[entityIndex] = ShapeOffsets.EDGE_LINES_12_B[v1][LineSlot.X2];
            this.stateEdgeY2[entityIndex] = ShapeOffsets.EDGE_LINES_12_B[v1][LineSlot.Y2];
        }
    }

    // $SF: renamed from: ax
    public boolean isEntityOnScreen(int entityIndex) {
        boolean v0 = false;
        if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
            v0 = true;
        } else {
            int[] v1 = new int[4];
            this.game.getAnimationBounds(
                this.game.spriteGroups[SineTable.SINE_STEPS[this.entities[entityIndex][EntitySlot.TYPE]]],
                100 + entityIndex,
                this.entities[entityIndex][EntitySlot.X],
                this.entities[entityIndex][EntitySlot.Y],
                0,
                v1
            );
            if (this.entities[entityIndex][EntitySlot.X] + (v1[2] >> 1) > this.game.cameraX
                    && this.entities[entityIndex][EntitySlot.X] + (v1[2] >> 1) <= this.game.cameraX + 640
                    && this.entities[entityIndex][EntitySlot.Y] - (v1[3] >> 1) > this.game.cameraY
                    && this.entities[entityIndex][EntitySlot.Y] - (v1[3] >> 1) <= this.game.cameraY + 360) {
                v0 = true;
            }
        }

        return v0;
    }

    // $SF: renamed from: ay
    public void updateFrontEdge(int entityIndex) {
        if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
            this.edgeX1[entityIndex] =
                ShapeOffsets.EDGE_LINES_35x20[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.X1];
            this.edgeY1[entityIndex] =
                ShapeOffsets.EDGE_LINES_35x20[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.Y1];
            this.edgeX2[entityIndex] =
                ShapeOffsets.EDGE_LINES_35x20[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.X2];
            this.edgeY2[entityIndex] =
                ShapeOffsets.EDGE_LINES_35x20[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.Y2];
        } else if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
            this.edgeX1[entityIndex] =
                ShapeOffsets.EDGE_LINES_35x25[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.X1];
            this.edgeY1[entityIndex] =
                ShapeOffsets.EDGE_LINES_35x25[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.Y1];
            this.edgeX2[entityIndex] =
                ShapeOffsets.EDGE_LINES_35x25[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.X2];
            this.edgeY2[entityIndex] =
                ShapeOffsets.EDGE_LINES_35x25[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.Y2];
        } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
            this.edgeX1[entityIndex] =
                ShapeOffsets.EDGE_LINES_34x25[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.X1];
            this.edgeY1[entityIndex] =
                ShapeOffsets.EDGE_LINES_34x25[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.Y1];
            this.edgeX2[entityIndex] =
                ShapeOffsets.EDGE_LINES_34x25[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.X2];
            this.edgeY2[entityIndex] =
                ShapeOffsets.EDGE_LINES_34x25[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.Y2];
        }
    }

    // $SF: renamed from: az
    public void updateFrontEdgeBox(int entityIndex) {
        if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
            this.edgeBoxX1[entityIndex] =
                ShapeOffsets.EDGE_LINES_35x20[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.X1];
            this.edgeBoxY1[entityIndex] =
                ShapeOffsets.EDGE_LINES_35x20[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.Y1];
            this.edgeBoxX2[entityIndex] =
                ShapeOffsets.EDGE_LINES_35x20[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.X2];
            this.edgeBoxY2[entityIndex] =
                ShapeOffsets.EDGE_LINES_35x20[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.Y2];
        } else if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
            this.edgeBoxX1[entityIndex] =
                ShapeOffsets.EDGE_LINES_35x25[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.X1];
            this.edgeBoxY1[entityIndex] =
                ShapeOffsets.EDGE_LINES_35x25[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.Y1];
            this.edgeBoxX2[entityIndex] =
                ShapeOffsets.EDGE_LINES_35x25[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.X2];
            this.edgeBoxY2[entityIndex] =
                ShapeOffsets.EDGE_LINES_35x25[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.Y2];
        } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
            this.edgeBoxX1[entityIndex] =
                ShapeOffsets.EDGE_LINES_34x25[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.X1];
            this.edgeBoxY1[entityIndex] =
                ShapeOffsets.EDGE_LINES_34x25[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.Y1];
            this.edgeBoxX2[entityIndex] =
                ShapeOffsets.EDGE_LINES_34x25[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.X2];
            this.edgeBoxY2[entityIndex] =
                ShapeOffsets.EDGE_LINES_34x25[this.entities[entityIndex][EntitySlot.DIRECTION]][LineSlot.Y2];
        }
    }

    // $SF: renamed from: aA
    public void updateStateEdge(int entityIndex) {
        if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
            this.stateEdgeX1[entityIndex] =
                ShapeOffsets.EDGE_LINES_12_A[this.entities[entityIndex][EntitySlot.STATE] - 12][LineSlot.X1];
            this.stateEdgeY1[entityIndex] =
                ShapeOffsets.EDGE_LINES_12_A[this.entities[entityIndex][EntitySlot.STATE] - 12][LineSlot.Y1];
            this.stateEdgeX2[entityIndex] =
                ShapeOffsets.EDGE_LINES_12_A[this.entities[entityIndex][EntitySlot.STATE] - 12][LineSlot.X2];
            this.stateEdgeY2[entityIndex] =
                ShapeOffsets.EDGE_LINES_12_A[this.entities[entityIndex][EntitySlot.STATE] - 12][LineSlot.Y2];
        } else if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
            this.stateEdgeX1[entityIndex] =
                ShapeOffsets.EDGE_LINES_12_B[this.entities[entityIndex][EntitySlot.STATE] - 12][LineSlot.X1];
            this.stateEdgeY1[entityIndex] =
                ShapeOffsets.EDGE_LINES_12_B[this.entities[entityIndex][EntitySlot.STATE] - 12][LineSlot.Y1];
            this.stateEdgeX2[entityIndex] =
                ShapeOffsets.EDGE_LINES_12_B[this.entities[entityIndex][EntitySlot.STATE] - 12][LineSlot.X2];
            this.stateEdgeY2[entityIndex] =
                ShapeOffsets.EDGE_LINES_12_B[this.entities[entityIndex][EntitySlot.STATE] - 12][LineSlot.Y2];
        } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
            this.stateEdgeX1[entityIndex] =
                ShapeOffsets.EDGE_LINES_12_C[this.entities[entityIndex][EntitySlot.STATE] - 12][LineSlot.X1];
            this.stateEdgeY1[entityIndex] =
                ShapeOffsets.EDGE_LINES_12_C[this.entities[entityIndex][EntitySlot.STATE] - 12][LineSlot.Y1];
            this.stateEdgeX2[entityIndex] =
                ShapeOffsets.EDGE_LINES_12_C[this.entities[entityIndex][EntitySlot.STATE] - 12][LineSlot.X2];
            this.stateEdgeY2[entityIndex] =
                ShapeOffsets.EDGE_LINES_12_C[this.entities[entityIndex][EntitySlot.STATE] - 12][LineSlot.Y2];
        }
    }

    // $SF: renamed from: aB
    public void activateZoneRecord(int zoneIndex) {
        this.zoneRecords[zoneIndex][3] = 2;

        if (this.game.level == 1) {
            if (this.zoneRecords[zoneIndex][0] == 0) {
                this.game.levelEffectActive = true;
                this.game.openScriptPopup(4, 14);
                this.game.activeWaypointIndex = 5;
                this.game.interactionStage = 2;
                this.game.activeInteractionMessageId = 441;
                this.game.addActiveObjective(230);
                this.game.removeActiveObjective(229);
            }
        } else if (this.game.level == 2 && this.zoneRecords[zoneIndex][0] == 8) {
            this.game.state = 102;
        }

        for (byte i = 0; i < this.zoneRecordIndices.length; i++) {
            if (this.zoneRecordIndices[i] != -1) {
                continue;
            }
            this.currentZoneSlot = i;
            if (this.game.level != 2) {
                break;
            }
            if (this.zoneRecords[zoneIndex][0] == 3) {
                this.zoneType3Slot = this.currentZoneSlot;
            }
            if (this.zoneRecords[zoneIndex][0] == 4) {
                this.zoneType4Slot = this.currentZoneSlot;
            }
            break;
        }

        this.zoneRecordIndices[this.currentZoneSlot] = (byte) zoneIndex;
        this.zoneEntityKinds[this.currentZoneSlot] = (byte) this.zoneRecords[zoneIndex][6];
        this.zoneEntityIndices[this.currentZoneSlot] =
            (byte) this.getEntityIndexByKind(this.zoneEntityKinds[this.currentZoneSlot]);
        if (this.entities[this.zoneEntityIndices[this.currentZoneSlot]][EntitySlot.TYPE] != 12
                && ((this.game.level == 1 && this.zoneRecords[zoneIndex][0] != 1) || this.game.level != 1)) {
            this.entities[this.zoneEntityIndices[this.currentZoneSlot]][EntitySlot.FLAG] = 0;
        }
        byte v0 = (byte) this.zoneRecords[zoneIndex][5];
        for (int j = 0; j < v0; j++) {
            byte v1 = (byte) this.getEntityIndexByKind((byte) (this.zoneRecords[zoneIndex][6] + j));
            this.entities[v1][35] = this.currentZoneSlot;
        }

        if (this.game.level == 2
                && this.entities[this.zoneEntityIndices[this.currentZoneSlot]][EntitySlot.TYPE] == 12) {
            GameCanvas.specialEventEntityA = this.zoneEntityIndices[this.currentZoneSlot];
            GameCanvas.specialEventEntityB = this.entities[this.zoneEntityIndices[this.currentZoneSlot]][9];
        }
    }

    // $SF: renamed from: aC
    public void startAttack(int entityIndex) {
        int v0 = -1;
        if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
            this.setEntityState(entityIndex, 5);
            this.previousAnimationFrame[entityIndex] = -1;
        } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
            this.previousAnimationFrame[entityIndex] = -1;
            this.setEntityState(entityIndex, 26);
        } else if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
            this.setEntityState(entityIndex, 28);
        }

        if (this.game.playerDirection == 1) {
            this.entities[entityIndex][EntitySlot.ANGLE] = (short) this.game.calculateAngleBetweenPoints(
                (this.game.playerX >> 8) - 16,
                this.game.playerY >> 8,
                this.entities[entityIndex][EntitySlot.X],
                this.entities[entityIndex][EntitySlot.Y],
                1
            );
        } else {
            this.entities[entityIndex][EntitySlot.ANGLE] = (short) this.game.calculateAngleBetweenPoints(
                this.game.playerX >> 8,
                this.game.playerY >> 8,
                this.entities[entityIndex][EntitySlot.X],
                this.entities[entityIndex][EntitySlot.Y],
                1
            );
        }

        if (this.entities[entityIndex][EntitySlot.ANGLE] <= 135
                && this.entities[entityIndex][EntitySlot.ANGLE] > 45) {
            this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
            v0 = this.entities[entityIndex][EntitySlot.TYPE] == 0
                ? 28 + this.getEntityAnimationOffset(entityIndex)
                : 40 + this.getEntityAnimationOffset(entityIndex);
        } else if (this.entities[entityIndex][EntitySlot.ANGLE] <= 225
                && this.entities[entityIndex][EntitySlot.ANGLE] > 135) {
            this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
            v0 = this.entities[entityIndex][EntitySlot.TYPE] == 0
                ? 31 + this.getEntityAnimationOffset(entityIndex)
                : 43 + this.getEntityAnimationOffset(entityIndex);
        } else if (this.entities[entityIndex][EntitySlot.ANGLE] <= 315
                && this.entities[entityIndex][EntitySlot.ANGLE] > 225) {
            this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
            v0 = this.entities[entityIndex][EntitySlot.TYPE] == 0
                ? 30 + this.getEntityAnimationOffset(entityIndex)
                : 42 + this.getEntityAnimationOffset(entityIndex);
        } else if ((this.entities[entityIndex][EntitySlot.ANGLE] <= 45
                && this.entities[entityIndex][EntitySlot.ANGLE] >= 0)
                || (this.entities[entityIndex][EntitySlot.ANGLE] > 315
                        && this.entities[entityIndex][EntitySlot.ANGLE] <= 360)) {
            this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
            v0 = this.entities[entityIndex][EntitySlot.TYPE] == 0
                ? 29 + this.getEntityAnimationOffset(entityIndex)
                : 41 + this.getEntityAnimationOffset(entityIndex);
        }

        this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v0);
    }

    // $SF: renamed from: aD
    public int getAttackRange(int entityIndex) {
        int v0 = 0;
        if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
            switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
                case 0:
                    return 27;
                case 1:
                    return 30;
                case 2:
                    return 40;
                case 3:
                    return 28;
                default:
                    return v0;
            }
        }

        if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
            switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
                case 0:
                case 2:
                    return 25;
                case 1:
                    return 30;
                case 3:
                    return 32;
                default:
                    return v0;
            }
        }

        return v0;
    }

    // $SF: renamed from: aE
    public void trySideStep(int entityIndex) {
        this.updateSideEdges(entityIndex);
        int v0 = 1;
        if (this.entities[entityIndex][EntitySlot.DIRECTION] == 3) {
            boolean v1 = false;
            for (int i = 0; i <= 32; i += this.game.tileWidth) {
                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.sideEdge1X1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.sideEdge1Y1[entityIndex] + i
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge1X2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge1Y2[entityIndex] + i
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge1X1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge1Y1[entityIndex] + i,
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge1X2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge1Y2[entityIndex] + i
                        )) {
                    v1 = true;
                    break;
                }
            }

            if (v1) {
                v0 = 2;
                v1 = false;
            } else {
                this.setEntityState(entityIndex, 12);
                int v2 = 15 + this.getEntityAnimationOffset(entityIndex);
                this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v2);
            }

            if (v0 != 2) {
                return;
            }

            for (int j = 0; j <= 32; j += this.game.tileWidth) {
                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.sideEdge2X1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.sideEdge2Y1[entityIndex] - j
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge2X2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge2Y2[entityIndex] - j
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge2X1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge2Y1[entityIndex] - j,
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge2X2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge2Y2[entityIndex] - j
                        )) {
                    v1 = true;
                    break;
                }
            }

            if (v1) {
                if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                    if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                            || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
                        this.setEntityState(entityIndex, 29);
                        this.animationId = 28 + this.entities[entityIndex][EntitySlot.DIRECTION]
                            + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(
                            100 + entityIndex,
                            this.getEntityResourceId(entityIndex),
                            this.animationId
                        );
                    } else {
                        this.reactToPlayerInSight(entityIndex);
                    }
                } else {
                    this.setEntityState(entityIndex, 4);
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        16 + this.entities[entityIndex][EntitySlot.DIRECTION]
                            + this.getEntityAnimationOffset(entityIndex)
                    );
                }
            } else {
                this.setEntityState(entityIndex, 13);
                int v3 = 14 + this.getEntityAnimationOffset(entityIndex);
                this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v3);
            }
        } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 1) {
            boolean v4 = false;
            for (int k = 0; k <= 32; k += this.game.tileWidth) {
                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.sideEdge1X1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.sideEdge1Y1[entityIndex] + k
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge1X2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge1Y2[entityIndex] + k
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge1X1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge1Y1[entityIndex] + k,
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge1X2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge1Y2[entityIndex] + k
                        )) {
                    v4 = true;
                    break;
                }
            }

            if (v4) {
                v0 = 2;
                v4 = false;
            } else {
                this.setEntityState(entityIndex, 14);
                int v5 = 11 + this.getEntityAnimationOffset(entityIndex);
                this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v5);
            }

            if (v0 != 2) {
                return;
            }

            for (int index = 0; index <= 32; index += this.game.tileWidth) {
                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.sideEdge2X1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.sideEdge2Y1[entityIndex] - index
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge2X2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge2Y2[entityIndex] - index
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge2X1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] - index,
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge2X2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] - index
                        )) {
                    v4 = true;
                    break;
                }
            }

            if (v4) {
                if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                    if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                            || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
                        this.setEntityState(entityIndex, 29);
                        this.animationId = 28 + this.entities[entityIndex][EntitySlot.DIRECTION]
                            + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(
                            100 + entityIndex,
                            this.getEntityResourceId(entityIndex),
                            this.animationId
                        );
                    } else {
                        this.reactToPlayerInSight(entityIndex);
                    }
                } else {
                    this.setEntityState(entityIndex, 4);
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        16 + this.entities[entityIndex][EntitySlot.DIRECTION]
                            + this.getEntityAnimationOffset(entityIndex)
                    );
                }
            } else {
                this.setEntityState(entityIndex, 15);
                int v6 = 10 + this.getEntityAnimationOffset(entityIndex);
                this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v6);
            }
        } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 0) {
            boolean v7 = false;
            for (int index2 = 0; index2 <= 32; index2 += this.game.tileWidth) {
                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.sideEdge1X1[entityIndex] + index2,
                    this.entities[entityIndex][EntitySlot.Y] + this.sideEdge1Y1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge1X2[entityIndex] + index2,
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge1Y2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge1X1[entityIndex] + index2,
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge1Y1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge1X2[entityIndex] + index2,
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge1Y2[entityIndex]
                        )) {
                    v7 = true;
                    break;
                }
            }

            if (v7) {
                v0 = 2;
                v7 = false;
            } else {
                this.setEntityState(entityIndex, 16);
                int v8 = 8 + this.getEntityAnimationOffset(entityIndex);
                this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v8);
            }

            if (v0 != 2) {
                return;
            }

            for (int index3 = 0; index3 <= 32; index3 += this.game.tileWidth) {
                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.sideEdge2X1[entityIndex] - index3,
                    this.entities[entityIndex][EntitySlot.Y] + this.sideEdge2Y1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge2X2[entityIndex] - index3,
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge2Y2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge2X1[entityIndex] - index3,
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge2Y1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge2X2[entityIndex] - index3,
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge2Y2[entityIndex]
                        )) {
                    v7 = true;
                    break;
                }
            }

            if (v7) {
                if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                    if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                            || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
                        this.setEntityState(entityIndex, 29);
                        this.animationId = 28 + this.entities[entityIndex][EntitySlot.DIRECTION]
                            + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(
                            100 + entityIndex,
                            this.getEntityResourceId(entityIndex),
                            this.animationId
                        );
                    } else {
                        this.reactToPlayerInSight(entityIndex);
                    }
                } else {
                    this.setEntityState(entityIndex, 4);
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        16 + this.entities[entityIndex][EntitySlot.DIRECTION]
                            + this.getEntityAnimationOffset(entityIndex)
                    );
                }
            } else {
                this.setEntityState(entityIndex, 17);
                int v9 = 9 + this.getEntityAnimationOffset(entityIndex);
                this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v9);
            }
        } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 2) {
            boolean v10 = false;
            for (int index4 = 0; index4 <= 32; index4 += this.game.tileWidth) {
                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.sideEdge1X1[entityIndex] + index4,
                    this.entities[entityIndex][EntitySlot.Y] + this.sideEdge1Y1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge1X2[entityIndex] + index4,
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge1Y2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge1X1[entityIndex] + index4,
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge1Y1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge1X2[entityIndex] + index4,
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge1Y2[entityIndex]
                        )) {
                    v10 = true;
                    break;
                }
            }

            if (v10) {
                v0 = 2;
                v10 = false;
            } else {
                this.setEntityState(entityIndex, 18);
                int v11 = 12 + this.getEntityAnimationOffset(entityIndex);
                this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v11);
            }

            if (v0 != 2) {
                return;
            }

            for (int index5 = 0; index5 <= 32; index5 += this.game.tileWidth) {
                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.sideEdge2X1[entityIndex] - index5,
                    this.entities[entityIndex][EntitySlot.Y] + this.sideEdge2Y1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge2X2[entityIndex] - index5,
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge2Y2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge2X1[entityIndex] - index5,
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge2Y1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.sideEdge2X2[entityIndex] - index5,
                            this.entities[entityIndex][EntitySlot.Y] + this.sideEdge2Y2[entityIndex]
                        )) {
                    v10 = true;
                    break;
                }
            }

            if (v10) {
                if (this.entitySeesPlayer(entityIndex) && !this.isSightBlockedByObject(entityIndex)) {
                    if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                            || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
                        this.setEntityState(entityIndex, 29);
                        this.animationId = 28 + this.entities[entityIndex][EntitySlot.DIRECTION]
                            + this.getEntityAnimationOffset(entityIndex);
                        this.game.setAnimation(
                            100 + entityIndex,
                            this.getEntityResourceId(entityIndex),
                            this.animationId
                        );
                    } else {
                        this.reactToPlayerInSight(entityIndex);
                    }
                } else {
                    this.setEntityState(entityIndex, 4);
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        16 + this.entities[entityIndex][EntitySlot.DIRECTION]
                            + this.getEntityAnimationOffset(entityIndex)
                    );
                }
            } else {
                this.setEntityState(entityIndex, 19);
                int v12 = 13 + this.getEntityAnimationOffset(entityIndex);
                this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v12);
            }
        }
    }

    // $SF: renamed from: aF
    public void updateSideEdges(int entityIndex) {
        short v0 = this.entities[entityIndex][EntitySlot.DIRECTION];
        int v1 = -1;

        if (v0 == 0) {
            v1 = 4;
        } else if (v0 == 1) {
            v1 = 2;
        } else if (v0 == 2) {
            v1 = 6;
        } else if (v0 == 3) {
            v1 = 0;
        }

        if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
            this.sideEdge1X1[entityIndex] = ShapeOffsets.EDGE_LINES_12_A[v1][LineSlot.X1];
            this.sideEdge1Y1[entityIndex] = ShapeOffsets.EDGE_LINES_12_A[v1][LineSlot.Y1];
            this.sideEdge1X2[entityIndex] = ShapeOffsets.EDGE_LINES_12_A[v1][LineSlot.X2];
            this.sideEdge1Y2[entityIndex] = ShapeOffsets.EDGE_LINES_12_A[v1][LineSlot.Y2];
            this.sideEdge2X1[entityIndex] = ShapeOffsets.EDGE_LINES_12_A[v1 + 1][LineSlot.X1];
            this.sideEdge2Y1[entityIndex] = ShapeOffsets.EDGE_LINES_12_A[v1 + 1][LineSlot.Y1];
            this.sideEdge2X2[entityIndex] = ShapeOffsets.EDGE_LINES_12_A[v1 + 1][LineSlot.X2];
            this.sideEdge2Y2[entityIndex] = ShapeOffsets.EDGE_LINES_12_A[v1 + 1][LineSlot.Y2];
        } else if (this.entities[entityIndex][EntitySlot.TYPE] == 8
                || this.entities[entityIndex][EntitySlot.TYPE] == 9) {
            this.sideEdge1X1[entityIndex] = ShapeOffsets.EDGE_LINES_12_B[v1][LineSlot.X1];
            this.sideEdge1Y1[entityIndex] = ShapeOffsets.EDGE_LINES_12_B[v1][LineSlot.Y1];
            this.sideEdge1X2[entityIndex] = ShapeOffsets.EDGE_LINES_12_B[v1][LineSlot.X2];
            this.sideEdge1Y2[entityIndex] = ShapeOffsets.EDGE_LINES_12_B[v1][LineSlot.Y2];
            this.sideEdge2X1[entityIndex] = ShapeOffsets.EDGE_LINES_12_B[v1 + 1][LineSlot.X1];
            this.sideEdge2Y1[entityIndex] = ShapeOffsets.EDGE_LINES_12_B[v1 + 1][LineSlot.Y1];
            this.sideEdge2X2[entityIndex] = ShapeOffsets.EDGE_LINES_12_B[v1 + 1][LineSlot.X2];
            this.sideEdge2Y2[entityIndex] = ShapeOffsets.EDGE_LINES_12_B[v1 + 1][LineSlot.Y2];
        } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
            this.sideEdge1X1[entityIndex] = ShapeOffsets.EDGE_LINES_12_C[v1][LineSlot.X1];
            this.sideEdge1Y1[entityIndex] = ShapeOffsets.EDGE_LINES_12_C[v1][LineSlot.Y1];
            this.sideEdge1X2[entityIndex] = ShapeOffsets.EDGE_LINES_12_C[v1][LineSlot.X2];
            this.sideEdge1Y2[entityIndex] = ShapeOffsets.EDGE_LINES_12_C[v1][LineSlot.Y2];
            this.sideEdge2X1[entityIndex] = ShapeOffsets.EDGE_LINES_12_C[v1 + 1][LineSlot.X1];
            this.sideEdge2Y1[entityIndex] = ShapeOffsets.EDGE_LINES_12_C[v1 + 1][LineSlot.Y1];
            this.sideEdge2X2[entityIndex] = ShapeOffsets.EDGE_LINES_12_C[v1 + 1][LineSlot.X2];
            this.sideEdge2Y2[entityIndex] = ShapeOffsets.EDGE_LINES_12_C[v1 + 1][LineSlot.Y2];
        }
    }

    // $SF: renamed from: aG
    public int getEntityActionDuration(int entityIndex) {
        int v0 = 0;
        switch (this.entities[entityIndex][EntitySlot.TYPE]) {
            case 0:
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
                if (this.entities[entityIndex][EntitySlot.STATE] == 37) {
                    switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
                        case 0:
                        case 1:
                        case 2:
                        case 3:
                            v0 = 800;
                            break;
                    }
                } else if (this.entities[entityIndex][EntitySlot.STATE] == 5) {
                    switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
                        case 0:
                            v0 = this.entities[entityIndex][EntitySlot.TYPE] == 0 ? 700 : 1300;
                            break;
                        case 1:
                            v0 = this.entities[entityIndex][EntitySlot.TYPE] >= 0
                                    && this.entities[entityIndex][EntitySlot.TYPE] <= 7
                                ? 700
                                : 1300;
                            break;
                        case 2:
                            v0 = this.entities[entityIndex][EntitySlot.TYPE] == 0 ? 700 : 1300;
                            break;
                        case 3:
                            v0 = this.entities[entityIndex][EntitySlot.TYPE] >= 0
                                    && this.entities[entityIndex][EntitySlot.TYPE] <= 7
                                ? 700
                                : 1300;
                            break;
                    }
                } else if (this.entities[entityIndex][EntitySlot.STATE] == 26) {
                    switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
                        case 0:
                            v0 = this.entities[entityIndex][EntitySlot.TYPE] == 1
                                    || this.entities[entityIndex][EntitySlot.TYPE] == 3
                                    || this.entities[entityIndex][EntitySlot.TYPE] == 5
                                ? 700
                                : 600;
                            break;
                        case 1:
                            v0 = this.entities[entityIndex][EntitySlot.TYPE] == 1
                                    || this.entities[entityIndex][EntitySlot.TYPE] == 3
                                    || this.entities[entityIndex][EntitySlot.TYPE] == 5
                                ? 700
                                : 600;
                            break;
                        case 2:
                            v0 = this.entities[entityIndex][EntitySlot.TYPE] == 1
                                    || this.entities[entityIndex][EntitySlot.TYPE] == 3
                                    || this.entities[entityIndex][EntitySlot.TYPE] == 5
                                ? 700
                                : 500;
                            break;
                        case 3:
                            v0 = this.entities[entityIndex][EntitySlot.TYPE] == 1
                                    || this.entities[entityIndex][EntitySlot.TYPE] == 3
                                    || this.entities[entityIndex][EntitySlot.TYPE] == 5
                                ? 800
                                : 600;
                            break;
                    }
                }

                if (this.entities[entityIndex][EntitySlot.STATE] == 31) {
                    switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
                        case 0:
                            v0 = 600;
                            break;
                    }
                } else if (this.entities[entityIndex][EntitySlot.STATE] == 24) {
                    if (this.entities[entityIndex][EntitySlot.TYPE] == 1
                            || this.entities[entityIndex][EntitySlot.TYPE] == 3
                            || this.entities[entityIndex][EntitySlot.TYPE] == 5) {
                        switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
                            case 0:
                            case 1:
                            case 3:
                                v0 = 450;
                                break;
                            case 2:
                                v0 = 400;
                                break;
                        }
                    } else if (this.entities[entityIndex][EntitySlot.TYPE] == 2
                            || this.entities[entityIndex][EntitySlot.TYPE] == 4
                            || this.entities[entityIndex][EntitySlot.TYPE] == 6
                            || this.entities[entityIndex][EntitySlot.TYPE] == 7) {
                        switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
                            case 0:
                                if (this.entities[entityIndex][EntitySlot.TYPE] == 2
                                        || this.entities[entityIndex][EntitySlot.TYPE] == 4
                                        || this.entities[entityIndex][EntitySlot.TYPE] == 6
                                        || this.entities[entityIndex][EntitySlot.TYPE] == 7) {
                                    v0 = 240;
                                }
                                break;
                            case 1:
                                if (this.entities[entityIndex][EntitySlot.TYPE] == 2
                                        || this.entities[entityIndex][EntitySlot.TYPE] == 4
                                        || this.entities[entityIndex][EntitySlot.TYPE] == 6
                                        || this.entities[entityIndex][EntitySlot.TYPE] == 7) {
                                    v0 = 240;
                                }
                                break;
                            case 2:
                                if (this.entities[entityIndex][EntitySlot.TYPE] == 2
                                        || this.entities[entityIndex][EntitySlot.TYPE] == 4
                                        || this.entities[entityIndex][EntitySlot.TYPE] == 6
                                        || this.entities[entityIndex][EntitySlot.TYPE] == 7) {
                                    v0 = 240;
                                }
                                break;
                            case 3:
                                if (this.entities[entityIndex][EntitySlot.TYPE] == 2
                                        || this.entities[entityIndex][EntitySlot.TYPE] == 4
                                        || this.entities[entityIndex][EntitySlot.TYPE] == 6
                                        || this.entities[entityIndex][EntitySlot.TYPE] == 7) {
                                    v0 = 440;
                                }
                                break;
                        }
                    }
                } else if (this.entities[entityIndex][EntitySlot.STATE] == 30
                        || this.entities[entityIndex][EntitySlot.STATE] == 27) {
                    switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
                        case 0:
                        case 1:
                        case 2:
                        case 3:
                            v0 = 135;
                            break;
                    }
                } else if (this.entities[entityIndex][EntitySlot.STATE] == 10) {
                    switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
                        case 0:
                            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                                v0 = 500;
                            }
                            break;
                        case 1:
                            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                                v0 = 500;
                            }
                            break;
                        case 2:
                            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                                v0 = 500;
                            }
                            break;
                        case 3:
                            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                                v0 = 500;
                            }
                            break;
                    }
                } else if (this.entities[entityIndex][EntitySlot.STATE] == 8) {
                    switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
                        case 0:
                            v0 = 500;

                            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                                v0 = 280;
                            } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                                    && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                                v0 = 381;
                            }
                            break;
                        case 1:
                            v0 = 500;

                            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                                v0 = 280;
                            } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                                    && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                                v0 = 300;
                            }
                            break;
                        case 2:
                            v0 = 500;

                            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                                v0 = 280;
                            } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                                    && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                                v0 = 381;
                            }
                            break;
                        case 3:
                            v0 = 500;

                            if (this.entities[entityIndex][EntitySlot.TYPE] == 0) {
                                v0 = 280;
                            } else if (this.entities[entityIndex][EntitySlot.TYPE] >= 1
                                    && this.entities[entityIndex][EntitySlot.TYPE] <= 7) {
                                v0 = 300;
                            }
                            break;
                    }
                } else if (this.entities[entityIndex][EntitySlot.STATE] == 29) {
                    if (this.entities[entityIndex][EntitySlot.MODE] == 7) {
                        switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
                            case 0:
                            case 1:
                            case 2:
                            case 3:
                                v0 = 1500;
                                break;
                        }
                    } else {
                        switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
                            case 0:
                            case 1:
                            case 2:
                            case 3:
                                v0 = 1300;
                                break;
                        }
                    }
                } else if (this.entities[entityIndex][EntitySlot.STATE] == 0) {
                    switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
                        case 0:
                            v0 = 240;
                            break;
                        case 1:
                            v0 = 300;
                            break;
                        case 2:
                            v0 = 400;
                            break;
                        case 3:
                            v0 = 600;
                            break;
                    }
                }
            default:
                return v0;
        }
    }

    // $SF: renamed from: aH
    public int getScriptedSceneTriggerFrame(int entityIndex) {
        int v0 = 0;
        switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
            case 0:
            case 1:
            case 2:
            case 3:
                v0 = 3;
            default:
                return v0;
        }
    }

    // $SF: renamed from: aI
    public int getScriptedMoveTriggerFrame(int entityIndex) {
        int v0 = 0;
        switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
            case 0:
            case 1:
            case 2:
            case 3:
                v0 = 2;
            default:
                return v0;
        }
    }

    // $SF: renamed from: aJ
    public void chasePlayer(int entityIndex) {
        if ((this.scriptedSceneActive
                || this.entities[entityIndex][EntitySlot.TYPE] != 0
                || ((this.game.playerDirection != 1
                        || this.game.isPathBlocked(
                            this.entities[entityIndex][EntitySlot.X],
                            this.entities[entityIndex][EntitySlot.Y],
                            this.game.playerCenterX,
                            this.game.playerCenterY,
                            4,
                            1
                        )
                        || this.game.isPathBlocked(
                            this.entities[entityIndex][EntitySlot.X],
                            this.entities[entityIndex][EntitySlot.Y],
                            this.game.playerCenterX,
                            (this.game.playerY >> 8) - 10,
                            4,
                            1
                        )
                        || this.isSightBlockedByObject(entityIndex))
                        && (this.game.playerDirection == 1
                                || this.game.isPathBlocked(
                                    this.entities[entityIndex][EntitySlot.X],
                                    this.entities[entityIndex][EntitySlot.Y],
                                    this.game.playerCenterX,
                                    this.game.playerCenterY,
                                    4,
                                    1
                                )
                                || this.game.isPathBlocked(
                                    this.entities[entityIndex][EntitySlot.X],
                                    this.entities[entityIndex][EntitySlot.Y],
                                    this.game.playerCenterX,
                                    (this.game.playerY >> 8) - 10,
                                    4,
                                    1
                                )
                                || this.isSightBlockedByObject(entityIndex)))
                || !this.tryLungeAttack(entityIndex)
                || this.game.viewMode == 11
                || this.game.viewMode == 12)
                && (!this.scriptedSceneActive
                        || this.entities[this.specialEntity][EntitySlot.TYPE] != 0
                        || this.game.isPathBlocked(
                            this.entities[this.specialEntity][EntitySlot.X],
                            this.entities[this.specialEntity][EntitySlot.Y],
                            this.entities[this.activeEntity][EntitySlot.X],
                            this.entities[this.activeEntity][EntitySlot.Y],
                            4,
                            1
                        )
                        || this.isSightBlockedByObject(entityIndex)
                        || !this.tryLungeAttack(this.specialEntity))) {
            if (this.entities[entityIndex][EntitySlot.TYPE] >= 1) {
                if (this.getDistance(
                    this.entities[entityIndex][EntitySlot.X],
                    this.entities[entityIndex][EntitySlot.Y],
                    this.game.playerX >> 8,
                    this.game.playerY >> 8
                ) <= 35L
                        && this.game.eve > 0) {
                    this.startAttack(entityIndex);
                }
                if (this.getDistance(
                    this.entities[entityIndex][EntitySlot.X],
                    this.entities[entityIndex][EntitySlot.Y],
                    this.game.playerX >> 8,
                    this.game.playerY >> 8
                ) <= 720L
                        && this.entitySeesPlayer(entityIndex)
                        && !this.isSightBlockedByObject(entityIndex)
                        && this.isEntityOnScreen(entityIndex)) {
                    this.onEntitySpotPlayer(entityIndex);
                }
            }

            if (this.entities[entityIndex][EntitySlot.MODE] == 1) {
                return;
            }

            if (this.entities[entityIndex][EntitySlot.DIRECTION] == 0) {
                if (this.entities[entityIndex][EntitySlot.Y] > this.entities[entityIndex][EntitySlot.SCREEN_Y]
                        || this.entities[entityIndex][EntitySlot.SCREEN_Y] == -1) {
                    return;
                }
                this.entities[entityIndex][EntitySlot.SCREEN_Y] = -1;

                if (this.entities[entityIndex][EntitySlot.X] > this.game.playerX >> 8) {
                    this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        19 + this.getEntityAnimationOffset(entityIndex)
                    );
                } else if (this.entities[entityIndex][EntitySlot.X] < this.game.playerX >> 8) {
                    this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        17 + this.getEntityAnimationOffset(entityIndex)
                    );
                }
            } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 2) {
                if (this.entities[entityIndex][EntitySlot.Y] < this.entities[entityIndex][EntitySlot.SCREEN_Y]
                        || this.entities[entityIndex][EntitySlot.SCREEN_Y] == -1) {
                    return;
                }
                this.entities[entityIndex][EntitySlot.SCREEN_Y] = -1;

                if (this.entities[entityIndex][EntitySlot.X] > this.game.playerX >> 8) {
                    this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        19 + this.getEntityAnimationOffset(entityIndex)
                    );
                } else if (this.entities[entityIndex][EntitySlot.X] < this.game.playerX >> 8) {
                    this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        17 + this.getEntityAnimationOffset(entityIndex)
                    );
                }
            } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 3) {
                if (this.entities[entityIndex][EntitySlot.X] > this.entities[entityIndex][EntitySlot.SCREEN_X]
                        || this.entities[entityIndex][EntitySlot.SCREEN_X] == -1) {
                    return;
                }
                this.entities[entityIndex][EntitySlot.SCREEN_X] = -1;

                if (this.entities[entityIndex][EntitySlot.Y] < this.game.playerY >> 8) {
                    this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        18 + this.getEntityAnimationOffset(entityIndex)
                    );
                } else if (this.entities[entityIndex][EntitySlot.Y] > this.game.playerY >> 8) {
                    this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        16 + this.getEntityAnimationOffset(entityIndex)
                    );
                }
            } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 1
                    && this.entities[entityIndex][EntitySlot.X] >= this.entities[entityIndex][EntitySlot.SCREEN_X]
                    && this.entities[entityIndex][EntitySlot.SCREEN_X] != -1) {
                this.entities[entityIndex][EntitySlot.SCREEN_X] = -1;

                if (this.entities[entityIndex][EntitySlot.Y] < this.game.playerY >> 8) {
                    this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        18 + this.getEntityAnimationOffset(entityIndex)
                    );
                } else if (this.entities[entityIndex][EntitySlot.Y] > this.game.playerY >> 8) {
                    this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        16 + this.getEntityAnimationOffset(entityIndex)
                    );
                }
            }

            return;
        }

        if (!this.scriptedSceneActive) {
            this.previousAnimationFrame[entityIndex] = -1;
            this.setEntityState(entityIndex, 10);
        } else {
            this.setEntityState(this.specialEntity, 10);
        }
    }

    // $SF: renamed from: aK
    public boolean tryLungeAttack(int entityIndex) {
        boolean v0 = false;
        int v1 = -1;
        int v2;

        if (!this.scriptedSceneActive) {
            if (this.game.playerDirection == 1) {
                v2 = (int) this.getDistance(
                    this.entities[entityIndex][EntitySlot.X],
                    this.entities[entityIndex][EntitySlot.Y],
                    (this.game.playerX >> 8) - 16,
                    this.game.playerY >> 8
                );
            } else {
                v2 = (int) this.getDistance(
                    this.entities[entityIndex][EntitySlot.X],
                    this.entities[entityIndex][EntitySlot.Y],
                    this.game.playerX >> 8,
                    this.game.playerY >> 8
                );
            }
        } else {
            v2 = (int) this.getDistance(
                this.entities[this.specialEntity][EntitySlot.X],
                this.entities[this.specialEntity][EntitySlot.Y],
                this.entities[this.activeEntity][EntitySlot.X],
                this.entities[this.activeEntity][EntitySlot.Y]
            );
        }

        if (v2 > 90 || v2 < this.getAttackRange(entityIndex)) {
            return v0;
        }

        if (!this.scriptedSceneActive) {
            if (this.game.playerDirection == 1) {
                this.entities[entityIndex][EntitySlot.ANGLE] = (short) this.game.calculateAngleBetweenPoints(
                    (this.game.playerX >> 8) - 16,
                    this.game.playerY >> 8,
                    this.entities[entityIndex][EntitySlot.X],
                    this.entities[entityIndex][EntitySlot.Y],
                    1
                );
            } else {
                this.entities[entityIndex][EntitySlot.ANGLE] = (short) this.game.calculateAngleBetweenPoints(
                    this.game.playerX >> 8,
                    this.game.playerY >> 8,
                    this.entities[entityIndex][EntitySlot.X],
                    this.entities[entityIndex][EntitySlot.Y],
                    1
                );
            }
        } else {
            this.entities[this.specialEntity][EntitySlot.ANGLE] = (short) this.game.calculateAngleBetweenPoints(
                this.entities[this.activeEntity][EntitySlot.X],
                this.entities[this.activeEntity][EntitySlot.Y],
                this.entities[this.specialEntity][EntitySlot.X],
                this.entities[this.specialEntity][EntitySlot.Y],
                1
            );
        }

        if (this.entities[entityIndex][EntitySlot.ANGLE] <= 135
                && this.entities[entityIndex][EntitySlot.ANGLE] > 45) {
            this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
            v1 = 40 + this.getEntityAnimationOffset(entityIndex);

            if ((this.entities[entityIndex][EntitySlot.ANGLE] <= 75
                    && this.entities[entityIndex][EntitySlot.ANGLE] > 45)
                    || (this.entities[entityIndex][EntitySlot.ANGLE] <= 135
                            && this.entities[entityIndex][EntitySlot.ANGLE] > 105)) {
                v2 -= 4;
            } else if (this.entities[entityIndex][EntitySlot.ANGLE] <= 135
                    && this.entities[entityIndex][EntitySlot.ANGLE] > 105) {
                v2 -= 8;
            }
        } else if (this.entities[entityIndex][EntitySlot.ANGLE] <= 225
                && this.entities[entityIndex][EntitySlot.ANGLE] > 135) {
            this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
            v1 = 43 + this.getEntityAnimationOffset(entityIndex);
            v2 += 5;
        } else if (this.entities[entityIndex][EntitySlot.ANGLE] <= 315
                && this.entities[entityIndex][EntitySlot.ANGLE] > 225) {
            this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
            v1 = 42 + this.getEntityAnimationOffset(entityIndex);

            if (this.scriptedSceneActive) {
                v2 -= 28;
            } else if ((this.entities[entityIndex][EntitySlot.ANGLE] <= 255
                    && this.entities[entityIndex][EntitySlot.ANGLE] > 225)
                    || (this.entities[entityIndex][EntitySlot.ANGLE] <= 315
                            && this.entities[entityIndex][EntitySlot.ANGLE] > 300)
                    || (this.entities[entityIndex][EntitySlot.ANGLE] <= 300
                            && this.entities[entityIndex][EntitySlot.ANGLE] > 255)) {
                v2 += 5;
            }
        } else if ((this.entities[entityIndex][EntitySlot.ANGLE] <= 45
                && this.entities[entityIndex][EntitySlot.ANGLE] >= 0)
                || (this.entities[entityIndex][EntitySlot.ANGLE] > 315
                        && this.entities[entityIndex][EntitySlot.ANGLE] <= 360)) {
            this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
            v1 = 41 + this.getEntityAnimationOffset(entityIndex);
            v2 -= 18;
        }

        this.entities[entityIndex][10] = (short) (v2 / this.getAnimationSpeedDivisor(v1));
        this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v1);
        return true;
    }

    // $SF: renamed from: aL
    public int getEntityAnimationOffset(int entityIndex) {
        int v0 = 0;
        if (this.entities[entityIndex][EntitySlot.TYPE] == 0
                || this.entities[entityIndex][EntitySlot.TYPE] == 8
                || this.entities[entityIndex][EntitySlot.TYPE] == 9
                || this.entities[entityIndex][EntitySlot.TYPE] == 1) {
            return v0;
        }

        if (this.entities[entityIndex][EntitySlot.TYPE] == 2) {
            v0 = 46;
        } else if (this.entities[entityIndex][EntitySlot.TYPE] == 3) {
            v0 = 90;
        } else if (this.entities[entityIndex][EntitySlot.TYPE] == 4) {
            v0 = 134;
        } else if (this.entities[entityIndex][EntitySlot.TYPE] == 5) {
            v0 = 178;
        } else if (this.entities[entityIndex][EntitySlot.TYPE] == 6) {
            v0 = 222;
        } else if (this.entities[entityIndex][EntitySlot.TYPE] == 7) {
            v0 = 266;
        }

        return v0;
    }

    // $SF: renamed from: aM
    public int getAnimationSpeedDivisor(int animationId) {
        int v0 = 0;
        switch (animationId) {
            case 40:
            case 41:
            case 42:
            case 43:
                return 5;
            default:
                return v0;
        }
    }

    // $SF: renamed from: u
    public boolean isBlockedPoint(int x, int y) {
        int v0 = this.game.tileWidth == 8 ? 3 : 4;
        if (x >> v0 >= this.game.columnCount
                || y >> v0 >= this.game.rowCount
                || x >> v0 <= -1
                || y >> v0 <= -1) {
            return false;
        }
        int v1 = this.game.background.getTile(x >> v0, y >> v0) & 0x1fff;
        v1 &= 0xfff;
        return v1 > this.game.maxWalkTile
                || v1 == this.game.blockedTile
                || v1 == this.game.blockedTile2
                || v1 == this.game.blockedTile3
                || v1 == this.game.blockedTile4;
    }

    // $SF: renamed from: aN
    public boolean isCornerBlocked(int entityIndex) {
        boolean v0 = false;
        if (this.entities[entityIndex][EntitySlot.X] > this.entities[entityIndex][EntitySlot.TARGET_X]
                && this.entities[entityIndex][EntitySlot.Y] < this.entities[entityIndex][EntitySlot.TARGET_Y]) {
            for (int i = 0; i <= 32; i += this.game.tileWidth) {
                if ((this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex] - i,
                    this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex] - i,
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex] - i,
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex] - i,
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                        ))
                        && (this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex] + i
                        )
                                || this.isBlockedPoint(
                                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                    this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex] + i
                                )
                                || this.intersectsBlockingObject(
                                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                                    this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex] + i,
                                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                    this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex] + i
                                ))) {
                    return true;
                }
            }

            return v0;
        }

        if (this.entities[entityIndex][EntitySlot.X] < this.entities[entityIndex][EntitySlot.TARGET_X]
                && this.entities[entityIndex][EntitySlot.Y] < this.entities[entityIndex][EntitySlot.TARGET_Y]) {
            for (int j = 0; j <= 32; j += this.game.tileWidth) {
                if ((this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex] + j,
                    this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex] + j,
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex] + j,
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex] + j,
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                        ))
                        && (this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex] + j
                        )
                                || this.isBlockedPoint(
                                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                    this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex] + j
                                )
                                || this.intersectsBlockingObject(
                                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                                    this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex] + j,
                                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                    this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex] + j
                                ))) {
                    return true;
                }
            }

            return v0;
        }

        if (this.entities[entityIndex][EntitySlot.X] < this.entities[entityIndex][EntitySlot.TARGET_X]
                && this.entities[entityIndex][EntitySlot.Y] > this.entities[entityIndex][EntitySlot.TARGET_Y]) {
            for (int k = 0; k <= 32; k += this.game.tileWidth) {
                if ((this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex] + k,
                    this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex] + k,
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex] + k,
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex] + k,
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                        ))
                        && (this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex] - k
                        )
                                || this.isBlockedPoint(
                                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                    this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex] - k
                                )
                                || this.intersectsBlockingObject(
                                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                                    this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex] - k,
                                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                    this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex] - k
                                ))) {
                    return true;
                }
            }

            return v0;
        }

        if (this.entities[entityIndex][EntitySlot.X] > this.entities[entityIndex][EntitySlot.TARGET_X]
                && this.entities[entityIndex][EntitySlot.Y] > this.entities[entityIndex][EntitySlot.TARGET_Y]) {
            for (int index = 0; index <= 32; index += this.game.tileWidth) {
                if ((this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex] - index,
                    this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex] - index,
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex] - index,
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex] - index,
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex]
                        ))
                        && (this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex] - index
                        )
                                || this.isBlockedPoint(
                                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                    this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex] - index
                                )
                                || this.intersectsBlockingObject(
                                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX1[entityIndex],
                                    this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY1[entityIndex] - index,
                                    this.entities[entityIndex][EntitySlot.X] + this.edgeBoxX2[entityIndex],
                                    this.entities[entityIndex][EntitySlot.Y] + this.edgeBoxY2[entityIndex] - index
                                ))) {
                    return true;
                }
            }

            return v0;
        }

        return v0;
    }

    // $SF: renamed from: aO
    public boolean isSightBlockedByObject(int entityIndex) {
        boolean v0 = false;
        short[] v1 = new short[10];

        for (short i = 0; i < this.game.nearbyEntityCount; i++) {
            int v2 = this.game.nearbyEntityIndices[i];
            if (this.game.entityGrid[v2][3] < 11
                    || (this.game.entityGrid[v2][3] == 11 && this.game.entityGrid[v2][2] == 6)) {
                continue;
            }
            short v3 = this.game.entityGrid[v2][5];
            this.game.getFrameHitboxes(v1, this.game.getAnimationResourceId(this.game.entityGrid[v2][10]), v3, 0);

            short v4 = this.game.entityGrid[v2][0];
            short v5 = this.game.entityGrid[v2][1];

            if ((this.entities[entityIndex][EntitySlot.TYPE] > 0
                    && this.entities[entityIndex][EntitySlot.TYPE] <= 12
                    && (this.game.segmentsIntersect(
                        v4 + v1[0],
                        v5 + v1[1],
                        v4 + v1[0] + v1[2],
                        v5 + v1[1],
                        this.game.playerCenterX,
                        (this.game.playerY >> 8) - 10,
                        this.entities[entityIndex][EntitySlot.X],
                        this.entities[entityIndex][EntitySlot.Y]
                    )
                            || this.game.segmentsIntersect(
                                v4 + v1[0] + v1[2],
                                v5 + v1[1],
                                v4 + v1[0] + v1[2],
                                v5 + v1[1] + v1[3],
                                this.game.playerCenterX,
                                (this.game.playerY >> 8) - 10,
                                this.entities[entityIndex][EntitySlot.X],
                                this.entities[entityIndex][EntitySlot.Y]
                            )
                            || this.game.segmentsIntersect(
                                v4 + v1[0] + v1[2],
                                v5 + v1[1] + v1[3],
                                v4 + v1[0],
                                v5 + v1[1] + v1[3],
                                this.game.playerCenterX,
                                (this.game.playerY >> 8) - 10,
                                this.entities[entityIndex][EntitySlot.X],
                                this.entities[entityIndex][EntitySlot.Y]
                            )
                            || this.game.segmentsIntersect(
                                v4 + v1[0],
                                v5 + v1[1] + v1[3],
                                v4 + v1[0],
                                v5 + v1[1],
                                this.game.playerCenterX,
                                (this.game.playerY >> 8) - 10,
                                this.entities[entityIndex][EntitySlot.X],
                                this.entities[entityIndex][EntitySlot.Y]
                            )))
                    || (this.entities[entityIndex][EntitySlot.TYPE] == 9
                            && this.entities[entityIndex][EntitySlot.TYPE] == 8
                            && (this.game.segmentsIntersect(
                                v4 + v1[0],
                                v5 + v1[1],
                                v4 + v1[0] + v1[2],
                                v5 + v1[1],
                                this.game.playerCenterX,
                                (this.game.playerY >> 8) - 10,
                                this.entities[entityIndex][EntitySlot.X],
                                this.entities[entityIndex][EntitySlot.Y]
                            )
                                    || this.game.segmentsIntersect(
                                        v4 + v1[0] + v1[2],
                                        v5 + v1[1],
                                        v4 + v1[0] + v1[2],
                                        v5 + v1[1] + v1[3],
                                        this.game.playerCenterX,
                                        (this.game.playerY >> 8) - 10,
                                        this.entities[entityIndex][EntitySlot.X],
                                        this.entities[entityIndex][EntitySlot.Y]
                                    )
                                    || this.game.segmentsIntersect(
                                        v4 + v1[0] + v1[2],
                                        v5 + v1[1] + v1[3],
                                        v4 + v1[0],
                                        v5 + v1[1] + v1[3],
                                        this.game.playerCenterX,
                                        (this.game.playerY >> 8) - 10,
                                        this.entities[entityIndex][EntitySlot.X],
                                        this.entities[entityIndex][EntitySlot.Y]
                                    )
                                    || this.game.segmentsIntersect(
                                        v4 + v1[0],
                                        v5 + v1[1] + v1[3],
                                        v4 + v1[0],
                                        v5 + v1[1],
                                        this.game.playerCenterX,
                                        (this.game.playerY >> 8) - 10,
                                        this.entities[entityIndex][EntitySlot.X],
                                        this.entities[entityIndex][EntitySlot.Y]
                                    )))
                    || (this.entities[entityIndex][EntitySlot.TYPE] == 0
                            && (this.game.segmentsIntersect(
                                v4 + v1[0],
                                v5 + v1[1],
                                v4 + v1[0] + v1[2],
                                v5 + v1[1],
                                this.game.playerCenterX,
                                this.game.playerCenterY,
                                this.entities[entityIndex][EntitySlot.X],
                                this.entities[entityIndex][EntitySlot.Y]
                            )
                                    || this.game.segmentsIntersect(
                                        v4 + v1[0] + v1[2],
                                        v5 + v1[1],
                                        v4 + v1[0] + v1[2],
                                        v5 + v1[1] + v1[3],
                                        this.game.playerCenterX,
                                        this.game.playerCenterY,
                                        this.entities[entityIndex][EntitySlot.X],
                                        this.entities[entityIndex][EntitySlot.Y]
                                    )
                                    || this.game.segmentsIntersect(
                                        v4 + v1[0] + v1[2],
                                        v5 + v1[1] + v1[3],
                                        v4 + v1[0],
                                        v5 + v1[1] + v1[3],
                                        this.game.playerCenterX,
                                        this.game.playerCenterY,
                                        this.entities[entityIndex][EntitySlot.X],
                                        this.entities[entityIndex][EntitySlot.Y]
                                    )
                                    || this.game.segmentsIntersect(
                                        v4 + v1[0],
                                        v5 + v1[1] + v1[3],
                                        v4 + v1[0],
                                        v5 + v1[1],
                                        this.game.playerCenterX,
                                        this.game.playerCenterY,
                                        this.entities[entityIndex][EntitySlot.X],
                                        this.entities[entityIndex][EntitySlot.Y]
                                    )
                                    || this.game.segmentsIntersect(
                                        v4 + v1[0],
                                        v5 + v1[1],
                                        v4 + v1[0] + v1[2],
                                        v5 + v1[1],
                                        this.game.playerCenterX,
                                        (this.game.playerY >> 8) - 10,
                                        this.entities[entityIndex][EntitySlot.X],
                                        this.entities[entityIndex][EntitySlot.Y]
                                    )
                                    || this.game.segmentsIntersect(
                                        v4 + v1[0] + v1[2],
                                        v5 + v1[1],
                                        v4 + v1[0] + v1[2],
                                        v5 + v1[1] + v1[3],
                                        this.game.playerCenterX,
                                        (this.game.playerY >> 8) - 10,
                                        this.entities[entityIndex][EntitySlot.X],
                                        this.entities[entityIndex][EntitySlot.Y]
                                    )
                                    || this.game.segmentsIntersect(
                                        v4 + v1[0] + v1[2],
                                        v5 + v1[1] + v1[3],
                                        v4 + v1[0],
                                        v5 + v1[1] + v1[3],
                                        this.game.playerCenterX,
                                        (this.game.playerY >> 8) - 10,
                                        this.entities[entityIndex][EntitySlot.X],
                                        this.entities[entityIndex][EntitySlot.Y]
                                    )
                                    || this.game.segmentsIntersect(
                                        v4 + v1[0],
                                        v5 + v1[1] + v1[3],
                                        v4 + v1[0],
                                        v5 + v1[1],
                                        this.game.playerCenterX,
                                        (this.game.playerY >> 8) - 10,
                                        this.entities[entityIndex][EntitySlot.X],
                                        this.entities[entityIndex][EntitySlot.Y]
                                    )))) {
                return true;
            }
        }

        return v0;
    }

    // $SF: renamed from: g
    public boolean intersectsBlockingObject(int x1, int y1, int x2, int y2) {
        boolean v0 = false;
        short[] v1 = new short[10];

        for (short i = 0; i < this.game.nearbyEntityCount; i++) {
            int v2 = this.game.nearbyEntityIndices[i];
            if (this.game.entityGrid[v2][3] < 11
                    || (this.game.entityGrid[v2][3] == 11 && this.game.entityGrid[v2][2] == 6)) {
                continue;
            }

            int v3 = Math.abs(x1 - x2);
            int v4 = Math.abs(y1 - y2);
            int v5 = x1 >= x2 ? x2 : x1;
            int v6 = y1 >= y2 ? y2 : y1;

            if (v3 == 0) {
                v3 = 2;
            }
            if (v4 == 0) {
                v4 = 2;
            }

            if (x2 == -1 && y2 == -1) {
                v3 = 5;
                v4 = 5;
                v5 = x1;
                v6 = y1;
            }

            short v7 = this.game.entityGrid[v2][5];
            this.game.getFrameHitboxes(v1, this.game.getAnimationResourceId(this.game.entityGrid[v2][10]), v7, 0);

            short v8 = this.game.entityGrid[v2][0];
            short v9 = this.game.entityGrid[v2][1];

            if (v1[2] > 0
                    && v1[3] > 0
                    && AppCanvas.intersects(v8 + v1[0], v9 + v1[1], v1[2], v1[3], v5, v6, v3, v4)) {
                return true;
            }
        }

        return v0;
    }

    // $SF: renamed from: aP
    public void enterDirectionState(int entityIndex) {
        int v0 = -1;
        if (this.entities[entityIndex][EntitySlot.DIRECTION] == 3) {
            this.setEntityState(entityIndex, 20);
            v0 = 27 + this.getEntityAnimationOffset(entityIndex);
        } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 1) {
            this.setEntityState(entityIndex, 21);
            v0 = 25 + this.getEntityAnimationOffset(entityIndex);
        } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 0) {
            this.setEntityState(entityIndex, 22);
            v0 = 24 + this.getEntityAnimationOffset(entityIndex);
        } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 2) {
            this.setEntityState(entityIndex, 23);
            v0 = 26 + this.getEntityAnimationOffset(entityIndex);
        }

        this.game.setAnimation(100 + entityIndex, this.getEntityResourceId(entityIndex), v0);
    }

    // $SF: renamed from: v
    public boolean hasSpeedAtLeast(int entityIndex, int speedThreshold) {
        boolean v0 = false;
        if (this.entities[entityIndex][EntitySlot.DIRECTION] == 3) {
            if (this.entities[entityIndex][10] <= -speedThreshold) {
                v0 = true;
            }
        } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 1) {
            if (this.entities[entityIndex][10] >= speedThreshold) {
                v0 = true;
            }
        } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 0) {
            if (this.entities[entityIndex][10] <= -speedThreshold) {
                v0 = true;
            }
        } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 2
                && this.entities[entityIndex][10] >= speedThreshold) {
            v0 = true;
        }

        return v0;
    }

    // $SF: renamed from: k
    public void paint(Graphics g) {
        try {
            this.game.drawAnimationFrame(
                g,
                this.game.introAreaSpriteFrames,
                1025,
                0,
                this.objectX - this.game.cameraX,
                this.objectY - this.game.cameraY,
                0
            );
            this.updateCamera();
            this.game.background.paint(g);
            this.game.background.setScroll(this.fixedCameraX, this.fixedCameraY + this.verticalCameraOffset);
            g.setColor(0x000000);
            this.game.drawSpecialEntitiesAndEffects();
            this.game.drawQueuedAnimations();
            this.game.drawQueuedSprites();
            this.game.drawRenderCommands();
            if (this.verticalCameraOffset > 0) {
                this.verticalCameraOffset--;
            }

            if (this.verticalCameraOffset > 0) {
                this.game.textOpen = true;

                if (this.verticalCameraOffset >= 75) {
                    this.game.scriptIconFrame = -1;
                    this.game.scriptCode = 432;
                } else if (this.verticalCameraOffset >= 25 && this.verticalCameraOffset <= 75) {
                    this.game.scriptIconFrame = -1;
                    this.game.scriptCode = 434;
                } else if (this.verticalCameraOffset == 5) {
                    this.introPanTimer = 0;
                    this.introPanFrame = 0;
                }
            }

            if (this.introPanTimer <= 75) {
                this.introPanTimer++;
            }

            if (this.introPanFrame <= 110 && this.verticalCameraOffset <= 0) {
                if (this.introPanFrame <= 50) {
                    this.game.textOpen = true;
                    this.game.scriptIconFrame = -1;
                    this.game.scriptCode = 435;
                } else if (this.introPanFrame >= 50 && this.introPanFrame <= 100) {
                    this.game.textOpen = true;
                    this.game.scriptIconFrame = -1;
                    this.game.scriptCode = 436;
                } else if (this.introPanFrame > 100) {
                    this.game.textOpen = false;
                }

                if (this.introPanFrame <= 110) {
                    this.introPanFrame++;
                }
            }

            if (this.entities[this.activeEntity][EntitySlot.STATE] == 0) {
                if (this.introPanFrame >= 145 && this.introPanFrame <= 160) {
                    this.game.levelIntroCutsceneActive = false;
                    this.game.textOpen = true;
                    this.game.scriptIconFrame = -1;
                    this.game.scriptCode = 437;
                }

                if (this.introPanFrame <= 190) {
                    this.introPanFrame++;
                }
            }

            g.setColor(0x000000);

            if (this.entities[this.specialEntity][EntitySlot.STATE] == 10
                    || this.entities[this.specialEntity][EntitySlot.STATE] == 5
                    || this.entities[this.specialEntity][EntitySlot.STATE] == 35) {
                if (this.entities[this.specialEntity][EntitySlot.STATE] == 10
                        || this.entities[this.specialEntity][EntitySlot.STATE] == 35) {
                    if (this.game.getCurrentFrameIndex(100 + this.specialEntity) >= 1
                            && this.game.getCurrentFrameIndex(100 + this.specialEntity) <= 3) {
                        this.game.drawFilledQuad(
                            g,
                            this.overlayLeft - this.game.cameraX,
                            this.overlayTop - this.game.cameraY - this.verticalCameraOffset + 134,
                            this.overlayLeft + 640 - this.game.cameraX + 20,
                            this.overlayTop + 134 - this.game.cameraY - this.verticalCameraOffset,
                            this.overlayLeft + 640 - this.game.cameraX + 20,
                            this.overlayTop + 854 - this.game.cameraY - this.verticalCameraOffset,
                            this.overlayLeft - this.game.cameraX,
                            this.overlayTop + 854 - this.game.cameraY - this.verticalCameraOffset,
                            150,
                            1,
                            45
                        );
                    } else {
                        this.game.drawFilledQuad(
                            g,
                            this.overlayLeft - this.game.cameraX,
                            this.overlayTop - this.game.cameraY - this.verticalCameraOffset + 134,
                            this.overlayLeft + 640 - this.game.cameraX + 20,
                            this.overlayTop + 134 - this.game.cameraY - this.verticalCameraOffset,
                            this.overlayLeft + 640 - this.game.cameraX + 20,
                            this.overlayTop + 854 - this.game.cameraY - this.verticalCameraOffset,
                            this.overlayLeft - this.game.cameraX,
                            this.overlayTop + 854 - this.game.cameraY - this.verticalCameraOffset,
                            255,
                            1,
                            46
                        );
                    }
                } else if (this.game.getCurrentFrameIndex(100 + this.specialEntity) >= 2
                        && this.game.getCurrentFrameIndex(100 + this.specialEntity) <= 3) {
                    this.game.drawFilledQuad(
                        g,
                        this.overlayLeft - this.game.cameraX,
                        this.overlayTop - this.game.cameraY - this.verticalCameraOffset + 134,
                        this.overlayLeft + 640 - this.game.cameraX + 20,
                        this.overlayTop + 134 - this.game.cameraY - this.verticalCameraOffset,
                        this.overlayLeft + 640 - this.game.cameraX + 20,
                        this.overlayTop + 854 - this.game.cameraY - this.verticalCameraOffset,
                        this.overlayLeft - this.game.cameraX,
                        this.overlayTop + 854 - this.game.cameraY - this.verticalCameraOffset,
                        150,
                        1,
                        47
                    );
                } else {
                    this.game.drawFilledQuad(
                        g,
                        this.overlayLeft - this.game.cameraX,
                        this.overlayTop - this.game.cameraY - this.verticalCameraOffset + 134,
                        this.overlayLeft + 640 - this.game.cameraX + 20,
                        this.overlayTop + 134 - this.game.cameraY - this.verticalCameraOffset,
                        this.overlayLeft + 640 - this.game.cameraX + 20,
                        this.overlayTop + 854 - this.game.cameraY - this.verticalCameraOffset,
                        this.overlayLeft - this.game.cameraX,
                        this.overlayTop + 854 - this.game.cameraY - this.verticalCameraOffset,
                        255,
                        1,
                        48
                    );
                }
            } else {
                if (this.introPanFrame == 70 || this.introPanFrame == 85) {
                    this.flickerDuration = this.game.nextRandomByte(10, 15);
                    this.flickerCounter = 0;
                }

                if (this.introPanFrame >= 70) {
                    this.flickerCounter++;
                }

                if (this.introPanFrame >= 70) {
                    if (this.flickerCounter < this.flickerDuration) {
                        this.game.drawFilledQuad(
                            g,
                            this.overlayLeft - this.game.cameraX,
                            this.overlayTop - this.game.cameraY - this.verticalCameraOffset + 134,
                            this.overlayLeft + 640 - this.game.cameraX + 20,
                            this.overlayTop + 134 - this.game.cameraY - this.verticalCameraOffset,
                            this.overlayLeft + 640 - this.game.cameraX + 20,
                            this.overlayTop + 854 - this.game.cameraY - this.verticalCameraOffset,
                            this.overlayLeft - this.game.cameraX,
                            this.overlayTop + 854 - this.game.cameraY - this.verticalCameraOffset,
                            150,
                            1,
                            49
                        );
                    } else if (this.flickerCounter < this.flickerDuration + 2) {
                        this.game.drawFilledQuad(
                            g,
                            this.overlayLeft - this.game.cameraX,
                            this.overlayTop - this.game.cameraY - this.verticalCameraOffset + 134,
                            this.overlayLeft + 640 - this.game.cameraX + 20,
                            this.overlayTop + 134 - this.game.cameraY - this.verticalCameraOffset,
                            this.overlayLeft + 640 - this.game.cameraX + 20,
                            this.overlayTop + 854 - this.game.cameraY - this.verticalCameraOffset,
                            this.overlayLeft - this.game.cameraX,
                            this.overlayTop + 854 - this.game.cameraY - this.verticalCameraOffset,
                            115,
                            1,
                            50
                        );
                    } else {
                        this.game.drawFilledQuad(
                            g,
                            this.overlayLeft - this.game.cameraX,
                            this.overlayTop - this.game.cameraY - this.verticalCameraOffset + 134,
                            this.overlayLeft + 640 - this.game.cameraX + 20,
                            this.overlayTop + 134 - this.game.cameraY - this.verticalCameraOffset,
                            this.overlayLeft + 640 - this.game.cameraX + 20,
                            this.overlayTop + 854 - this.game.cameraY - this.verticalCameraOffset,
                            this.overlayLeft - this.game.cameraX,
                            this.overlayTop + 854 - this.game.cameraY - this.verticalCameraOffset,
                            255,
                            1,
                            51
                        );
                    }
                } else {
                    this.game.drawFilledQuad(
                        g,
                        this.overlayLeft - this.game.cameraX,
                        this.overlayTop - this.game.cameraY - this.verticalCameraOffset + 134,
                        this.overlayLeft + 640 - this.game.cameraX + 20,
                        this.overlayTop + 134 - this.game.cameraY - this.verticalCameraOffset,
                        this.overlayLeft + 640 - this.game.cameraX + 20,
                        this.overlayTop + 854 - this.game.cameraY - this.verticalCameraOffset,
                        this.overlayLeft - this.game.cameraX,
                        this.overlayTop + 854 - this.game.cameraY - this.verticalCameraOffset,
                        255,
                        1,
                        52
                    );
                }
            }

            if (!this.scriptedSceneActive) {
                this.game.levelIntroCutsceneActive = true;
                this.game.textOpen = false;
                this.game.drawIntroClosingBars(g);
                this.verticalCameraOffset = 120;
            }

            if (this.game.textOpen) {
                this.game.drawScriptDialoguePanel(this.game.scriptIconFrame, this.game.scriptCode);
            }
            if (this.game.bannerImage1 != null) {
                g.drawImage(this.game.bannerImage1, 335, 10, Graphics.LEFT | Graphics.TOP);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // $SF: renamed from: a
    public void faceTarget(int entityIndex, int targetX, int targetY, int entityX, int entityY, byte animationSet) {
        if (this.entities[entityIndex][EntitySlot.DIRECTION] == 3
                || this.entities[entityIndex][EntitySlot.DIRECTION] == 1) {
            if (targetY < entityY) {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 0;

                if (animationSet == 0) {
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        4 + this.getEntityAnimationOffset(entityIndex)
                    );
                } else if (animationSet == 1) {
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        16 + this.getEntityAnimationOffset(entityIndex)
                    );
                }
            } else {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 2;

                if (animationSet == 0) {
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        6 + this.getEntityAnimationOffset(entityIndex)
                    );
                } else if (animationSet == 1) {
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        18 + this.getEntityAnimationOffset(entityIndex)
                    );
                }
            }
        } else if (this.entities[entityIndex][EntitySlot.DIRECTION] == 0
                || this.entities[entityIndex][EntitySlot.DIRECTION] == 2) {
            if (targetX < entityX) {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 3;

                if (animationSet == 0) {
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        7 + this.getEntityAnimationOffset(entityIndex)
                    );
                } else if (animationSet == 1) {
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        19 + this.getEntityAnimationOffset(entityIndex)
                    );
                }
            } else {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 1;

                if (animationSet == 0) {
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        5 + this.getEntityAnimationOffset(entityIndex)
                    );
                } else if (animationSet == 1) {
                    this.game.setAnimation(
                        100 + entityIndex,
                        this.getEntityResourceId(entityIndex),
                        17 + this.getEntityAnimationOffset(entityIndex)
                    );
                }
            }
        }
    }

    // $SF: renamed from: aQ
    public void chooseFreeDirection(int entityIndex) {
        int v0 = 1;
        boolean v1 = false;

        this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
        this.updateFrontEdge(entityIndex);

        for (int i = 0; i <= 16; i += this.game.tileWidth) {
            if (this.isBlockedPoint(
                this.entities[entityIndex][EntitySlot.X] + this.edgeX1[entityIndex],
                this.entities[entityIndex][EntitySlot.Y] + this.edgeY1[entityIndex] - i
            )
                    || this.isBlockedPoint(
                        this.entities[entityIndex][EntitySlot.X] + this.edgeX2[entityIndex],
                        this.entities[entityIndex][EntitySlot.Y] + this.edgeY2[entityIndex] - i
                    )
                    || this.intersectsBlockingObject(
                        this.entities[entityIndex][EntitySlot.X] + this.edgeX1[entityIndex],
                        this.entities[entityIndex][EntitySlot.Y] + this.edgeY1[entityIndex] - i,
                        this.entities[entityIndex][EntitySlot.X] + this.edgeX2[entityIndex],
                        this.entities[entityIndex][EntitySlot.Y] + this.edgeY2[entityIndex] - i
                    )) {
                v1 = true;
                break;
            }
        }

        if (v1) {
            v0 = 2;
            v1 = false;
        } else {
            this.entities[entityIndex][EntitySlot.DIRECTION] = 0;
            this.setEntityState(entityIndex, 6);
            this.game.setAnimation(
                100 + entityIndex,
                this.getEntityResourceId(entityIndex),
                4 + this.getEntityAnimationOffset(entityIndex)
            );
        }

        if (v0 == 2) {
            this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
            this.updateFrontEdge(entityIndex);

            for (int j = 0; j <= 16; j += this.game.tileWidth) {
                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.edgeX1[entityIndex] + j,
                    this.entities[entityIndex][EntitySlot.Y] + this.edgeY1[entityIndex]
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeX2[entityIndex] + j,
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeY2[entityIndex]
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeX1[entityIndex] + j,
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeY1[entityIndex],
                            this.entities[entityIndex][EntitySlot.X] + this.edgeX2[entityIndex] + j,
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeY2[entityIndex]
                        )) {
                    v1 = true;
                    break;
                }
            }

            if (v1) {
                v0 = 3;
                v1 = false;
            } else {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 1;
                this.setEntityState(entityIndex, 6);
                this.game.setAnimation(
                    100 + entityIndex,
                    this.getEntityResourceId(entityIndex),
                    5 + this.getEntityAnimationOffset(entityIndex)
                );
            }
        }

        if (v0 == 3) {
            this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
            this.updateFrontEdge(entityIndex);

            for (int k = 0; k <= 16; k += this.game.tileWidth) {
                if (this.isBlockedPoint(
                    this.entities[entityIndex][EntitySlot.X] + this.edgeX1[entityIndex],
                    this.entities[entityIndex][EntitySlot.Y] + this.edgeY1[entityIndex] + k
                )
                        || this.isBlockedPoint(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeY2[entityIndex] + k
                        )
                        || this.intersectsBlockingObject(
                            this.entities[entityIndex][EntitySlot.X] + this.edgeX1[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeY1[entityIndex] + k,
                            this.entities[entityIndex][EntitySlot.X] + this.edgeX2[entityIndex],
                            this.entities[entityIndex][EntitySlot.Y] + this.edgeY2[entityIndex] + k
                        )) {
                    v1 = true;
                    break;
                }
            }

            if (v1) {
                v0 = 4;
                v1 = false;
            } else {
                this.entities[entityIndex][EntitySlot.DIRECTION] = 2;
                this.setEntityState(entityIndex, 6);
                this.game.setAnimation(
                    100 + entityIndex,
                    this.getEntityResourceId(entityIndex),
                    6 + this.getEntityAnimationOffset(entityIndex)
                );
            }
        }

        if (v0 != 4) {
            return;
        }
        this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
        this.updateFrontEdge(entityIndex);

        for (int index = 0; index <= 16; index += this.game.tileWidth) {
            if (this.isBlockedPoint(
                this.entities[entityIndex][EntitySlot.X] + this.edgeX1[entityIndex] - index,
                this.entities[entityIndex][EntitySlot.Y] + this.edgeY1[entityIndex]
            )
                    || this.isBlockedPoint(
                        this.entities[entityIndex][EntitySlot.X] + this.edgeX2[entityIndex] - index,
                        this.entities[entityIndex][EntitySlot.Y] + this.edgeY2[entityIndex]
                    )
                    || this.intersectsBlockingObject(
                        this.entities[entityIndex][EntitySlot.X] + this.edgeX1[entityIndex] - index,
                        this.entities[entityIndex][EntitySlot.Y] + this.edgeY1[entityIndex],
                        this.entities[entityIndex][EntitySlot.X] + this.edgeX2[entityIndex] - index,
                        this.entities[entityIndex][EntitySlot.Y] + this.edgeY2[entityIndex]
                    )) {
                v1 = true;
                break;
            }
        }

        if (v1) {
            this.trySideStep(entityIndex);
        } else {
            this.entities[entityIndex][EntitySlot.DIRECTION] = 3;
            this.setEntityState(entityIndex, 6);
            this.game.setAnimation(
                100 + entityIndex,
                this.getEntityResourceId(entityIndex),
                7 + this.getEntityAnimationOffset(entityIndex)
            );
        }
    }

    // $SF: renamed from: aR
    public void advanceToNextWaypoint(int entityIndex) {
        if (this.entities[entityIndex][EntitySlot.TYPE] <= 9) {
            this.entities[entityIndex][EntitySlot.X] =
                entityWaypoints[this.entities[entityIndex][EntitySlot.KIND]][this.entities[entityIndex][18]];
            this.entities[entityIndex][EntitySlot.Y] =
                entityWaypoints[this.entities[entityIndex][EntitySlot.KIND]][this.entities[entityIndex][19]];
        } else if (this.entities[entityIndex][EntitySlot.MODE] == 4) {
            this.entities[entityIndex][EntitySlot.X] =
                entityWaypoints[this.entities[entityIndex][EntitySlot.KIND]][3 * (this.entities[entityIndex][32] - 1)];
        } else if (this.entities[entityIndex][18] == 32) {
            this.entities[entityIndex][EntitySlot.X] =
                entityWaypoints[this.entities[entityIndex][EntitySlot.KIND]][this.entities[entityIndex][18]];
            this.entities[entityIndex][EntitySlot.Y] =
                entityWaypoints[this.entities[entityIndex][EntitySlot.KIND]][this.entities[entityIndex][19]];
        }

        if (this.entities[entityIndex][EntitySlot.TYPE] == 10
                || this.entities[entityIndex][EntitySlot.TYPE] == 11) {
            this.entities[entityIndex][38] = 0;
        }
        this.entities[entityIndex][EntitySlot.DIRECTION] =
            entityWaypoints[this.entities[entityIndex][EntitySlot.KIND]][this.entities[entityIndex][20]];
        this.entities[entityIndex][18] += 3;
        this.entities[entityIndex][19] += 3;
        this.entities[entityIndex][20] += 3;

        if (this.entities[entityIndex][20] >= entityWaypoints[this.entities[entityIndex][EntitySlot.KIND]].length) {
            if (this.game.level == 1 && this.entities[entityIndex][EntitySlot.MODE] == 2) {
                switch (this.entities[entityIndex][EntitySlot.TYPE]) {
                    case 10:
                        this.game.setEntityAnimation(
                            entityIndex,
                            12 + this.entities[entityIndex][EntitySlot.DIRECTION]
                        );
                        this.entities[entityIndex][EntitySlot.STATE] = 4;
                        this.entities[entityIndex][EntitySlot.FLAG] = 1;
                        return;
                    case 12:
                        if (this.game.scriptedEncounterEntityIndex != -1) {
                            this.game.entityGrid[this.game.scriptedEncounterEntityIndex][2] = 1;
                        }
                        this.game.setEntityAnimation(
                            entityIndex,
                            16 + this.entities[entityIndex][EntitySlot.DIRECTION]
                        );
                        this.entities[entityIndex][EntitySlot.STATE] = 0;
                        this.entities[entityIndex][EntitySlot.FLAG] = 1;
                        this.game.lockInput();
                        this.game.weaponTemporarilyRemoved = false;
                        this.game.activeWeaponId = this.game.weaponIdBeforeScriptRemoval;
                        this.game.activeAmmoSlot = this.game.weaponIdBeforeScriptRemoval;
                        this.game.setPlayerWeaponAnimation();
                        return;
                    default:
                        return;
                }
            }

            this.entities[entityIndex][18] = 0;
            this.entities[entityIndex][19] = 1;
            this.entities[entityIndex][20] = 2;
        }

        if (this.entities[entityIndex][EntitySlot.TYPE] > 9
                && this.entities[entityIndex][EntitySlot.TYPE] != 10
                && this.entities[entityIndex][EntitySlot.TYPE] != 11
                && this.entities[entityIndex][EntitySlot.TYPE] != 12) {
            return;
        }

        switch (this.entities[entityIndex][EntitySlot.TYPE]) {
            case 0:
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
                this.game.setAnimation(
                    100 + entityIndex,
                    this.getEntityResourceId(entityIndex),
                    4 + this.entities[entityIndex][EntitySlot.DIRECTION] + this.getEntityAnimationOffset(entityIndex)
                );
                return;
            case 10:
                this.game.setEntityAnimation(entityIndex, (int) this.entities[entityIndex][EntitySlot.DIRECTION]);
                return;
            case 11:
                this.game.setEntityAnimation(entityIndex, 4 + this.entities[entityIndex][EntitySlot.DIRECTION]);
                return;
            case 12:
                if (this.entities[entityIndex][EntitySlot.STATE] == 3) {
                    this.game.setEntityAnimation(entityIndex, (int) this.entities[entityIndex][EntitySlot.DIRECTION]);
                } else {
                    this.game.setEntityAnimation(entityIndex, 4 + this.entities[entityIndex][EntitySlot.DIRECTION]);
                }
                return;
            default:
                return;
        }
    }

    // $SF: renamed from: aS
    public void checkEntityArrival(int entityIndex) {
        switch (this.entities[entityIndex][EntitySlot.DIRECTION]) {
            case 0:
                if (this.entities[entityIndex][EntitySlot.Y]
                    <= entityWaypoints[this.entities[entityIndex][EntitySlot.KIND]][this.entities[entityIndex][19]]) {
                    this.advanceToNextWaypoint(entityIndex);
                }
                return;
            case 1:
                if (this.entities[entityIndex][EntitySlot.X]
                    >= entityWaypoints[this.entities[entityIndex][EntitySlot.KIND]][this.entities[entityIndex][18]]) {
                    this.advanceToNextWaypoint(entityIndex);
                }
                return;
            case 2:
                if (this.entities[entityIndex][EntitySlot.Y]
                    >= entityWaypoints[this.entities[entityIndex][EntitySlot.KIND]][this.entities[entityIndex][19]]) {
                    this.advanceToNextWaypoint(entityIndex);
                }
                return;
            case 3:
                if (this.entities[entityIndex][EntitySlot.X]
                    <= entityWaypoints[this.entities[entityIndex][EntitySlot.KIND]][this.entities[entityIndex][18]]) {
                    this.advanceToNextWaypoint(entityIndex);
                }
                return;
            default:
                return;
        }
    }

    // $SF: renamed from: aT
    public int getEntityResourceId(int entityIndex) {
        int v0 = -1;
        switch (this.entities[entityIndex][EntitySlot.TYPE]) {
            case 0:
                return 5120;
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
                return 12288;
            case 8:
            case 9:
                return 6144;
            case 10:
                return 13312;
            case 11:
                return 19456;
            case 12:
                return 15361;
            case 13:
            case 14:
            case 15:
            case 16:
            case 17:
            case 18:
            case 19:
            case 20:
                return 16384;
            case 21:
            case 22:
            case 23:
            case 24:
            case 25:
            case 26:
                return 10241;
            case 27:
                return 10240;
            default:
                return v0;
        }
    }

    // $SF: renamed from: w
    public void setEntityState(int entityIndex, int newState) {
        this.game.previousEntityState[entityIndex] = this.entities[entityIndex][EntitySlot.STATE];
        this.entities[entityIndex][EntitySlot.STATE] = (short) newState;
    }

    // $SF: renamed from: cf
    public void updateCamera() {
        if (this.entities[this.specialEntity][EntitySlot.STATE] == 35
                && this.entities[this.specialEntity][EntitySlot.BOX_LEFT] < 10
                && this.game.getCurrentFrameIndex(100 + this.specialEntity) == 3) {
            this.entities[this.specialEntity][EntitySlot.BOX_LEFT] = 40;
        }

        if (this.entities[this.specialEntity][EntitySlot.BOX_LEFT] <= 70
                && this.entities[this.specialEntity][EntitySlot.BOX_LEFT] > 40) {
            this.fixedCameraX -= this.game.nextRandomByte(-1, 1);
            this.fixedCameraY -= this.game.nextRandomByte(-1, 1);
        }

        if (this.entities[this.specialEntity][EntitySlot.BOX_LEFT] <= 71
                && this.entities[this.specialEntity][EntitySlot.BOX_LEFT] > 10) {
            this.entities[this.specialEntity][EntitySlot.BOX_LEFT]++;
        }
        this.game.cameraX = this.fixedCameraX;
        this.game.cameraY = this.fixedCameraY + this.verticalCameraOffset;
    }
}

package com.bloodclient.core;

import java.util.List;

/** A HUD module drawn as labelled cells instead of one line of text. */
public interface GridHud {
    record Cell(String label, int x, int y, int width, int height, boolean pressed) {}

    int gridWidth();

    int gridHeight();

    List<Cell> cells();
}

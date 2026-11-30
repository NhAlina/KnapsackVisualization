package com.example.knapsackvisualization.model;
public class StepState {
    private final int     i;
    private final int     w;
    private final int     currentValue;
    private final boolean itemTaken;
    private final int[][] matrixSnapshot;

    public StepState(int i, int w, int currentValue,
                     int[][] matrix, boolean itemTaken) {
        this.i             = i;
        this.w             = w;
        this.currentValue  = currentValue;
        this.itemTaken     = itemTaken;
        this.matrixSnapshot = deepCopy(matrix);
    }

    private static int[][] deepCopy(int[][] src) {
        int[][] dst = new int[src.length][];
        for (int r = 0; r < src.length; r++) {
            dst[r] = src[r].clone();
        }
        return dst;
    }

    //Геттери
    public int     getI()              { return i;              }
    public int     getW()              { return w;              }
    public int     getCurrentValue()   { return currentValue;   }
    public boolean isItemTaken()       { return itemTaken;      }

    public int[][] getMatrixSnapshot() { return matrixSnapshot; }
}
package com.example.knapsackvisualization.logic;
import com.example.knapsackvisualization.model.Item;
import com.example.knapsackvisualization.model.KnapsackTask;
import com.example.knapsackvisualization.model.StepState;
import java.util.ArrayList;
import java.util.List;

public class DPKnapsackAlgorithm implements IKnapsackSolver {
    private long computationTimeMs;

    // ─────────────────────────────────────────────────────────────────────────
    //  solve()
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    public List<StepState> solve(KnapsackTask task) {
        List<Item> items = task.getItsItems();
        int n = items.size();
        int W = task.getCapacity();

        int[][] T = new int[n + 1][W + 1];
        List<StepState> steps = new ArrayList<>();

        long startTime = System.currentTimeMillis();
        for (int i = 1; i <= n; i++) {
            Item currentItem = items.get(i - 1);
            for (int w = 0; w <= W; w++) {
                boolean taken = false;
                if (currentItem.getWeight() > w) {
                    //предмет не вміщується
                    T[i][w] = T[i - 1][w];

                } else {
                    //предмет може вміститися
                    int valueWithout = T[i - 1][w];
                    int valueWith    = T[i - 1][w - currentItem.getWeight()]
                            + currentItem.getValue();

                    if (valueWith > valueWithout) {
                        T[i][w] = valueWith;
                        taken   = true; // вигідніше взяти предмет
                    } else {
                        T[i][w] = valueWithout;
                    }
                }
                steps.add(new StepState(i, w, T[i][w], T, taken));
            }
        }
        computationTimeMs = System.currentTimeMillis() - startTime;
        return steps;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  traceback() — відновлення списку обраних предметів
    // ─────────────────────────────────────────────────────────────────────────
    public List<Integer> traceback(KnapsackTask task, int[][] finalMatrix) {
        List<Item> items = task.getItsItems();
        int n = items.size();
        int w = task.getCapacity();
        List<Integer> chosenIndices = new ArrayList<>();
        for (int i = n; i >= 1; i--) {
            if (finalMatrix[i][w] != finalMatrix[i - 1][w]) {
                chosenIndices.add(i - 1);
                w -= items.get(i - 1).getWeight();
            }
        }
        return chosenIndices; // порядок: від останнього предмета до першого
    }
    public long getComputationTimeMs() {
        return computationTimeMs;
    }
}
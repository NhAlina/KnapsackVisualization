package com.example.knapsackvisualization.logic;
import com.example.knapsackvisualization.model.KnapsackTask;
import com.example.knapsackvisualization.model.StepState;
import java.util.List;
public interface IKnapsackSolver {
    List<StepState> solve(KnapsackTask task);
}

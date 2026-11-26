package ru.mirea.elevator.simulation;

import java.util.Comparator;
import java.util.List;
import java.util.Queue;
import ru.mirea.elevator.model.Scenario.Call;

final class Dispatcher {
    void assignPending(Queue<Call> pending, List<Elevator> elevators) {
        while (!pending.isEmpty()) {
            Call call = pending.element();
            var nearest = elevators.stream()
                    .filter(Elevator::isIdle)
                    .min(Comparator.comparingInt((Elevator elevator) ->
                            Math.abs(elevator.floor() - call.origin()))
                            .thenComparingInt(Elevator::id));
            if (nearest.isEmpty()) {
                return;
            }
            nearest.get().assign(pending.remove());
        }
    }
}

package ru.mirea.elevator.simulation;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import ru.mirea.elevator.model.Scenario;

public final class Simulation {
    public Result run(Scenario scenario) throws InterruptedException, ExecutionException {
        Objects.requireNonNull(scenario, "scenario");
        var pending = new ArrayDeque<>(scenario.calls());
        var dispatcher = new Dispatcher();
        var elevators = new ArrayList<Elevator>();
        var workers = new ArrayList<ExecutorService>();
        var trips = new ArrayList<Trip>();
        long tick = 0;

        try {
            for (int id = 1; id <= scenario.elevators(); id++) {
                elevators.add(new Elevator(id));
                String name = "elevator-" + id;
                workers.add(Executors.newSingleThreadExecutor(task -> new Thread(task, name)));
            }

            while (trips.size() < scenario.calls().size()) {
                dispatcher.assignPending(pending, elevators);
                long currentTick = ++tick;
                var steps = new ArrayList<Future<Trip>>();
                for (int index = 0; index < elevators.size(); index++) {
                    Elevator elevator = elevators.get(index);
                    steps.add(workers.get(index).submit(() -> elevator.step(currentTick)));
                }

                // Read every worker's result before scheduling the next tick.
                for (Future<Trip> step : steps) {
                    Trip trip = step.get();
                    if (trip != null) {
                        trips.add(trip);
                    }
                }
            }
        } finally {
            workers.forEach(ExecutorService::shutdownNow);
        }
        return new Result(tick, List.copyOf(trips));
    }

    public record Trip(int elevatorId, Scenario.Call call, long boardedAt, long arrivedAt) {}

    public record Result(long ticks, List<Trip> trips) {
        public Result { trips = List.copyOf(trips); }
    }
}

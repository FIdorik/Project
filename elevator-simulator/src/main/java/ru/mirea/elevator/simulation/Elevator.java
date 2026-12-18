package ru.mirea.elevator.simulation;

import ru.mirea.elevator.model.Scenario.Call;
import java.util.Objects;

final class Elevator {
    private final int id;
    private int floor = 1;
    private Call call;
    private long boardedAt;

    Elevator(int id) {
        if (id < 1) throw new IllegalArgumentException("id must be positive");
        this.id = id;
    }

    int id() {
        return id;
    }

    int floor() {
        return floor;
    }

    boolean isIdle() {
        return call == null;
    }

    void assign(Call nextCall) {
        Objects.requireNonNull(nextCall, "call");
        if (!isIdle()) throw new IllegalStateException("Elevator is already busy");
        call = nextCall;
        boardedAt = 0;
    }

    Simulation.Trip step(long tick) {
        if (tick < 1) throw new IllegalArgumentException("tick must be positive");
        if (isIdle()) {
            return null;
        }

        boolean onboard = boardedAt > 0;
        int target = onboard ? call.destination() : call.origin();
        if (floor != target) {
            floor += Integer.compare(target, floor);
            return null;
        }
        if (!onboard) {
            boardedAt = tick;
            return null;
        }

        var trip = new Simulation.Trip(id, call, boardedAt, tick);
        call = null;
        return trip;
    }
}

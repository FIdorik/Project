package ru.mirea.elevator.simulation;

import ru.mirea.elevator.model.Scenario.Call;

final class Elevator {
    private final int id;
    private int floor = 1;
    private Call call;
    private long boardedAt;

    Elevator(int id) {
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
        call = nextCall;
        boardedAt = 0;
    }

    Simulation.Trip step(long tick) {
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

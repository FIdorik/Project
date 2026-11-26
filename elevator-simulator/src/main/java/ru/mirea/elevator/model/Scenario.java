package ru.mirea.elevator.model;

import java.util.List;

public record Scenario(int floors, int elevators, List<Call> calls) {
    public Scenario {
        if (floors < 2 || floors > 100) {
            throw new IllegalArgumentException("floors must be between 2 and 100");
        }
        if (elevators < 1 || elevators > 32) {
            throw new IllegalArgumentException("elevators must be between 1 and 32");
        }
        if (calls == null || calls.stream().anyMatch(call -> call == null)) {
            throw new IllegalArgumentException("calls must be an array of call objects");
        }
        calls = List.copyOf(calls);
        for (Call call : calls) {
            if (call.origin() < 1 || call.origin() > floors
                    || call.destination() < 1 || call.destination() > floors
                    || call.origin() == call.destination()) {
                throw new IllegalArgumentException("Invalid call: " + call);
            }
        }
    }

    public record Call(int origin, int destination) {}
}

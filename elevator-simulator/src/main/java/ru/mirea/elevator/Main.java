package ru.mirea.elevator;

import ru.mirea.elevator.cli.SimulatorCommand;

public final class Main {
    private Main() {}
    public static void main(String[] args) throws Exception {
        int status = new SimulatorCommand(System.out, System.err).run(args);
        if (status != 0) {
            System.exit(status);
        }
    }
}

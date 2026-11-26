package ru.mirea.elevator.cli;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import ru.mirea.elevator.model.Scenario;
import ru.mirea.elevator.simulation.Simulation;

public final class SimulatorCommand {
    private final PrintStream out;
    private final PrintStream err;

    public SimulatorCommand(PrintStream out, PrintStream err) {
        this.out = out;
        this.err = err;
    }

    public int run(String[] args) throws InterruptedException, ExecutionException {
        if (args.length == 1 && "--help".equals(args[0])) {
            out.println("Usage: java -jar elevator-simulator-1.0.0.jar [scenario.json]");
            return 0;
        }
        if (args.length > 1) {
            err.println("Expected at most one JSON scenario path. Use --help for usage.");
            return 2;
        }

        Scenario scenario;
        try (InputStream input = args.length == 0
                ? SimulatorCommand.class.getResourceAsStream("/scenarios/demo.json")
                : Files.newInputStream(Path.of(args[0]))) {
            if (input == null) {
                throw new IOException("Bundled demo scenario is missing");
            }
            scenario = new ObjectMapper()
                    .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
                    .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                    .readValue(input, Scenario.class);
            if (scenario == null) {
                throw new IllegalArgumentException("Expected a JSON scenario object");
            }
        } catch (IOException | IllegalArgumentException error) {
            err.println("Cannot load scenario: " + error.getMessage());
            return 2;
        }

        Simulation.Result result = new Simulation().run(scenario);
        for (Simulation.Trip trip : result.trips()) {
            out.printf("Elevator %d: %d -> %d | wait: %d | ride: %d%n",
                    trip.elevatorId(), trip.call().origin(), trip.call().destination(),
                    trip.boardedAt(), trip.arrivedAt() - trip.boardedAt());
        }
        double averageWait = result.trips().stream()
                .mapToLong(Simulation.Trip::boardedAt)
                .average().orElse(0);
        out.printf(Locale.ROOT, "Completed: %d | ticks: %d | average wait: %.2f%n",
                result.trips().size(), result.ticks(), averageWait);
        return 0;
    }
}

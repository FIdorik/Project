package ru.mirea.elevator.integration;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** End-to-end scenarios use the real packaged JAR in a separate JVM. */
class ApplicationIT {
    @TempDir Path temp;
    @ParameterizedTest
    @ValueSource(strings={"S01-demo","S02-custom","S03-empty","S04-help","S05-missing","S06-invalid","S07-extra"})
    void packagedApplicationScenario(String scenario) throws Exception {
        var args=new ArrayList<>(List.of(Path.of(System.getProperty("java.home"),"bin","java").toString(),
                "-jar",Path.of("target/elevator-simulator-1.0.0.jar").toAbsolutePath().toString()));
        int expected=0;String text="Completed: 3 | ticks: 8 | average wait: 3.00";
        switch(scenario) {
            case "S02-custom" -> {
                Path f=temp.resolve("мой сценарий.json");
                Files.writeString(f,"{\"floors\":5,\"elevators\":2,\"calls\":[{\"origin\":1,\"destination\":5},{\"origin\":3,\"destination\":2}]}");
                args.add(f.toString());text="Completed: 2 | ticks: 6 | average wait: 2.00";
            }
            case "S03-empty" -> {
                Path f=temp.resolve("empty.json");Files.writeString(f,"{\"floors\":2,\"elevators\":1,\"calls\":[]}");
                args.add(f.toString());text="Completed: 0 | ticks: 0 | average wait: 0.00";
            }
            case "S04-help" -> {args.add("--help");text="Usage:";}
            case "S05-missing" -> {args.add(temp.resolve("missing.json").toString());expected=2;text="Cannot load scenario:";}
            case "S06-invalid" -> {
                Path f=temp.resolve("bad.json");Files.writeString(f,"{\"floors\":5,\"elevators\":1,\"calls\":[{\"origin\":2,\"destination\":2}]}");
                args.add(f.toString());expected=2;text="Cannot load scenario:";
            }
            case "S07-extra" -> {args.addAll(List.of("one","two"));expected=2;text="Expected at most one";}
        }
        Path log=temp.resolve("process.log");
        Process process=new ProcessBuilder(args).redirectErrorStream(true).redirectOutput(log.toFile()).start();
        try {
            assertTrue(process.waitFor(15,TimeUnit.SECONDS),"Timed out: "+scenario);
            assertEquals(expected,process.exitValue(),Files.readString(log));
            assertTrue(Files.readString(log).contains(text),Files.readString(log));
        } finally {process.destroyForcibly();}
    }
}

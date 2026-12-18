package ru.mirea.elevator;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MainTest {
    @TempDir Path temp;
    @ParameterizedTest
    @ValueSource(strings={"demo","help","missing","invalid","extra","empty","trip"})
    void mainPropagatesArgumentsAndExitCode(String mode) throws Exception {
        String cp=System.getProperty("surefire.test.class.path",System.getProperty("java.class.path"));
        var args=new ArrayList<>(List.of(Path.of(System.getProperty("java.home"),"bin","java").toString(),
                "-cp",cp,"ru.mirea.elevator.Main"));
        int expected=0;String text="Completed:";
        switch(mode) {
            case "help" -> {args.add("--help");text="Usage:";}
            case "missing" -> {args.add(temp.resolve("missing.json").toString());expected=2;text="Cannot load scenario:";}
            case "invalid" -> {
                Path f=temp.resolve("bad.json");Files.writeString(f,"{");args.add(f.toString());
                expected=2;text="Cannot load scenario:";
            }
            case "extra" -> {args.addAll(List.of("one","two"));expected=2;text="Expected at most one";}
            case "empty", "trip" -> {
                Path f=temp.resolve("input.json");
                Files.writeString(f,"{\"floors\":5,\"elevators\":1,\"calls\":"+
                        (mode.equals("empty")?"[]":"[{\"origin\":1,\"destination\":5}]")+"}");
                args.add(f.toString());text=mode.equals("empty")?"Completed: 0":"Completed: 1";
            }
            default -> text="Completed: 3 | ticks: 8 | average wait: 3.00";
        }
        Path log=temp.resolve("process.log");
        Process p=new ProcessBuilder(args).redirectErrorStream(true).redirectOutput(log.toFile()).start();
        try {
            assertTrue(p.waitFor(15,TimeUnit.SECONDS),"Process did not finish");
            assertEquals(expected,p.exitValue(),Files.readString(log));
            assertTrue(Files.readString(log).contains(text),Files.readString(log));
        } finally {p.destroyForcibly();}
    }
}

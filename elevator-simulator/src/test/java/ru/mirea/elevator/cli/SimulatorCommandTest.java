package ru.mirea.elevator.cli;

import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

class SimulatorCommandTest {
    @TempDir Path temp;
    private final ByteArrayOutputStream stdout=new ByteArrayOutputStream();
    private final ByteArrayOutputStream stderr=new ByteArrayOutputStream();
    private SimulatorCommand command() {
        return new SimulatorCommand(new PrintStream(stdout,true,StandardCharsets.UTF_8),
                new PrintStream(stderr,true,StandardCharsets.UTF_8));
    }
    @ParameterizedTest
    @CsvSource({"2,1,1,2,3", "3,2,3,1,6", "5,3,2,5,6", "25,4,25,1,50",
            "100,32,1,100,101", "10,1,9,10,11", "50,16,50,49,52"})
    void runReadsJsonAndPrintsStatistics(int floors,int elevators,int from,int to,int ticks) throws Exception {
        Path json=temp.resolve("сценарий с пробелами.json");
        Files.writeString(json,"{\"floors\":"+floors+",\"elevators\":"+elevators+
                ",\"calls\":[{\"origin\":"+from+",\"destination\":"+to+"}]}");
        assertEquals(0,command().run(new String[]{json.toString()}));
        assertTrue(stdout.toString(StandardCharsets.UTF_8).contains("Completed: 1 | ticks: "+ticks+" |"));
        assertTrue(stdout.toString(StandardCharsets.UTF_8).contains(from+" -> "+to));
        assertEquals("",stderr.toString(StandardCharsets.UTF_8));
    }
    @ParameterizedTest
    @ValueSource(strings={"{", "null", "{}", "{\"floors\":1,\"elevators\":1,\"calls\":[]}",
            "{\"floors\":5,\"elevators\":0,\"calls\":[]}",
            "{\"floors\":5.5,\"elevators\":1,\"calls\":[]}",
            "{\"floors\":5,\"elevators\":1,\"calls\":[]} {}"})
    void runRejectsInvalidJson(String json) throws Exception {
        Path file=temp.resolve("invalid.json");Files.writeString(file,json);
        assertEquals(2,command().run(new String[]{file.toString()}));
        assertTrue(stderr.toString(StandardCharsets.UTF_8).startsWith("Cannot load scenario:"));
        assertEquals("",stdout.toString(StandardCharsets.UTF_8));
    }
    @ParameterizedTest @ValueSource(strings={"a.json","b.json","c.json","missing.json","нет.json","space file.json","file7.json"})
    void missingFileReturnsCodeTwo(String name) throws Exception {
        assertEquals(2,command().run(new String[]{temp.resolve(name).toString()}));
        assertTrue(stderr.toString(StandardCharsets.UTF_8).contains("Cannot load scenario:"));
    }
    @ParameterizedTest @ValueSource(ints={2,3,4,5,6,7,8})
    void tooManyArgumentsReturnCodeTwo(int count) throws Exception {
        String[] args=new String[count];java.util.Arrays.fill(args,"extra");
        assertEquals(2,command().run(args));
        assertTrue(stderr.toString(StandardCharsets.UTF_8).contains("Expected at most one"));
    }
    @Test void defaultDemoWorks() throws Exception {
        assertEquals(0,command().run(new String[0]));
        assertTrue(stdout.toString(StandardCharsets.UTF_8).contains("Completed: 3 | ticks: 8 | average wait: 3.00"));
    }
    @Test void helpDoesNotStartSimulation() throws Exception {
        assertEquals(0,command().run(new String[]{"--help"}));
        assertTrue(stdout.toString(StandardCharsets.UTF_8).startsWith("Usage:"));
        assertFalse(stdout.toString(StandardCharsets.UTF_8).contains("Completed:"));
    }
    @Test void emptyScenarioHasZeroAverage() throws Exception {
        Path file=temp.resolve("empty.json");
        Files.writeString(file,"{\"floors\":5,\"elevators\":1,\"calls\":[]}");
        assertEquals(0,command().run(new String[]{file.toString()}));
        assertTrue(stdout.toString(StandardCharsets.UTF_8).contains("Completed: 0 | ticks: 0 | average wait: 0.00"));
    }
}

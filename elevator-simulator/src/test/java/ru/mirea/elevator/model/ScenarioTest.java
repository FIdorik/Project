package ru.mirea.elevator.model;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

class ScenarioTest {
    @ParameterizedTest
    @CsvSource({"2,1,1,2", "3,2,3,1", "5,3,2,5", "25,4,25,1",
            "100,32,1,100", "10,1,9,10", "50,16,50,49"})
    void acceptsValidScenarioAndProtectsCalls(int floors, int elevators, int from, int to) {
        var call = new Scenario.Call(from, to);
        var source = new ArrayList<>(List.of(call));
        var scenario = new Scenario(floors, elevators, source);
        source.clear();
        assertAll(() -> assertEquals(floors, scenario.floors()),
                () -> assertEquals(elevators, scenario.elevators()),
                () -> assertEquals(List.of(call), scenario.calls()),
                () -> assertThrows(UnsupportedOperationException.class, () -> scenario.calls().clear()));
    }

    static Stream<Arguments> invalidScenarios() {
        var valid = List.of(new Scenario.Call(1, 2));
        return Stream.of(arguments(1, 1, valid), arguments(101, 1, valid),
                arguments(5, 0, valid), arguments(5, 33, valid), arguments(5, 1, null),
                arguments(5, 1, Arrays.asList((Scenario.Call) null)),
                arguments(5, 1, List.of(new Scenario.Call(0, 2))),
                arguments(5, 1, List.of(new Scenario.Call(6, 2))),
                arguments(5, 1, List.of(new Scenario.Call(1, 0))),
                arguments(5, 1, List.of(new Scenario.Call(1, 6))),
                arguments(5, 1, List.of(new Scenario.Call(2, 2))));
    }
    private static Arguments arguments(int floors, int elevators, List<Scenario.Call> calls) {
        return Arguments.of(floors, elevators, calls);
    }
    @ParameterizedTest @MethodSource("invalidScenarios")
    void rejectsInvalidScenario(int floors, int elevators, List<Scenario.Call> calls) {
        assertThrows(IllegalArgumentException.class, () -> new Scenario(floors, elevators, calls));
    }

    @ParameterizedTest
    @CsvSource({"1,2", "2,1", "3,7", "25,1", "1,100", "50,49", "99,100"})
    void callKeepsItsEndpoints(int from, int to) {
        var call = new Scenario.Call(from, to);
        assertEquals(from, call.origin());
        assertEquals(to, call.destination());
    }
}

package ru.mirea.elevator.simulation;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import ru.mirea.elevator.model.Scenario;
import ru.mirea.elevator.model.Scenario.Call;

@Timeout(10)
class SimulationTest {
    @ParameterizedTest
    @CsvSource({"1,2,1,3", "2,1,2,4", "1,5,1,6", "5,1,5,10",
            "3,7,3,8", "7,3,7,12", "25,1,25,50"})
    void runCompletesSingleTrip(int from,int to,long boarded,long arrived) throws Exception {
        var call=new Call(from,to);
        var result=new Simulation().run(new Scenario(25,1,List.of(call)));
        assertEquals(arrived,result.ticks());
        assertEquals(List.of(new Simulation.Trip(1,call,boarded,arrived)),result.trips());
    }
    @ParameterizedTest @ValueSource(ints={1,2,3,4,8,16,32})
    void runHandlesEmptyScenario(int count) throws Exception {
        var result=new Simulation().run(new Scenario(25,count,List.of()));
        assertEquals(0,result.ticks());assertTrue(result.trips().isEmpty());
    }
    @ParameterizedTest @ValueSource(ints={1,2,3,4,8,16,32})
    void parallelRunIsDeterministicAndDoesNotLoseCalls(int count) throws Exception {
        var calls=IntStream.range(0,15).mapToObj(i->new Call(1,2+i%8)).toList();
        var scenario=new Scenario(25,count,calls);
        var first=new Simulation().run(scenario);
        var second=new Simulation().run(scenario);
        assertEquals(first,second);
        assertEquals(calls.size(),first.trips().size());
        assertEquals(calls.stream().collect(java.util.stream.Collectors.groupingBy(c->c,java.util.stream.Collectors.counting())),
                first.trips().stream().map(Simulation.Trip::call).collect(java.util.stream.Collectors.groupingBy(c->c,java.util.stream.Collectors.counting())));
    }
    @ParameterizedTest @CsvSource({"1,2,1,3","2,3,2,5","3,4,3,7","4,5,4,9",
            "5,6,5,11","6,7,6,13","7,8,7,15"})
    void tripAndResultPreserveValuesAndProtectLists(int id,int to,long boarded,long arrived) {
        var call=new Call(1,to);
        var trip=new Simulation.Trip(id,call,boarded,arrived);
        assertEquals(id,trip.elevatorId());assertEquals(call,trip.call());
        assertEquals(boarded,trip.boardedAt());assertEquals(arrived,trip.arrivedAt());
        var source=new ArrayList<>(List.of(trip));
        var result=new Simulation.Result(arrived,source);source.clear();
        assertEquals(arrived,result.ticks());assertEquals(List.of(trip),result.trips());
        assertThrows(UnsupportedOperationException.class,()->result.trips().clear());
    }
    @Test void rejectsNullScenario() {
        assertThrows(NullPointerException.class,()->new Simulation().run(null));
    }
}

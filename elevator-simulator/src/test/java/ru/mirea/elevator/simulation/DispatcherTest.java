package ru.mirea.elevator.simulation;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayDeque;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.mirea.elevator.model.Scenario.Call;

class DispatcherTest {
    private Elevator at(int id, int floor) {
        var e=new Elevator(id);
        if(floor>1) {
            e.assign(new Call(1,floor));
            for(long t=1;t<=floor+1;t++) e.step(t);
        }
        assertTrue(e.isIdle());
        return e;
    }
    @ParameterizedTest
    @CsvSource({"1,5,1,1", "1,5,5,2", "1,5,3,1", "5,1,1,2",
            "5,1,3,1", "4,7,6,2", "8,2,7,1"})
    void assignsNearestIdleAndUsesIdForTies(int first,int second,int origin,int chosen) {
        var a=at(1,first);var b=at(2,second);
        var pending=new ArrayDeque<>(List.of(new Call(origin,origin+1)));
        new Dispatcher().assignPending(pending,List.of(b,a));
        assertTrue(pending.isEmpty());
        assertEquals(chosen==1,!a.isIdle());
        assertEquals(chosen==2,!b.isIdle());
    }
    @ParameterizedTest @CsvSource({"1,1","1,2","1,3","2,1","2,2","3,2","3,7"})
    void servesFifoAndKeepsUnassignedCalls(int elevatorCount,int callCount) {
        var elevators=java.util.stream.IntStream.rangeClosed(1,elevatorCount)
                .mapToObj(Elevator::new).toList();
        var calls=java.util.stream.IntStream.range(0,callCount)
                .mapToObj(i->new Call(1,i+2)).toList();
        var pending=new ArrayDeque<>(calls);
        new Dispatcher().assignPending(pending,elevators);
        int assigned=Math.min(elevatorCount,callCount);
        assertEquals(calls.subList(assigned,callCount),List.copyOf(pending));
        for(int i=0;i<assigned;i++) {
            var e=elevators.get(i);
            Simulation.Trip trip=null;
            for(long t=1;t<=i+3;t++) trip=e.step(t);
            assertNotNull(trip);
            assertEquals(calls.get(i),trip.call());
        }
    }
    @ParameterizedTest @CsvSource({"1,1","1,2","2,1","2,2","3,1","3,3","4,7"})
    void doesNotAssignBusyElevators(int elevatorCount,int callCount) {
        var elevators=java.util.stream.IntStream.rangeClosed(1,elevatorCount)
                .mapToObj(Elevator::new).toList();
        elevators.forEach(e->e.assign(new Call(1,10)));
        var pending=new ArrayDeque<Call>();
        for(int i=0;i<callCount;i++) pending.add(new Call(2,3));
        var original=List.copyOf(pending);
        new Dispatcher().assignPending(pending,elevators);
        assertEquals(original,List.copyOf(pending));
    }
    @ParameterizedTest @CsvSource({"1","2","3","4","8","16","32"})
    void emptyQueueDoesNotChangeElevators(int count) {
        var elevators=java.util.stream.IntStream.rangeClosed(1,count).mapToObj(Elevator::new).toList();
        new Dispatcher().assignPending(new ArrayDeque<>(),elevators);
        assertTrue(elevators.stream().allMatch(Elevator::isIdle));
    }
}

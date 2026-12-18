package ru.mirea.elevator.simulation;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import ru.mirea.elevator.model.Scenario.Call;

class ElevatorTest {
    @ParameterizedTest @ValueSource(ints={1,2,3,7,16,31,32})
    void startsIdleOnFirstFloorWithGivenId(int id) {
        var elevator = new Elevator(id);
        assertEquals(id, elevator.id());
        assertEquals(1, elevator.floor());
        assertTrue(elevator.isIdle());
    }
    @ParameterizedTest @ValueSource(ints={0,-1,-2,-7,-32,-100,Integer.MIN_VALUE})
    void rejectsInvalidId(int id) {
        assertThrows(IllegalArgumentException.class, () -> new Elevator(id));
    }
    @ParameterizedTest @CsvSource({"1,2","2,1","1,5","5,1","3,7","7,3","25,1"})
    void assignMarksBusyAndRejectsReplacingActiveTrip(int from, int to) {
        var elevator = new Elevator(1);
        elevator.assign(new Call(from,to));
        assertFalse(elevator.isIdle());
        assertThrows(IllegalStateException.class, () -> elevator.assign(new Call(1,2)));
        assertEquals(1, elevator.floor());
    }
    @ParameterizedTest @ValueSource(ints={1,2,3,7,16,31,32})
    void assignRejectsNullWithoutChangingState(int id) {
        var elevator = new Elevator(id);
        assertThrows(NullPointerException.class, () -> elevator.assign(null));
        assertTrue(elevator.isIdle());
    }
    @ParameterizedTest
    @CsvSource({"1,2,1,3", "2,1,2,4", "1,5,1,6", "5,1,5,10",
            "3,7,3,8", "7,3,7,12", "25,1,25,50"})
    void stepMovesOneFloorBoardsAndCompletes(int from,int to,long boarded,long arrived) {
        var elevator = new Elevator(7);
        var call = new Call(from,to);
        elevator.assign(call);
        int previous=1;
        Simulation.Trip completed=null;
        for (long tick=1;tick<=arrived;tick++) {
            var trip=elevator.step(tick);
            assertTrue(Math.abs(elevator.floor()-previous)<=1);
            assertEquals(7,elevator.id());
            if (tick<arrived) {
                assertNull(trip);
                assertFalse(elevator.isIdle());
            } else completed=trip;
            previous=elevator.floor();
        }
        assertNotNull(completed);
        assertEquals(new Simulation.Trip(7,call,boarded,arrived),completed);
        assertEquals(to,elevator.floor());
        assertTrue(elevator.isIdle());
        assertNull(elevator.step(arrived+1));
    }
    @ParameterizedTest @ValueSource(longs={1,2,3,7,25,100,1000})
    void idleStepDoesNothing(long tick) {
        var elevator=new Elevator(1);
        assertNull(elevator.step(tick));
        assertTrue(elevator.isIdle());
        assertEquals(1,elevator.floor());
    }
    @ParameterizedTest @ValueSource(longs={0,-1,-2,-3,-7,-100,Long.MIN_VALUE})
    void rejectsInvalidTick(long tick) {
        assertThrows(IllegalArgumentException.class, () -> new Elevator(1).step(tick));
    }
}

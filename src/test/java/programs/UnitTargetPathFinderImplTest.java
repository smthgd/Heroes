package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class UnitTargetPathFinderImplTest {
    private final UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();

    @ParameterizedTest
    @CsvSource({"0,0,26,20", "26,20,0,0", "1,2,0,0", "0,20,0,0", "26,0,25,1", "5,5,5,5"})
    void shortestPathOnOpenBoard(int x, int y, int tx, int ty) {
        Unit start = unit(x, y);
        Unit target = unit(tx, ty);
        var path = finder.getTargetPath(start, target, List.of(start, target));
        assertPath(path, start, target, Math.max(Math.abs(x - tx), Math.abs(y - ty)));
    }

    @Test
    void detoursThroughOnlyGapEvenWhenUnitsHaveIdenticalNames() {
        Unit start = unit(0, 0);
        Unit target = unit(4, 0);
        List<Unit> wall = new ArrayList<>();
        for (int y = 0; y < 21; y++) {
            if (y != 3) {
                wall.add(unit(2, y));
            }
        }
        var path = finder.getTargetPath(start, target, wall);
        assertPath(path, start, target, 6);
        assertTrue(path.stream().anyMatch(e -> e.getX() == 2 && e.getY() == 3));
        assertFalse(path.stream().anyMatch(e -> e.getX() == 2 && e.getY() != 3));

        wall.add(unit(2, 3));
        assertTrue(finder.getTargetPath(start, target, wall).isEmpty());
    }

    @Test
    void deadUnitNoLongerBlocksOnlyDiagonalExit() {
        Unit start = unit(0, 0);
        Unit target = unit(2, 2);
        Unit blocker = unit(1, 1);
        var obstacles = List.of(unit(0, 1), unit(1, 0), blocker);
        assertTrue(finder.getTargetPath(start, target, obstacles).isEmpty());
        blocker.setAlive(false);
        assertPath(finder.getTargetPath(start, target, obstacles), start, target, 2);
    }

    private void assertPath(List<Edge> path, Unit start, Unit target, int steps) {
        assertEquals(steps + 1, path.size());
        assertEquals(start.getxCoordinate(), path.get(0).getX());
        assertEquals(start.getyCoordinate(), path.get(0).getY());
        assertEquals(target.getxCoordinate(), path.get(steps).getX());
        assertEquals(target.getyCoordinate(), path.get(steps).getY());
        for (int i = 1; i < path.size(); i++) {
            Edge next = path.get(i);
            Edge previous = path.get(i - 1);
            assertTrue(next.getX() >= 0 && next.getX() < 27);
            assertTrue(next.getY() >= 0 && next.getY() < 21);
            assertEquals(1, Math.max(Math.abs(next.getX() - previous.getX()),
                    Math.abs(next.getY() - previous.getY())));
        }
    }

    private Unit unit(int x, int y) {
        return new Unit("Knight", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), x, y);
    }
}

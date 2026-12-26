package programs;

import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SuitableForAttackUnitsFinderImplTest {
    private final SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void selectsExposedUnitsIndependentlyForEachY(boolean left) {
        int x = left ? 0 : 24;
        Unit low = unit(x, 0);
        Unit middle = unit(x + 1, 0);
        Unit high = unit(x + 2, 0);
        Unit isolated = unit(x + 1, 20);
        var rows = List.of(List.of(isolated, middle), List.of(high), List.of(low));

        assertEquals(List.of(left ? high : low, isolated), finder.getSuitableUnits(rows, left));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void deadFrontUnitExposesRearUnitAcrossEmptyColumn(boolean left) {
        Unit front = unit(left ? 2 : 24, 7);
        Unit rear = unit(left ? 0 : 26, 7);
        List<List<Unit>> rows = List.of(List.of(rear), List.of(), List.of(front));

        assertEquals(List.of(front), finder.getSuitableUnits(rows, left));
        front.setAlive(false);
        assertEquals(List.of(rear), finder.getSuitableUnits(rows, left));
        rear.setAlive(false);
        assertTrue(finder.getSuitableUnits(rows, left).isEmpty());
    }

    @Test
    void emptyArmyHasNoTargets() {
        assertTrue(finder.getSuitableUnits(List.of(), true).isEmpty());
        assertTrue(finder.getSuitableUnits(List.of(List.of(), List.of(), List.of()), false).isEmpty());
    }

    private Unit unit(int x, int y) {
        return new Unit("Unit " + x + "-" + y, "Knight", 10, 5, 20, "Melee",
                Map.of(), Map.of(), x, y);
    }
}

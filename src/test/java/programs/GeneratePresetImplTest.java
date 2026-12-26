package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;
import static org.junit.jupiter.api.Assertions.*;

class GeneratePresetImplTest {
    private final GeneratePresetImpl generator = new GeneratePresetImpl();

    @Test
    void spendsStandardBudgetAndKeepsArchersBehindMelee() {
        var templates = List.of(unit("Knight", 30, 5, 50), unit("Swordsman", 20, 4, 40),
                unit("Pikeman", 15, 3, 30), unit("Archer", 10, 2, 20));
        Army army = generator.generate(templates, 1500);

        assertEquals(1500, army.getPoints());
        assertEquals(army.getPoints(), army.getUnits().stream().mapToInt(Unit::getCost).sum());
        assertEquals(Map.of("Knight", 11L, "Archer", 11L, "Pikeman", 11L, "Swordsman", 10L),
                army.getUnits().stream().collect(groupingBy(Unit::getUnitType, counting())));
        assertPlacement(army);
        for (Unit unit : army.getUnits()) {
            assertEquals("Archer".equals(unit.getUnitType()), unit.getxCoordinate() == 0);
        }
    }

    @Test
    void prioritizesAttackPerPointThenHealthPerPoint() {
        var templates = List.of(unit("Tank", 100, 4, 10), unit("Heavy", 15, 10, 20),
                unit("Light", 10, 5, 10));
        Army army = generator.generate(templates, 20);
        assertEquals(List.of("Light", "Light"), army.getUnits().stream().map(Unit::getUnitType).toList());
    }

    @Test
    void fillsRemainderWithCheaperTypeAndReportsActualCost() {
        Army army = generator.generate(List.of(unit("A", 10, 10, 15), unit("B", 5, 1, 6)), 23);
        assertEquals(21, army.getPoints());
        assertEquals(List.of("A", "B"), army.getUnits().stream().map(Unit::getUnitType).toList());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 9})
    void returnsEmptyArmyWhenNothingIsAffordable(int budget) {
        Army army = generator.generate(List.of(unit("A", 10, 5, 10)), budget);
        assertTrue(army.getUnits().isEmpty());
        assertEquals(0, army.getPoints());
    }

    @Test
    void repeatedTemplateCannotBypassLimitAndCopiesAreIndependent() {
        Unit template = unit("Knight", 30, 5, 50);
        Army army = generator.generate(List.of(template, template), 1500);
        assertEquals(11, army.getUnits().size());
        Unit first = army.getUnits().get(0);
        assertNotSame(template, first);
        assertEquals(template.getAttackBonuses(), first.getAttackBonuses());
        assertEquals(template.getDefenceBonuses(), first.getDefenceBonuses());
        first.getAttackBonuses().clear();
        first.getDefenceBonuses().clear();
        assertEquals(template.getAttackBonuses(), army.getUnits().get(1).getAttackBonuses());
        assertEquals(template.getDefenceBonuses(), army.getUnits().get(1).getDefenceBonuses());
    }

    @Test
    void stopsWhenDeploymentZoneIsFull() {
        var templates = IntStream.range(0, 8).mapToObj(i -> unit("Type" + i, 1, 1, 1)).toList();
        Army army = generator.generate(templates, 100);
        assertEquals(63, army.getUnits().size());
        assertPlacement(army);
    }

    private void assertPlacement(Army army) {
        var names = new HashSet<String>();
        var cells = new HashSet<Integer>();
        for (Unit unit : army.getUnits()) {
            assertTrue(unit.isAlive());
            assertTrue(names.add(unit.getName()));
            int x = unit.getxCoordinate();
            int y = unit.getyCoordinate();
            assertTrue(x >= 0 && x <= 2 && y >= 0 && y <= 20);
            assertTrue(cells.add(x * 21 + y));
        }
    }

    private Unit unit(String type, int health, int attack, int cost) {
        return new Unit(type, type, health, attack, cost,
                type.equals("Archer") ? "Ranged combat" : "Close combat",
                Map.of("Knight", 1.1), Map.of("Archer", 1.2), 0, 0);
    }
}

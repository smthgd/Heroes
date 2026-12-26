package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int TYPE_LIMIT = 11;
    private static final int HEIGHT = 21;
    private static final int CAPACITY = 3 * HEIGHT;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Army army = new Army();
        if (maxPoints <= 0) {
            return army;
        }

        List<Unit> templates = new ArrayList<>();
        for (Unit unit : unitList) {
            if (unit.getCost() > 0 && unit.getCost() <= maxPoints) {
                templates.add(unit);
            }
        }
        templates.sort(GeneratePresetImpl::compareEfficiency);

        Map<String, Integer> counts = new HashMap<>();
        int melee = 0;
        int ranged = 0;
        int remaining = maxPoints;
        for (Unit template : templates) {
            String type = template.getUnitType();
            int previous = counts.getOrDefault(type, 0);
            int count = Math.min(TYPE_LIMIT - previous, remaining / template.getCost());
            count = Math.min(count, CAPACITY - army.getUnits().size());
            for (int i = 1; i <= count; i++) {
                // Заполняем поле с противоположных концов, оставляя лучников в тылу.
                int cell = "Ranged combat".equals(template.getAttackType())
                        ? ranged++ : CAPACITY - 1 - melee++;
                army.getUnits().add(createUnit(template, previous + i, cell));
            }
            counts.put(type, previous + count);
            remaining -= count * template.getCost();
            if (remaining == 0 || army.getUnits().size() == CAPACITY) {
                break;
            }
        }
        army.setPoints(maxPoints - remaining);
        return army;
    }

    private static int compareEfficiency(Unit a, Unit b) {
        // Сравниваем дроби без округления и переполнения int.
        int attack = Long.compare((long) b.getBaseAttack() * a.getCost(),
                (long) a.getBaseAttack() * b.getCost());
        if (attack != 0) {
            return attack;
        }
        int health = Long.compare((long) b.getHealth() * a.getCost(),
                (long) a.getHealth() * b.getCost());
        return health != 0 ? health : Integer.compare(a.getCost(), b.getCost());
    }

    private static Unit createUnit(Unit template, int number, int cell) {
        String type = template.getUnitType();
        return new Unit(type + " " + number, type, template.getHealth(), template.getBaseAttack(),
                template.getCost(), template.getAttackType(), new HashMap<>(template.getAttackBonuses()),
                new HashMap<>(template.getDefenceBonuses()), cell / HEIGHT, cell % HEIGHT);
    }
}

package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {
    private static final int HEIGHT = 21;

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        // Игра группирует юнитов по X, а прикрывать друг друга они могут только при одинаковом Y.
        Unit[] frontByY = new Unit[HEIGHT];
        for (List<Unit> row : unitsByRow) {
            for (Unit unit : row) {
                if (!unit.isAlive()) {
                    continue;
                }

                int y = unit.getyCoordinate();
                Unit front = frontByY[y];
                if (front == null || isCloserToEnemy(unit, front, isLeftArmyTarget)) {
                    frontByY[y] = unit;
                }
            }
        }

        List<Unit> targets = new ArrayList<>();
        for (Unit front : frontByY) {
            if (front != null) {
                targets.add(front);
            }
        }
        return targets;
    }

    private boolean isCloserToEnemy(Unit candidate, Unit front, boolean isLeftArmyTarget) {
        return isLeftArmyTarget
                ? candidate.getxCoordinate() > front.getxCoordinate()
                : candidate.getxCoordinate() < front.getxCoordinate();
    }
}

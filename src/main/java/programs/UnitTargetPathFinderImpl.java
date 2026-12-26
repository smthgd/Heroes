package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;
    private static final int UNVISITED = -1;
    private static final int BLOCKED = -2;

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int start = cell(attackUnit);
        int target = cell(targetUnit);
        if (start == target) {
            return List.of(new Edge(start % WIDTH, start / WIDTH));
        }

        int[] parent = new int[WIDTH * HEIGHT];
        Arrays.fill(parent, UNVISITED);
        for (Unit unit : existingUnitList) {
            if (unit.isAlive()) {
                parent[cell(unit)] = BLOCKED;
            }
        }
        // Обе конечные клетки могут входить в список занятых.
        parent[start] = start;
        parent[target] = UNVISITED;

        int[] queue = new int[WIDTH * HEIGHT];
        int head = 0;
        int tail = 0;
        queue[tail++] = start;
        while (head < tail) {
            int current = queue[head++];
            int x = current % WIDTH;
            int y = current / WIDTH;
            for (int ny = Math.max(0, y - 1); ny <= Math.min(HEIGHT - 1, y + 1); ny++) {
                for (int nx = Math.max(0, x - 1); nx <= Math.min(WIDTH - 1, x + 1); nx++) {
                    int next = ny * WIDTH + nx;
                    if (parent[next] != UNVISITED) {
                        continue;
                    }
                    parent[next] = current;
                    if (next == target) {
                        return restorePath(parent, start, target);
                    }
                    queue[tail++] = next;
                }
            }
        }
        return List.of();
    }

    private static int cell(Unit unit) {
        return unit.getyCoordinate() * WIDTH + unit.getxCoordinate();
    }

    private static List<Edge> restorePath(int[] parent, int start, int target) {
        List<Edge> path = new ArrayList<>();
        for (int cell = target; cell != start; cell = parent[cell]) {
            path.add(new Edge(cell % WIDTH, cell / WIDTH));
        }
        path.add(new Edge(start % WIDTH, start / WIDTH));
        Collections.reverse(path);
        return path;
    }
}

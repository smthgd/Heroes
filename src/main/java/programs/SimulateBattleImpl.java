package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;

public class SimulateBattleImpl implements SimulateBattle {
    // Игра устанавливает поле по имени через рефлексию.
    private PrintBattleLog printBattleLog;

    public SimulateBattleImpl() {
    }

    SimulateBattleImpl(PrintBattleLog printBattleLog) {
        this.printBattleLog = printBattleLog;
    }

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        while (true) {
            Side player = new Side(playerArmy);
            Side computer = new Side(computerArmy);
            if (player.alive == 0 || computer.alive == 0) {
                return;
            }

            long initialHealth = player.health + computer.health;
            Side current = player.turns.element().getBaseAttack() >= computer.turns.element().getBaseAttack()
                    ? player : computer;
            Side opponent = current == player ? computer : player;

            while (!current.turns.isEmpty() || !opponent.turns.isEmpty()) {
                Unit attacker = current.turns.poll();
                if (attacker != null) {
                    if (!attacker.isAlive()) {
                        // Погибший не расходует ход своей стороны.
                        continue;
                    }
                    Unit target = attacker.getProgram().attack();
                    if (printBattleLog != null) {
                        printBattleLog.printBattleLog(attacker, target);
                    }
                    if (!attacker.isAlive()) {
                        current.alive--;
                    }
                    if (target != null && target != attacker && !target.isAlive()) {
                        opponent.alive--;
                    }
                    if (current.alive == 0 || opponent.alive == 0) {
                        return;
                    }
                }
                Side previous = current;
                current = opponent;
                opponent = previous;
            }

            if (livingHealth(playerArmy) + livingHealth(computerArmy) >= initialHealth) {
                return;
            }
        }
    }

    private static long livingHealth(Army army) {
        return army.getUnits().stream().filter(Unit::isAlive).mapToLong(Unit::getHealth).sum();
    }

    private static class Side {
        final Deque<Unit> turns = new ArrayDeque<>();
        final long health;
        int alive;

        Side(Army army) {
            army.getUnits().stream()
                    .filter(Unit::isAlive)
                    .sorted(Comparator.comparingInt(Unit::getBaseAttack).reversed())
                    .forEachOrdered(turns::addLast);
            alive = turns.size();
            health = turns.stream().mapToLong(Unit::getHealth).sum();
        }
    }
}

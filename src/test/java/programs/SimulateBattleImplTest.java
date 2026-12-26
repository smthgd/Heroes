package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Program;
import com.battle.heroes.army.programs.computer.ComputerArcherProgram;
import com.battle.heroes.army.programs.user.UserArcherProgram;
import com.battle.heroes.util.GameSpeedUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(5)
class SimulateBattleImplTest {
    private final List<String> log = new ArrayList<>();
    private final SimulateBattleImpl battle = new SimulateBattleImpl((a, t) ->
            log.add(a.getName() + "->" + (t == null ? "-" : t.getName())));

    @Test
    void strongestStartsAndRemainingUnitsFinishRound() throws InterruptedException {
        Unit p = unit("P", 4);
        Unit a = unit("A", 5);
        Unit b = unit("B", 3);
        Unit c = unit("C", 1);
        program(c, () -> kill(p));
        battle.simulate(army(p), army(c, b, a));
        assertEquals(List.of("A->-", "P->-", "B->-", "C->P"), log);
    }

    @Test
    void deadUnitsDoNotConsumeTurnsAndLastKillStopsImmediately() throws InterruptedException {
        Unit p = unit("P", 5);
        Unit q = unit("Q", 4);
        Unit extra = unit("Extra", 1);
        Unit a = unit("A", 5);
        Unit b = unit("B", 2);
        program(p, () -> kill(a));
        program(q, () -> kill(b));
        battle.simulate(army(extra, q, p), army(a, b));
        assertEquals(List.of("P->A", "B->-", "Q->B"), log);
    }

    @Test
    void reordersSurvivorsAtStartOfNextRound() throws InterruptedException {
        Unit p = unit("P", 5);
        Unit q = unit("Q", 1);
        Unit enemy = unit("E", 4);
        program(p, () -> {
            enemy.setHealth(1);
            return enemy;
        });
        program(q, () -> {
            q.setBaseAttack(6);
            program(q, () -> kill(enemy));
            return null;
        });
        battle.simulate(army(p, q), army(enemy));
        assertEquals(List.of("P->E", "E->-", "Q->-", "Q->E"), log);
    }

    @Test
    void logsBothKindsOfSkippedTurnAndEndsStalemate() throws InterruptedException {
        Unit p = unit("P", 5);
        Unit enemy = unit("E", 4);
        program(enemy, () -> enemy);
        battle.simulate(army(p), army(enemy));
        assertEquals(List.of("P->-", "E->E"), log);
    }

    @Test
    void simultaneousDeathsLeaveSurvivorsTheirTurns() throws InterruptedException {
        Unit p = unit("P", 5);
        Unit q = unit("Q", 1);
        Unit a = unit("A", 4);
        Unit b = unit("B", 2);
        program(p, () -> {
            kill(p);
            return kill(a);
        });
        program(b, () -> kill(q));
        battle.simulate(army(p, q), army(a, b));
        assertEquals(List.of("P->A", "B->Q"), log);
    }

    @Test
    void emptyOrDefeatedArmyCannotFight() throws InterruptedException {
        Unit p = unit("P", 2);
        battle.simulate(army(), army(p));
        battle.simulate(army(p), army(kill(unit("E", 4))));
        assertTrue(log.isEmpty());
    }

    @Test
    void interruptedAttackPropagatesWithoutLogging() {
        Unit p = unit("P", 5);
        program(p, () -> { throw new InterruptedException(); });
        assertThrows(InterruptedException.class, () -> battle.simulate(army(p), army(unit("E", 1))));
        assertTrue(log.isEmpty());
    }

    @Test
    void handlesLargeQueuesWithoutRepeatedlySortingAfterKills() throws InterruptedException {
        int size = 10000;
        var enemies = IntStream.range(0, size).mapToObj(i -> unit("E" + i, 1)).toList();
        var players = IntStream.range(0, size).mapToObj(i -> {
            Unit player = unit("P" + i, 2);
            program(player, () -> kill(enemies.get(i)));
            return player;
        }).toList();
        battle.simulate(new Army(players), new Army(enemies));
        assertEquals(2 * size - 1, log.size());
        assertFalse(enemies.stream().anyMatch(Unit::isAlive));
    }

    @Test
    void libraryArchersFightForFiveRounds() throws InterruptedException {
        Unit p = new Unit("P", "Archer", 10, 2, 20, "Ranged combat", Map.of(), Map.of(), 26, 0);
        Unit e = new Unit("E", "Archer", 10, 2, 20, "Ranged combat", Map.of(), Map.of(), 0, 0);
        Army player = army(p);
        Army computer = army(e);
        GameSpeedUtil speed = new GameSpeedUtil(0);
        p.setProgram(new UserArcherProgram(p, player, computer, speed));
        e.setProgram(new ComputerArcherProgram(e, computer, player, speed));

        battle.simulate(player, computer);

        assertEquals(9, log.size());
        assertEquals(2, p.getHealth());
        assertTrue(p.isAlive());
        assertFalse(e.isAlive());
    }

    private Army army(Unit... units) {
        return new Army(List.of(units));
    }

    private Unit unit(String name, int attack) {
        Unit unit = new Unit(name, "Knight", 10, attack, 50, "Close combat", Map.of(), Map.of(), 0, 0);
        program(unit, () -> null);
        return unit;
    }

    private Unit kill(Unit unit) {
        unit.setAlive(false);
        return unit;
    }

    private interface Attack {
        Unit run() throws InterruptedException;
    }

    private void program(Unit unit, Attack attack) {
        unit.setProgram(new Program(unit, null, null, null) {
            @Override
            public Unit attack() throws InterruptedException {
                return attack.run();
            }
        });
    }
}

package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.computer.ComputerArcherProgram;
import com.battle.heroes.army.programs.computer.ComputerKnightProgram;
import com.battle.heroes.army.programs.computer.ComputerPikemanProgram;
import com.battle.heroes.army.programs.computer.ComputerSwordsmanProgram;
import com.battle.heroes.army.programs.user.UserArcherProgram;
import com.battle.heroes.army.programs.user.UserKnightProgram;
import com.battle.heroes.army.programs.user.UserPikemanProgram;
import com.battle.heroes.army.programs.user.UserSwordsmanProgram;
import com.battle.heroes.util.GameSpeedUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BattleIntegrationTest {
    private final GameSpeedUtil speed = new GameSpeedUtil(0);
    private final SuitableForAttackUnitsFinderImpl targets = new SuitableForAttackUnitsFinderImpl();
    private final UnitTargetPathFinderImpl paths = new UnitTargetPathFinderImpl();

    @Test
    @Timeout(10)
    void mirroredArmiesFightUntilOneSideIsDefeated() throws InterruptedException {
        var templates = List.of(template("Knight", 30, 5, 50), template("Swordsman", 20, 4, 40),
                template("Pikeman", 15, 3, 30), template("Archer", 10, 2, 20));
        var generator = new GeneratePresetImpl();
        Army computer = generator.generate(templates, 1500);
        Army player = generator.generate(templates, 1500);
        assertEquals(43, computer.getUnits().size());
        assertEquals(43, player.getUnits().size());
        for (Unit u : player.getUnits()) {
            u.setxCoordinate(26 - u.getxCoordinate());
            u.setProgram(switch (u.getUnitType()) {
                case "Knight" -> new UserKnightProgram(u, player, computer, speed, targets, paths);
                case "Pikeman" -> new UserPikemanProgram(u, player, computer, speed, targets, paths);
                case "Swordsman" -> new UserSwordsmanProgram(u, player, computer, speed, targets, paths);
                case "Archer" -> new UserArcherProgram(u, player, computer, speed);
                default -> throw new AssertionError(u.getUnitType());
            });
        }
        for (Unit u : computer.getUnits()) {
            u.setProgram(switch (u.getUnitType()) {
                case "Knight" -> new ComputerKnightProgram(u, computer, player, speed, targets, paths);
                case "Pikeman" -> new ComputerPikemanProgram(u, computer, player, speed, targets, paths);
                case "Swordsman" -> new ComputerSwordsmanProgram(u, computer, player, speed, targets, paths);
                case "Archer" -> new ComputerArcherProgram(u, computer, player, speed);
                default -> throw new AssertionError(u.getUnitType());
            });
        }

        var meleeSides = new HashSet<Boolean>();
        var battle = new SimulateBattleImpl((attacker, target) -> {
            assertTrue(attacker.isAlive());
            if (target != null && target != attacker) {
                boolean computerAttacks = attacker.getxCoordinate() < 3;
                assertNotEquals(computerAttacks, target.getxCoordinate() < 3);
                if (!attacker.getUnitType().equals("Archer")) {
                    meleeSides.add(computerAttacks);
                }
                assertEquals(target.getHealth() > 0, target.isAlive());
            }
        });
        battle.simulate(player, computer);

        assertEquals(2, meleeSides.size(), "Обе армии должны нанести урон в ближнем бою");
        assertNotEquals(player.getUnits().stream().anyMatch(Unit::isAlive),
                computer.getUnits().stream().anyMatch(Unit::isAlive));
    }

    private Unit template(String type, int health, int attack, int cost) {
        return new Unit(type, type, health, attack, cost,
                type.equals("Archer") ? "Ranged combat" : "Close combat", Map.of(), Map.of(), 0, 0);
    }
}

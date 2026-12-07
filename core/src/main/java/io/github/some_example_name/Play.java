package io.github.some_example_name;

import java.util.ArrayList;
import java.util.List;

public class Play {
    static void printAllStatus(List<GameCharacter> party, GameCharacter monster)
    {
        System.out.println("=== Party ===");
        for (GameCharacter member : party)
        {
            member.printStatus();
            System.out.println();
        }
        System.out.println("=== Monster ===");
        monster.printStatus();
        System.out.println();
    }

    static boolean partyAlive(List<GameCharacter> party)
    {
        for (GameCharacter member : party) 
        	if (member.isAlive()) 
        		return true;
        return false;
    }

    static boolean battleturn(List<GameCharacter> party, GameCharacter monster)
    {
        int originalMonsterStrength = monster.getStrength();
        monster.selectSkill(party);
        for (GameCharacter member : party) if (member.isAlive()) member.selectSkill();

        for (GameCharacter member : party)
        {
            if (!member.isAlive() || !monster.isAlive()) continue;
            member.usedSkill(party, monster);
        }
        if (!monster.isAlive()) return true;

        try
        {
            monster.usedSkill(party);
        }
        finally
        {
            monster.setStrength(originalMonsterStrength);
        }
        if (!partyAlive(party)) return true;

        for (GameCharacter member : party) member.setSkill(0);
        monster.setSkill(0);
        return false;
    }

    public static void main(String[] args)
    {
        List<GameCharacter> party = new ArrayList<>();
        party.add(new Warrior("Warrior", 100, 50));
        party.add(new Mage("Mage", 100, 20, 60));
        party.add(new Healer("Healer", 100, 20, 40));
        GameCharacter monster = new Monster("Dragon", 200, 50);

        printAllStatus(party, monster);
        int turn = 1;
        boolean gameover = false;
        while (!gameover) {
            System.out.println("----- Turn " + turn + " -----");
            gameover = battleturn(party, monster);
            printAllStatus(party, monster);
            turn++;
        }
        System.out.println(monster.isAlive() ? "Monster Wins!" : "Player Wins!");
    }
}


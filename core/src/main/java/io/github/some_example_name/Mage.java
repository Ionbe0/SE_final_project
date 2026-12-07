package io.github.some_example_name;

import java.util.Random;

public class Mage extends GameCharacter
{
	private final Random random = new Random();
    private final int magicPoint;

    public Mage(String name, int hp, int strength, int magicPoint)
    {
        super(name, hp, strength);
        this.magicPoint = Math.max(0, magicPoint);
    }

    @Override
    public void printStatus()
    {
        super.printStatus();
        System.out.println("Magic damage: " + magicPoint);
    }

    @Override
    public void selectSkill()
    {
        System.out.println(getName() + " select skill");
        System.out.println("(1) attack: " + getStrength() + " damage");
        System.out.println("(2) fireball: 0 ~ " + magicPoint + " damage");
        setSkill(chooseSkill());
    }

    @Override
    public void usedSkill(GameCharacter target)
    {
        if (!isAlive() || !target.isAlive()) return;
        switch (getSkill())
        {
            case 1: attack(target); break;
            case 2: fireball(target); break;
            default: break;
        }
    }

    public void fireball(GameCharacter target)
    { 
    	int realDamage = random.nextInt(magicPoint);
    	dealDamage(target, realDamage, "casts fireball on");
    }
}

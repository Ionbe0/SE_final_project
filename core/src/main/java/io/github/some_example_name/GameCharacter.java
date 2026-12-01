package io.github.some_example_name;

public class GameCharacter
{
    private final String name;
    private final int maxHealthPoint;
    private int healthPoint;
    private int strength;
    private int skill;

    public GameCharacter(String name, int maxHealthPoint, int strength)
    {
        this.name = name;
        this.maxHealthPoint = Math.max(1, maxHealthPoint);
        this.healthPoint = this.maxHealthPoint;
        this.strength = Math.max(0, strength);
        this.skill = 0;
    }

    public String getName()
    {
        return name;
    }

    public int getMaxHealthPoint()
    {
        return maxHealthPoint;
    }

    public int getHealthPoint()
    {
        return healthPoint;
    }

    public void setHealthPoint(int hp)
    {
        this.healthPoint = Math.max(0, Math.min(maxHealthPoint, hp));
    }

    public int getStrength()
    {
        return strength;
    }

    public void setStrength(int strength)
    {
        this.strength = Math.max(0, strength);
    }

    public int getSkill()
    {
        return skill;
    }

    public void setSkill(int skill)
    {
        this.skill = skill;
    }

    public boolean isAlive()
    {
        return healthPoint > 0;
    }

    public int getAlive()
    {
        return isAlive() ? 1 : 0;
    }

    public void setAlive(int alive)
    {
        if (alive == 0)
        {
            this.healthPoint = 0;
        }
    }
}
package io.github.some_example_name;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// 몬스터 객체는 게임 캐릭터를 상속받아 확장한 클래스
// 이를 응용하여 몬스터 객체 작성이 가능
public class Monster extends GameCharacter
{
    private final Random random = new Random();
    private GameCharacter target;
    private final List<GameCharacter> attackedTargets = new ArrayList<>();

    // 기본적으로 이름, 체력, 힘(= 공격력)을 받아냄
    public Monster(String name, int hp, int strength)
    {
    	super(name, hp, strength); 
    }

    @Override
    public void selectSkill(List<GameCharacter> party)
    {
    	target = null;
    	
        List<GameCharacter> aliveMembers = new ArrayList<>();
        for (GameCharacter member : party) 
        	if (member.isAlive()) 
        		aliveMembers.add(member);
        if (aliveMembers.isEmpty())
        {
        	setSkill(0); 
        	return; 
        }
        if (random.nextInt(4) == 0)
        {
            setSkill(2);
            System.out.println(getName() + " prepares an area attack!");
        }
        else
        {
            setSkill(1);
            target = aliveMembers.get(random.nextInt(aliveMembers.size()));
            System.out.println(getName() + " targets " + target.getName());
        }
    }

    @Override
    public void usedSkill(List<GameCharacter> party)
    {
    	// 스킬 사용의 대상을 파티원으로 지정
    	// 단일 대상에 대한 공격을 생존한 파티원을 판정하여
    	// 파티 전체에 반복하여 적용하는 방식
    	// 이렇게 하면 하나의 공격 로직만 가지고도 다양한 유형의 공격을 만드는 것이 가능하다
        if (!isAlive()) return;
        switch (getSkill())
        {
            case 1:
                if (target != null && target.isAlive()) 
                	attack(target);
                else {
                    for (GameCharacter member : party)
                    {
                        if (member.isAlive())
                        { 
                        	attack(member); 
                        	break; 
                        }
                    }
                }
                break;
            case 2: AOEattack(party); break;
            default: break;
        }
    }

    public void AOEattack(List<GameCharacter> party)
    {
        System.out.println(getName() + " attacks all living party members!");
        for (GameCharacter member : party)
        {
            if (member.isAlive()) dealDamage(member, getStrength() / 2, "area-attacks");
        }
    }
    
    public GameCharacter getTarget()
    {
        return target;
    }
}


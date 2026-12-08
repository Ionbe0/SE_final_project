package io.github.some_example_name;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// 파티 및 전투 통제 관리 단
public class BattleController
{

	// 파티는 리스트 형태로 관리
	// (자세한 아이디어는 과제 GameCharacter.java를 참조)
	// 몬스터는 따로 몬스터로 관리
    private final List<GameCharacter> party;
    private final Monster monster;

    private int turn;
    private boolean gameover;

    // 전투 초기화 및 파티에 애들 집어넣기
    public BattleController()
    {
        party = new ArrayList<>();

        party.add(new Warrior("Knight", 100, 50));
        party.add(new Mage("Wizard", 100, 50, 100));
        party.add(new Healer("Priest", 100, 50, 40));

        monster = new Monster("Dragon", 500, 50);

        turn = 1;
        gameover = false;
    }

    // 캐릭터의 스킬 선택 단
    public void selectSkill(int index, int skill)
    {
        if (gameover) return;

        if (index < 0 || index >= party.size()) return;

        if (skill != 1 && skill != 2) return;

        GameCharacter member = party.get(index);

        if (member.isAlive()) {
            member.setSkill(skill);
        }
    }

    // 생존한 모든 파티원의 스킬 선택 여부 확인
    public boolean isAllSkillsSelected()
    {
        for (GameCharacter member : party)
        {
            if (member.isAlive() && member.getSkill() == 0)
            {
                return false;
            }
        }

        return true;
    }
    
    public void startTurn()
    {
        if (isGameOver())
        {
            return;
        }

        monster.setSkill(0);
        monster.selectSkill(party);
    }
    
    public boolean isTargeted(GameCharacter member)
    {
        if (isGameOver() || !member.isAlive())
        {
            return false;
        }

        // 단일 공격
        if (monster.getSkill() == 1)
        {
            return monster.getTarget() == member;
        }

        // 광역 공격
        if (monster.getSkill() == 2)
        {
            return true;
        }

        return false;
    }

    // 한 턴의 전투 실행
    public void executeTurn()
    {
        if (gameover || !isAllSkillsSelected()) return;

        int originalMonsterStrength = monster.getStrength();

        // 파티원 스킬 실행
        for (GameCharacter member : party)
        {
            if (!member.isAlive() || !monster.isAlive())
            {
                continue;
            }

            member.usedSkill(party, monster);
        }

        // 몬스터가 생존한 경우 공격 실행
        if (monster.isAlive())
        {
            try
            {
                monster.usedSkill(party);
            }
            finally
            {
                monster.setStrength(originalMonsterStrength);
            }
        }

        // 전투 종료 여부 확인
        gameover = isVictory() || isDefeat();

        // 선택한 스킬 초기화
        for (GameCharacter member : party)
        {
            member.setSkill(0);
        }

        // 전투 종료되지 않았으면 턴 수를 증가시키고 다음 턴으로 이동
        if (!gameover)
        {
            turn++;
        }
    }

    // 파티원 생존 여부 확인
    public boolean partyAlive()
    {
        for (GameCharacter member : party)
        {
            if (member.isAlive())
            {
                return true;
            }
        }

        return false;
    }

    // 플레이어 승리 여부
    // 조건은 몬스터의 비생존 판정
    public boolean isVictory()
    {
        return !monster.isAlive();
    }

    // 플레이어 패배 여부
    // 조건은 파티의 전멸 판정
    public boolean isDefeat()
    {
        return !partyAlive();
    }

    // 전투 종료 여부
    public boolean isGameOver()
    {
        return gameover;
    }

    // 파티원 리스트 반환
    public List<GameCharacter> getParty()
    {
        return Collections.unmodifiableList(party);
    }

    // 몬스터 객체 반환
    public Monster getMonster()
    {
        return monster;
    }

    // 현재 턴 반환
    public int getTurn()
    {
        return turn;
    }
}
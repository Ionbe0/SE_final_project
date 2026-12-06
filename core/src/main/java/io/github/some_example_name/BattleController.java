package io.github.some_example_name;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BattleController {

    private final List<GameCharacter> party;
    private final Monster monster;

    private int turn;
    private boolean gameover;

    // 전투 초기화
    public BattleController() {
        party = new ArrayList<>();

        party.add(new Warrior("Harmonia", 100, 50));
        party.add(new Mage("Heretic", 100, 50, 100));
        party.add(new Healer("Highpr", 100, 50, 40));

        monster = new Monster("Dragon", 500, 50);

        turn = 1;
        gameover = false;
    }

    // 캐릭터의 스킬 선택
    public void selectSkill(int index, int skill) {
        if (gameover) return;

        if (index < 0 || index >= party.size()) return;

        if (skill != 1 && skill != 2) return;

        GameCharacter member = party.get(index);

        if (member.isAlive()) {
            member.setSkill(skill);
        }
    }

    // 생존한 모든 파티원의 스킬 선택 여부 확인
    public boolean isAllSkillsSelected() {
        for (GameCharacter member : party) {
            if (member.isAlive() && member.getSkill() == 0) {
                return false;
            }
        }

        return true;
    }

    // 한 턴의 전투 실행
    public void executeTurn() {
        if (gameover || !isAllSkillsSelected()) return;

        int originalMonsterStrength = monster.getStrength();

        // 몬스터의 스킬 및 공격 대상 결정
        monster.selectSkill(party);

        // 파티원 스킬 실행
        for (GameCharacter member : party) {
            if (!member.isAlive() || !monster.isAlive()) {
                continue;
            }

            member.usedSkill(party, monster);
        }

        // 몬스터가 생존한 경우 공격 실행
        if (monster.isAlive()) {
            try {
                monster.usedSkill(party);
            } finally {
                monster.setStrength(originalMonsterStrength);
            }
        }

        // 전투 종료 여부 확인
        gameover = isVictory() || isDefeat();

        // 선택한 스킬 초기화
        for (GameCharacter member : party) {
            member.setSkill(0);
        }

        monster.setSkill(0);

        // 전투가 종료되지 않았다면 다음 턴으로 이동
        if (!gameover) {
            turn++;
        }
    }

    // 파티원 생존 여부 확인
    public boolean partyAlive() {
        for (GameCharacter member : party) {
            if (member.isAlive()) {
                return true;
            }
        }

        return false;
    }

    // 플레이어 승리 여부
    public boolean isVictory() {
        return !monster.isAlive();
    }

    // 플레이어 패배 여부
    public boolean isDefeat() {
        return !partyAlive();
    }

    // 전투 종료 여부
    public boolean isGameOver() {
        return gameover;
    }

    // 파티원 리스트 반환
    public List<GameCharacter> getParty() {
        return Collections.unmodifiableList(party);
    }

    // 몬스터 객체 반환
    public Monster getMonster() {
        return monster;
    }

    // 현재 턴 반환
    public int getTurn() {
        return turn;
    }
}
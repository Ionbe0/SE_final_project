public class RandomPattern
{
	if (!enemy.checkDead())
	{
		// 주사위를 던져서 25 초과가 나오면
		int DiceRoll = (int)(Math.random() * 100) + 1;
		if (DiceRoll > 25)
		{
			// 무작위로 파티 사이즈만큼 주사위를 다시 굴려서 나온 눈의 수에 있던 놈을 때림
			// 주사위 크기는 파티원 수에 따라 동적으로 바뀌므로 파티원이 늘어도 괜찮음
			int snipeToCharacter = (int)(Math.random() * party.size());
			boss.attack(party.get(snipeToCharacter));
		}
		
		// 25 이하가 나왔다면...
		// 브레스를 쏴서 광역 공격을 시전
		else
		{
			boss.castSpell(party);
		}
	}
}

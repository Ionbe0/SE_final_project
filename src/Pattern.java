import java.util.List;

public class Pattern
{
    public void castSpell(GameCharacter enemy)
    {
    	int damage = (int)(getAtk()*0.2);
    	enemy.setHealthPoint(enemy.getHealthPoint() - damage);
    	
    	System.out.println(getName() + "이 " + enemy.getName() + "에게 브레스를 발사합니다. 피해량: " + damage);
    	System.out.println("");
    }
    
    // 위에서 지은 브레스 공격을 반복문으로 파티원 전원에게 죽은 캐릭터를 제외하고 한 번씩 시전
    public void castSpell(List<GameCharacter> party)
    {
    	for (GameCharacter p: party)
    	{
    		if (!p.checkDead())
    			castSpell(p);
    	}
    }
}

package io.github.some_example_name;

import com.badlogic.gdx.InputAdapter;

// 클릭 및 마우스 좌표값을 받는 이벤트 드라이븐용 리스너임
// XY값을 인수로 받아서 클릭 등을 탐지
// 얘가 확장으로 상속받은 인풋 어답터 안에 클릭 등이 다 들어 있어서 추후 키설정 로직으로도 확장 가능함
public class BattleInputListener extends InputAdapter
{
    private final BattleScreen screen;

    public BattleInputListener(BattleScreen screen)
    {
        this.screen = screen;
    }
    
    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button)
    {
        screen.onTouchDown(screenX, screenY);
        return true;
    }
}
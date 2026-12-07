package io.github.some_example_name;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Main extends Game
{
    public SpriteBatch batch;

    // 첫 화면을 메인 메뉴로 설정
    @Override
    public void create()
    {
        batch = new SpriteBatch();
        setScreen(new MenuScreen(this));
    }

    @Override
    public void dispose()
    {
        // 게임 종료 시 현재 활성화된 화면과 남은 스프라이트 배치의 메모리를 모두 해제
        if (getScreen() != null)
        {
            getScreen().dispose();
        }
        batch.dispose();
    }
}
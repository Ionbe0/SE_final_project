package io.github.some_example_name;

import com.badlogic.gdx.InputAdapter;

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
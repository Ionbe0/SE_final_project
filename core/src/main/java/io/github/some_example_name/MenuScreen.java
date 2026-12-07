package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

// 메인 화면부
public class MenuScreen implements Screen
{
    private final Main game;
    private final Viewport viewport;

    // 주요 객체들 선언
    private Texture background;
    private Texture startBtn;
    private Texture exitBtn;
    private Texture indicator;

    private Rectangle startBounds;
    private Rectangle exitBounds;
    private Rectangle selectedBounds;

    private final Vector2 mousePos = new Vector2();

    public MenuScreen(Main game)
    {
        this.game = game;
        this.viewport = new FitViewport(1280, 720);

        background = AssetLoader.loadTexture("Main_page_bg.png", 1280, 720);
        startBtn = AssetLoader.loadTexture("start_button.png", 260, 70);
        exitBtn = AssetLoader.loadTexture("exit_button.png", 260, 70);
        indicator = AssetLoader.loadTexture("indicator.png", 32, 32);

        float startX = (1280 - startBtn.getWidth()) / 2f;
        float startY = 260f;
        startBounds = new Rectangle(startX, startY, startBtn.getWidth(), startBtn.getHeight());

        float exitX = (1280 - exitBtn.getWidth()) / 2f;
        float exitY = 160f;
        exitBounds = new Rectangle(exitX, exitY, exitBtn.getWidth(), exitBtn.getHeight());

        selectedBounds = startBounds;
    }

    @Override
    public void render(float delta)
    {
        mousePos.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mousePos);

        if (startBounds.contains(mousePos.x, mousePos.y))
        {
            selectedBounds = startBounds;
            if (Gdx.input.justTouched())
            {
                game.setScreen(new StageSelectScreen(game)); // 스테이지 선택 화면으로 이동
                dispose();
                return;
            }
        }
        else if (exitBounds.contains(mousePos.x, mousePos.y))
        {
            selectedBounds = exitBounds;
            if (Gdx.input.justTouched())
            {
                Gdx.app.exit();
                return;
            }
        }

        float indicatorX = selectedBounds.x - indicator.getWidth() - 15f;
        float indicatorY = selectedBounds.y + (selectedBounds.height - indicator.getHeight()) / 2f;

        ScreenUtils.clear(0, 0, 0, 1);
        viewport.apply();
        game.batch.setProjectionMatrix(viewport.getCamera().combined);

        game.batch.begin();
        game.batch.draw(background, 0, 0, 1280, 720);
        game.batch.draw(startBtn, startBounds.x, startBounds.y);
        game.batch.draw(exitBtn, exitBounds.x, exitBounds.y);
        game.batch.draw(indicator, indicatorX, indicatorY);
        game.batch.end();
    }

    @Override
    public void resize(int width, int height)
    {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose()
    {
        background.dispose();
        startBtn.dispose();
        exitBtn.dispose();
        indicator.dispose();
    }

    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
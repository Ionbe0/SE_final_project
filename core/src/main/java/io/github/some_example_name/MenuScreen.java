package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class MenuScreen implements Screen
{
    private final Main game;
    private final Viewport viewport;

    private Texture background;
    private Texture startBtn;
    private Texture exitBtn;
    private Texture indicator;

    private Rectangle startBounds;
    private Rectangle exitBounds;
    private Rectangle selectedBounds; // 인디케이터가 따라갈 현재/마지막 버튼 영역

    private final Vector2 mousePos = new Vector2();

    public MenuScreen(Main game)
    {
        this.game = game;
        this.viewport = new FitViewport(1280, 720);

        background = new Texture("background.png");
        startBtn = new Texture("start_button.png");
        exitBtn = new Texture("exit_button.png");
        indicator = new Texture("indicator.png");

        // 버튼 배치 좌표 계산 (화면 가로 중앙 정렬)
        float startX = (1280 - startBtn.getWidth()) / 2f;
        float startY = 260f;
        startBounds = new Rectangle(startX, startY, startBtn.getWidth(), startBtn.getHeight());

        float exitX = (1280 - exitBtn.getWidth()) / 2f;
        float exitY = 160f;
        exitBounds = new Rectangle(exitX, exitY, exitBtn.getWidth(), exitBtn.getHeight());

        // 초기 인디케이터 위치는 Game Start 버튼으로 지정
        selectedBounds = startBounds;
    }

    @Override
    public void render(float delta)
    {
        // 마우스 화면 좌표(좌상단 기준)를 게임 월드 좌표(좌하단 1280x720 기준)로 변환
        mousePos.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mousePos);

        // 마우스 호버 및 클릭 처리
        if (startBounds.contains(mousePos.x, mousePos.y))
        {
            selectedBounds = startBounds;
            if (Gdx.input.justTouched())
            {
                game.setScreen(new BattleScreen(game)); // 인게임 화면으로 전환
                dispose(); // 메뉴 화면 리소스 해제
                return;
            }
        }
        else if (exitBounds.contains(mousePos.x, mousePos.y))
        {
            selectedBounds = exitBounds;
            if (Gdx.input.justTouched())
            {
                Gdx.app.exit(); // Main.dispose()를 호출하며 안전하게 종료
                return;
            }
        }

        // 인디케이터 위치: 선택된 버튼의 왼쪽에 세로 중앙 정렬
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

    // 
    @Override
    public void resize(int width, int height)
    {
        viewport.update(width, height, true);
    }

    // 메모리 해제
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
package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

// 전투 결과 출력 단
public class BattleResultScreen implements Screen
{
	// isVictory를 부울 변수로서 활용
	// 이 isVictory가 전투 승리, 패배를 판단함
    private final Main game;
    private final Viewport viewport;
    private final boolean isVictory;

    // 일단 배틀 결과는 비트맵 폰트로 표시
    private Texture resultTexture;
    private BitmapFont font;
    
    public BattleResultScreen(Main game, boolean isVictory)
    {
        this.game = game;
        this.viewport = new FitViewport(1280, 720);
        this.isVictory = isVictory;

        // 승패 이미지
        // 에셋에는 따로 없지만 파일명만 일치시켜서 보내면 됨
        // 배틀 승리 시 이 화면으로 보내기 때문에 굳이 배틀마다 화면을 만들 필요 없고
        // 그냥 이 화면에서 표시만 계속 바꿔주는 식으로 다른 스테이지에서도 작동 가능
        String imagePath = isVictory ? "victory.png" : "defeat.png";
        resultTexture = AssetLoader.loadTexture(imagePath, 500, 260);

        font = new BitmapFont();
        font.getData().setScale(2.2f);
        font.setColor(Color.WHITE);
    }

    @Override
    public void show()
    {
        Gdx.input.setInputProcessor(new InputAdapter()
        {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button)
            {
                dispose();
                game.setScreen(new StageSelectScreen(game));
                return true;
            }
        });
    }

    // 전투 결과에 텍스트 표시
    // 위에서 정의된 비트맵 폰트를 여기서 써먹음
    @Override
    public void render(float delta)
    {
        ScreenUtils.clear(0.08f, 0.08f, 0.1f, 1f);
        viewport.apply();
        game.batch.setProjectionMatrix(viewport.getCamera().combined);

        float imgX = (1280f - resultTexture.getWidth()) / 2f;
        float imgY = (720f - resultTexture.getHeight()) / 2f + 40f;

        game.batch.begin();
        game.batch.draw(resultTexture, imgX, imgY);
        String title = isVictory ? "VICTORY! (Dragon defeated!)" : "DEFEAT! (Party wiped out...)";
        font.draw(game.batch, title, 430f, imgY - 40f);
        font.draw(game.batch, "CLICK ANYWHERE: RETURN TO STAGE SELECT", 330f, imgY - 90f);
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
        resultTexture.dispose();
        font.dispose();
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
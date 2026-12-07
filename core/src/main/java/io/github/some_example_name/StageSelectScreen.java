package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

// 스테이지 선택 화면
public class StageSelectScreen implements Screen
{
    private final Main game;
    private final Viewport viewport;

    // 기본적인 배경 등은 그냥 메인 화면과 동일한 걸 사용
    // 추후에 새 스테이지 등을 추가하기 용이할 것 같아 제작했습니다
    private Texture background;
    private Texture stage1ButtonTexture;
    private Rectangle stage1Bounds;
    private BitmapFont font;

    public StageSelectScreen(Main game)
    {
        this.game = game;
        this.viewport = new FitViewport(1280, 720);

        // 마찬가지로 에셋로더를 이용해 예외가 발생해도 진행되도록 적용
        background = AssetLoader.loadTexture("Main_page_bg.png", 1280, 720);
        stage1ButtonTexture = AssetLoader.loadTexture("stage_1_button.png", 96, 96);
        
        // background = AssetLoader.loadTexture("stage_select_bg.png", 1280, 720);

        float btnX = (1280f - stage1ButtonTexture.getWidth()) / 2f;
        float btnY = (720f - stage1ButtonTexture.getHeight()) / 2f;
        stage1Bounds = new Rectangle(btnX, btnY, stage1ButtonTexture.getWidth(), stage1ButtonTexture.getHeight());

        font = new BitmapFont();
        font.getData().setScale(2.0f);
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
                Vector2 worldPos = viewport.unproject(new Vector2(screenX, screenY));
                if (stage1Bounds.contains(worldPos.x, worldPos.y))
                {
                    dispose();
                    game.setScreen(new BattleScreen(game));
                    return true;
                }
                return false;
            }
        });
    }

    // 현재 스테이지 소개하는 글씨
    @Override
    public void render(float delta)
    {
        ScreenUtils.clear(0, 0, 0, 1);
        viewport.apply();
        game.batch.setProjectionMatrix(viewport.getCamera().combined);

        game.batch.begin();
        game.batch.draw(background, 0, 0, 1280, 720);
        game.batch.draw(stage1ButtonTexture, stage1Bounds.x, stage1Bounds.y);
        font.draw(game.batch, "STAGE 1 : DRAGON BOSS", stage1Bounds.x - 110f, stage1Bounds.y - 30f);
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
        stage1ButtonTexture.dispose();
        font.dispose();
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
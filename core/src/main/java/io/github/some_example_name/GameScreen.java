package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class GameScreen implements Screen {
    private final Main game;
    private final Viewport viewport;
    
    private Texture dragonIdle1;
    private Texture dragonIdle2;
    private Animation<TextureRegion> dragonAnimation;
    private float stateTime = 0f;

    // 플레이어 캐릭터 리소스 및 좌우 반전 플래그
    private Texture harmonia;
    private boolean flip = true;
    
    private Texture background;
    private Texture terrain;
    
    private final float groundY = 114f;
    private float harmoniaX = 280f;
    private float dragonX = 850f;

    public GameScreen(Main game)
    {
        this.game = game;
        this.viewport = new FitViewport(1280, 720);

        background = new Texture("background.png");
        terrain = new Texture("terrain.png");
        
     // 1. 드래곤 idle 1, 2 프레임 로드 및 애니메이션 구성
        dragonIdle1 = new Texture("Dragon_idle_1.png");
        dragonIdle2 = new Texture("Dragon_idle_2.png");

        TextureRegion frame1 = new TextureRegion(dragonIdle1);
        TextureRegion frame2 = new TextureRegion(dragonIdle2);
        // 원본 드래곤이 오른쪽을 보고 있으므로 생성 시 한 번만 좌우 반전하여 왼쪽을 보게 설정
        frame1.flip(true, false);
        frame2.flip(true, false);

        // 0.45초 간격으로 idle_1과 idle_2를 무한 반복(LOOP)
        dragonAnimation = new Animation<>(0.45f, frame1, frame2);
        dragonAnimation.setPlayMode(Animation.PlayMode.LOOP);

        // 2. 아군 캐릭터 로드
        harmonia = new Texture("harmonia_3_attack.png");
    }

    @Override
    public void render(float delta)
    {
    	// 애니메이션 경과 시간 누적
        stateTime += Gdx.graphics.getDeltaTime();
        TextureRegion currentDragonFrame = dragonAnimation.getKeyFrame(stateTime, true);

        ScreenUtils.clear(0, 0, 0, 1);
        viewport.apply();
        game.batch.setProjectionMatrix(viewport.getCamera().combined);

        game.batch.begin();

        // 1. 배경 및 성벽(높이 114px) 그리기
        game.batch.draw(background, 0, 0, 1280, 720);
        game.batch.draw(terrain, 0, 0, 1280, groundY);

        // 2. 드래곤 그리기 (성벽 위 groundY = 114f)
        game.batch.draw(currentDragonFrame, dragonX, groundY);

        // 3. Harmonia 그리기 (성벽 위 groundY = 114f, flip 변수로 가로 반전)
        game.batch.draw(
            harmonia,
            harmoniaX, groundY,
            harmonia.getWidth(), harmonia.getHeight(),
            0, 0,
            harmonia.getWidth(), harmonia.getHeight(),
            flip, false
        );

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
        terrain.dispose();
        dragonIdle1.dispose();
        dragonIdle2.dispose();
        harmonia.dispose();
    }

    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
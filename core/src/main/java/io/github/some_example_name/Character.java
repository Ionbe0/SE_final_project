package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

public class Character
{
    private GameCharacter data;
    private Texture texture;
    private Texture wait2Texture;
    private Texture attackTexture;
    private Texture deathTexture;
    private Texture profileTexture;

    private Animation<TextureRegion> idleAnimation;
    private TextureRegion attackRegion;
    private TextureRegion deathRegion;

    private float x;
    private float y;
    private float actionOffsetX = 0f;
    private float lastScale = 1.0f;
    private boolean flipX;
    private boolean attacking = false;
    private Rectangle bounds;

    // 이 컨스트럭터를 통해 애니메이션을 구현
    // 인수는 x, y값을 통한 위치 오프셋과
    // 플립x 부울값은 좌우반전용
    public Character(GameCharacter data, String idle1Path, String idle2Path, String profilePath, float x, float y, boolean flipX)
    {
        this(data, idle1Path, idle2Path, null, null, profilePath, x, y, flipX);
    }

    // 파티원용 생성자 (대기 1·2, 공격 3, 사망 4, 프로필 이미지 포함)
    public Character(GameCharacter data, String idle1Path, String idle2Path, String attackPath, String deathPath, String profilePath, float x, float y, boolean flipX)
    {
        this.data = data;
        this.texture = AssetLoader.loadTexture(idle1Path, 96, 96);
        this.wait2Texture = AssetLoader.loadTexture(idle2Path, 96, 96);
        this.profileTexture = AssetLoader.loadTexture(profilePath, 88, 88);

        if (attackPath != null)
        {
            this.attackTexture = AssetLoader.loadTexture(attackPath, 96, 96);
            this.attackRegion = new TextureRegion(this.attackTexture);
        }
        if (deathPath != null)
        {
            this.deathTexture = AssetLoader.loadTexture(deathPath, 96, 96);
            this.deathRegion = new TextureRegion(this.deathTexture);
        }

        this.x = x;
        this.y = y;
        this.flipX = false;

        TextureRegion frame1 = new TextureRegion(this.texture);
        TextureRegion frame2 = new TextureRegion(this.wait2Texture);
        this.idleAnimation = new Animation<>(0.45f, frame1, frame2);
        this.idleAnimation.setPlayMode(Animation.PlayMode.LOOP);

        this.bounds = new Rectangle(x, y, texture.getWidth(), texture.getHeight());
        setFlipX(flipX);
    }

    public void draw(SpriteBatch batch)
    {
        draw(batch, 0f, 1.0f);
    }

    public void draw(SpriteBatch batch, float stateTime, float scale)
    {
        this.lastScale = scale;

        // 상태 우선순위는 사망 -> 행동 -> 대기 순서대로 갖는다
        // 행동은 idle로 지정된 2개의 파일
        // 행동은 3, 사망은 4로 우선순위에 따라 에셋의 이름 값을 증가시키면 알아보기 쉬움
        TextureRegion currentFrame;
        if (!data.isAlive() && deathRegion != null)
        {
            currentFrame = deathRegion;
        }
        else if (attacking && attackRegion != null)
        {
            currentFrame = attackRegion;
        }
        else
        {
            currentFrame = idleAnimation.getKeyFrame(stateTime, true);
        }

        float drawWidth = currentFrame.getRegionWidth() * scale;
        float drawHeight = currentFrame.getRegionHeight() * scale;
        float renderX = x + actionOffsetX;

        bounds.set(renderX, y, drawWidth, drawHeight);
        batch.draw(currentFrame, renderX, y, drawWidth, drawHeight);
    }

    public void setFlipX(boolean flipX)
    {
        if (this.flipX != flipX)
        {
            this.flipX = flipX;
            for (TextureRegion frame : idleAnimation.getKeyFrames())
            {
                frame.flip(true, false);
            }
            if (attackRegion != null)
            {
                attackRegion.flip(true, false);
            }
            if (deathRegion != null)
            {
                deathRegion.flip(true, false);
            }
        }
    }

    public boolean isFlipX()
    {
        return flipX;
    }

    public boolean isClicked(float clickX, float clickY)
    {
        return bounds.contains(clickX, clickY);
    }

    public void syncStatus()
    {
    	
    }
    
    // 이하로는 게터
    public GameCharacter getData()
    {
        return data;
    }

    public Texture getProfileTexture()
    {
        return profileTexture;
    }

    public void setActionOffsetX(float actionOffsetX)
    {
        this.actionOffsetX = actionOffsetX;
    }

    public void setAttacking(boolean attacking)
    {
        this.attacking = attacking;
    }

    public float getX()
    {
        return x;
    }

    public float getY()
    {
        return y;
    }

    public float getDrawWidth()
    {
        return texture.getWidth() * lastScale;
    }

    public float getDrawHeight()
    {
        return texture.getHeight() * lastScale;
    }

    // 메모리 해제
    public void dispose()
    {
        texture.dispose();
        if (wait2Texture != null)
        {
            wait2Texture.dispose();
        }
        if (attackTexture != null)
        {
            attackTexture.dispose();
        }
        if (deathTexture != null)
        {
            deathTexture.dispose();
        }
        if (profileTexture != null)
        {
            profileTexture.dispose();
        }
    }
}
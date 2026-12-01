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
    private Animation<TextureRegion> idleAnimation;

    private float x;
    private float y;
    private float lastScale = 1.0f;
    private boolean flipX;
    private Rectangle bounds;

    public Character(GameCharacter data, String idle1Path, String idle2Path, float x, float y, boolean flipX)
    {
        this.data = data;
        this.texture = new Texture(idle1Path);
        this.wait2Texture = new Texture(idle2Path);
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
        TextureRegion currentFrame = idleAnimation.getKeyFrame(stateTime, true);
        float drawWidth = currentFrame.getRegionWidth() * scale;
        float drawHeight = currentFrame.getRegionHeight() * scale;

        bounds.set(x, y, drawWidth, drawHeight);
        batch.draw(currentFrame, x, y, drawWidth, drawHeight);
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
        // 백엔드 GameCharacter 상태와 프론트엔드 표시 상태 동기화 지점
    }

    public GameCharacter getData()
    {
        return data;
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

    public void dispose()
    {
        texture.dispose();
        if (wait2Texture != null)
        {
            wait2Texture.dispose();
        }
    }
}
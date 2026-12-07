package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class SkillButton
{
    private int skillNumber;
    private String label;
    private Rectangle bounds;
    private boolean enabled;
    private Texture texture;

    public SkillButton(int skillNumber, String label, String texturePath, float x, float y)
    {
        this.skillNumber = skillNumber;
        this.label = label;
        this.texture = AssetLoader.loadTexture(texturePath, 96, 96);
        this.bounds = new Rectangle(x, y, texture.getWidth(), texture.getHeight());
        this.enabled = true;
    }

    public void setTexture(Texture texture)
    {
        this.texture = texture;
    }

    public void draw(SpriteBatch batch)
    {
        if (texture != null && enabled)
        {
        	batch.draw(texture, bounds.x, bounds.y);
        }
    }

    public boolean contains(float x, float y)
    {
        return enabled && bounds.contains(x, y);
    }

    // 버튼 클릭 시 선택 효과 및 스킬 번호 전달 처리
    public void onClick()
    {
        
    }

    public int getSkillNumber()
    {
        return skillNumber;
    }

    public String getLabel()
    {
        return label;
    }

    public Rectangle getBounds()
    {
        return bounds;
    }

    public boolean isEnabled()
    {
        return enabled;
    }

    public void setEnabled(boolean enabled)
    {
        this.enabled = enabled;
    }

    public void dispose()
    {
        if (texture != null)
        {
            texture.dispose();
        }
    }
}
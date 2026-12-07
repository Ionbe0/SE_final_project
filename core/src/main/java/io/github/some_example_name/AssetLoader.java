package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;

// 에셋 누락 시 방어하기 위해 구현
// 누락된 에셋은 시안 컬러의 솔리드 텍스처로 교환
public class AssetLoader
{
    public static Texture loadTexture(String path)
    {
        return loadTexture(path, 96, 96);
    }

    public static Texture loadTexture(String path, int fallbackWidth, int fallbackHeight)
    {
    	// 트라이-캐치 구문절로 예외 처리
    	// 에셋이 존재하지 않으면 이 단에서 이미지 실패를 판정한다
        try
        {
            if (path != null && Gdx.files.internal(path).exists())
            {
                return new Texture(Gdx.files.internal(path));
            }
        }
        catch (Throwable t)
        {
            Gdx.app.error("AssetLoader", "이미지 로드 실패: " + path, t);
        }
        return createCyanTexture(fallbackWidth, fallbackHeight);
    }

    // 최종적으로 실패한 경우 Cyan 컬러의 솔리드 사각형 오브젝트를 표현하여
    // 에셋이 패스 내에 들어있지 않아도 정상적으로 프로그램은 실행할 수 있게 구현됨
    public static Texture createCyanTexture(int width, int height)
    {
        Pixmap pixmap = new Pixmap(Math.max(1, width), Math.max(1, height), Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.CYAN);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }
}
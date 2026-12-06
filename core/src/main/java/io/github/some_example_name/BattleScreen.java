package io.github.some_example_name;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.Color;

//승패 
import com.badlogic.gdx.graphics.g2d.BitmapFont;

public class BattleScreen implements Screen
{
    // 전투 UI 진행 상태 열거형
    public enum BattleState
    {
        WARRIOR_TURN,   // 전사 스킬 선택
        MAGE_TURN,      // 마법사 스킬 선택
        HEALER_TURN,    // 힐러 스킬 선택
        MONSTER_BREATH, // 드래곤 브레스 애니메이션 재생
        PARTY_HIT,      // 파티원 리스트 순회 피격(먼지) 애니메이션 재생
        VICTORY,        // 승리
        DEFEAT          // 패배
    }

    private final Main game;
    private final Viewport viewport;
    private final BattleController controller;

    // 배경 및 지형 리소스
    private Texture background;
    private Texture terrain;

    // 핵심 객체 리스트
    private List<Character> party;
    private Character monster;
    private List<SkillButton> skillButtons;
    private int selectedIndex;
    private BattleState battleState;

    // 몬스터 브레스 및 피격 먼지 이펙트 애니메이션
    private Texture dragonBreath1;
    private Texture dragonBreath2;
    private Animation<TextureRegion> dragonBreathAnimation;

    private Texture[] dustTextures;
    private Animation<TextureRegion> dustAnimation;

    // UI 인디케이터 및 게이지 바 리소스
    private Texture playerIndicator;
    private Texture mobIndicator;
    private Texture hpBar;
    //private Texture mpBar;
    private Texture icons;
    private TextureRegion barRegion;

    // 배치 상수 및 타이머
    private final float groundY = 114f;
    private final float partyScale = 0.6f;
    private final int uiMargin = 20;
    private final int skillGap = 12;

    private float stateTime = 0f;
    private float actionTimer = 0f;

    //승패
    private BitmapFont font;
    
    private final GlyphLayout layout = new GlyphLayout();
    
    public BattleScreen(Main game)
    {
        this.game = game;
        this.viewport = new FitViewport(1280, 720);

        background = new Texture("background.png");
        terrain = new Texture("terrain.png");

        // 1. 파티 초기화 (0: 전사 Harmonia, 1: 마법사 Heretic, 2: 힐러 Highpr)
        // 파티는 리스트 형태로 관리
        controller = new BattleController();

        party = new ArrayList<>();
        
        party.add(new Character(
            controller.getParty().get(0),
            "harmonia_1_wait.png", "harmonia_2_wait.png",
            280f, groundY, true
        ));

        party.add(new Character(
            controller.getParty().get(1),
            "Heretic_1_wait.png", "Heretic_2_wait.png",
            210f, groundY, true
        ));

        party.add(new Character(
            controller.getParty().get(2),
            "Highpr_1_wait.png", "Highpr_2_wait.png",
            140f, 124f, true
        ));

        monster = new Character(
            controller.getMonster(),
            "Dragon_idle_1.png", "Dragon_idle_2.png",
            850f, 134f, true
        );

        // 2-1. 드래곤 브레스 애니메이션 (Dragon_breath_1 -> Dragon_breath_2 순차 출력)
        dragonBreath1 = new Texture("Dragon_breath_1.png");
        dragonBreath2 = new Texture("Dragon_breath_2.png");
        TextureRegion bFrame1 = new TextureRegion(dragonBreath1);
        TextureRegion bFrame2 = new TextureRegion(dragonBreath2);
        bFrame1.flip(true, false);
        bFrame2.flip(true, false);

        dragonBreathAnimation = new Animation<>(0.4f, bFrame1, bFrame2);
        dragonBreathAnimation.setPlayMode(Animation.PlayMode.NORMAL);

        // 2-2. 파티원 피격 먼지 이펙트 애니메이션 (effect_dust_1 ~ 4 순차 출력)
        dustTextures = new Texture[4];
        TextureRegion[] dustFrames = new TextureRegion[4];
        
        for (int i = 0; i < 4; i++)
        {
            dustTextures[i] = new Texture("effect_dust_" + (i + 1) + ".png");
            dustFrames[i] = new TextureRegion(dustTextures[i]);
        }
        
        dustAnimation = new Animation<>(0.15f, dustFrames);
        dustAnimation.setPlayMode(Animation.PlayMode.NORMAL);

        // 3. 스킬 버튼 6개 생성 (좌측 하단 2칸 위치에 캐릭터별 2개씩 배치)
        skillButtons = new ArrayList<>();
        String[] skillFiles = {
            "warrior_skill_1.png", "warrior_skill_2.png",
            "mage_skill_1.png",    "mage_skill_2.png",
            "healer_skill_1.png",  "healer_skill_2.png"
        };
        String[] skillLabels = {
            "attack", "strengthDown",
            "attack", "fireball",
            "attack", "healing"
        };

        for (int i = 0; i < skillFiles.length; i++)
        {
            int skillNum = (i % 2) + 1;
            int slotPos = i % 2;
            float btnX = uiMargin + slotPos * (96 + skillGap);
            float btnY = uiMargin;
            skillButtons.add(new SkillButton(skillNum, skillLabels[i], skillFiles[i], btnX, btnY));
        }

        // 4. UI 이미지 로드
        playerIndicator = new Texture("player_indicator.png");
        mobIndicator = new Texture("mob_indicator.png");
        hpBar = new Texture("hp_bar.png");
        //mpBar = new Texture("mp_bar.png");
        barRegion = new TextureRegion(hpBar);

        // 시작 시 전사 턴으로 설정
        startPlayerTurn();
        
        //승패 출력
        font = new BitmapFont();
        font.getData().setScale(2f);
    }

    @Override
    public void show()
    {
        Gdx.input.setInputProcessor(new BattleInputListener(this));
    }

    // 현재 BattleState에 해당하는 캐릭터의 스킬 버튼 2개만 화면에 표시하게 함
    private void updateSkillButtonsVisibility()
    {
        for (int i = 0; i < skillButtons.size(); i++)
        {
            boolean visible = false;
            if (battleState == BattleState.WARRIOR_TURN && (i == 0 || i == 1)) {
                visible = true;
            } else if (battleState == BattleState.MAGE_TURN && (i == 2 || i == 3)) {
                visible = true;
            } else if (battleState == BattleState.HEALER_TURN && (i == 4 || i == 5)) {
                visible = true;
            }
            skillButtons.get(i).setEnabled(visible);
        }
    }

    // 플레이어 턴 시작부분
    private void startPlayerTurn()
    {
        advanceFromIndex(0);
    }

    // 전사 -> 법사 -> 힐러 순서로 턴 넘기고, 다 끝나면 몬스터 진행
    private void advanceFromIndex(int startIndex)
    {
        for (int i = startIndex; i < party.size(); i++)
        {
            if (party.get(i).getData().isAlive())
            {
                selectedIndex = i;
                if (i == 0) {
                    battleState = BattleState.WARRIOR_TURN;
                } else if (i == 1) {
                    battleState = BattleState.MAGE_TURN;
                } else {
                    battleState = BattleState.HEALER_TURN;
                }
                updateSkillButtonsVisibility();
                return;
            }
        }
        executeTurn();
    }

    @Override
    public void render(float delta)
    {
        float dt = Gdx.graphics.getDeltaTime();
        stateTime += dt;

        updateBattleState(dt);

        ScreenUtils.clear(0, 0, 0, 1);
        viewport.apply();
        game.batch.setProjectionMatrix(viewport.getCamera().combined);

        game.batch.begin();

        // 1. 배경
        game.batch.draw(background, 0, 0, 1280, 720);

        // 2. 몬스터 및 파티원 그리기
        if (battleState == BattleState.MONSTER_BREATH)
        {
            int frameIndex = dragonBreathAnimation.getKeyFrameIndex(actionTimer);
            TextureRegion breathFrame = dragonBreathAnimation.getKeyFrame(actionTimer, false);

            // 프레임별 X좌표 보정
            float baseOffset = -(breathFrame.getRegionWidth() - monster.getDrawWidth());
            float breath1OffsetX = baseOffset;
            float breath2OffsetX = baseOffset - 40f; // 뒤로 후퇴하는 픽셀만큼 빼서 앞으로 당김

            float adjustX = (frameIndex == 0) ? breath1OffsetX : breath2OffsetX;
            game.batch.draw(breathFrame, monster.getX() + adjustX, monster.getY());
        }
        else if (monster.getData().isAlive())
        {
            monster.draw(game.batch, stateTime, 1.0f);
        }

        for (Character member : party)
        {
            if (member.getData().isAlive())
            {
                member.draw(game.batch, stateTime, partyScale);
            }
        }

        // 3. 파티 히트 할 때 먼지 이펙트를 출력함
        if (battleState == BattleState.PARTY_HIT)
        {
            TextureRegion dustFrame = dustAnimation.getKeyFrame(actionTimer, false);
            for (Character member : party)
            {
                if (member.getData().isAlive()) {
                    float dustX = member.getX() + (member.getDrawWidth() - dustFrame.getRegionWidth()) / 2f;
                    float dustY = member.getY() + (member.getDrawHeight() - dustFrame.getRegionHeight()) / 2f;
                    game.batch.draw(dustFrame, dustX, dustY);
                }
            }
        }

        // 4. 성벽 그리기
        game.batch.draw(terrain, 0, 0, 1280, 181);

        // 5. 왼쪽 상단: 플레이어 인디케이터
        int barOffsetX = 122;
        int nameOffsetY = 85;
        int hpOffsetY = 51;
        int slotStepY = 108;

        int pX = uiMargin;
        int pY = 720 - playerIndicator.getHeight() - uiMargin;

        for (int i = 0; i < party.size(); i++)
        {
            GameCharacter data = party.get(i).getData();
            int slotY = pY + (2 - i) * slotStepY;

            float hpRatio = (float) data.getHealthPoint() / data.getMaxHealthPoint();
            //float mpRatio = data.isAlive() ? 1.0f : 0.0f;

            drawBar(hpBar, pX + barOffsetX, slotY + hpOffsetY, hpRatio);
            //drawBar(mpBar, pX + barOffsetX, slotY + mpOffsetY, mpRatio);
        }
        game.batch.draw(playerIndicator, pX, pY);
        
        // HP 숫자 출력
        for (int i = 0; i < party.size(); i++)
        {
            GameCharacter data = party.get(i).getData();
            int slotY = pY + (2 - i) * slotStepY;

            // 위쪽 공간: 캐릭터 이름
            drawNameText(
                data,
                pX + barOffsetX,
                slotY + nameOffsetY
            );

            // 아래쪽 공간: 현재 HP / 최대 HP
            drawHealthText(
                data,
                pX + barOffsetX,
                slotY + hpOffsetY
            );
        }

        // 6. 오른쪽 상단: 몬스터 인디케이터
        int mX = 1280 - mobIndicator.getWidth() - uiMargin;
        int mY = 720 - mobIndicator.getHeight() - uiMargin;

        GameCharacter mobData = monster.getData();

        float mobHpRatio = (float) mobData.getHealthPoint()
                         / mobData.getMaxHealthPoint();

        // 아래쪽 공간: HP 게이지
        drawBar(hpBar, mX + 122, mY + 49, mobHpRatio);

        // 인디케이터 테두리 출력
        game.batch.draw(mobIndicator, mX, mY);

        // 위쪽 공간: 몬스터 이름
        drawNameText(mobData, mX + 122, mY + 83);

        // 아래쪽 공간: HP 숫자
        drawHealthText(mobData, mX + 122, mY + 49);
        
        // 7. 왼쪽 하단: 현재 턴 스킬 버튼 2개 그리기
        for (SkillButton button : skillButtons)
        {
            button.draw(game.batch);
        }
        drawSkillDescription();
        
        // 8. 현재 턴 번호 출력
        font.draw(
            game.batch,
            "Turn : " + controller.getTurn(),
            570f, 680f
        );

        // 9. 전투 결과 출력
        if (battleState == BattleState.VICTORY)
        {
            font.draw(game.batch, "VICTORY!", 560f, 400f);
        }
        else if (battleState == BattleState.DEFEAT)
        {
            font.draw(game.batch, "DEFEAT!", 560f, 400f);
        }
        
        game.batch.end();
    }
    
    //스킬 이름 및 설명 출력 
    private void drawSkillDescription()
    {
        Vector2 mousePos = viewport.unproject(
            new Vector2(Gdx.input.getX(), Gdx.input.getY())
        );

        for (SkillButton button : skillButtons)
        {
            if (!button.contains(mousePos.x, mousePos.y))
            {
                continue;
            }

            String name = "";
            String description = "";

            switch (button.getLabel())
            {
                case "attack":
                    name = "Attack";
                    description = "Deals 0 ~ 100 damage to the enemy.";
                    break;

                case "strengthDown":
                    name = "Strength Down";
                    description = "Reduces enemy attack power by 5.\n"
                                + "Lasts for one turn.";
                    break;

                case "fireball":
                    name = "Fireball";
                    description = "Deals 0 ~ 100 random damage to the enemy.";
                    break;

                case "healing":
                    name = "Healing";
                    description = "Restores 40 HP to the living ally\n"
                                + "with the lowest HP.";
                    break;

                default:
                    return;
            }
            
//			한국어 지원 안되므로 보류            
//            switch (button.getLabel())
//            {
//                case "attack":
//                    name = "Attack";
//                    description = "적에게 피해를 줍니다.";
//                    break;
//
//                case "strengthDown":
//                    name = "Strength Down";
//                    description = "적의 공격력을 한 턴동안 \n"
//                                + "5만큼 감소.";
//                    break;
//
//                case "fireball":
//                    name = "Fireball";
//                    description = "적에게 0 ~ 100의 랜덤한 피해.";
//                    break;
//
//                case "healing":
//                    name = "Healing";
//                    description = "가장 hp가 낮은 아군의 hp를 \n"
//                                + "40 회복.";
//                    break;
//
//                default:
//                    return;
//            }

            font.getData().setScale(2f);
            font.setColor(Color.GOLD);
            font.draw(game.batch, name, 800f, 145f);

            font.getData().setScale(1.5f);
            font.setColor(Color.WHITE);
            font.draw(game.batch, description, 800f, 105f);

            font.getData().setScale(2f);

            break;
        }
    }

    // 브레스 및 피격 이펙트 애니메이션 재생 완료에 맞춰 다음 BattleState로 전환
    private void updateBattleState(float dt) {
        if (battleState == BattleState.MONSTER_BREATH)
        {
            actionTimer += dt;
            if (dragonBreathAnimation.isAnimationFinished(actionTimer))
            {
                actionTimer = 0f;
                battleState = BattleState.PARTY_HIT;
            }
        }
        else if (battleState == BattleState.PARTY_HIT)
        {
            actionTimer += dt;
            if (dustAnimation.isAnimationFinished(actionTimer))
            {
                checkBattleResult();
            }
        }
    }

    public void onTouchDown(int screenX, int screenY)
    {
        Vector2 worldPos = viewport.unproject(new Vector2(screenX, screenY));
        handleClick(worldPos.x, worldPos.y);
    }

    public void handleClick(float x, float y)
    {
        if (battleState != BattleState.WARRIOR_TURN &&
            battleState != BattleState.MAGE_TURN &&
            battleState != BattleState.HEALER_TURN)
        {
            return;
        }

        for (SkillButton button : skillButtons)
        {
            if (button.contains(x, y))
            {
                button.onClick();

                controller.selectSkill(
                    selectedIndex,
                    button.getSkillNumber()
                );

                advanceFromIndex(selectedIndex + 1);
                break;
            }
        }
    }

    // 스킬 선택이 완료되면 버튼을 숨기고 몬스터의 브레스 페이즈로 전환
    public void executeTurn()
    {
        if (!controller.isAllSkillsSelected())
        {
            return;
        }

        controller.executeTurn();

        // 몬스터가 사망했다면 반격하지 않음
        if (controller.isVictory())
        {
            checkBattleResult();
            return;
        }

        actionTimer = 0f;
        battleState = BattleState.MONSTER_BREATH;

        updateSkillButtonsVisibility();
    }

    // 연출 종료 후 다음 턴의 시작=전사 턴으로 복귀
    public void checkBattleResult()
    {
        if (controller.isVictory())
        {
            battleState = BattleState.VICTORY;
        }
        else if (controller.isDefeat())
        {
            battleState = BattleState.DEFEAT;
        }
        else
        {
            startPlayerTurn();
        }

        updateSkillButtonsVisibility();
    }

    private void drawBar(Texture bar, int x, int y, float ratio)
    {
        float clamped = MathUtils.clamp(ratio, 0f, 1f);
        int cropW = Math.round(bar.getWidth() * clamped);

        if (cropW <= 0) return;

        barRegion.setTexture(bar);
        barRegion.setRegion(0, 0, cropW, bar.getHeight());

        game.batch.draw(barRegion, x, y);
    }
    
    //hp에 text로 현재체력/최대체력 표시
    private void drawHealthText(GameCharacter data, float x, float y)
    {
        String hpText = data.getHealthPoint()
                      + " / "
                      + data.getMaxHealthPoint();

        font.getData().setScale(1f);
        font.setColor(Color.WHITE);

        layout.setText(font, hpText);

        float barWidth = hpBar.getWidth();
        float barHeight = hpBar.getHeight();

        float textX = x + (barWidth - layout.width) / 2f;
        float textY = y + (barHeight + layout.height) / 2f;

        font.draw(game.batch, hpText, textX, textY);

        font.getData().setScale(2f);
    }
    
    private void drawNameText(GameCharacter data, float x, float y)
    {
        String name = data.getName();

        font.getData().setScale(1f);
        font.setColor(Color.WHITE);

        layout.setText(font, name);

        float barWidth = hpBar.getWidth();
        float barHeight = hpBar.getHeight();

        float textX = x + (barWidth - layout.width) / 2f;
        float textY = y + (barHeight + layout.height) / 2f;

        font.draw(game.batch, name, textX, textY);
    }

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
        terrain.dispose();
        monster.dispose();
        dragonBreath1.dispose();
        dragonBreath2.dispose();

        for (Texture dust : dustTextures)
        {
            if (dust != null) {
                dust.dispose();
            }
        }
        for (Character member : party)
        {
            member.dispose();
        }
        for (SkillButton button : skillButtons)
        {
            button.dispose();
        }

        playerIndicator.dispose();
        mobIndicator.dispose();
        hpBar.dispose();
        //mpBar.dispose();
        if (icons != null) {
            icons.dispose();
        }
        font.dispose();
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
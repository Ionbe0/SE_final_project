package io.github.some_example_name;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

// 본 게임은 이 배틀 스크린 화면에 다른 객체들을 띄우는 식으로 진행
// 하나의 스테이지를 만들고 내부 몬스터나 캐릭터 등을 바꾸는 것만으로도
// 여러가지 기능 확장이 가능할 것이라 여겼기 때문
public class BattleScreen implements Screen
{
    // 전투 진행 상태 열거형
	// 에뉴멀레이블로 관리하면 각 case마다 참조시켜서 관리하기가 편하당
	// 응용하면 switch-case 구문절을 이용해서
	// 에뉴멀레이블을 참조하면 case 1. 에서는 에뉴멀레이블의 1번인 워리어 턴이 되므로
	// 각 case별로 따로따로 여러가지 상황을 만드는 것도 가능할 것 같아 이런 방향으로 구현했음
    public enum BattleState
    {
        WARRIOR_TURN,   // 전사 스킬 선택
        MAGE_TURN,      // 마법사 스킬 선택
        HEALER_TURN,    // 힐러 스킬 선택
        WARRIOR_ACTION, // 전사 행동 개별 실행
        MAGE_ACTION,    // 마법사 행동 개별 실행
        HEALER_ACTION,  // 힐러 행동 개별 실행
        MONSTER_BREATH, // 드래곤 공격(단일 스톰프 / 광역 브레스) 애니메이션 재생
        PARTY_HIT,      // 피격 대상 먼지 이펙트 애니메이션 재생
        VICTORY,        // 승리
        DEFEAT          // 패배
    }

    private final Main game;
    private final Viewport viewport;
    private final BattleController controller;

    // 배경 및 지형 리소스
    private Texture background;
    private Texture terrain;
    private BitmapFont font;

    // 핵심 객체 리스트
    private List<Character> party;
    private Character monster;
    private List<SkillButton> skillButtons;
    private int selectedIndex;
    private int actingIndex;
    private BattleState battleState;

    // 몬스터 패턴에 매칭하는 애니메이션
    // 광역기인 브레스는 skill == 2, 단일인 땅 찍기는 skill == 1
    // 이거 밑에 잘 적혀있음
    private Texture dragonBreath1;
    private Texture dragonBreath2;
    private Animation<TextureRegion> dragonBreathAnimation;

    private Texture dragonStomp1;
    private Texture dragonStomp2;
    private Animation<TextureRegion> dragonStompAnimation;

    // 피격 먼지 이펙트 애니메이션
    private Texture[] dustTextures;
    private Animation<TextureRegion> dustAnimation;
    private final Set<Character> damagedTargets = new HashSet<>();

    // UI 인디케이터 및 게이지 바 리소스
    // 원래 마나 넣을려고 했는데 백엔드랑 상의한 결과 제외하기로 함
    private Texture playerIndicator;
    private Texture mobIndicator;
    private Texture hpBar;
    // private Texture mpBar;
    private Texture icons;
    private TextureRegion barRegion;

    // 배치 상수 및 타이머
    private final float groundY = 114f;
    private final float partyScale = 0.6f;
    private final int uiMargin = 20;
    private final int skillGap = 12;

    private float stateTime = 0f;
    private float actionTimer = 0f;
    private int savedMonsterStrength = 50;
    
    // 대신 사라진 마나 자리에 체력을 놓고
    // 그 자리에 이름이랑 체력 수치표기 등을 할 생각임
    private final GlyphLayout layout = new GlyphLayout();

    // 배틀 스크린 주 진입점
    public BattleScreen(Main game)
    {
        this.game = game;
        this.viewport = new FitViewport(1280, 720);
        this.controller = new BattleController();

        // 배경 - 지형 순서대로 그려서 지형이 파묻히지 않게 꺼내줌
        // 그 뒤에 비트맵 폰트
        // 얘는 스킬 툴팁 출력에 사용할 생각
        background = AssetLoader.loadTexture("background.png", 1280, 720);
        terrain = AssetLoader.loadTexture("terrain.png", 1280, 181);
        font = new BitmapFont();

        // 우선 파티 초기화 (_1_wait, _2_wait, _3_attack, _4_death, _profile 경로 각각 지정)
        // 캐릭터를 리스트에 추가하면서 각 그래픽 에셋을 참조하도록 실행
        List<GameCharacter> backendParty = controller.getParty();
        party = new ArrayList<>();
        party.add(new Character(
            backendParty.get(0),
            "harmonia_1_wait.png", "harmonia_2_wait.png",
            "harmonia_3_attack.png", "harmonia_4_death.png",
            "harmonia_profile.png",
            280f, groundY, true
        ));
        party.add(new Character(
            backendParty.get(1),
            "Heretic_1_wait.png", "Heretic_2_wait.png",
            "Heretic_3_attack.png", "Heretic_4_death.png",
            "heretic_profile.png",
            210f, groundY, true
        ));
        party.add(new Character(
            backendParty.get(2),
            "Highpr_1_wait.png", "Highpr_2_wait.png",
            "Highpr_3_attack.png", "Highpr_4_death.png",
            "highpr_profile.png",
            140f, 124f, true
        ));

        // 이건 몬스터 초기화
        // 몬스터는 단일 개체라 일단 리스트에 넣지 않고 그대로 객체로 불러옴
        // 기본적으로는 대기 자세 애니메이션 2종과 프로필 이미지
        monster = new Character(
            controller.getMonster(),
            "Dragon_idle_1.png", "Dragon_idle_2.png", "dragon_profile.png",
            850f, 134f, true
        );

        // 드래곤 광역 브레스 애니메이션
        // 에셋로더를 이용해 예외를 받아내면서 불러옴
        // 또한 기괴하게 위치가 바뀌는 것을 우려하여 위치를 좌표로 고정
        dragonBreath1 = AssetLoader.loadTexture("Dragon_breath_1.png", 300, 240);
        dragonBreath2 = AssetLoader.loadTexture("Dragon_breath_2.png", 300, 240);
        TextureRegion bFrame1 = new TextureRegion(dragonBreath1);
        TextureRegion bFrame2 = new TextureRegion(dragonBreath2);
        bFrame1.flip(true, false);
        bFrame2.flip(true, false);

        dragonBreathAnimation = new Animation<>(0.4f, bFrame1, bFrame2);
        dragonBreathAnimation.setPlayMode(Animation.PlayMode.NORMAL);

        // 이쪽은 땅 찍기 애니에미션
        // 로직은 브레스랑 똑같습니다
        // 이것 자체는 에셋 로드 말고는 기능이 없지만... 밑에서 얘네를 호출하는 방식으로 그려낼 것
        dragonStomp1 = AssetLoader.loadTexture("Dragon_stomp_1.png", 300, 240);
        dragonStomp2 = AssetLoader.loadTexture("Dragon_stomp_2.png", 300, 240);
        TextureRegion sFrame1 = new TextureRegion(dragonStomp1);
        TextureRegion sFrame2 = new TextureRegion(dragonStomp2);
        sFrame1.flip(true, false);
        sFrame2.flip(true, false);

        dragonStompAnimation = new Animation<>(0.4f, sFrame1, sFrame2);
        dragonStompAnimation.setPlayMode(Animation.PlayMode.NORMAL);

        // 피격 먼지 이펙트 애니메이션
        // 맞으면 그 대상한테 먼지 흩날리게 함
        dustTextures = new Texture[4];
        TextureRegion[] dustFrames = new TextureRegion[4];
        for (int i = 0; i < 4; i++)
        {
        	// 에셋을 _1, _2, _3, _4로 관리하기 때문에 그냥 for 구문절로 순회시키면 편하게 호출 가능함
            dustTextures[i] = AssetLoader.loadTexture("effect_dust_" + (i + 1) + ".png", 64, 64);
            dustFrames[i] = new TextureRegion(dustTextures[i]);
        }
        dustAnimation = new Animation<>(0.15f, dustFrames);
        dustAnimation.setPlayMode(Animation.PlayMode.NORMAL);

        // 스킬 버튼 6개 생성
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

        // 스킬 아이콘 위치 오프셋
        for (int i = 0; i < skillFiles.length; i++)
        {
            int skillNum = (i % 2) + 1;
            int slotPos = i % 2;
            float btnX = uiMargin + slotPos * (96 + skillGap);
            float btnY = uiMargin;
            skillButtons.add(new SkillButton(skillNum, skillLabels[i], skillFiles[i], btnX, btnY));
        }

        // UI 이미지 로드
        // 유저 인디케이터, 몹 인디케이터, 그리고 체력바를 불러올거임
        playerIndicator = AssetLoader.loadTexture("player_indicator.png", 340, 324);
        mobIndicator = AssetLoader.loadTexture("mob_indicator.png", 340, 108);
        hpBar = AssetLoader.loadTexture("hp_bar.png", 200, 16);
        // mpBar = AssetLoader.loadTexture("mp_bar.png", 200, 16);
        barRegion = new TextureRegion(hpBar);
        	
        startPlayerTurn();
    }

    @Override
    public void show()
    {
        Gdx.input.setInputProcessor(new BattleInputListener(this));
    }

    // 각 턴 순회마다 스킬창에 나타나는 아이콘
    // 오브젝트 풀링 느낌으로 미리 리스트에 넣어둔 스킬 아이콘을
    // 부울 값인 visible을 이용해 '보인다, 보이지 않게 한다' 형식으로 구현
    // 이렇게 하면 일일히 스킬 아이콘 연산을 수행하지 않을 수 있음
    // 실제 게임 개발에서도 다량의 몬스터 등을 불러올 때 사용하는 기법으로 알고 있습니다
    private void updateSkillButtonsVisibility()
    {
        for (int i = 0; i < skillButtons.size(); i++)
        {
            boolean visible = false;
            if (battleState == BattleState.WARRIOR_TURN && (i == 0 || i == 1))
            {
                visible = true;
            }
            else if (battleState == BattleState.MAGE_TURN && (i == 2 || i == 3))
            {
                visible = true;
            }
            else if (battleState == BattleState.HEALER_TURN && (i == 4 || i == 5))
            {
                visible = true;
            }
            skillButtons.get(i).setEnabled(visible);
        }
    }

    // 플레이어 턴
    private void startPlayerTurn()
    {
        for (Character member : party)
        {
            member.getData().setSkill(0);
            member.setActionOffsetX(0f);
            member.setAttacking(false);
        }
        controller.getMonster().setSkill(0);
        
        controller.startTurn();
        advanceSelectionFromIndex(0);
    }

    // 에뉴멀레이블을 참조해서 턴 상태를 조절함
    private void advanceSelectionFromIndex(int startIndex)
    {
        for (int i = startIndex; i < party.size(); i++)
        {
            if (party.get(i).getData().isAlive())
            {
                selectedIndex = i;
                if (i == 0)
                {
                    battleState = BattleState.WARRIOR_TURN;
                }
                else if (i == 1)
                {
                    battleState = BattleState.MAGE_TURN;
                }
                else
                {
                    battleState = BattleState.HEALER_TURN;
                }
                updateSkillButtonsVisibility();
                return;
            }
        }
        executeTurn();
    }

    // 실질적으로 화면에 다 그려내는 부분
    @Override
    public void render(float delta)
    {
        float dt = Gdx.graphics.getDeltaTime();
        stateTime += dt;

        updateBattleState(dt);

        if (battleState == BattleState.VICTORY || battleState == BattleState.DEFEAT)
        {
            return;
        }

        ScreenUtils.clear(0, 0, 0, 1);
        viewport.apply();
        game.batch.setProjectionMatrix(viewport.getCamera().combined);

        game.batch.begin();

        // 일단 배경에 불타는 성 불러오기
        game.batch.draw(background, 0, 0, 1280, 720);

        // 몬스터 그리기
        if (battleState == BattleState.MONSTER_BREATH)
        {
        	// isAOE값에 따라 브레스 또는 스톰프를 호출함
        	// isAOE값은 무작위 난수로 결정하기로 상의했습니다
            boolean isAOE = (controller.getMonster().getSkill() == 2);
            Animation<TextureRegion> currentMonsterAnim = isAOE ? dragonBreathAnimation : dragonStompAnimation;

            int frameIndex = currentMonsterAnim.getKeyFrameIndex(actionTimer);
            TextureRegion attackFrame = currentMonsterAnim.getKeyFrame(actionTimer, false);

            float baseOffset = -(attackFrame.getRegionWidth() - monster.getDrawWidth());
            float adjustX = (isAOE && frameIndex == 1) ? (baseOffset - 40f) : baseOffset;
            game.batch.draw(attackFrame, monster.getX() + adjustX, monster.getY());
        }
        else
        {
            monster.draw(game.batch, stateTime, 1.0f);
        }

        // 파티원 그림
        for (Character member : party)
        {
        	if (controller.isTargeted(member.getData()))
            {
                game.batch.setColor(1f, 0.4f, 0.4f, 1f);
            }
            else
            {
                game.batch.setColor(Color.WHITE);
            }

            member.draw(game.batch, stateTime, partyScale);

            game.batch.setColor(Color.WHITE);
        }

        // 피격 시 먼지 이펙트 출력하는 거 호출
        if (battleState == BattleState.PARTY_HIT)
        {
            TextureRegion dustFrame = dustAnimation.getKeyFrame(actionTimer, false);
            for (Character member : damagedTargets)
            {
                float dustX = member.getX() + (member.getDrawWidth() - dustFrame.getRegionWidth()) / 2f;
                float dustY = member.getY() + (member.getDrawHeight() - dustFrame.getRegionHeight()) / 2f;
                game.batch.draw(dustFrame, dustX, dustY);
            }
        }

        // 성벽(지형임)
        game.batch.draw(terrain, 0, 0, 1280, 181);

        // 플레이어 체력 인디케이터 이미지 위치 오프셋
        int barOffsetX = 122;
        int nameOffsetY = 85;
        int hpOffsetY = 51;
        // int mpOffsetY = 51;
        int slotStepY = 108;
        
        // 플레이어 프로필 이미지 위치 오프셋
        int profileOffsetX = 13;
        int profileOffsetY = 10;
        int profileSize = 96;

        int pX = uiMargin;
        int pY = 720 - playerIndicator.getHeight() - uiMargin;

        // 백엔드가 마나를 없애자고 제안해서 제거한 뒤
        // 거기에 이름이랑 체력값 등을 불러옵니다
        for (int i = 0; i < party.size(); i++)
        {
            Character member = party.get(i);
            GameCharacter data = member.getData();
            int slotY = pY + (2 - i) * slotStepY;

            game.batch.draw(
                member.getProfileTexture(),
                pX + profileOffsetX, slotY + profileOffsetY,
                profileSize, profileSize
            );

            float hpRatio = (float) data.getHealthPoint() / data.getMaxHealthPoint();
            drawBar(hpBar, pX + barOffsetX, slotY + hpOffsetY, hpRatio);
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

        // 오른쪽 상단에 몬스터 인디케이터 그려넣기
        // 초상화는 그냥 인간화 했다는 느낌으로 그려봄
        int mX = 1280 - mobIndicator.getWidth() - uiMargin;
        int mY = 720 - mobIndicator.getHeight() - uiMargin;
        game.batch.draw(monster.getProfileTexture(), mX + profileOffsetX, mY + profileOffsetY, profileSize, profileSize);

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

        // 왼쪽 하단에 스킬 버튼 그리기
        for (SkillButton button : skillButtons)
        {
            button.draw(game.batch);
        }
        
        // 스킬 툴팁 호출
        drawSkillDescription();

        game.batch.end();
    }

    // =============================================
    // ========== 여기부터 실제 전투 흐름 기능들 ==========
    // =============================================
    private void updateBattleState(float dt)
    {
    	// 각각의 상태를 적용해서 행동에 딜레이를 줌
    	// 순서대로 행동하는 것처럼 보이도록 적용
    	// 워리어, 메이지, 힐러는 각 다른 액션 에뉴멀레이블을 가지게 해서
        if (battleState == BattleState.WARRIOR_ACTION ||
            battleState == BattleState.MAGE_ACTION ||
            battleState == BattleState.HEALER_ACTION)
        {

        	// 타이머에 델타값 더해가면서 차례로 캐릭마다 각각 진행
            actionTimer += dt;
            if (actionTimer >= 0.65f)
            {
                Character actor = party.get(actingIndex);
                actor.setActionOffsetX(0f);
                actor.setAttacking(false);

                // 어 이겼나?
                // 그럼 승리화면으로
                if (controller.isVictory())
                {
                    checkBattleResult();
                    return;
                }

                startPartyActionFromIndex(actingIndex + 1);
            }
        }
        // 두 번째는 몬스터의 브레스 상황
        // 동일하게 기본 타이머에 딜레이 줘서 순차 재생
        else if (battleState == BattleState.MONSTER_BREATH)
        {
            actionTimer += dt;
            boolean isAOE = (controller.getMonster().getSkill() == 2);
            Animation<TextureRegion> currentMonsterAnim = isAOE ? dragonBreathAnimation : dragonStompAnimation;

            if (currentMonsterAnim.isAnimationFinished(actionTimer))
            {
                executeMonsterAttackAndRecordTargets();
                actionTimer = 0f;
                battleState = BattleState.PARTY_HIT;
            }
        }
        else if (battleState == BattleState.PARTY_HIT)
        {
            actionTimer += dt;
            if (dustAnimation.isAnimationFinished(actionTimer))
            {
                damagedTargets.clear();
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
                controller.selectSkill(selectedIndex, button.getSkillNumber());
                advanceSelectionFromIndex(selectedIndex + 1);
                break;
            }
        }
    }

    public void executeTurn()
    {
        updateSkillButtonsVisibility();
        savedMonsterStrength = controller.getMonster().getStrength();
        startPartyActionFromIndex(0);
    }

    private void startPartyActionFromIndex(int startIndex)
    {
        Monster backendMonster = controller.getMonster();

        for (int i = startIndex; i < party.size(); i++)
        {
            Character actor = party.get(i);
            GameCharacter actorData = actor.getData();

            if (actorData.isAlive() && backendMonster.isAlive() && actorData.getSkill() != 0) {
                actingIndex = i;
                actionTimer = 0f;
                actor.setActionOffsetX(35f);
                actor.setAttacking(true);

                if (i == 0)
                {
                    battleState = BattleState.WARRIOR_ACTION;
                }
                else if (i == 1)
                {
                    battleState = BattleState.MAGE_ACTION;
                }
                else
                {
                    battleState = BattleState.HEALER_ACTION;
                }

                actorData.usedSkill(controller.getParty(), backendMonster);
                return;
            }
        }

        if (controller.isVictory())
        {
            checkBattleResult();
        }
        else
        {
            actionTimer = 0f;
            battleState = BattleState.MONSTER_BREATH;
        }
    }

    private void executeMonsterAttackAndRecordTargets()
    {
        Monster backendMonster = controller.getMonster();
        int[] beforeHp = new int[party.size()];
        for (int i = 0; i < party.size(); i++)
        {
            beforeHp[i] = party.get(i).getData().getHealthPoint();
        }

        try
        {
            backendMonster.usedSkill(controller.getParty());
        }
        finally
        {
            backendMonster.setStrength(savedMonsterStrength);
        }

        damagedTargets.clear();
        for (int i = 0; i < party.size(); i++)
        {
            if (party.get(i).getData().getHealthPoint() < beforeHp[i])
            {
                damagedTargets.add(party.get(i));
            }
        }
    }

    public void checkBattleResult()
    {
        if (controller.isVictory())
        {
            battleState = BattleState.VICTORY;
            dispose();
            game.setScreen(new BattleResultScreen(game, true));
            return;
        }

        if (controller.isDefeat())
        {
            battleState = BattleState.DEFEAT;
            dispose();
            game.setScreen(new BattleResultScreen(game, false));
        }
        else
        {
            startPlayerTurn();
        }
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
            
//			한국어 지원이 안 되므로 보류하였음           
//          switch (button.getLabel())
//          {
//              case "attack":
//                  name = "Attack";
//                  description = "적에게 피해를 줍니다.";
//                  break;
//
//              case "strengthDown":
//                  name = "Strength Down";
//                  description = "적의 공격력을 한 턴동안 \n"
//                              + "5만큼 감소.";
//                  break;
//
//              case "fireball":
//                  name = "Fireball";
//                  description = "적에게 0 ~ 100의 랜덤한 피해.";
//                  break;
//
//              case "healing":
//                  name = "Healing";
//                  description = "가장 hp가 낮은 아군의 hp를 \n"
//                              + "40 회복.";
//                  break;
//
//              default:
//                  return;
//          }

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
    
    // 각 객체마다 이름 적기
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

    // 종료 시 메모리 해제
    @Override
    public void dispose()
    {
        background.dispose();
        terrain.dispose();
        monster.dispose();
        dragonBreath1.dispose();
        dragonBreath2.dispose();
        dragonStomp1.dispose();
        dragonStomp2.dispose();

        for (Texture dust : dustTextures)
        {
            if (dust != null)
            {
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
        // mpBar.dispose();
        if (icons != null)
        {
            icons.dispose();
        }
        if (font != null)
        {
            font.dispose();
        }
        
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
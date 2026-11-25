import com.badlogic.gdx.utils.Align;
import sk.sivak.eldritchhorror.core.view.utils.BackgroundUtils;
import sk.sivak.eldritchhorror.core.view.components.combat.FireballImage;
import sk.sivak.eldritchhorror.core.constants.monster.SkeletonMonster;
import sk.sivak.eldritchhorror.core.view.map.monster.MonsterUtils;
import sk.sivak.eldritchhorror.core.view.monster.MonsterViewImpl;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Audio;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import rx.Subscription;
import sk.sivak.eldritchhorror.core.constants.TokenCardInfo;
import sk.sivak.eldritchhorror.core.constants.combat.CombatOverviewTableData;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.view.components.combat.CombatOverviewTable;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.test.UsableAsset;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.utils.ScreenUtils;
import com.kotcrab.vis.ui.VisUI;
import sk.sivak.eldritchhorror.core.constants.test.DiceRoll;
import sk.sivak.eldritchhorror.core.constants.MysteryCardInfo;
import sk.sivak.eldritchhorror.core.view.components.diceroller.*;
import sk.sivak.eldritchhorror.core.view.components.combat.Fireball;
import sk.sivak.eldritchhorror.core.view.components.combat.TokenInFrame;
import sk.sivak.eldritchhorror.core.view.components.combat.TokenInFrameBar;
import sk.sivak.eldritchhorror.core.view.components.combat.MonsterCombatTable;
import sk.sivak.eldritchhorror.core.view.components.combat.ScreenHitEffect;
import sk.sivak.eldritchhorror.core.constants.combat.MonsterCombatTableData;
import sk.sivak.eldritchhorror.core.view.test.TestTableStack;
import sk.sivak.eldritchhorror.core.view.test.TestResultTable;
import rx.Completable;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.components.sheet.mystery.MysteryCard;
import sk.sivak.eldritchhorror.core.view.components.table.LabelTable;
import sk.sivak.eldritchhorror.core.view.game.InfoStage;
import sk.sivak.eldritchhorror.core.view.game.MapStage;
import sk.sivak.eldritchhorror.core.view.map.monster.MonsterImage;
import com.badlogic.gdx.graphics.Texture;
import sk.sivak.eldritchhorror.core.view.map.investigator.InvestigatorImage;
import sk.sivak.eldritchhorror.core.view.map.investigator.InvestigatorUtils;
import com.badlogic.gdx.graphics.OrthographicCamera;
import sk.sivak.eldritchhorror.core.view.test.TestViewImpl;
import sk.sivak.eldritchhorror.core.view.utils.ButtonBuilder;
import sk.sivak.eldritchhorror.core.view.utils.FastForwardAction;
import sk.sivak.eldritchhorror.core.view.utils.UiText;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Real Scene2D rendering and animation checks; does not load or alter a saved game. */
public class PromptPreview extends ApplicationAdapter {
    private Stage stage;
    private static boolean combatDisplayOnly;
    private static boolean mapReportsOnly;
    private static boolean noticesOnly;
    private static boolean combatResultsOnly;
    private static boolean testSetupOnly;
    private static boolean gatePulseOnly;
    private final List<Float> gatePulseVolumes = new ArrayList<>();

    public static void main(String[] args) {
        combatDisplayOnly = Arrays.asList(args).contains("--combat-display");
        mapReportsOnly = Arrays.asList(args).contains("--map-reports");
        combatResultsOnly = Arrays.asList(args).contains("--combat-results");
        noticesOnly = Arrays.asList(args).contains("--notices");
        testSetupOnly = Arrays.asList(args).contains("--test-setup");
        gatePulseOnly = Arrays.asList(args).contains("--gate-pulse");
        LwjglApplicationConfiguration.disableAudio = true;
        LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
        config.width = 960; config.height = 540; config.x = -10000; config.y = -10000;
        config.forceExit = false;
        new LwjglApplication(new PromptPreview(), config);
    }

    @Override public void create() {
        try {
            Sound silent = (Sound) Proxy.newProxyInstance(Sound.class.getClassLoader(),
                    new Class<?>[]{Sound.class}, (proxy, method, args) -> {
                        if (method.getName().equals("hashCode")) return System.identityHashCode(proxy);
                        if (method.getName().equals("equals")) return proxy == args[0];
                        return method.getReturnType() == long.class ? 0L : null;
                    });
            Gdx.audio = (Audio) Proxy.newProxyInstance(Audio.class.getClassLoader(),
                    new Class<?>[]{Audio.class}, (proxy, method, args) -> {
                        if (gatePulseOnly && method.getName().equals("newSound") && args[0].toString().endsWith("gate_pulse.wav")) {
                            return Proxy.newProxyInstance(Sound.class.getClassLoader(), new Class[]{Sound.class}, (p,m,a) -> {
                                if (m.getName().equals("play")) gatePulseVolumes.add((Float) a[0]);
                                return m.getReturnType() == long.class ? 0L : null;
                            });
                        }
                        return silent;
                    });
            VisUI.load();
            stage = InfoStage.getStageSafe();
            if (gatePulseOnly) { previewGatePulse(); return; }
            if (testSetupOnly) {
                previewTestSetup();
                System.out.println("PASS: readable test cards, scroll access and HUD bounds");
                return;
            }
            if (combatResultsOnly) {
                Stage backdropStage = new Stage(stage.getViewport(), stage.getBatch());
                Actor backdrop = new BackgroundUtils(backdropStage, null).toBackground(CustomAssetManager.ENCOUNTER_COMBAT);
                stage.getRoot().addActorAt(0, backdrop);
                backdropStage.dispose();
                for (boolean fast : new boolean[]{false, true}) {
                    checkDice(fast);
                    checkCombatDamage(0, fast, false);
                    checkCombatDamage(1, fast, false);
                }
                previewMonsterAttack();
                return;
            }
            if (noticesOnly) {
                previewNotices();
                checkMystery();
                checkDice(false);
                checkDice(true);
                System.out.println("PASS: notice wrapping, portrait/icon bounds, answers, prompt restoration, mystery spacing and rerolls");
                return;
            }
            if (mapReportsOnly) {
                previewMapReports();
                return;
            }
            if (combatDisplayOnly) {
                previewCombatPanel();
                previewMonsterHealthHit();
                previewMonsterAttack();
                previewSurplusSuccesses();
                previewMonsterAttackOnStand();
                previewEpicMonsterAndPhases();
                System.out.println("PASS: ordinary and epic combat displays, phase highlighting and cleanup");
                return;
            }
            checkMystery();
            checkDice(false);
            checkDice(true);
            for (boolean fast : new boolean[]{false, true}) {
                checkCombatDamage(0, fast, false);
                checkCombatDamage(1, fast, false);
            }
            checkCombatDamage(0, false, true);
            previewCombatTokens();
            previewCombatPanel();
            previewTestSetup();
            previewMonsterHealthHit();
            previewMonsterAttack();
            previewMonsterAttackOnStand();
        previewCombatInterruption();
        previewSurplusSuccesses();
            previewEpicMonsterAndPhases();
            previewMapMonsterWalk();
            previewCombatOverview();
            System.out.println("PASS: mystery prompt bounds/restoration; dice reroll completion, prompt visibility and cleanup at normal/fast-forward speed");
        } catch (Throwable failure) {
            failure.printStackTrace();
            System.exit(1);
        } finally {
            Gdx.app.exit();
        }
    }

    private void previewGatePulse() throws Exception {
        CustomAssetManager.getSound("sounds/gate_pulse.wav");
        OrthographicCamera camera = (OrthographicCamera) stage.getCamera();
        camera.position.set(0, 0, 0);
        camera.zoom = 1f;
        sk.sivak.eldritchhorror.core.view.map.gate.NewGateAnimatedImage gate =
                new sk.sivak.eldritchhorror.core.view.map.gate.NewGateAnimatedImage(
                        sk.sivak.eldritchhorror.core.constants.gate.GateColor.BLUE,
                        sk.sivak.eldritchhorror.core.constants.omen.OmenColor.BLUE);
        gate.setSize(135, 135);
        gate.setPosition(-67.5f, -67.5f);
        gate.setPulseSoundEnabled(true);
        stage.addActor(gate);
        gate.act(1f / 60);
        require(gatePulseVolumes.size() == 1, "pulse onset did not play once");
        float near = gatePulseVolumes.get(0);
        for (int i = 0; i < 45; i++) gate.act(1f / 60);
        require(gatePulseVolumes.size() == 1, "sound repeated during the same pulse");
        camera.zoom = 2f;
        for (int i = 0; i < 50; i++) gate.act(1f / 60);
        require(gatePulseVolumes.size() == 2 && gatePulseVolumes.get(1) < near, "next pulse ignored camera zoom");
        camera.zoom = 1f;
        camera.position.x = 700;
        for (int i = 0; i < 85; i++) gate.act(1f / 60);
        require(gatePulseVolumes.size() == 3 && gatePulseVolumes.get(2) < near, "pulse ignored XY distance");
        int count = gatePulseVolumes.size();
        camera.position.x = 2955;
        for (int i = 0; i < 85; i++) gate.act(1f / 60);
        require(gatePulseVolumes.size() == count, "wrapped distant gate emitted audio");
        camera.position.x = 0;
        gate.setVisible(false);
        for (int i = 0; i < 85; i++) gate.act(1f / 60);
        require(gatePulseVolumes.size() == count, "hidden gate emitted audio");
        gate.setVisible(true);
        gate.setPulseSoundEnabled(false);
        for (int i = 0; i < 85; i++) gate.act(1f / 60);
        require(gatePulseVolumes.size() == count, "gate icon emitted audio");
        gate.setPulseSoundEnabled(true);
        FastForwardAction.turnOn();
        for (int i = 0; i < 85; i++) gate.act(1f / 60);
        require(gatePulseVolumes.size() == count, "fast-forward emitted pulse audio");
        FastForwardAction.turnOff();
        gate.updateOmen(sk.sivak.eldritchhorror.core.constants.omen.OmenColor.RED);
        for (int i = 0; i < 85; i++) gate.act(1f / 60);
        require(gatePulseVolumes.size() == count, "nonmatching gate continued pulsing");
        gate.remove();
        System.out.println("PASS: sound synchronized to pulse, camera attenuation, silent wrapped/hidden/icon/inactive gates and fast-forward");
    }

    private void previewNotices() throws Exception {
        new sk.sivak.eldritchhorror.core.view.game.HudButtons(null);
        com.badlogic.gdx.scenes.scene2d.ui.Image map = new com.badlogic.gdx.scenes.scene2d.ui.Image(
                CustomAssetManager.getTexture(CustomAssetManager.MAP));
        map.setBounds(0, 0, 960, 540);
        map.setTouchable(Touchable.disabled);
        stage.addActor(map);
        map.toBack();
        String[] prompts = {
                UiText.get("encounter.displayPrompt"),
                "Spend 1 Focus to reroll a die?",
                "The expedition has returned with news from the ruins. Choose an investigator to receive the recovered artifact, then continue your journey to the next encounter.",
                "Gate closed: the Priest gains a Boon.\nRecover 1 Sanity before continuing."
        };
        for (int i = 0; i < prompts.length; i++) {
            InfoStage.setBottomHeight(5);
            sk.sivak.eldritchhorror.core.constants.question.Question<Boolean> question =
                    new sk.sivak.eldritchhorror.core.constants.question.Question<>();
            question.setTitle(prompts[i]);
            if (i == 3) question.setPortraitBeforeTitle(InvestigatorId.THE_PRIEST);
            question.addOption(new sk.sivak.eldritchhorror.core.constants.question.Question.Option<>(
                    i == 0 ? UiText.get("encounter.show") : "Continue", true));
            sk.sivak.eldritchhorror.core.view.question.QuestionView view =
                    new sk.sivak.eldritchhorror.core.view.question.QuestionView();
            AtomicInteger answered = new AtomicInteger();
            view.ask(question).subscribe(value -> answered.incrementAndGet());
            tick(100);
            LabelTable panel = (LabelTable) field(view, "labelTable");
            Button button = ((List<Button>) field(view, "buttons")).get(0);
            require(panel.getWidth() <= 640.1f && panel.getX() >= 0 && panel.getTop() < 540,
                    "Notice exceeds safe screen bounds");
            require(panel.getY() >= button.getTop() + 4.9f, "Notice overlaps its action");
            for (Actor child : panel.getChildren()) {
                require(child.getX() >= 0 && child.getRight() <= panel.getWidth() + .1f
                        && child.getY() >= 0 && child.getTop() <= panel.getHeight() + .1f,
                        "Notice clips its text or portrait");
            }
            if (i == 2) require(panel.getHeight() > 60, "Long question failed to wrap");
            if (i == 3) require(panel.getHeight() >= 74, "Portrait height was not reserved");
            if (i < 2) require(panel.getHeight() < 50, "Short prompt unnecessarily wrapped");
            require(button.getHeight() < 60, "Short action unnecessarily wrapped");
            draw("notice-" + i);
            Vector2 point = button.localToStageCoordinates(new Vector2(button.getWidth() / 2, button.getHeight() / 2));
            stage.stageToScreenCoordinates(point);
            stage.touchDown((int) point.x, (int) point.y, 0, 0);
            stage.touchUp((int) point.x, (int) point.y, 0, 0);
            tick(100);
            require(answered.get() == 1 && panel.getParent() == null && InfoStage.getBottomHeight() == 5,
                    "Answer failed to dismiss the notice or restore layout");
        }
        // Render the exact hidden-encounter control from the reported screen as well.
        sk.sivak.eldritchhorror.core.view.components.encounter.SelectEncounterTable encounters =
                new sk.sivak.eldritchhorror.core.view.components.encounter.SelectEncounterTable();
        java.lang.reflect.Method hideEncounters = encounters.getClass().getDeclaredMethod("beforeHide");
        hideEncounters.setAccessible(true);
        hideEncounters.invoke(encounters);
        tick(100);
        com.badlogic.gdx.scenes.scene2d.ui.TextButton show =
                (com.badlogic.gdx.scenes.scene2d.ui.TextButton) field(encounters, "showButton");
        require(show.getLabel().getPrefWidth() + 30 <= show.getWidth(), "Encounter action text exceeds its button");
        draw("notice-encounter");
        show.remove();
        ((Actor) field(encounters, "showLabel")).remove();
        InfoStage.setBottomHeight(60);
        LabelTable token = LabelTable.createAndShowTable(0, "Reroll this die?",
                CustomAssetManager.getTexture(CustomAssetManager.FOCUS_TOKEN));
        tick(2);
        draw("notice-token");
        token.remove();
        Field suppression = InfoStage.class.getDeclaredField("supressTextOnLabel");
        suppression.setAccessible(true);
        boolean wasSuppressed = suppression.getBoolean(null);
        suppression.setBoolean(null, false);
        InfoStage.displayTextDontHide("Choose a destination for your investigator.");
        tick(100);
        draw("notice-status");
        InfoStage.hideLabel("Choose a destination for your investigator.");
        tick(100);
        suppression.setBoolean(null, wasSuppressed);
        InfoStage.setBottomHeight(5);
        map.remove();
    }

    private void checkMystery() throws Exception {
        MysteryCardInfo info = (MysteryCardInfo) Proxy.newProxyInstance(
                MysteryCardInfo.class.getClassLoader(), new Class<?>[]{MysteryCardInfo.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getName": return "mystery.azathoth.voice.name";
                        case "getFlavorText": return "mystery.azathoth.voice.flavor";
                        case "getMysteryText": return "mystery.azathoth.voice.text";
                        case "getMysteryComplexity": return 2;
                        case "getProgress": case "getClueCredit": return 0;
                        default: return null;
                    }
                });
        MysteryCard card = new MysteryCard();
        card.init(info, 2, 3);
        // Open state without starting a game or creating its HUD controllers.
        Object display = field(card, "displayHide");
        Field displayed = display.getClass().getDeclaredField("displayed");
        displayed.setAccessible(true); displayed.set(display, true);
        card.setTouchable(Touchable.enabled);
        card.setX((960 - card.getWidth()) / 2);
        card.setOrigin(card.getWidth() / 2, card.getHeight() / 2);
        InfoStage.addBigActor(null, card, null, null);
        card.act(0);
        float centered = card.getY();
        Button button = ButtonBuilder.buildButton("OK");
        InfoStage.showButton(button);
        InfoStage.addBigActor(null, button, null, null);
        tick(90);
        require(card.localToStageCoordinates(new Vector2()).y >= button.getTop() + 9.9f, "Standalone button overlaps card");
        InfoStage.setBottomHeight(button.getTop() + 5);
        LabelTable prompt = LabelTable.createAndShowTable(0, "Gain 'Requiem per Shuggay' Artifact instead?");
        InfoStage.addBigActor(null, prompt, null, null);
        tick(100);
        require(card.localToStageCoordinates(new Vector2()).y >= prompt.getTop() + 9.9f, "Prompt overlaps card");
        require(card.localToStageCoordinates(new Vector2(0, card.getHeight())).y <= 540, "Card clipped at top");
        draw("mystery-prompt");
        button.remove(); prompt.remove(); card.act(0);
        require(Math.abs(card.getY() - centered) < 0.01f, "Card did not recenter");
        draw("mystery-centered");
        card.remove();
    }

    private void checkDice(boolean fast) throws Exception {
        FastForwardAction.turnOff();
        if (fast) FastForwardAction.turnOn();
        Group layer = InfoStage.getDiceLayer();
        TestViewImpl view = new TestViewImpl();
        DiceRoller roller = ((DiceRollerStack) field(view, "diceRollerStack")).push();
        roller.setDiceLayer(layer);
        List<DiceRoll> rolls = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            DiceRoll roll = new DiceRoll(DiceRoll.Score.BAD);
            roll.setDiceNr(i); roll.setDiceValue(2 + i % 2); rolls.add(roll);
        }
        roller.init(rolls);
        AtomicInteger completed = new AtomicInteger();
        roller.rollDice().subscribe(completed::incrementAndGet);
        tickDice(layer, 600);
        require(completed.get() == 1, "Initial roll completion");
        completed.set(0);
        roller.rollDice(0).subscribe(() -> {
            completed.incrementAndGet();
            DiceAreaCalculator area = (DiceAreaCalculator) field(roller, "diceAreaCalculator");
            List<DiceImage> dice = (List<DiceImage>) field(roller, "dices");
            for (int i = 0; i < dice.size(); i++) {
                Vector2 target = area.getReturnArea(i);
                require(Math.abs(dice.get(i).getX() - target.x) < 0.01f
                        && Math.abs(dice.get(i).getY() - target.y) < 0.01f,
                        "Reroll completed before all dice returned");
            }
        });
        tickDice(layer, 600);
        require(completed.get() == 1, "Reroll completion");
        checkRerollPrompts(view, layer);
        if (fast) FastForwardAction.turnOn();
        completed.set(0);
        List<Actor> added = new ArrayList<>();
        List<Actor> hidden = new ArrayList<>();
        Subscription add = InfoStage.getAddSmallActorSubject().subscribe(added::add);
        Subscription hide = InfoStage.getHideActorSubject().subscribe(hidden::add);
        try {
            view.confirmRollResult(0).subscribe(completed::incrementAndGet);
            require(completed.get() == 1 && added.size() == 1 && hidden.equals(added)
                            && !added.get(0).isVisible(),
                    "Roll result must complete and emit add/hide once without a visible result frame");
        } finally {
            add.unsubscribe();
            hide.unsubscribe();
        }
        tickDice(layer, 150);
        require(completed.get() == 1 && layer.getChildren().size == 0, "Failed dice linger after cleanup");
        FastForwardAction.turnOff();
    }

    private void checkRerollPrompts(TestViewImpl view, Group layer) throws Exception {
        for (boolean focus : new boolean[]{true, false}) {
            for (int choice = 0; choice < 2; choice++) {
                InfoStage.setBottomHeight(InfoStage.getInvestigatorHud().getPrefHeight() + 5);
                Map<Actor, Vector2> positions = new HashMap<>();
                for (Actor die : layer.getChildren()) positions.put(die, new Vector2(die.getX(), die.getY()));
                AtomicInteger answer = new AtomicInteger(-1);
                (focus ? view.askRerollUsingFocus(null) : view.askRerollUsingClue(null))
                        .subscribe(value -> answer.set(value ? 1 : 0));
                tick(100);
                require(answer.get() == -1, "Reroll prompt answered without input");
                for (Actor actor : layer.getChildren()) {
                    DiceImage die = (DiceImage) actor;
                    Vector2 before = positions.get(die);
                    require(die.isVisible() && die.getColor().a > 0 && die.getTop() > 0,
                            "Dice must remain visible during reroll decisions");
                    require(die.getX() == before.x && die.getY() == before.y,
                            "Reroll prompt moved the dice");
                    require(die.getDiceValue() == 2 + die.getDiceNumber() % 2,
                            "Reroll prompt changed the values");
                }
                if (!focus && choice == 0) draw("clue-reroll-visible-dice");
                Button button = ((Button[]) field(view, "buttons"))[choice];
                Vector2 point = button.localToStageCoordinates(new Vector2(button.getWidth() / 2, button.getHeight() / 2));
                stage.stageToScreenCoordinates(point);
                stage.touchDown((int) point.x, (int) point.y, 0, 0);
                stage.touchUp((int) point.x, (int) point.y, 0, 0);
                require(answer.get() == choice, "Reroll choice did not complete");
                tick(100);
                for (Actor die : layer.getChildren()) require(die.isVisible(), "Answer hid dice");
            }
        }
    }

    /** Exercises the real result -> destroy-claws -> hide-dice path, including its zero-success shortcut. */
    private void checkCombatDamage(int successes, boolean fast, boolean reproduceOldOrder) throws Exception {
        if (fast) FastForwardAction.turnOn(); else FastForwardAction.turnOff();
        TestViewImpl view = new TestViewImpl();
        MonsterCombatTable table = new MonsterCombatTable();
        InfoStage.addSmallActorToInfoStage(table);
        MonsterCombatTableData data = new MonsterCombatTableData();
        data.setMonsterClassName("ElderThingMonster"); data.setMonsterName("Elder Thing");
        data.setHorror(2); data.setDamage(3); data.setToughness(3); data.setCurrentHealth(3);
        data.getEncounteredMonsters().add(new SkeletonMonster());
        data.getWaitingMonsters().add(new sk.sivak.eldritchhorror.core.constants.monster.GhoulMonster());
        table.init(data);
        table.setPosition(MonsterCombatTable.X_POSITION, 540 - table.getHeight());
        table.setCentered();
        ((Stack<MonsterCombatTable>) field(view, "monsterCombatTableStack")).push(table);
        List<DiceRoll> rolls = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            DiceRoll roll = new DiceRoll(i < successes ? DiceRoll.Score.GOOD : DiceRoll.Score.BAD);
            roll.setDiceNr(i); roll.setDiceValue(i < successes ? 5 : 2); rolls.add(roll);
        }
        view.showRolledTestDices(rolls, null, false).subscribe();
        tickCombat(600, fast);
        DiceRoller roller = ((DiceRollerStack) field(view, "diceRollerStack")).peek();
        AtomicInteger completed = new AtomicInteger();
        if (reproduceOldOrder) {
            // Before the fix, confirmation launched movement without awaiting it.
            TestResultTable result = TestResultTable.createScoreTable(0);
            result.setY(5);
            ((TestTableStack) field(view, "testTableStack")).push(result);
            InfoStage.showActor(result);
            roller.moveUp(result.getTop() + 5).subscribe();
            view.destroyDamage(rolls).subscribe(completed::incrementAndGet);
        } else {
            view.confirmTestResult(true, successes > 0, successes).subscribe(completed::incrementAndGet);
            require(completed.get() == 1 && !((TestTableStack) field(view, "testTableStack")).peek().isVisible(),
                    "Combat result should complete before another frame without showing the result");
            completed.set(0);
            view.destroyDamage(rolls).subscribe(completed::incrementAndGet);
        }
        if (successes > 0 && !fast) {
            Map<Actor, Vector2> row = new HashMap<>();
            for (Actor die : InfoStage.getDiceLayer().getChildren()) row.put(die, new Vector2(die.getX(), die.getY()));
            Set<Actor> volley = new HashSet<>();
            for (int frame = 0; frame < 240 && volley.isEmpty(); frame++) {
                stage.act(1f / 60);
                collectFireballs(volley);
            }
            require(!volley.isEmpty() && row.size() == rolls.size(), "Expected a volley with the whole roll");
            for (Map.Entry<Actor, Vector2> entry : row.entrySet()) {
                Actor die = entry.getKey();
                require(die.getParent() == InfoStage.getDiceLayer() && die.isVisible()
                        && die.getScaleX() == 1f && die.getScaleY() == 1f
                        && entry.getValue().epsilonEquals(die.getX(), die.getY(), .01f),
                        "Combat changed the settled dice row before the shot");
            }
            draw("combat-dice-and-monsters");
        }
        tickCombat(1200, fast);
        require(completed.get() == 1, "Combat damage phase did not complete once");
        boolean allBelowScreen = true;
        for (Actor die : InfoStage.getDiceLayer().getChildren()) {
            allBelowScreen &= die.getTop() <= 0.001f;
            require(die.isVisible(), "Combat should slide dice down, not toggle their visibility");
        }
        require(allBelowScreen != reproduceOldOrder,
                reproduceOldOrder ? "Old ordering no longer reproduces lingering failed dice"
                        : "Combat dice stayed on-screen: successes=" + successes + ", fast=" + fast);
        draw("combat-dice-" + (reproduceOldOrder ? "old-order" : successes + "-successes-" + fast));
        if (successes == 0) {
            completed.set(0);
            view.destroyMonsterHealth(successes).subscribe(completed::incrementAndGet);
            tickCombat(100, fast);
            require(completed.get() == 1 && InfoStage.getDiceLayer().getChildren().size == 0,
                    "Zero-success combat did not remove its finished roll");
        } else {
            roller.hideDices();
            ((TestTableStack) field(view, "testTableStack")).pop().remove();
            tickCombat(100, fast);
        }
        table.remove();
        FastForwardAction.turnOff();
        System.out.println("PASS: combat damage successes=" + successes + ", fast=" + fast
                + ", reproduceOldOrder=" + reproduceOldOrder);
    }

    private void tickCombat(int frames, boolean fast) {
        for (int i = 0; i < frames; i++) {
            if (fast) FastForwardAction.turnOn(); else FastForwardAction.turnOff();
            stage.act(1f / 60);
        }
    }

    /** Portrait bullets hit the monster and remove its hearts on impact. */
    private void previewMonsterHealthHit() throws Exception {
        MonsterCombatTable table = new MonsterCombatTable();
        InfoStage.addSmallActorToInfoStage(table);
        MonsterCombatTableData data = new MonsterCombatTableData();
        data.setMonsterClassName("ElderThingMonster"); data.setMonsterName("Elder Thing");
        data.setHorror(0); data.setDamage(2); data.setToughness(4); data.setCurrentHealth(4);
        table.init(data);
        table.setPosition(table.getCenteredX(), table.getTopY());
        table.highlightDamageAndToughness();
        tick(200);
        Actor image = table.getMonsterImage();
        Actor plate = table.getStatusPlate();
        require(plate.getParent() == InfoStage.getCreatureLayer(), "status plate not on the creature layer");
        require(plate.getY() >= image.getY() + image.getHeight() * 0.3f && plate.getTop() <= 540,
                "health plate not above the monster " + bounds(plate) + " / " + bounds(image));
        draw("monster-health-plate");

        AtomicInteger completed = new AtomicInteger();
        InvestigatorImage portrait = new InvestigatorImage(InvestigatorId.THE_BOUNTY_HUNTER, null);
        portrait.setPosition(130, 80, Align.center);
        stage.addActor(portrait);
        table.destroyMonsterHealth(2, new Vector2(130, 80), null).subscribe(completed::incrementAndGet);
        float restingTime = (float) field(table, "stanceTime");
        Set<Actor> bullets = new HashSet<>();
        for (int i = 0; i < 600 && completed.get() == 0; i++) {
            stage.act(1f / 60);
            Actor tracer = stage.getRoot().findActor("combat-bullet-tracer");
            if (tracer != null && bullets.add(tracer)) {
                Vector2 shooter = tracer.localToStageCoordinates(new Vector2());
                require(shooter.dst(130, 80) < 1f, "bullet started away from the portrait: " + shooter);
                draw("monster-health-bullets");
            }
            if (completed.get() == 0) require(restingTime == (float) field(table, "stanceTime"), "monster walked during recoil");
        }
        portrait.remove();
        require(completed.get() == 1, "monster health destruction did not complete");
        require(((sk.sivak.eldritchhorror.core.view.components.sheet.monster.ToughnessBar) field(table, "toughnessBar"))
                .getCurrentHealth() == 2, "monster health did not update with the impacts");
        require(stage.getRoot().findActor("vitality-loss-monster") == null,
                "combat advanced while monster health fragments were still on screen");
        require(bullets.size() == 2, "expected two bullets, saw " + bullets.size());
        tick(120);
        require(stage.getRoot().findActor("combat-bullet-tracer") == null, "gunshot effects outlived the volley");
        draw("monster-health-after");
        table.remove();
        tick(60);
        require(plate.getStage() == null && image.getStage() == null, "status plate / image left behind");
        System.out.println("PASS: monster health plate and aimed bullets");
    }

    /** The investigator intercepts two horror fireballs, then takes unblocked horror and damage. */
    private void previewMonsterAttack() throws Exception {
        MonsterCombatTable table = new MonsterCombatTable();
        InfoStage.addSmallActorToInfoStage(table);
        MonsterCombatTableData data = new MonsterCombatTableData();
        data.setMonsterClassName("SkeletonMonster"); data.setMonsterName("Skeleton");
        data.setHorror(3); data.setDamage(2); data.setToughness(3); data.setCurrentHealth(3);
        table.init(data);
        table.highlightHorror();
        tick(200);
        Actor image = table.getMonsterImage();
        Group plate = table.getStatusPlate();
        Map<Actor, Vector2> slots = new LinkedHashMap<>();
        for (Actor actor : descendants(plate)) {
            if (actor.getParent() instanceof TokenInFrame && ((TokenInFrame) actor.getParent()).getImage() == actor) {
                slots.put(actor, slotPosition(actor, plate));
            }
        }
        require(slots.size() == 5, "expected 3 horror + 2 damage tokens on the plate, got " + slots.size());

        AtomicInteger completed = new AtomicInteger();
        table.destroyHorror(2, new Vector2(130, 80), null).subscribe(completed::incrementAndGet);
        Set<Actor> fireballs = new HashSet<>();
        Map<Actor, Vector2> origins = new HashMap<>();
        Set<Actor> intercepts = new HashSet<>();
        Vector2 shooter = new Vector2(130, 80);
        Actor incoming = null;
        Vector2 impact = null;
        float previousDistance = 0f;
        int bursts = 0;
        for (int i = 0; i < 600 && completed.get() == 0; i++) {
            stage.act(1f / 60);
            collectFireballs(fireballs);
            for (Actor ball : fireballs) {
                if (!origins.containsKey(ball)) origins.put(ball, new Vector2(ball.getX(Align.center), ball.getY(Align.center)));
            }
            Actor tracer = stage.getRoot().findActor("combat-bullet-tracer");
            if (tracer != null && intercepts.add(tracer)) {
                impact = tracer.localToStageCoordinates(new Vector2(tracer.getWidth(), 0f));
                for (Actor ball : fireballs) {
                    if (!ball.isVisible() || ball.getParent() == null) continue;
                    Vector2 source = origins.get(ball);
                    Vector2 flight = new Vector2(shooter).sub(source);
                    float fraction = new Vector2(impact).sub(source).dot(flight) / flight.len2();
                    if (Math.abs(fraction - 0.5f) < 0.01f) incoming = ball;
                }
                require(incoming != null && impact.dst(incoming.getX(Align.center), incoming.getY(Align.center)) > 1f,
                        "The shot should lead the incoming fireball");
                previousDistance = Float.POSITIVE_INFINITY;
                draw("monster-horror-intercept");
            }
            if (incoming != null) {
                float distance = impact.dst(incoming.getX(Align.center), incoming.getY(Align.center));
                require(distance < previousDistance, "Fireball stopped before impact");
                previousDistance = distance;
                if (!incoming.isVisible()) {
                    boolean burstAtImpact = false;
                    for (Actor actor : descendants(stage.getRoot())) {
                        if ("combat-fireball-shatter".equals(actor.getName()) && actor.isVisible()
                                && impact.dst(actor.getX(), actor.getY()) < 1f) burstAtImpact = true;
                    }
                    require(distance < 1f && burstAtImpact, "Fireball did not burst at the bullet endpoint");
                    draw("monster-horror-impact");
                    bursts++;
                    incoming = null;
                }
            }
            requireTokensInSlots(slots, plate);
            if (i == 30) draw("monster-horror-shootdown-1");
            if (i == 60) draw("monster-horror-shootdown-2");
        }
        require(completed.get() == 1, "horror destruction did not complete");
        require(fireballs.size() == 2 && intercepts.size() == 2 && bursts == 2, "expected two incoming fireballs and two intercepts");
        tick(30);

        for (boolean sanity : new boolean[]{true, false}) {
            completed.set(0);
            List<Vector2> investigator = Arrays.asList(new Vector2(110, 40), new Vector2(150, 40));
            (sanity ? table.destroySanity(investigator) : table.destroyHealth(investigator)).subscribe(completed::incrementAndGet);
            float startX = image.getX();
            fireballs.clear();
            int impactFrame = -1;
            for (int i = 0; i < 900 && completed.get() == 0; i++) {
                stage.act(1f / 60);
                collectFireballs(fireballs);
                require(Math.abs(image.getX() - startX) < 6f, "monster kept walking while attacking sanity=" + sanity + " i=" + i + " dx=" + (image.getX() - startX));
                requireTokensInSlots(slots, plate);
                if (i == 60) draw("monster-attack-" + (sanity ? "sanity" : "health"));
                if (impactFrame < 0 && stage.getRoot().findActor("combat-fireball-impact") != null) impactFrame = i;
                if (impactFrame >= 0 && (i - impactFrame == 2 || i - impactFrame == 12)) {
                    draw("monster-attack-" + (sanity ? "sanity" : "health") + "-impact-" + (i - impactFrame));
                }
            }
            require(completed.get() == 1, "monster attack did not complete (sanity=" + sanity + ")");
            require(impactFrame >= 0, "unblocked fireballs should burst on the investigator (sanity=" + sanity + ")");
            require(fireballs.size() == investigator.size(), "expected one fireball per point lost, saw " + fireballs.size());
            tick(60);
        }
        tick(30);
        require(stage.getRoot().findActor("combat-fireball-impact") == null
                && stage.getRoot().findActor("combat-fireball-trail") == null, "fireball trails or impacts outlived the attack");
        table.remove();
        tick(60);
        require(image.getStage() == null && table.getStatusPlate().getStage() == null, "monster left behind after attack");
        System.out.println("PASS: midpoint interceptions and unblocked attacks on the investigator");
    }

    /**
     * Through TestViewImpl: the monster's attack fireballs land on the investigator's stand on the map.
     * The map wraps, so the stand exists at x - MAP_WIDTH, x and x + MAP_WIDTH; the on-screen copy must be used.
     */
    @SuppressWarnings("unchecked")
    private void previewMonsterAttackOnStand() throws Exception {
        MapStage.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        InvestigatorId id = InvestigatorId.values()[0];
        float mapWidth = sk.sivak.eldritchhorror.core.constants.ViewProperties.MAP_WIDTH;
        InvestigatorImage visibleStand = null;
        for (float dx : new float[]{-mapWidth, 0, mapWidth}) {
            InvestigatorImage stand = new InvestigatorImage(id, null);
            MapStage.addToLayer(stand, InvestigatorUtils.getIdLayerResolver(id, false));
            stand.setPosition(900 + dx, 500);
            if (dx == 0) visibleStand = stand;
        }
        OrthographicCamera camera = MapStage.getCamera();
        camera.zoom = 1f; camera.position.set(1000, 600, 0); camera.update();
        Vector2 expected = new Vector2(900 - 1000 + 480 + visibleStand.getWidth() / 2f, 500 - 600 + 270 + visibleStand.getHeight() / 2f);

        TestViewImpl view = new TestViewImpl();
        MonsterCombatTable table = new MonsterCombatTable();
        InfoStage.addSmallActorToInfoStage(table);
        MonsterCombatTableData data = new MonsterCombatTableData();
        data.setMonsterClassName("SkeletonMonster"); data.setMonsterName("Skeleton");
        data.setHorror(2); data.setDamage(2); data.setToughness(3); data.setCurrentHealth(3);
        table.init(data);
        ((Stack<MonsterCombatTable>) field(view, "monsterCombatTableStack")).push(table);
        Field idField = TestViewImpl.class.getDeclaredField("combatInvestigatorId");
        idField.setAccessible(true); idField.set(view, id);
        tick(120);

        for (boolean sanity : new boolean[]{true, false}) {
            sk.sivak.eldritchhorror.core.view.components.hud.ContainerBar bar = sanity
                    ? InfoStage.getInvestigatorHud().getSanityBar() : InfoStage.getInvestigatorHud().getHealthBar();
            bar.setTotalEmptyContainers(7);
            bar.setCurrentValue(5);
            AtomicInteger completed = new AtomicInteger();
            (sanity ? view.destroySanity(3) : view.destroyHealth(3)).subscribe(completed::incrementAndGet);
            Map<Actor, Vector2> landing = new HashMap<>();
            Map<Actor, Integer> thrownAt = new HashMap<>();
            List<Integer> lossFrames = new ArrayList<>();
            int lastValue = 5;
            Vector3 hudRest = stage.getCamera().position.cpy(), mapRest = camera.position.cpy();
            int hitFrame = -1;
            float hudJolt = 0f, mapJolt = 0f;
            for (int i = 0; i < 1200 && completed.get() == 0; i++) {
                stage.act(1f / 60);
                if (hitFrame < 0 && stage.getRoot().findActor(ScreenHitEffect.NAME) != null) hitFrame = i;
                if (hitFrame >= 0 && i - hitFrame < 30) {
                    hudJolt = Math.max(hudJolt, stage.getCamera().position.dst(hudRest));
                    mapJolt = Math.max(mapJolt, camera.position.dst(mapRest));
                }
                if (hitFrame >= 0 && i - hitFrame == 3) draw("monster-attack-stand-" + (sanity ? "sanity" : "health") + "-hit");
                for (Actor actor : descendants(stage.getRoot())) {
                    if (actor instanceof Fireball && actor.getActions().size > 0) {
                        if (!thrownAt.containsKey(actor)) thrownAt.put(actor, i);
                        landing.put(actor, new Vector2(actor.getX() + actor.getWidth() / 2f, actor.getY() + actor.getHeight() / 2f));
                    }
                }
                if (bar.getCurrentValue() != lastValue) {
                    require(lastValue - bar.getCurrentValue() == 1, "several tokens lost in one frame: " + lastValue + " -> " + bar.getCurrentValue());
                    lastValue = bar.getCurrentValue();
                    lossFrames.add(i);
                }
                if (i == 70) draw("monster-attack-stand-" + (sanity ? "sanity" : "health"));
            }
            require(completed.get() == 1, "attack on the stand did not complete (sanity=" + sanity + ")");
            require(stage.getRoot().findActor(sanity ? "vitality-loss-sanity" : "vitality-loss-health") == null,
                    "combat advanced while investigator fragments were still on screen");
            require(landing.size() == 3, "expected 3 fireballs at the stand, saw " + landing.size());
            for (Vector2 end : landing.values()) {
                require(end.dst(expected) < 30f, "fireball landed at " + end + ", stand centre is " + expected);
            }
            List<Integer> throwFrames = new ArrayList<>(thrownAt.values());
            Collections.sort(throwFrames);
            for (int k = 1; k < throwFrames.size(); k++) {
                require(throwFrames.get(k) - throwFrames.get(k - 1) >= 24, "fireballs thrown together, frames " + throwFrames);
            }
            require(lossFrames.size() == 3, "expected 3 separate token losses, saw " + lossFrames);
            // Fireball velocity varies from 250 to 300: impact spacing need not equal
            // launch spacing. The loop above verifies one token lost per impact frame.
            // The model-driven loss afterwards must not animate those tokens again.
            int skipped = sanity ? sk.sivak.eldritchhorror.core.view.action.PrePlayedTokenLoss.consumeSanity(3)
                    : sk.sivak.eldritchhorror.core.view.action.PrePlayedTokenLoss.consumeHealth(3);
            require(skipped == 3, "expected 3 pre-played tokens, got " + skipped);
            require(hitFrame >= 0, "investigator hit did not flare the screen (sanity=" + sanity + ")");
            require(hudJolt > 1f && mapJolt > 1f, "investigator hit did not shake the screen: hud=" + hudJolt + " map=" + mapJolt);
            tick(60);
            require(stage.getRoot().findActor(ScreenHitEffect.NAME) == null, "screen hit effect outlived the attack");
            require(stage.getCamera().position.dst(hudRest) < .01f && camera.position.dst(mapRest) < .01f,
                    "screen shake did not return the cameras to rest");
        }
        table.remove();
        MapStage.removeActor(InvestigatorUtils.getIdLayerResolver(id, false));
        tick(60);
        System.out.println("PASS: monster fireballs hit the on-screen copy of the investigator stand");
    }
    /**
     * Flesh Ward style interruption: the monster fades away (and torn tokens go back on the bar),
     * then returns with the darkened world when the fight continues.
     */
    @SuppressWarnings("unchecked")
    private void previewCombatInterruption() throws Exception {
        TestViewImpl view = new TestViewImpl();
        MonsterCombatTable table = new MonsterCombatTable();
        InfoStage.addSmallActorToInfoStage(table);
        MonsterCombatTableData data = new MonsterCombatTableData();
        data.setMonsterClassName("SkeletonMonster"); data.setMonsterName("Skeleton");
        data.setHorror(2); data.setDamage(2); data.setToughness(3); data.setCurrentHealth(3);
        table.init(data);
        ((Stack<MonsterCombatTable>) field(view, "monsterCombatTableStack")).push(table);
        sk.sivak.eldritchhorror.core.view.components.combat.CombatInterruption.start(table, InvestigatorId.values()[0]);
        tick(120);
        Actor image = table.getMonsterImage();
        require(image.isVisible() && image.getColor().a > 0.9f, "monster not shown before the interruption");

        sk.sivak.eldritchhorror.core.view.components.hud.ContainerBar bar = InfoStage.getInvestigatorHud().getHealthBar();
        bar.setTotalEmptyContainers(7);
        bar.setCurrentValue(5);
        AtomicInteger completed = new AtomicInteger();
        view.destroyHealth(2).subscribe(completed::incrementAndGet);
        for (int i = 0; i < 1200 && completed.get() == 0; i++) stage.act(1f / 60);
        require(completed.get() == 1 && bar.getCurrentValue() == 3, "impacts should tear 2 tokens, bar=" + bar.getCurrentValue());

        sk.sivak.eldritchhorror.core.view.game.MapStage.brightenWorld();
        sk.sivak.eldritchhorror.core.view.components.combat.CombatInterruption.onActiveInvestigatorShown(InvestigatorId.values()[1]);
        tick(90);
        draw("combat-interrupted");
        require(!image.isVisible() && !table.getStatusPlate().isVisible(),
                "monster still shown during the interruption");
        require(bar.getCurrentValue() == 5, "torn tokens should go back on the bar, bar=" + bar.getCurrentValue());
        require(sk.sivak.eldritchhorror.core.view.action.PrePlayedTokenLoss.consumeHealth(2) == 0, "ledger not cleared on interruption");

        view.updateMonsterDamage(2).subscribe();
        tick(90);
        require(image.isVisible() && image.getColor().a > 0.9f && table.getStatusPlate().isVisible(), "monster did not come back");
        require(sk.sivak.eldritchhorror.core.view.game.MapStage.isWorldDarkened(), "world not darkened again after the interruption");
        draw("combat-resumed");

        sk.sivak.eldritchhorror.core.view.components.combat.CombatInterruption.finish();
        table.remove();
        sk.sivak.eldritchhorror.core.view.game.MapStage.brightenWorld();
        tick(60);
        System.out.println("PASS: combat interruption hides the monster and brings it back");
    }

    /** Defense is capped by incoming fireballs and the killing shot ends the offensive volley. */
    private void previewSurplusSuccesses() throws Exception {
        previewSurplusSuccesses(1, 6);
        previewSurplusSuccesses(2, 4);
        previewSurplusSuccesses(3, 3);
    }

    private void previewSurplusSuccesses(int health, int successes) throws Exception {
        MonsterCombatTable table = new MonsterCombatTable();
        InfoStage.addSmallActorToInfoStage(table);
        MonsterCombatTableData data = new MonsterCombatTableData();
        data.setMonsterClassName("SkeletonMonster"); data.setMonsterName("Skeleton");
        SkeletonMonster monster = new SkeletonMonster();
        data.setMonsterInfo(monster);
        data.setHorror(1); data.setDamage(1); data.setToughness(3); data.setCurrentHealth(health);
        MonsterUtils.MonsterIdLayerResolver resolver = new MonsterUtils.MonsterIdLayerResolver(monster);
        MapStage.addToLayer(new Actor(), resolver);
        table.init(data);
        table.highlightHorror();
        tick(150);

        Vector2 portrait = new Vector2(130, 80);
        InvestigatorImage fighter = new InvestigatorImage(InvestigatorId.THE_BOUNTY_HUNTER, null);
        fighter.setPosition(portrait.x, portrait.y, Align.center);
        stage.addActor(fighter);
        String[] phases = {"horror", "damage", "health"};
        for (String phase : phases) {
            AtomicInteger completed = new AtomicInteger();
            AtomicInteger shots = new AtomicInteger();
            Completable attack = phase.equals("horror") ? table.destroyHorror(successes, portrait, null)
                    : phase.equals("damage") ? table.destroyDamage(successes, portrait, null) : table.destroyMonsterHealth(successes, portrait, shots::incrementAndGet);
            attack.subscribe(completed::incrementAndGet);
            Set<Actor> bullets = new HashSet<>();
            int killingFrame = -1;
            for (int i = 0; i < 900 && completed.get() == 0; i++) {
                stage.act(1f / 60);
                for (Actor effect : descendants(stage.getRoot())) {
                    if ("combat-bullet-tracer".equals(effect.getName())) bullets.add(effect);
                }
                if (phase.equals("health")) {
                    if (shots.get() < successes) {
                        require(table.getMonsterImage().isVisible(), "monster shattered before the final round");
                        require(MapStage.getActor(resolver).size() > 0, "monster removed before the final round");
                    }
                    if (killingFrame < 0 && stage.getRoot().findActor("defeat-fragment-0") != null) {
                        killingFrame = i;
                        require(shots.get() == successes, "defeat did not wait for all rounds");
                        require(stage.getRoot().findActor(successes > health ? "overkill-blood" : "defeat-blood") != null, "wrong defeat intensity");
                        require(table.getStage() == stage && table.getStatusPlate().getStage() == null, "defeat waited for combat teardown");
                        require(!table.getMonsterImage().isVisible() && MapStage.getActor(resolver).isEmpty(), "defeated monster still visible");
                    }
                }
                if (killingFrame >= 0 && i == killingFrame + 8) draw("combat-killing-hit");
            }
            require(completed.get() == 1, phase + " with surplus successes did not complete");
            if (phase.equals("health")) require(killingFrame >= 0 && shots.get() == successes, "missing final impact");
            require(bullets.size() == (phase.equals("health") ? successes : 1), phase + ": unexpected bullet count " + bullets.size());
            tick(60);
        }
        AtomicInteger confirmed = new AtomicInteger();
        monster.generateUuid(); // The cup renews this before the defeat notification.
        new MonsterViewImpl().defeatMonster(monster).subscribe(confirmed::incrementAndGet);
        require(confirmed.get() == 1 && stage.getRoot().findActor("monster-defeat") == null, "board replayed combat defeat");
        fighter.remove();
        table.remove();
        tick(60);
        System.out.println("PASS: full damage volleys shatter on the last shot with overkill blood");
    }

    /** Epic monster: bigger portrait, gold plate and bigger fireballs. */
    private void previewEpicMonsterAndPhases() throws Exception {
        MonsterCombatTable table = new MonsterCombatTable();
        InfoStage.addSmallActorToInfoStage(table);
        MonsterCombatTableData data = new MonsterCombatTableData();
        data.setMonsterClassName("DunwichHorrorMonster"); data.setMonsterName("Dunwich Horror"); data.setMonsterEpic(true);
        data.setHorror(3); data.setDamage(3); data.setToughness(6); data.setCurrentHealth(6);
        table.init(data);
        tick(90);
        Actor image = table.getMonsterImage();
        require(image.getWidth() > 250, "epic portrait should be bigger, is " + image.getWidth());
        for (Actor actor : image.getParent().getChildren()) {
            require(!(actor instanceof sk.sivak.eldritchhorror.core.view.components.combat.SilhouetteImage),
                    "epic combat portrait has a silhouette behind it");
        }
        table.highlightHorror();
        tick(70);
        require(table.getStatusPlate().isVisible(), "status plate missing during horror");
        draw("epic-monster-horror-phase");
        tick(600);
        table.highlightDamageAndToughness();
        tick(70);
        require(table.getStatusPlate().isVisible(), "status plate missing during damage");
        draw("epic-monster-damage-phase");

        AtomicInteger completed = new AtomicInteger();
        table.destroyHealth(Arrays.asList(new Vector2(110, 40), new Vector2(150, 40))).subscribe(completed::incrementAndGet);
        boolean drawn = false;
        float biggest = 0f;
        for (int i = 0; i < 900 && completed.get() == 0; i++) {
            stage.act(1f / 60);
            for (Actor actor : descendants(stage.getRoot())) {
                if (actor instanceof Fireball) biggest = Math.max(biggest, actor.getScaleX());
            }
            if (!drawn && biggest > 0.5f) { draw("epic-monster-attack"); drawn = true; }
        }
        require(completed.get() == 1, "epic attack did not complete");
        require(biggest > 0.6f, "epic fireballs should be bigger, max scale " + biggest);
        tick(60);
        table.remove();
        tick(60);
        require(image.getStage() == null && table.getStatusPlate().getStage() == null,
                "combat artwork left behind");
        System.out.println("PASS: epic monster appearance, horror/damage steps and cleanup");
    }
    private void previewMapReports() throws Exception {
        com.badlogic.gdx.scenes.scene2d.ui.Image map = new com.badlogic.gdx.scenes.scene2d.ui.Image(
                CustomAssetManager.getTexture(CustomAssetManager.MAP));
        map.setBounds(0, 0, 960, 540);
        stage.addActor(map);
        sk.sivak.eldritchhorror.core.view.map.monster.EpicMonsterImage epic =
                new sk.sivak.eldritchhorror.core.view.map.monster.EpicMonsterImage(null, null, true,
                        new Vector2(), CustomAssetManager.getEpicMonsterTexture("WindWalkerMonster"));
        epic.setPosition(550, 240);
        stage.addActor(epic);
        MonsterImage ordinary = new MonsterImage(null, null, true, false, null,
                CustomAssetManager.getNonEpicMonsterTexture("SkeletonMonster"));
        ordinary.setPosition(380, 240);
        stage.addActor(ordinary);
        InvestigatorImage delayed = new InvestigatorImage(InvestigatorId.THE_SAILOR, null);
        delayed.setPosition(230, 240);
        stage.addActor(delayed);
        delayed.displayHourglass();
        tick(90);
        require(field(delayed, "hourglassComponent") != null, "Living delayed investigator lost hourglass");
        draw("map-reports-delayed");
        delayed.setDefeatedByHealth(true);
        require(field(delayed, "hourglassComponent") == null, "Defeat retained delayed hourglass");
        delayed.displayHourglass();
        require(field(delayed, "hourglassComponent") == null, "Late delayed notification recreated hourglass");
        epic.removeReckoningImage();
        draw("map-reports-defeated");
        checkEpicPulse(epic, (Actor) field(epic, "epicRim"), "map-epic-pulse");
        // Also cover defeat during the entrance animation and defeat from sanity loss.
        InvestigatorImage insane = new InvestigatorImage(InvestigatorId.THE_NUN, null);
        insane.setPosition(130, 240);
        stage.addActor(insane);
        insane.displayHourglass();
        insane.act(.1f);
        insane.setDefeatedByHealth(false);
        require(field(insane, "hourglassComponent") == null, "Sanity defeat retained entering hourglass");
        epic.addAction(com.badlogic.gdx.scenes.scene2d.actions.Actions.moveBy(60, 20, 1f));
        tick(30);
        float x = epic.getX(), y = epic.getY(), rotation = epic.getRotation();
        draw("map-reports-moving");
        require(epic.getX() == x && epic.getY() == y && epic.getRotation() == rotation,
                "Epic rim drawing changed the map actor transform");
        epic.getColor().a = 0;
        draw("map-reports-hidden");
        require(((Actor) field(epic, "epicRim")).getColor().a == 0, "Epic rim ignored actor fade");
        epic.remove(); ordinary.remove(); delayed.remove(); insane.remove(); map.remove();
        draw("map-reports-cleanup");
        System.out.println("PASS: epic map outline, reckoning removal, walking/fade/cleanup; delayed hourglass removed on both defeat types");
    }

    private void checkEpicPulse(Actor owner, Actor rim, String filename) throws Exception {
        require(rim.getColor().r > .9f && rim.getColor().g < .25f && rim.getColor().b < .25f,
                "Epic outline must be red");
        float min = 1f, max = 0f;
        boolean capturedBright = false, capturedDim = false;
        for (int frame = 0; frame < 150; frame++) {
            owner.act(1f / 60f);
            // The map rim follows its owner during draw; combat updates it during act.
            stage.draw();
            float alpha = rim.getColor().a;
            min = Math.min(min, alpha);
            max = Math.max(max, alpha);
            if (!capturedBright && alpha > .98f) {
                draw(filename + "-bright"); capturedBright = true;
            }
            if (!capturedDim && alpha < .42f) {
                draw(filename + "-dim"); capturedDim = true;
            }
        }
        require(min >= .39f && min < .42f && max > .98f && max <= 1f,
                "Epic outline should pulse without disappearing: " + min + ".." + max);
    }

    /** Map monsters bounce and waddle while they move, keep still when they stop, and their real position is untouched. */
    private void previewMapMonsterWalk() throws Exception {
        Texture texture = CustomAssetManager.getNonEpicMonsterTexture("SkeletonMonster");
        MonsterImage monster = new MonsterImage(null, null, true, false, null, texture);
        monster.setPosition(200, 200);
        stage.addActor(monster);
        tick(30);
        Object walker = field(monster, "walkAnimator");
        java.lang.reflect.Method bob = walker.getClass().getDeclaredMethod("getBob", float.class);
        java.lang.reflect.Method tilt = walker.getClass().getDeclaredMethod("getTilt");
        bob.setAccessible(true); tilt.setAccessible(true);
        require((float) bob.invoke(walker, monster.getHeight()) == 0f, "monster bounces while standing");

        monster.addAction(com.badlogic.gdx.scenes.scene2d.actions.Actions.moveBy(400, 60, 2f));
        float maxBob = 0f, minTilt = 0f, maxTilt = 0f;
        for (int i = 0; i < 120; i++) {
            stage.act(1f / 60);
            float x = monster.getX(), y = monster.getY();
            if (i == 40) draw("map-monster-walk-1");
            if (i == 47) draw("map-monster-walk-2");
            require(monster.getX() == x && monster.getY() == y && monster.getRotation() == 0f, "drawing moved the real monster");
            maxBob = Math.max(maxBob, (float) bob.invoke(walker, monster.getHeight()));
            float t = (float) tilt.invoke(walker);
            minTilt = Math.min(minTilt, t); maxTilt = Math.max(maxTilt, t);
        }
        // The direction-of-travel lean offsets the whole waddle, so it need not cross +3 degrees.
        require(maxBob > 2f && minTilt < -3f && maxTilt - minTilt > 8f, "monster did not walk: bob " + maxBob + " tilt " + minTilt + ".." + maxTilt);
        tick(30);
        require((float) bob.invoke(walker, monster.getHeight()) == 0f && (float) tilt.invoke(walker) == 0f, "monster keeps walking after it stopped");
        monster.remove();
        System.out.println("PASS: map monsters walk while moving");
    }
    /** Tokens may shake (a few px) and scale in place, but never leave their slot on the plate. */
    /** Unscaled position (scaling around the centre is allowed) of a token relative to the plate. */
    private static Vector2 slotPosition(Actor token, Group plate) {
        return token.getParent().localToAscendantCoordinates(plate, new Vector2(token.getX(), token.getY()));
    }

    private static void requireTokensInSlots(Map<Actor, Vector2> slots, Group plate) {
        for (Map.Entry<Actor, Vector2> slot : slots.entrySet()) {
            require(slot.getKey().getParent() instanceof TokenInFrame && slot.getKey().getStage() != null, "token left the plate");
            Vector2 now = slotPosition(slot.getKey(), plate);
            require(now.dst(slot.getValue()) <= 4.5f, "token drifted from its slot by " + now.dst(slot.getValue()));
        }
    }

    private void collectFireballs(Set<Actor> seen) {
        for (Actor actor : descendants(stage.getRoot())) {
            if (actor instanceof Fireball) seen.add(actor);
        }
    }

    private static List<Actor> descendants(Group group) {
        List<Actor> result = new ArrayList<>();
        for (Actor actor : group.getChildren()) {
            result.add(actor);
            if (actor instanceof Group) result.addAll(descendants((Group) actor));
        }
        return result;
    }

    private static Object field(Object owner, String name) {
        try {
            Field field = owner.getClass().getDeclaredField(name);
            field.setAccessible(true); return field.get(owner);
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }

    private void previewCombatTokens() throws Exception {
        for (FireballImage.Kind kind : FireballImage.Kind.values()) {
            for (int count : new int[]{4, 12}) {
                TokenInFrameBar bar = new TokenInFrameBar(count, kind);
                stage.addActor(bar);
                bar.setSize(bar.getPrefWidth(), bar.getPrefHeight());
                bar.validate();
                bar.highlightRemainingTokens();
                tick(100);
                draw("combat-" + kind.name().toLowerCase(Locale.ROOT) + "-" + count);
                for (Actor token : bar.getDetachedList()) token.remove();
                bar.remove();
            }
        }
    }

    private void previewCombatPanel() throws Exception {
        for (int count : new int[]{2, 8}) {
            MonsterCombatTable panel = new MonsterCombatTable();
            InfoStage.addSmallActorToInfoStage(panel);
            MonsterCombatTableData data = new MonsterCombatTableData();
            data.setMonsterClassName("SkeletonMonster");
            data.setMonsterName(count == 2 ? "Skeleton" : "A very long monster name");
            data.setHorror(count); data.setDamage(count == 2 ? 1 : count);
            data.setToughness(count); data.setCurrentHealth(count);
            panel.init(data);
            panel.setPosition((960 - panel.getWidth()) / 2, (540 - panel.getHeight()) / 2);
            panel.highlightHorror();
            tick(100);
            draw("combat-panel-horror-" + count);
            panel.highlightDamageAndToughness();
            tick(100);
            draw("combat-panel-damage-" + count);
            panel.updateHorror(0).subscribe();
            panel.updateDamage(1).subscribe();
            tick(100);
            draw("combat-panel-updated-" + count);
            require(panel.getStatusPlate().getTop() <= 540 && panel.getStatusPlate().getX() >= 0 && panel.getStatusPlate().getRight() <= 960, "status plate off screen " + bounds(panel.getStatusPlate()));
            panel.remove();
            tick(60);
        }
    }

    /** Asset selection before a (combat) test: panels must not overlap each other or the fixed HUD controls. */
    private void previewTestSetup() throws Exception {
        float hudTop = InfoStage.getInvestigatorHud().getPrefHeight();
        Map<String, Rectangle> reserved = new LinkedHashMap<>();
        reserved.put("side menu", new Rectangle(0, 0, 72, 540));
        reserved.put("clock", new Rectangle(72, 468, 74, 72));
        reserved.put("menu button", new Rectangle(898, 483, 62, 57));
        reserved.put("fast forward", new Rectangle(898, 0, 62, 57));
        reserved.put("investigator hud", new Rectangle(0, 0, 265, hudTop));
        for (boolean combat : new boolean[]{true, false}) {
            for (int cards : new int[]{1, 2, 3, 8}) {
                TestViewImpl view = new TestViewImpl();
                MonsterCombatTable panel = null;
                if (combat) {
                    MonsterCombatTableData data = new MonsterCombatTableData();
                    data.setMonsterClassName("SkeletonMonster"); data.setMonsterName("Skeleton");
                    data.setHorror(3); data.setDamage(3); data.setToughness(4); data.setCurrentHealth(4);
                    view.showCombatTable(data).subscribe();
                    tick(120);
                    panel = ((Stack<MonsterCombatTable>) field(view, "monsterCombatTableStack")).peek();
                    if (cards == 1) {
                        // The opponent holds its place behind the combat UI.
                        draw("test-setup-combat-centred");
                        Actor image = panel.getMonsterImage();
                        require(image.getParent() == InfoStage.getCreatureLayer() && image.getTouchable() == Touchable.enabled,
                                "monster artwork must remain clickable on the creature layer");
                        Vector2 start = new Vector2(image.getX(), image.getY());
                        float travelled = 0;
                        for (int i = 0; i < 3600; i++) {
                            stage.act(1f / 60);
                            require(image.getRotation() == 0 && image.getX() >= 480f, "monster left its stance");
                            travelled = Math.max(travelled, start.dst(image.getX(), image.getY()));
                        }
                        require(travelled > 3 && travelled < 7.1f, "unexpected stance movement (" + travelled + ")");
                        draw("test-setup-combat-wander");
                    }
                }
                List<UsableAsset> assets = new ArrayList<>();
                for (int i = 0; i < cards; i++) {
                    UsableAsset asset = new UsableAsset();
                    asset.setCardInfo(TokenCardInfo.buildClueTokenCardInfo());
                    asset.setDicePoolBonus(1);
                    assets.add(asset);
                }
                view.confirmTest(Stat.WILL, -1, 3, combat ? 0 : 1, assets, combat ? 0 : 1, combat).subscribe(selected -> { });
                for (int i = 0; i < 120; i++) {
                    // Card art loads on an IO thread and completes through posted render-thread runnables.
                    CustomAssetManager.pumpLoading(10);
                    Thread.sleep(5);
                    ((LwjglApplication) Gdx.app).executeRunnables();
                    stage.act(1f / 60);
                }
                Map<String, Actor> actors = new LinkedHashMap<>();
                actors.put("cards", (Actor) field(view, "selectAssetsToUseActor"));
                actors.put("test info", (Actor) field(view, "testInfoTable"));
                actors.put("test button", (Actor) field(view, "testButton"));
                String name = "test-setup-" + (combat ? "combat-" : "plain-") + cards;
                for (Actor actor : descendants((Group) actors.get("cards"))) {
                    if (actor instanceof sk.sivak.eldritchhorror.core.view.components.card.CardTemplate) {
                        sk.sivak.eldritchhorror.core.view.components.card.CardTemplate card =
                                (sk.sivak.eldritchhorror.core.view.components.card.CardTemplate) actor;
                        require(card.getPrefWidth() >= 170f && card.getPrefHeight() >= 180f,
                                name + ": card too small to drag on a phone");
                    }
                    if (actor instanceof com.badlogic.gdx.scenes.scene2d.ui.ScrollPane) {
                        com.badlogic.gdx.scenes.scene2d.ui.ScrollPane scroll =
                                (com.badlogic.gdx.scenes.scene2d.ui.ScrollPane) actor;
                        if (scroll.getWidget().getWidth() > scroll.getWidth()) {
                            require(scroll.getMaxX() > 0, name + ": overflow cards cannot scroll");
                            scroll.setScrollPercentX(1f);
                            scroll.updateVisualScroll();
                            require(scroll.getScrollX() == scroll.getMaxX(), name + ": final card unreachable");
                            scroll.setScrollPercentX(0f);
                            scroll.updateVisualScroll();
                        }
                    }
                }
                if (combat) {
                    require(actors.get("cards").getRight() <= 481f, name + ": cards extend onto the monster side");
                    require(actors.get("test button").getY() > 220f, name + ": Test button crowds the investigator");
                    Group root = stage.getRoot();
                    int creature = root.getChildren().indexOf(InfoStage.getCreatureLayer(), true);
                    require(creature < root.getChildren().indexOf(actors.get("cards").getParent(), true)
                                    && creature < root.getChildren().indexOf(InfoStage.getDiceLayer(), true),
                            name + ": cards and dice must be drawn over the monster");
                }
                require(actors.get("test info").getRight() < actors.get("cards").getX()
                                && actors.get("test button").getRight() < actors.get("cards").getX(),
                        name + ": dice summary and Test button must sit left of the cards");
                draw(name);
                List<String> names = new ArrayList<>(actors.keySet());
                for (int i = 0; i < names.size(); i++) {
                    Rectangle a = bounds(actors.get(names.get(i)));
                    require(a.x >= 0 && a.y >= 0 && a.x + a.width <= 960 && a.y + a.height <= 540,
                            name + ": " + names.get(i) + " off screen " + a);
                    for (int j = i + 1; j < names.size(); j++) {
                        require(!a.overlaps(bounds(actors.get(names.get(j)))),
                                name + ": " + names.get(i) + " overlaps " + names.get(j));
                    }
                    for (Map.Entry<String, Rectangle> hud : reserved.entrySet()) {
                        require(!a.overlaps(hud.getValue()), name + ": " + names.get(i) + " overlaps " + hud.getKey() + " " + a);
                    }
                }
                for (Actor actor : actors.values()) actor.remove();
                if (panel != null) { panel.remove(); tick(60); }
                require(panel == null || panel.getMonsterImage().getStage() == null, "monster image left behind");
                for (Subscription s : (List<Subscription>) field(view, "monsterCombatTableSubscriptions")) s.unsubscribe();
                System.out.println("PASS: " + name);
            }
        }
    }

    private static Rectangle bounds(Actor actor) {
        Vector2 corner = actor.localToStageCoordinates(new Vector2());
        // Unscaled bounds: the only scaled actor is the pulsing button, which shrinks around its centre.
        return new Rectangle(corner.x, corner.y, actor.getWidth(), actor.getHeight());
    }

    private void previewCombatOverview() throws Exception {
        CombatOverviewTableData data = new CombatOverviewTableData();
        data.setInvestigatorId(Arrays.stream(InvestigatorId.values()).max(Comparator.comparingInt(id -> id.toString().length())).get());
        CombatOverviewTableData.StatRowData will = new CombatOverviewTableData.StatRowData(Stat.WILL, 3);
        will.setModifier(-1);
        data.setHorrorRowData(will);
        CombatOverviewTableData.StatRowData strength = new CombatOverviewTableData.StatRowData(Stat.STRENGTH, 2);
        strength.setBonus(1);
        data.setDamageRowData(strength);
        data.setMonsterClassName("SkeletonMonster"); data.setMonsterName("Skeleton");
        data.setHorror(1); data.setDamage(2); data.setToughness(3); data.setCurrentHealth(3);
        TestViewImpl view = new TestViewImpl();
        view.showCombatOverview(data).subscribe();
        tick(60);
        CombatOverviewTable overview = null;
        for (Actor actor : descendants(stage.getRoot())) {
            if (actor instanceof CombatOverviewTable) overview = (CombatOverviewTable) actor;
        }
        require(overview != null, "combat overview not shown");
        Rectangle box = bounds(overview);
        require(Math.abs(box.x + box.width / 2 - 480) < 1, "combat overview not centred " + box);
        require(box.y >= InfoStage.getInvestigatorHud().getPrefHeight() && box.y + box.height <= 500, "combat overview overlaps HUD/title " + box);
        draw("combat-overview");
        overview.remove();
        data.setMonsterClassName("DunwichHorrorMonster"); data.setMonsterName("Dunwich Horror"); data.setMonsterEpic(true);
        data.setToughness(10); data.setCurrentHealth(10);
        CombatOverviewTable epicOverview = new CombatOverviewTable();
        epicOverview.init(data);
        epicOverview.setPosition(480 - epicOverview.getWidth() / 2, 120);
        stage.addActor(epicOverview);
        tick(30);
        for (Actor actor : descendants(epicOverview)) {
            if (actor instanceof sk.sivak.eldritchhorror.core.view.components.sheet.monster.ToughnessBar) {
                Group card = actor.getParent();
                Vector2 left = actor.localToAscendantCoordinates(card, new Vector2(0, 0));
                float heartsWidth = 0;
                for (Actor heart : ((Group) actor).getChildren()) heartsWidth += heart.getWidth();
                require(left.x >= 0 && left.x + heartsWidth <= card.getWidth(), "10 hearts overflow the monster card: " + left.x + " + " + heartsWidth + " > " + card.getWidth());
            }
        }
        require(Math.abs(epicOverview.getWidth() - box.width) < 1, "epic name widened the overview: " + epicOverview.getWidth() + " vs " + box.width);
        draw("combat-overview-epic");
        epicOverview.remove();
        data.setMonsterEpic(false);
        InfoStage.hideLabel(UiText.get("combat.title"));
        for (Actor actor : descendants(stage.getRoot())) {
            if (actor instanceof Button && actor.getParent() != null && actor.getParent().getParent() == stage.getRoot()
                    && actor.getY() < 20) actor.remove(); // the Fight button
        }
        TestResultTable result = TestResultTable.createScoreTable(2);
        result.setPosition(480 - result.getWidth() / 2, 5);
        stage.addActor(result);
        tick(5);
        draw("test-result");
        result.remove();
    }

    private void drawPanel(Actor panel, String filename) throws Exception {
        Gdx.gl.glClearColor(0.12f, 0.15f, 0.14f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT); stage.draw();
        Pixmap pixels = ScreenUtils.getFrameBufferPixmap((int) panel.getX() - 8, (int) panel.getY() - 8,
                (int) panel.getWidth() + 16, (int) panel.getHeight() + 16);
        PixmapIO.PNG png = new PixmapIO.PNG(); png.setFlipY(true);
        png.write(Gdx.files.local("../build/prompt-preview/" + filename + ".png"), pixels);
        png.dispose(); pixels.dispose();
    }
    private void tick(int frames) { for (int i = 0; i < frames; i++) stage.act(1f / 60); }
    private void tickDice(Group layer, int frames) {
        // Act dice directly so the idle fast-forward button cannot reset the selected test speed.
        for (int i = 0; i < frames; i++) layer.act(1f / 60);
    }
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    private void draw(String filename) throws Exception {
        Gdx.gl.glClearColor(0.12f, 0.15f, 0.14f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT); stage.draw();
        Pixmap pixels = ScreenUtils.getFrameBufferPixmap(0, 0, 960, 540);
        PixmapIO.PNG png = new PixmapIO.PNG(); png.setFlipY(true);
        png.write(Gdx.files.local("../build/prompt-preview/" + filename + ".png"), pixels);
        png.dispose(); pixels.dispose();
    }
}



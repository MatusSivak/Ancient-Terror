package sk.sivak.eldritchhorror.core.view.bigactors;

import sk.sivak.eldritchhorror.core.view.utils.GameplaySounds;

import com.badlogic.gdx.Gdx;
import com.kotcrab.vis.ui.VisUI;
import rx.SingleSubscriber;
import rx.functions.Action0;
import rx.functions.Action1;
import rx.functions.Func1;
import sk.sivak.eldritchhorror.core.constants.MysteryCardInfo;
import sk.sivak.eldritchhorror.core.constants.action.ActionPhaseAction;
import sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneId;
import sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneInfo;
import sk.sivak.eldritchhorror.core.constants.asset.AssetInfo;
import sk.sivak.eldritchhorror.core.constants.card.CardInfo;
import sk.sivak.eldritchhorror.core.constants.encounter.EncounterButtonData;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorBasics;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.monster.MonsterInfo;
import sk.sivak.eldritchhorror.core.view.components.action.SelectActionComponent;
import sk.sivak.eldritchhorror.core.view.components.encounter.SelectEncounterTable;
import sk.sivak.eldritchhorror.core.view.components.sheet.ancientone.AncientOneCard;
import sk.sivak.eldritchhorror.core.view.components.sheet.ancientone.AwakenCthulhuCard;
import sk.sivak.eldritchhorror.core.view.components.sheet.ancientone.AwakenShubNiggurathCard;
import sk.sivak.eldritchhorror.core.view.components.sheet.ancientone.AwakenYogSothothCard;
import sk.sivak.eldritchhorror.core.view.components.sheet.ancientone.AzathothCard;
import sk.sivak.eldritchhorror.core.view.components.sheet.ancientone.CthulhuCard;
import sk.sivak.eldritchhorror.core.view.components.sheet.ancientone.ShubNiggurathCard;
import sk.sivak.eldritchhorror.core.view.components.sheet.ancientone.YogSothothCard;
import sk.sivak.eldritchhorror.core.view.components.sheet.discard.DiscardSheet;
import sk.sivak.eldritchhorror.core.view.components.sheet.investigator.*;
import sk.sivak.eldritchhorror.core.view.components.sheet.monster.MonsterCard;
import sk.sivak.eldritchhorror.core.view.components.sheet.mystery.MysteryCard;
import sk.sivak.eldritchhorror.core.view.components.sheet.reserve.ReserveSheet;
import sk.sivak.eldritchhorror.core.view.components.sheet.rumor.RumorCard;
import sk.sivak.eldritchhorror.core.view.components.track.MaxMinComponent;
import sk.sivak.eldritchhorror.core.view.components.typewriter.TypewriterViewImpl;
import sk.sivak.eldritchhorror.core.view.game.HudButtons;

import java.util.Collection;
import java.util.List;

import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.TRACK_ZOOM_IN_SOUND;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.TRACK_ZOOM_OUT_SOUND;
import static sk.sivak.eldritchhorror.core.view.utils.ButtonUtils.addClickListener;

public class BigActorsManager {

    private static BigActorsManager instance;


    private PassportTable passportTable;
    private MysteryCard mysteryCard;
    private RumorCard rumorCard;
    private AncientOneCard ancientOneCard;
    private AncientOneId ancientOneId;
    private Boolean ancientOneAwaken;
    private ReserveSheet reserveSheet;
    private InvestigatorsSheet investigatorsSheet;
    private DiscardSheet discardSheet;
    private MonsterCard monsterCard;
    private SelectEncounterTable selectEncounterTable;
    private TypewriterViewImpl typewriterView;
    private SelectActionComponent selectActionComponent;
    private MaxMinComponent omenTrack;
    private MaxMinComponent doomTrack;

    private boolean lock;
    private BigActorKey lockOwner;
    private BigActorKey currentBigActorKey;

    private BigActorsManager() {
        if (!VisUI.isLoaded()) {
            VisUI.load();
        }
        lock = false;
        lockOwner = null;
        currentBigActorKey = null;
        passportTable = new PassportTable();
        mysteryCard = new MysteryCard();
        rumorCard = new RumorCard();
        reserveSheet = new ReserveSheet();
        investigatorsSheet = new InvestigatorsSheet();
        discardSheet = new DiscardSheet();
        monsterCard = new MonsterCard();
        selectEncounterTable = new SelectEncounterTable();
        selectActionComponent = new SelectActionComponent();
        omenTrack = new MaxMinComponent(HudButtons.getOmenTrack(), BigActorKey.OMEN_TRACK)
                .withSounds(TRACK_ZOOM_IN_SOUND, TRACK_ZOOM_OUT_SOUND);
        doomTrack = new MaxMinComponent(HudButtons.getDoomTrack(), BigActorKey.DOOM_TRACK)
                .withSounds(TRACK_ZOOM_IN_SOUND, TRACK_ZOOM_OUT_SOUND);
    }

    public static void reset() {
        instance = new BigActorsManager();
    }
    public static void setTypewriterView(TypewriterViewImpl typewriterView) {
        getInstance().typewriterView = typewriterView;
    }

    private static BigActorsManager getInstance() {
        if (instance == null) {
            instance = new BigActorsManager();
        }
        return instance;
    }

    public static void nullifyInstance() {
        instance = null;
    }

    public static boolean isLocked() {
        return getInstance().lock;
    }

    public static void lock(BigActorKey lockOwner) {
        getInstance().lock = true;
        getInstance().lockOwner = lockOwner;
        HudButtons.getInstance().disableEnabledButtons();
    }

    public static void unlock(BigActorKey caller) {
        if (caller == null) {
            return;
        }
        if (!caller.equals(getInstance().lockOwner)) {
            return;
        }
        getInstance().lockOwner = null;
        getInstance().lock = false;
        HudButtons.getInstance().enableEnabledButtons();
    }

    private static boolean checkLockFlipAndLock(BigActorKey bigActorKey) {
        if (isLocked()) {
            return true;
        }
        flip(bigActorKey);
        lock(bigActorKey);
        return false;
    }

    public static void initPassport(InvestigatorBasics investigatorBasics, List<CardInfo> cards) {
        if (isLocked()) return;
        getInstance().passportTable.init(
                new BioTableData.Builder().fromInvestigatorBasics(investigatorBasics).build(),
                new StatsTableData.Builder().fromInvestigatorBasics(investigatorBasics).build(),
                new TokensTableData.Builder().fromInvestigatorBasics(investigatorBasics).build(),
                new SpecialTableData.Builder().fromInvestigatorBasics(investigatorBasics).build(), cards);
    }

    public static void displayOrHidePassport() {
        displayOrHide(BigActorKey.PASSPORT);
    }

    public static void initMonsterCard(MonsterInfo monsterInfo, Action0 onClickAction, Action0 onDisplayHideAction) {
        if (isLocked()) return;
        getInstance().monsterCard.init(monsterInfo, onDisplayHideAction);
        if (onClickAction != null) {
            addClickListener(getInstance().monsterCard, onClickAction::call);
        }
    }

    public static void displayOrHideMonsterCard() {
        displayOrHide(BigActorKey.MONSTER_CARD);
    }

    /** Call before a monster click is handled; closing clicks and clicks during a sheet animation stay silent. */
    public static void voiceMonsterIfOpening(MonsterInfo monsterInfo) {
        if (monsterInfo == null || isLocked() || getInstance().monsterCard.getStage() != null) return;
        GameplaySounds.playMonsterVoice(monsterInfo.isEpic());
    }

    public static void advanceCurrentMystery(MysteryCardInfo currentMysteryCard, Action0 onClickAction, Action0 afterHideAction, int amount, int mysteryNumber, int mysteriesRequired) {
        if (isLocked()) return;
        getInstance().mysteryCard.init(currentMysteryCard, mysteryNumber, mysteriesRequired);
        getInstance().mysteryCard.advanceActiveMystery(amount);
        addClickListener(getInstance().mysteryCard, onClickAction::call);
        getInstance().mysteryCard.setAfterHideAction(afterHideAction);
    }

    public static void displayOrHideCurrentMystery() {
        displayOrHide(BigActorKey.MYSTERY_CARD);
    }

    public static void displayOrHideRumor() {
        displayOrHide(BigActorKey.RUMOR_CARD);
    }

    public static void initAncientOne(AncientOneInfo ancientOneInfo, Action0 onClickAction, Action0 afterHideAction) {
        if (isLocked()) return;
        createAncientOneCard(ancientOneInfo.getAncientOneId(), ancientOneInfo.isAwaken());
        getInstance().ancientOneCard.init(ancientOneInfo);
        addClickListener(getInstance().ancientOneCard.getActor(), onClickAction::call);
        getInstance().ancientOneCard.setAfterHideAction(afterHideAction);
    }

    public static void createAncientOneCard(AncientOneId ancientOneId, boolean awaken) {
        if (getInstance().ancientOneId == ancientOneId
                && getInstance().ancientOneAwaken != null
                && getInstance().ancientOneAwaken.equals(awaken)) {
            return;
        }
        getInstance().ancientOneId = ancientOneId;
        getInstance().ancientOneAwaken = awaken;
        switch (ancientOneId) {
            case YIG:
                getInstance().ancientOneCard = new sk.sivak.eldritchhorror.core.view.components.sheet.ancientone.YigCard();
                break;
            case AZATHOTH:
                getInstance().ancientOneCard = new AzathothCard();
                break;
            case CTHULHU:
                if (!awaken) {
                    getInstance().ancientOneCard = new CthulhuCard();
                } else {
                    getInstance().ancientOneCard = new AwakenCthulhuCard();
                }
                break;
            case SHUB_NIGGURATH:
                if (!awaken) {
                    getInstance().ancientOneCard = new ShubNiggurathCard();
                } else {
                    getInstance().ancientOneCard = new AwakenShubNiggurathCard();
                }
                break;
            case YOG_SOTHOTH:
                if (!awaken) {
                    getInstance().ancientOneCard = new YogSothothCard();
                } else {
                    getInstance().ancientOneCard = new AwakenYogSothothCard();
                }
                break;
        }
    }

    public static void displayOrHideAncientOne() {
        displayOrHide(BigActorKey.ANCIENT_ONE);
    }

    public static void initReserveSheet(List<AssetInfo> assets, Action0 onClickAction) {
        if (isLocked()) return;
        getInstance().reserveSheet.init(assets, onClickAction);
    }

    public static void displayOrHideReserve() {
        displayOrHide(BigActorKey.RESERVE);
    }

    public static void initInvestigatorsSheet(List<InvestigatorBasics> investigators, InvestigatorId activeInvestigatorId,
                                              Action1<InvestigatorId> onInvestigatorSelected,
                                              Func1<InvestigatorId, Integer> remainingActions) {
        if (isLocked()) return;
        getInstance().investigatorsSheet.init(investigators, activeInvestigatorId, onInvestigatorSelected, remainingActions);
    }

    public static void displayOrHideInvestigators() {
        displayOrHide(BigActorKey.INVESTIGATORS);
    }

    public static void initDiscardSheet(List<CardInfo> discardedCards, Action0 onClickAction) {
        if (isLocked()) return;
        getInstance().discardSheet.init(discardedCards, onClickAction);
    }

    public static void displayOrHideDiscard() {
        displayOrHide(BigActorKey.DISCARD);
    }

    public static void initEncounterTable(SingleSubscriber<? super String> onSub, Collection<EncounterButtonData> encounterButtonDataList) {
        if (isLocked()) {
            Gdx.app.postRunnable(() -> {
                onSub.onError(new IllegalStateException("It's locked"));
            });
            return;
        }
        getInstance().selectEncounterTable.setOnSub(onSub);
        getInstance().selectEncounterTable.init(encounterButtonDataList);
    }

    public static void displayOrHideEncounterTable() {
        displayOrHide(BigActorKey.ENCOUNTER_TABLE);
    }

    /** Encounter executors close the table; a lone encounter starts without ever opening it. */
    public static boolean isEncounterTableDisplayed() {
        return getInstance().currentBigActorKey == BigActorKey.ENCOUNTER_TABLE;
    }

    public static void displayOrHidePaper() {
        displayOrHide(BigActorKey.PAPER);
    }

    public static void displayOrHideOmenTrack() {
        displayOrHide(BigActorKey.OMEN_TRACK);
    }

    public static void displayOrHideDoomTrack() {
        displayOrHide(BigActorKey.DOOM_TRACK);
    }

    public static void initActionsTable(List<ActionPhaseAction> actionPhaseActions, int actionNumber, SingleSubscriber<? super ActionPhaseAction> sub, Action0 onShowAction) {
        if (isLocked()) {
            sub.onError(new IllegalArgumentException("something is blocking action table"));
            return;
        }
        getInstance().selectActionComponent.setSubscriber(sub);
        getInstance().selectActionComponent.init(actionPhaseActions, actionNumber, onShowAction);
    }

    public static void displayOrHideActionsTable() {
        displayOrHide(BigActorKey.ACTION_TABLE);
    }

    /**
     * Resolves a pending action selection with the given action (e.g. switching active investigator),
     * closing the action table and any big actor displayed over it.
     *
     * @return false when no action selection is pending or the screen is locked
     */
    public static boolean resolveActionSelection(ActionPhaseAction action) {
        if (isLocked() || !getInstance().selectActionComponent.isOnStage()) {
            return false;
        }
        BigActorKey displayedOverActionTable = getInstance().currentBigActorKey;
        if (!getInstance().selectActionComponent.cancelWith(action)) {
            return false;
        }
        if (displayedOverActionTable != null && displayedOverActionTable != BigActorKey.ACTION_TABLE
                && getInstance().currentBigActorKey == displayedOverActionTable) {
            displayOrHide(displayedOverActionTable);
        }
        return true;
    }

    private static void displayOrHide(BigActorKey bigActorKey) {
        if (checkLockFlipAndLock(bigActorKey)) return;
        bigActorKey.displayHideAction.call();
    }

    private static void flip(BigActorKey bigActorKey) {
        if (getInstance().currentBigActorKey == null) {
            getInstance().currentBigActorKey = bigActorKey;
            return;
        }
        if (getInstance().currentBigActorKey == bigActorKey) {
            getInstance().currentBigActorKey = null;
            onEmptyScren();
        } else {
            getInstance().currentBigActorKey.displayHideAction.call();
            getInstance().currentBigActorKey = bigActorKey;
        }
    }

    private static void onEmptyScren() {
        HudButtons.getInstance().uncheckAll();
        if (getInstance().selectActionComponent.isOnStage()) {
            getInstance().selectActionComponent.flipAlpha();
            getInstance().currentBigActorKey = BigActorKey.ACTION_TABLE;
        }
    }

    /** Clear a destroyed sheet without toggling it back open or firing its old dismissal callback. */
    public static void finishRemoval(BigActorKey key) {
        unlock(key);
        if (getInstance().currentBigActorKey == key) {
            getInstance().currentBigActorKey = null;
            onEmptyScren();
        }
    }


    public static MonsterCard getMonsterCard() {
        return getInstance().monsterCard;
    }

    public static MysteryCard getMysteryCard() {
        return getInstance().mysteryCard;
    }

    public static PassportTable getPassportTable() {
        return getInstance().passportTable;
    }

    public static AncientOneCard getAncientOneCard() {
        return getInstance().ancientOneCard;
    }

    public static ReserveSheet getReserveSheet() {
        return getInstance().reserveSheet;
    }

    public static InvestigatorsSheet getInvestigatorsSheet() {
        return getInstance().investigatorsSheet;
    }

    public static boolean isActionTableOnStage() {
        return getInstance().selectActionComponent.getParent() != null;
    }

    public static RumorCard getRumorCard() {
        return getInstance().rumorCard;
    }


    public enum BigActorKey {
        OMEN_TRACK(() -> getInstance().omenTrack.maximizeOrMinimize()),
        DOOM_TRACK(() -> getInstance().doomTrack.maximizeOrMinimize()),
        ACTION_TABLE(() -> getInstance().selectActionComponent.displayOrHide()),
        MYSTERY_CARD(() -> getInstance().mysteryCard.displayOrHide()),
        RUMOR_CARD(() -> getInstance().rumorCard.displayOrHide()),
        ANCIENT_ONE(() -> getInstance().ancientOneCard.displayOrHide()),
        RESERVE(() -> getInstance().reserveSheet.displayOrHide(null)),
        INVESTIGATORS(() -> getInstance().investigatorsSheet.displayOrHide()),
        DISCARD(() -> getInstance().discardSheet.displayOrHide(null)),
        PASSPORT(() -> getInstance().passportTable.displayOrHide()),
        PAPER(() -> getInstance().typewriterView.displayOrHide()),
        MONSTER_CARD(() -> getInstance().monsterCard.displayOrHide()),
        ENCOUNTER_TABLE(() -> getInstance().selectEncounterTable.displayOrHide()),
        BLOCKER_QUESTION(() -> {});

        private Action0 displayHideAction;

        BigActorKey(Action0 displayHideAction) {
            this.displayHideAction = displayHideAction;
        }

    }

    public static boolean isPaperDisplayed() {
        return getInstance().currentBigActorKey == BigActorKey.PAPER;
    }

    public static boolean isMonsterCardDisplayed() {
        return getInstance().currentBigActorKey == BigActorKey.MONSTER_CARD;
    }

    public static void setCurrentBigActorKey(BigActorKey bigActorKey) {
        getInstance().currentBigActorKey = bigActorKey;
    }
}

package sk.sivak.eldritchhorror.core.eventlistener.back.condition.detained;

import rx.Single;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionId;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionInfo;
import sk.sivak.eldritchhorror.core.constants.displayasset.DisplayAssetResponseType;
import sk.sivak.eldritchhorror.core.constants.displayasset.HideType;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardRequest;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardResponse;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.back.condition.AbstractConditionBackListener;
import sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils;
import sk.sivak.eldritchhorror.core.eventtype.data.investigator.DelayedData;

import static sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils.TEST_FAILED;
import static sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils.TEST_PASSED;
import static sk.sivak.eldritchhorror.core.eventtype.data.test.TestData.JUST_ONE;

public class DetainedConditionBackListener1 extends AbstractConditionBackListener {

    public DetainedConditionBackListener1(ConditionInfo conditionInfo) {
        super(conditionInfo);
    }

    @Override
    protected void execute() {
        // only if can spend clue
        ServicePlatform.get().getTokenService().canSpend(1,0,0,0).subscribe(spendData -> {
            if (spendData.hasEnough()) {
                onCanSpendClue();
            } else {
                onCanNotSpendClue();
            }
        });

    }

    private void onCanNotSpendClue() {
        TypewriterUtils.displayTestConditionButton(Stat.OBSERVATION, -1, getConditionInfo(), this::onSuccess, this::onFail);
    }

    private void onSuccess() {
        ServicePlatform.get().getService().hold();
        ServicePlatform.get().getEncounterService().typeFlavor("You catch the faint oily sheen floating across the tin cup and pour it down the floor drain instead. Parched but clear-headed, you outlast the lockup until they turn you loose at morning.");
        TypewriterUtils.confirmInfos("Discard this card").subscribe(this::onConfirmSuccessResult);
        ServicePlatform.get().getService().release();
    }

    private void onSpendClueSuccess() {
        ServicePlatform.get().getService().hold();
        ServicePlatform.get().getEncounterService().typeFlavor("You trade a page of your notes to the turnkey in exchange for clean water and a quiet release. By dawn, the heavy iron door clicks open and you step back into the alley.");
        TypewriterUtils.confirmInfos("Discard this card").subscribe(this::onConfirmSuccessResult);
        ServicePlatform.get().getService().release();
    }

    private void onFail() {
        ServicePlatform.get().getService().hold();
        ServicePlatform.get().getEncounterService().typeFlavor("Desperate thirst wins out, and the foul brackish water burns all the way down. Within minutes the damp stone walls begin to breathe and melt around you as fever grips your limbs.");
        TypewriterUtils.confirmInfos(
                "[#BAD]Gain a Poisoned Condition[]",
                "[#BAD]Gain a Hallucinations Condition[]",
                "[#BAD]Become Delayed[]",
                "[#GOOD]Discard this card[]").subscribe(this::onConfirmFailResult);
        ServicePlatform.get().getService().release();
    }

    private void onConfirmSuccessResult() {
        ServicePlatform.get().getEncounterService().hold();
        ServicePlatform.get().getEncounterService().finishTypewriterPaper();
        discardThisCard();
        ServicePlatform.get().getEncounterService().release();
    }

    private void onConfirmFailResult() {
        ServicePlatform.get().getEncounterService().hold();
        ServicePlatform.get().getEncounterService().finishTypewriterPaper();
        ServicePlatform.get().getGameService().gainCondition(ConditionId.POISONED);
        ServicePlatform.get().getGameService().gainCondition(ConditionId.HALLUCINATIONS);
        ServicePlatform.get().getInvestigatorService().becomeDelayed(new DelayedData(getActiveInvestigatorId(), true));
        discardThisCard();
        ServicePlatform.get().getEncounterService().release();
    }

    private void discardThisCard() {
        ShowCardRequest showCardRequest = new ShowCardRequest();
        showCardRequest.setConditionInfo(getConditionInfo());
        showCardRequest.setHideType(HideType.DISCARD_ALWAYS);
        showCardRequest.setTitle("Discard Detained Condition");
        showCardRequest.setDisplayAssetResponseType(DisplayAssetResponseType.OK);
        Single<ShowCardResponse> displayCondition = ServicePlatform.get().getGameService().showCard(showCardRequest);
        displayCondition.subscribe(response -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getService().discardConditionFromInvestigator(getActiveInvestigatorId(), getConditionInfo());
            ServicePlatform.get().getService().release();
        });
    }

    private void onCanSpendClue() {
        ServicePlatform.get().getService().hold();
        ServicePlatform.get().getEncounterService().typeInfo(TypewriterUtils.CHOOSE_ONE);
        String[] buttonTexts = new String[] {
                "[#BAD]Spend one Clue[]",
                "[#BAD]Test Observation[]"
        };
        ServicePlatform.get().getEncounterService().displayButtons(buttonTexts).subscribe(choice -> {
            if (choice == 0) {
                onSpendClueChoice();
            } else {
                onTestChoice();
            }
        });
        ServicePlatform.get().getService().release();
    }

    private void onTestChoice() {
        ServicePlatform.get().getEncounterService().hold();
        ServicePlatform.get().getEncounterService().hideTypewriterPaper();
        ServicePlatform.get().getTestService().test(Stat.OBSERVATION, -1, JUST_ONE, createConditionFlavorRequest()).subscribe(
                testData -> {
                    if (testData.isSuccessful()) {
                        ServicePlatform.get().getService().hold();
                        ServicePlatform.get().getEncounterService().showTypewriterPaper(false);
                        ServicePlatform.get().getEncounterService().typeInfo(TEST_PASSED);
                        onSuccess();
                        ServicePlatform.get().getService().release();
                    } else {
                        ServicePlatform.get().getService().hold();
                        ServicePlatform.get().getEncounterService().showTypewriterPaper(false);
                        ServicePlatform.get().getEncounterService().typeInfo(TEST_FAILED);
                        onFail();
                        ServicePlatform.get().getService().release();
                    }
                }
        );
        ServicePlatform.get().getEncounterService().release();
    }

    private void onSpendClueChoice() {
        ServicePlatform.get().getService().hold();
        ServicePlatform.get().getEncounterService().hideTypewriterPaper();
        ServicePlatform.get().getTokenService().spend(1,0,0,0).subscribe(spendData -> {
            if (spendData.hasEnough()) {
                ServicePlatform.get().getService().hold();
                spendData.pay();
                ServicePlatform.get().getEncounterService().showTypewriterPaper(false);
                onSpendClueSuccess();
                ServicePlatform.get().getService().release();
            } else {
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getEncounterService().showTypewriterPaper(false);
                onCanNotSpendClue();
                ServicePlatform.get().getService().release();
            }
        });
        ServicePlatform.get().getService().release();
    }
}

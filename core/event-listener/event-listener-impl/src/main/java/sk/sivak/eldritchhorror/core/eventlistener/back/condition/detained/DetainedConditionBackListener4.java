package sk.sivak.eldritchhorror.core.eventlistener.back.condition.detained;

import rx.Single;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionId;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionInfo;
import sk.sivak.eldritchhorror.core.constants.displayasset.DisplayAssetResponseType;
import sk.sivak.eldritchhorror.core.constants.displayasset.HideType;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardRequest;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardResponse;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.test.TestFlavorType;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.back.condition.AbstractConditionBackListener;
import sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils;
import sk.sivak.eldritchhorror.core.eventtype.data.test.TestFlavorRequest;

import static sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils.TEST_FAILED;
import static sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils.TEST_PASSED;
import static sk.sivak.eldritchhorror.core.eventtype.data.test.TestData.JUST_ONE;

public class DetainedConditionBackListener4 extends AbstractConditionBackListener {

    public DetainedConditionBackListener4(ConditionInfo conditionInfo) {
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
        TypewriterUtils.displayTestConditionButton(Stat.STRENGTH, -1, getConditionInfo(), this::onSuccess, this::onFail);
    }

    private void onSuccess() {
        ServicePlatform.get().getService().hold();
        ServicePlatform.get().getEncounterService().typeFlavor("You set your jaw against the sleet and haul load after load until the long shift ends without faltering. Seeing you will not break, the warden cuts you loose at dusk.");
        TypewriterUtils.confirmInfos("Discard this card").subscribe(this::onConfirmSuccessResult);
        ServicePlatform.get().getService().release();
    }

    private void onSpendClueSuccess() {
        ServicePlatform.get().getService().hold();
        ServicePlatform.get().getEncounterService().typeFlavor("You hand over a dossier of hard-won notes before the irons can close around your wrists. The warden pockets the papers and signs your release without another word.");
        TypewriterUtils.confirmInfos("Discard this card").subscribe(this::onConfirmSuccessResult);
        ServicePlatform.get().getService().release();
    }

    private void onFail() {
        ServicePlatform.get().getService().hold();
        ServicePlatform.get().getEncounterService().typeFlavor("A heavy coal cart slips on the icy cobbles and slams into your ribs as the guard's baton drives you back down. By the time they unchain you at the gate, every breath stabs like broken glass.");
        TypewriterUtils.confirmInfos(
                "[#BAD]Lose three Health[]",
                "[#BAD]Gain an Internal Injury Condition[]",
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
        ServicePlatform.get().getTokenService().loseHealth(3);
        ServicePlatform.get().getGameService().gainCondition(ConditionId.INTERNAL_INJURY);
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
                "[#BAD]Test Strength[]"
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
        ServicePlatform.get().getTestService().test(Stat.STRENGTH, -1, JUST_ONE, createConditionFlavorRequest()).subscribe(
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

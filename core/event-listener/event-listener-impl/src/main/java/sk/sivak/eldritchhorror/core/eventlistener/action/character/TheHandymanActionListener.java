package sk.sivak.eldritchhorror.core.eventlistener.action.character;

import java8.features.stream.Stream;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import sk.sivak.eldritchhorror.core.constants.action.ActionButtonData;
import sk.sivak.eldritchhorror.core.constants.asset.AssetInfo;
import sk.sivak.eldritchhorror.core.constants.card.CardInfo;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.constants.question.Question;
import sk.sivak.eldritchhorror.core.constants.reserve.ShowReserveDragAndDropOutput;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseAction;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseListener;
import sk.sivak.eldritchhorror.core.eventtype.SelectCardData;

import java.util.List;

/**
 * @author msivak
 */
public class TheHandymanActionListener extends AbstractActionPhaseListener<TheHandymanActionListener.TheHandymanAction> {

    private static final Logger logger = LogManager.getLogger(TheHandymanActionListener.class);

    public TheHandymanActionListener() {
        name = "Check\nReserve";
    }

    @Override
    protected String getAdditionalInfo() {
        if (isDisabled()) {
            return null;
        }
        List<AssetInfo> reserve = ServicePlatform.get().getAssetDeck().getReserve();

        StringBuilder sb = new StringBuilder();
        for (AssetInfo asset : reserve) {
            sb.append(asset.getName()).append(" (").append(asset.getCost()).append(")").append("\n");
        }
        return sb.toString();
    }

    private List<AssetInfo> findEligibleAssets(List<AssetInfo> reserve) {
        int maxCost = getActiveInvestigator().getFocusTokens() > 0 ? 2 : 1;
        return Stream.collectToList(reserve, assetInfo -> assetInfo.getCost() <= maxCost);
    }

    @Override
    protected String getGeneralDescription() {
        return SkillId.THE_HANDYMAN_ACTION.getDescriptionKey();
    }

    @Override
    protected TheHandymanAction createAction() {
        return new TheHandymanAction();
    }

    @Override
    protected SkillId getSkillId() { return SkillId.THE_HANDYMAN_ACTION; }
    @Override protected boolean isVisible() {
        return hasActiveInvestigatorSkill(SkillId.THE_HANDYMAN_ACTION);
    }

    @Override
    protected boolean isDisabled() {
        return false;
    }

    @Override
    protected ActionButtonData.ActionButtonId getActionButtonId() {
        return ActionButtonData.ActionButtonId.INVESTIGATOR;
    }

    @Override
    protected String getTexturePath() {
        return "investigator/THE_HANDYMAN.png";
    }

    @Override
    protected float getScaleDownPercentage() {
        return 0.75f;
    }

    @Override
    protected boolean isNotRecommended() {
        return false;
    }

    protected class TheHandymanAction extends AbstractActionPhaseAction {

        @Override
        public void execute() {
            List<AssetInfo> reserve = ServicePlatform.get().getAssetDeck().getReserve();
            List<AssetInfo> eligibleAssets = findEligibleAssets(reserve);

            if (eligibleAssets.isEmpty()) {
                discardOneAsset(reserve);
            } else {
                Question<Boolean> question = new Question<>();
                question.setPortraitBeforeTitle(getInvestigators().getActiveInvestigatorId());
                Question.SelectComponentsTableData<AssetInfo> tableData = new Question.SelectComponentsTableData<>();
                tableData.setType(Question.SelectComponentsTableType.CARDS);
                tableData.setAvailableKeys(eligibleAssets);
                question.setSelectComponentsTableData(tableData);
                question.setTitle("Gain one Asset? (Value 2 costs 1 Focus)");
                question.setOptions(Question.Option.noYesOptions);
                ServicePlatform.get().getGameService().<Boolean, CardInfo>ask(question).subscribe(answer -> {
                    if (!answer.getResponseData()) {
                        discardOneAsset(reserve);
                        return;
                    }
                    ServicePlatform.get().getService().hold();
                    onPickAssetFromReserve(answer.getAdditionalData());
                    ServicePlatform.get().getTokenService().convertToNull();
                    ServicePlatform.get().getService().release();
                });
            }
        }

        private void onPickAssetFromReserve(CardInfo selectedAsset) {
            if (selectedAsset == null) {
                SelectCardData selectCardData = new SelectCardData();
                selectCardData.setAvailableCards(findEligibleAssets(ServicePlatform.get().getAssetDeck().getReserve()));
                selectCardData.setHideText("Display Reserve?");
                selectCardData.setTitleText("Select Asset");
                ServicePlatform.get().getCardService().selectSingleCard(selectCardData).subscribe(this::onSelectedCardToGain);
            } else {
                onSelectedCardToGain(selectedAsset);
            }
        }

        private void onSelectedCardToGain(CardInfo cardToGain) {
            AssetInfo asset = (AssetInfo) cardToGain;
            ServicePlatform.get().getService().hold();
            if (asset.getCost() >= 2) {
                ServicePlatform.get().getTokenService().loseFocus();
            }
            ServicePlatform.get().getGameService().gainAsset(asset);
            ServicePlatform.get().getCardService().refillReserve();
            ServicePlatform.get().getGameService().convertToNull();
            ServicePlatform.get().getService().release();
        }

        private void discardOneAsset(List<AssetInfo> reserve) {
            Question<Object> question = new Question<>();
            question.setPortraitBeforeTitle(getInvestigators().getActiveInvestigatorId());
            Question.SelectComponentsTableData<AssetInfo> tableData = new Question.SelectComponentsTableData<>();
            tableData.setType(Question.SelectComponentsTableType.CARDS);
            tableData.setAvailableKeys(reserve);
            question.setSelectComponentsTableData(tableData);
            question.setTitle("Discard one Asset (Free Action)");
            question.setOptions(Question.Option.okOption);
            ServicePlatform.get().getGameService().<Object, CardInfo>ask(question).subscribe(ok -> {
                onDiscardAssetFromReserve(ok.getAdditionalData());
            });
        }

        private void onDiscardAssetFromReserve(CardInfo selectedAsset) {
            if (selectedAsset != null) {
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getCardService().discardAssetFromReserve(selectedAsset);
                ServicePlatform.get().getCardService().refillReserve();
                ServicePlatform.get().getBasicActionService().addFreeAction();
                ServicePlatform.get().getGameService().convertToNull();
                ServicePlatform.get().getService().release();
            } else {
                SelectCardData selectCardData = new SelectCardData();
                selectCardData.setTitleText("Select Asset to replace");
                selectCardData.setHideText("Display Reserve?");
                selectCardData.setAvailableCards(ServicePlatform.get().getAssetDeck().getReserve());
                ServicePlatform.get().getCardService().selectSingleCard(selectCardData).subscribe(this::onDiscardAssetFromReserve);
            }
        }
    }
}

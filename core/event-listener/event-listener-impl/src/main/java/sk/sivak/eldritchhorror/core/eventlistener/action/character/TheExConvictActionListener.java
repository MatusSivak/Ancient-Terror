package sk.sivak.eldritchhorror.core.eventlistener.action.character;

import java8.features.function.Predicate;
import java8.features.stream.Stream;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import rx.Single;
import sk.sivak.eldritchhorror.core.constants.action.ActionButtonData;
import sk.sivak.eldritchhorror.core.constants.asset.AssetInfo;
import sk.sivak.eldritchhorror.core.constants.asset.AssetTrait;
import sk.sivak.eldritchhorror.core.constants.card.CardInfo;
import sk.sivak.eldritchhorror.core.constants.displayasset.DisplayAssetResponseType;
import sk.sivak.eldritchhorror.core.constants.displayasset.HideType;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardRequest;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.constants.question.Answer;
import sk.sivak.eldritchhorror.core.constants.question.Question;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseAction;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseListener;
import sk.sivak.eldritchhorror.core.eventtype.SelectCardData;

import java.util.Collections;
import java.util.List;

/**
 * @author msivak
 */
public class TheExConvictActionListener extends AbstractActionPhaseListener<TheExConvictActionListener.TheExConvictAction> {

    private static final Logger logger = LogManager.getLogger(TheExConvictActionListener.class);

    public TheExConvictActionListener() {
        name = "Trade\nAsset";
    }

    @Override
    protected String getAdditionalInfo() {
        if (isDisabled()) {
            return null;
        }
        List<AssetInfo> reserve = ServicePlatform.get().getAssetDeck().getReserve();

        List<AssetInfo> itemsOrTrinkets = findItemsOrTrinkets(reserve);
        StringBuilder sb = new StringBuilder();
        for (AssetInfo itemsOrTrinket : itemsOrTrinkets) {
            sb.append(itemsOrTrinket.getName()).append(" (").append(itemsOrTrinket.getCost()).append(")").append("\n");
        }
        return sb.toString();
    }

    private List<AssetInfo> findItemsOrTrinkets(List<AssetInfo> assets) {
        Predicate<AssetInfo> predicate = assetInfo ->
                assetInfo.getTraits().contains(AssetTrait.ITEM) ||
                        assetInfo.getTraits().contains(AssetTrait.TRINKET);

        return Stream.collectToList(assets, predicate);
    }

    @Override
    protected String getGeneralDescription() {
        return SkillId.THE_EX_CONVICT_ACTION.getDescriptionKey();
    }

    @Override
    protected TheExConvictActionListener.TheExConvictAction createAction() {
        return new TheExConvictActionListener.TheExConvictAction();
    }

    @Override
    protected SkillId getSkillId() { return SkillId.THE_EX_CONVICT_ACTION; }
    @Override protected boolean isVisible() {
        return hasActiveInvestigatorSkill(SkillId.THE_EX_CONVICT_ACTION);
    }

    @Override
    protected boolean isDisabled() {
        if (isItemOrTrinketNotPresent(ServicePlatform.get().getAssetDeck().getAssets(getInvestigators().getActiveInvestigatorId()))) {
            disabledReason = "You don't own any Items or Trinkets";
            return true;
        }

        if (isItemOrTrinketNotPresent(ServicePlatform.get().getAssetDeck().getReserve())) {
            disabledReason = "No Items or Trinkets in Reserve.";
            return true;
        }
        return false;
    }

    private boolean isItemOrTrinketNotPresent(List<AssetInfo> assets) {
        return !Stream.anyMatch(assets, assetInfo ->
                assetInfo.getTraits().contains(AssetTrait.ITEM) ||
                        assetInfo.getTraits().contains(AssetTrait.TRINKET));
    }

    @Override
    protected ActionButtonData.ActionButtonId getActionButtonId() {
        return ActionButtonData.ActionButtonId.INVESTIGATOR;
    }

    @Override
    protected String getTexturePath() {
        return "investigator/THE_EX_CONVICT.png";
    }

    @Override
    protected float getScaleDownPercentage() {
        return 0.75f;
    }

    @Override
    protected boolean isNotRecommended() {
        return false;
    }

    protected class TheExConvictAction extends AbstractActionPhaseAction {

        private AssetInfo assetToDiscard;
        private List<AssetInfo> itemsOrTrinkets;

        @Override
        public void execute() {
            logger.info("Executing the ex convict action...");

            List<AssetInfo> assets = ServicePlatform.get().getAssetDeck().getAssets(getInvestigators().getActiveInvestigatorId());
            SelectCardData selectCardData = new SelectCardData();
            selectCardData.setHideText("Display assets?");
            selectCardData.setTitleText("Select Item or Trinket to discard");
            selectCardData.setAvailableCards(findItemsOrTrinkets(assets));

            ServicePlatform.get().getCardService().selectSingleCard(selectCardData).subscribe(this::onSelectedCardToDiscard);
        }

        private void onSelectedCardToDiscard(CardInfo cardToDiscard) {
            this.assetToDiscard = ((AssetInfo) cardToDiscard);
            int maxBonus = getActiveInvestigator().getFocusTokens() > 0 ? 2 : 1;
            itemsOrTrinkets = findItemsOrTrinkets(ServicePlatform.get().getAssetDeck().getReserve());
            itemsOrTrinkets = Stream.collectToList(itemsOrTrinkets, itemOrTrinket -> itemOrTrinket.getCost() <= assetToDiscard.getCost() + maxBonus);

            if (itemsOrTrinkets.size() == 0) {
                showNothingWithinValue();
                return;
            }

            askToPickAssetFromReserve();
        }

        private void askToPickAssetFromReserve() {
            Question<Boolean> question = new Question<>();
            question.addOption(new Question.Option<>("No", false, 0x800000ff))
                    .addOption(new Question.Option<>("Yes", true, 0x008000ff));

            question.setTitle("Trade " + assetToDiscard.getName() + " for other asset?");
            Question.SelectComponentsTableData<AssetInfo> tableData = new Question.SelectComponentsTableData<>();
            tableData.setType(Question.SelectComponentsTableType.CARDS);
            tableData.setAvailableKeys(itemsOrTrinkets);
            question.setSelectComponentsTableData(tableData);
            Single<Answer<Boolean, CardInfo>> ask = ServicePlatform.get().getGameService().ask(question);
            ask.subscribe(this::pickAssetFromReserveAnswer);
        }

        private void pickAssetFromReserveAnswer(Answer<Boolean, CardInfo> answer) {
            if (answer.getResponseData()) {
                onPickAssetFromReserve(answer.getAdditionalData());
            } else {
                onNothingToTradeFor();
            }
        }

        private void onPickAssetFromReserve(CardInfo selectedAsset) {
            if (selectedAsset == null) {
                SelectCardData selectCardData = new SelectCardData();
                selectCardData.setAvailableCards(itemsOrTrinkets);
                selectCardData.setHideText("Display Reserve?");
                selectCardData.setTitleText("Select Trinket or Item");
                ServicePlatform.get().getCardService().selectSingleCard(selectCardData).subscribe(this::onSelectedCardToGain);
            } else {
                onSelectedCardToGain(selectedAsset);
            }
        }

        private void showNothingWithinValue() {
            Question<Boolean> question = new Question<>();
            question.setOptions(Collections.singletonList(new Question.Option<>("OK", Boolean.TRUE)));
            question.setTitle("Nothing to trade for.");
            ServicePlatform.get().getGameService().ask(question).subscribe((response) -> onNothingToTradeFor());
        }

        private void onNothingToTradeFor() {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getBasicActionService().addFreeAction();
            ServicePlatform.get().getBasicActionService().removePerformedAction(TheExConvictAction.this);
            ServicePlatform.get().getService().convertToNull();
            ServicePlatform.get().getService().release();
        }

        private void onSelectedCardToGain(CardInfo cardToGain) {
            AssetInfo gainedAsset = (AssetInfo) cardToGain;
            ServicePlatform.get().getService().hold();
            if (gainedAsset.getCost() > assetToDiscard.getCost() + 1) {
                ServicePlatform.get().getTokenService().loseFocus();
            }
            showDiscardInfo();
            ServicePlatform.get().getGameService().gainAsset(gainedAsset);
            ServicePlatform.get().getCardService().refillReserve();
            ServicePlatform.get().getGameService().convertToNull();
            ServicePlatform.get().getService().release();
        }

        private void showDiscardInfo() {
            ShowCardRequest request = new ShowCardRequest();
            request.setHideType(HideType.DISCARD_ALWAYS);
            request.setAssetInfo(assetToDiscard);
            request.setTitle("Discard " + assetToDiscard.getName());
            request.setDisplayAssetResponseType(DisplayAssetResponseType.NOTHING);

            ServicePlatform.get().getGameService().showCard(request).subscribe(response -> onDiscardAssetConfirm());
        }

        private void onDiscardAssetConfirm() {
            ServicePlatform.get().getService().discardAssetFromInvestigator(getInvestigators().getActiveInvestigatorId(), assetToDiscard, false);
        }
    }
}

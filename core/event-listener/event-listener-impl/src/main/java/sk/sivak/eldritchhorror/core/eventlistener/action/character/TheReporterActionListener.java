package sk.sivak.eldritchhorror.core.eventlistener.action.character;

import sk.sivak.eldritchhorror.core.constants.action.ActionButtonData;
import sk.sivak.eldritchhorror.core.constants.asset.AssetInfo;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseAction;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseListener;
import sk.sivak.eldritchhorror.core.eventtype.SelectCardData;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;
import java.util.ArrayList;
import java.util.List;

public class TheReporterActionListener extends AbstractActionPhaseListener<TheReporterActionListener.CharacterAction> {
    public TheReporterActionListener() { name = "Sources"; }
    @Override protected String getAdditionalInfo() { return null; }
    @Override protected String getGeneralDescription() { return SkillId.THE_REPORTER_ACTION.getDescriptionKey(); }
    @Override protected CharacterAction createAction() { return new CharacterAction(); }
    @Override protected SkillId getSkillId() { return SkillId.THE_REPORTER_ACTION; }
    @Override protected boolean isVisible() { return hasActiveInvestigatorSkill(SkillId.THE_REPORTER_ACTION); }
    @Override protected boolean isDisabled() {
        if (ServicePlatform.get().getAssetDeck().getReserve().isEmpty()) {
            disabledReason = "Reserve is empty.";
            return true;
        }
        if (eligibleReserveAssets().isEmpty()) {
            disabledReason = "No Asset in Reserve within your Influence.";
            return true;
        }
        return false;
    }
    @Override protected boolean isNotRecommended() { return false; }
    @Override protected ActionButtonData.ActionButtonId getActionButtonId() { return ActionButtonData.ActionButtonId.INVESTIGATOR; }
    @Override protected String getTexturePath() { return "investigator/THE_REPORTER.png"; }

    private int budget() {
        InvestigatorRead investigator = getActiveInvestigator();
        return investigator.getInfo().getBaseStat(Stat.INFLUENCE) + investigator.getStatBonus(Stat.INFLUENCE);
    }

    private List<AssetInfo> eligibleReserveAssets() {
        int maxCost = budget();
        List<AssetInfo> result = new ArrayList<>();
        for (AssetInfo asset : ServicePlatform.get().getAssetDeck().getReserve()) {
            if (asset.getCost() <= maxCost) {
                result.add(asset);
            }
        }
        return result;
    }

    protected class CharacterAction extends AbstractActionPhaseAction {
        @Override public void execute() {
            SelectCardData selectCardData = new SelectCardData();
            selectCardData.setTitleText("Select 1 Asset (value <= " + budget() + ")");
            selectCardData.setHideText("Display Reserve?");
            selectCardData.setAvailableCards(eligibleReserveAssets());
            ServicePlatform.get().getCardService().selectSingleCard(selectCardData).subscribe(card -> {
                if (card == null) {
                    ServicePlatform.get().getService().convertToNull();
                    return;
                }
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getGameService().gainAsset((AssetInfo) card);
                ServicePlatform.get().getCardService().refillReserve();
                ServicePlatform.get().getService().convertToNull();
                ServicePlatform.get().getService().release();
            });
        }
    }
}

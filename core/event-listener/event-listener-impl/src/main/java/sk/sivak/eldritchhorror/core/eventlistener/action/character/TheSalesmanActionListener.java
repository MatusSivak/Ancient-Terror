package sk.sivak.eldritchhorror.core.eventlistener.action.character;

import sk.sivak.eldritchhorror.core.constants.action.ActionButtonData;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseAction;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseListener;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;
import sk.sivak.eldritchhorror.core.constants.artifact.ArtifactInfo;
import sk.sivak.eldritchhorror.core.constants.asset.AssetInfo;
import sk.sivak.eldritchhorror.core.constants.asset.AssetTrait;
import sk.sivak.eldritchhorror.core.constants.card.CardInfo;
import sk.sivak.eldritchhorror.core.constants.trade.TradeData;
import sk.sivak.eldritchhorror.core.eventtype.data.investigator.InvestigatorRestriction;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class TheSalesmanActionListener extends AbstractActionPhaseListener<TheSalesmanActionListener.CharacterAction> {
    public TheSalesmanActionListener() { name = "Make a\nDeal"; }
    @Override protected String getAdditionalInfo() { return null; }
    @Override protected String getGeneralDescription() { return SkillId.THE_SALESMAN_ACTION.getDescriptionKey(); }
    @Override protected CharacterAction createAction() { return new CharacterAction(); }
    @Override protected SkillId getSkillId() { return SkillId.THE_SALESMAN_ACTION; }
    @Override protected boolean isVisible() { return hasActiveInvestigatorSkill(SkillId.THE_SALESMAN_ACTION); }
    @Override protected boolean isDisabled() {
        if (getInvestigators().getOnBoardInvestigators().size() < 2) {
            disabledReason = "No one to trade with.";
            return true;
        }
        disabledReason = "No one has Items, Trinkets, or Tickets to trade.";
        return partners().isEmpty();
    }
    @Override protected boolean isNotRecommended() { return false; }
    @Override protected ActionButtonData.ActionButtonId getActionButtonId() { return ActionButtonData.ActionButtonId.INVESTIGATOR; }
    @Override protected String getTexturePath() { return "investigator/THE_SALESMAN.png"; }

    private static boolean isTradeable(Set<AssetTrait> traits) {
        return traits != null && (traits.contains(AssetTrait.ITEM) || traits.contains(AssetTrait.TRINKET));
    }

    private static List<CardInfo> tradeableCards(InvestigatorId investigatorId) {
        List<CardInfo> result = new ArrayList<>();
        for (AssetInfo asset : ServicePlatform.get().getAssetDeck().getAssets(investigatorId))
            if (isTradeable(asset.getTraits())) result.add(asset);
        for (ArtifactInfo artifact : ServicePlatform.get().getArtifactsDeck().getArtifacts(investigatorId))
            if (isTradeable(artifact.getTraits())) result.add(artifact);
        return result;
    }

    private static void filterOutCardsWithSameId(List<CardInfo> sourceCards, List<CardInfo> targetCards) {
        Iterator<CardInfo> iterator = sourceCards.iterator();
        while (iterator.hasNext()) {
            CardInfo sourceCard = iterator.next();
            for (CardInfo targetCard : targetCards) {
                if (targetCard.getId().equals(sourceCard.getId())) {
                    iterator.remove();
                    targetCards.remove(targetCard);
                    break;
                }
            }
        }
    }

    private boolean hasTickets(InvestigatorId investigatorId) {
        InvestigatorRead investigator = getInvestigators().getInvestigator(investigatorId);
        return investigator != null && (investigator.getTrainTickets() > 0 || investigator.getShipTickets() > 0);
    }

    private List<InvestigatorId> partners() {
        InvestigatorId actorId = getInvestigators().getActiveInvestigatorId();
        boolean actorHasTickets = hasTickets(actorId);
        List<InvestigatorId> result = new ArrayList<>();
        for (InvestigatorRead investigator : getInvestigators().getOnBoardInvestigators()) {
            InvestigatorId id = investigator.getInfo().getInvestigatorId();
            if (id == actorId) continue;
            List<CardInfo> source = tradeableCards(actorId);
            List<CardInfo> target = tradeableCards(id);
            filterOutCardsWithSameId(source, target);
            if (!source.isEmpty() || !target.isEmpty() || actorHasTickets || hasTickets(id)) result.add(id);
        }
        return result;
    }

    private TradeData.TokenTrading ticketTokens(InvestigatorId investigatorId) {
        InvestigatorRead investigator = getInvestigators().getInvestigator(investigatorId);
        TradeData.TokenTrading tokenTrading = new TradeData.TokenTrading();
        TradeData.Tokens tokens = new TradeData.Tokens();
        if (investigator != null) {
            tokens.setTrainTickets(investigator.getTrainTickets());
            tokens.setShipTickets(investigator.getShipTickets());
        }
        tokenTrading.setBeforeTrade(tokens);
        return tokenTrading;
    }

    protected class CharacterAction extends AbstractActionPhaseAction {
        @Override public void execute() {
            InvestigatorId actorId = getInvestigators().getActiveInvestigatorId();
            InvestigatorRestriction restriction = new InvestigatorRestriction(true);
            restriction.addAllowedInvestigators(partners());
            restriction.addDisabledInvestigator(actorId);
            ServicePlatform.get().getInvestigatorService().selectInvestigator(restriction).subscribe(targetId -> trade(actorId, targetId));
        }

        private void trade(InvestigatorId actorId, InvestigatorId targetId) {
            List<CardInfo> sourceCards = tradeableCards(actorId);
            List<CardInfo> targetCards = tradeableCards(targetId);
            filterOutCardsWithSameId(sourceCards, targetCards);
            TradeData tradeData = new TradeData();
            tradeData.setSourceInvestigatorId(actorId);
            tradeData.setSourceTokenTrading(ticketTokens(actorId));
            tradeData.setSourceCards(sourceCards);
            tradeData.setTargetInvestigatorId(targetId);
            tradeData.setTargetTokenTrading(ticketTokens(targetId));
            tradeData.setTargetCards(targetCards);
            ServicePlatform.get().getBasicActionService().psychicAction(tradeData);
        }
    }
}

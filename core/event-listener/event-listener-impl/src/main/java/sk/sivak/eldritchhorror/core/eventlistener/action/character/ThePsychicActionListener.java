package sk.sivak.eldritchhorror.core.eventlistener.action.character;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import sk.sivak.eldritchhorror.core.constants.action.ActionButtonData;
import sk.sivak.eldritchhorror.core.constants.asset.AssetInfo;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.question.Question;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.constants.trade.TradeData;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseAction;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseListener;
import sk.sivak.eldritchhorror.core.eventtype.data.investigator.InvestigatorRestriction;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;

import java.util.Collections;
import java.util.List;

/**
 * @author msivak
 */
public class ThePsychicActionListener extends AbstractActionPhaseListener<ThePsychicActionListener.ThePsychicAction> {

    private static final Logger logger = LogManager.getLogger(ThePsychicActionListener.class);

    public ThePsychicActionListener() {
        name = "Trade\nClues";
    }

    @Override
    protected String getAdditionalInfo() {
        if (isDisabled()) {
            return null;
        }

        InvestigatorId actorId = getInvestigators().getActiveInvestigatorId();
        StringBuilder sb = new StringBuilder();
        for (InvestigatorRead investigator : ServicePlatform.get().getInvestigators().getOnBoardInvestigators()) {
            if (investigator.getInfo().getInvestigatorId() == actorId) {
                continue;
            }
            sb.append(investigator.getInfo().getInvestigatorId().toString());
            sb.append(" (");
            sb.append(ServicePlatform.get().getCluePool().getClueCount(investigator.getInfo().getInvestigatorId()));
            sb.append(")");
            sb.append("\n");
        }
        return sb.toString();
    }

    @Override
    protected String getGeneralDescription() {
        return SkillId.THE_PSYCHIC_ACTION.getDescriptionKey();
    }

    @Override
    protected ThePsychicAction createAction() {
        return new ThePsychicAction();
    }

    @Override
    protected SkillId getSkillId() { return SkillId.THE_PSYCHIC_ACTION; }
    @Override protected boolean isVisible() {
        return hasActiveInvestigatorSkill(SkillId.THE_PSYCHIC_ACTION);
    }

    @Override
    protected boolean isDisabled() {
        if (ServicePlatform.get().getInvestigators().getOnBoardInvestigators().size() < 2) {
            disabledReason = "No one to trade with.";
            return true;
        }
        int ownedClues = 0;
        int ownedFocus = 0;
        for (InvestigatorRead onBoardInvestigator : ServicePlatform.get().getInvestigators().getOnBoardInvestigators()) {
            ownedClues += ServicePlatform.get().getCluePool().getClueCount(onBoardInvestigator.getInfo().getInvestigatorId());
            ownedFocus += onBoardInvestigator.getFocusTokens();
        }
        if (ownedClues == 0 && ownedFocus == 0) {
            disabledReason = "No one owns any Clue or Focus.";
            return true;
        }
        return false;
    }

    @Override
    protected ActionButtonData.ActionButtonId getActionButtonId() {
        return ActionButtonData.ActionButtonId.INVESTIGATOR;
    }

    @Override
    protected String getTexturePath() {
        return "investigator/THE_PSYCHIC.png";
    }

    @Override
    protected float getScaleDownPercentage() {
        return 0.75f;
    }

    @Override
    protected boolean isNotRecommended() {
        return false;
    }

    protected class ThePsychicAction extends AbstractActionPhaseAction {

        @Override
        public void execute() {
            InvestigatorId actorId = getInvestigators().getActiveInvestigatorId();
            InvestigatorRestriction restriction = new InvestigatorRestriction(true);
            restriction.addDisabledInvestigator(actorId);
            if (!hasClueOrFocus(actorId)) {
                for (InvestigatorRead otherInvestigator : ServicePlatform.get().getInvestigators().getOnBoardInvestigators()) {
                    if (hasClueOrFocus(otherInvestigator.getInfo().getInvestigatorId())) {
                        continue;
                    }
                    restriction.addDisabledInvestigator(otherInvestigator.getInfo().getInvestigatorId());
                }
            }
            ServicePlatform.get().getInvestigatorService().selectInvestigator(restriction)
                    .subscribe(targetId -> onSelectedTarget(actorId, targetId));

            logger.info("Executing psychic action...");
        }

        private void onSelectedTarget(InvestigatorId actorId, InvestigatorId targetInvestigatorId) {
            int sourceClues = ServicePlatform.get().getCluePool().getClueCount(actorId);
            int targetClues = ServicePlatform.get().getCluePool().getClueCount(targetInvestigatorId);
            InvestigatorRead actor = ServicePlatform.get().getInvestigators().getInvestigator(actorId);
            InvestigatorRead target = ServicePlatform.get().getInvestigators().getInvestigator(targetInvestigatorId);
            boolean canTradeClues = sourceClues > 0 || targetClues > 0;
            boolean canGiveFocus = actor.getFocusTokens() > 0 && target.getFocusTokens() < 2;
            boolean canTakeFocus = target.getFocusTokens() > 0 && actor.getFocusTokens() < 2;

            if (!canGiveFocus && !canTakeFocus) {
                tradeWithSelectedInvestigator(actorId, targetInvestigatorId);
                return;
            }
            Question<String> question = new Question<>();
            question.setTitle("Trade Clues or transfer Focus?");
            question.setPortraitBeforeTitle(actorId);
            java.util.List<Question.Option<String>> options = new java.util.ArrayList<>();
            if (canTradeClues) {
                options.add(new Question.Option<>("Trade Clues", "CLUES", 0x008000ff));
            }
            if (canGiveFocus) {
                options.add(new Question.Option<>("Give 1 Focus", "GIVE_FOCUS", 0x004080ff));
            }
            if (canTakeFocus) {
                options.add(new Question.Option<>("Take 1 Focus", "TAKE_FOCUS", 0x004080ff));
            }
            question.setOptions(options);
            ServicePlatform.get().getGameService().ask(question).subscribe(answer -> {
                String choice = answer.getResponseData();
                if ("CLUES".equals(choice)) {
                    tradeWithSelectedInvestigator(actorId, targetInvestigatorId);
                } else if ("GIVE_FOCUS".equals(choice)) {
                    transferFocus(actorId, targetInvestigatorId, actorId);
                } else if ("TAKE_FOCUS".equals(choice)) {
                    transferFocus(targetInvestigatorId, actorId, actorId);
                }
            });
        }

        private void transferFocus(InvestigatorId fromId, InvestigatorId toId, InvestigatorId actorId) {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(fromId);
            ServicePlatform.get().getTokenService().loseFocus();
            ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(toId);
            ServicePlatform.get().getTokenService().gainFocus();
            ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(actorId);
            ServicePlatform.get().getService().convertToNull();
            ServicePlatform.get().getService().release();
        }

        private void tradeWithSelectedInvestigator(InvestigatorId actorId, InvestigatorId targetInvestigatorId) {
            int sourceClues = ServicePlatform.get().getCluePool().getClueCount(actorId);
            int targetClues = ServicePlatform.get().getCluePool().getClueCount(targetInvestigatorId);
            TradeData tradeData = new TradeData();

            tradeData.setSourceInvestigatorId(actorId);
            TradeData.TokenTrading sourceTokenTrading = new TradeData.TokenTrading();
            TradeData.Tokens sourceBeforeTrade = new TradeData.Tokens();
            sourceBeforeTrade.setClues(sourceClues);
            sourceTokenTrading.setBeforeTrade(sourceBeforeTrade);
            tradeData.setSourceTokenTrading(sourceTokenTrading);

            tradeData.setTargetInvestigatorId(targetInvestigatorId);
            TradeData.TokenTrading targetTokenTrading = new TradeData.TokenTrading();
            TradeData.Tokens targetBeforeTrade = new TradeData.Tokens();
            targetBeforeTrade.setClues(targetClues);
            targetTokenTrading.setBeforeTrade(targetBeforeTrade);
            tradeData.setTargetTokenTrading(targetTokenTrading);

            tradeData.setSourceCards(Collections.emptyList());
            tradeData.setTargetCards(Collections.emptyList());

            ServicePlatform.get().getBasicActionService().psychicAction(tradeData);
        }
    }

    private boolean hasClueOrFocus(InvestigatorId investigatorId) {
        if (ServicePlatform.get().getCluePool().getClueCount(investigatorId) > 0) {
            return true;
        }
        InvestigatorRead investigator = ServicePlatform.get().getInvestigators().getInvestigator(investigatorId);
        return investigator != null && investigator.getFocusTokens() > 0;
    }
}

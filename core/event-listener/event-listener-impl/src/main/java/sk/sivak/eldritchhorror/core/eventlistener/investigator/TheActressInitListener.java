package sk.sivak.eldritchhorror.core.eventlistener.investigator;

import rx.Single;
import sk.sivak.eldritchhorror.core.constants.asset.AssetId;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.question.Answer;
import sk.sivak.eldritchhorror.core.constants.question.Question;
import sk.sivak.eldritchhorror.core.eventlistener.EventListenerImpl;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.test.FreeRerollPolicy;
import sk.sivak.eldritchhorror.core.eventtype.BeforeAfterEvent;
import sk.sivak.eldritchhorror.core.eventtype.data.GainAssetFromDeckData;
import sk.sivak.eldritchhorror.core.eventtype.data.test.TestData;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;

import java.util.Arrays;

/**
 * @author msivak
 */
public class TheActressInitListener extends AbstractInvestigatorInitListener {

    private ImproveSkillListener improveSkillListener;
    private TheActressPassiveListener theActressPassiveListener;

    @Override
    protected InvestigatorId getInvestigatorId() {
        return InvestigatorId.THE_ACTRESS;
    }

    @Override
    protected void initInvestigator() {
        improveSkillListener = new ImproveSkillListener();
        getEventQueue().addAfterEventListener(improveSkillListener, BeforeAfterEvent.SHOW_PHASE);

        theActressPassiveListener = new TheActressPassiveListener();
        getEventQueue().addAfterEventListener(theActressPassiveListener, BeforeAfterEvent.SHOW_ROLLED_DICES);

        getService().hold();
        getService().gainAssetFromDeck(getInvestigatorId(), AssetId.FINE_CLOTHES);
        getService().convertFromTo(GainAssetFromDeckData.class, InvestigatorId.class, (in) -> eventData);
        getService().registerNewInvestigatorAction(getInvestigatorId());
        getService().release();
    }

    @Override
    public void justRegisterListeners() {
        theActressPassiveListener = new TheActressPassiveListener();
        getEventQueue().addAfterEventListener(theActressPassiveListener, BeforeAfterEvent.SHOW_ROLLED_DICES);
    }

    @Override
    public void unregisterInvestigator() {
        getEventQueue().unregisterListener(improveSkillListener);
        getEventQueue().unregisterListener(theActressPassiveListener);
        getEventQueue().unregisterListener(this);
    }

    private class ImproveSkillListener extends EventListenerImpl<Void> {

        @Override
        public void onNotify(Void eventData) {
            getEventQueue().unregisterListener(this);
            ServicePlatform.get().getService().addEventCommand(in -> {
                InvestigatorId activeInvestigatorId = ServicePlatform.get().getInvestigators().getActiveInvestigatorId();
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(InvestigatorId.THE_ACTRESS);
                ServicePlatform.get().getInvestigatorService().showActiveInvestigator(false);
                Question<Object> question = new Question<>();
                question.setTitle("The Actress starts with one skill improved.");
                question.setPortraitBeforeTitle(InvestigatorId.THE_ACTRESS);
                question.setOptions(Question.Option.okOption);
                ServicePlatform.get().getGameService().ask(question).subscribe(answer -> {
                    ServicePlatform.get().getService().hold();
                    ServicePlatform.get().getInvestigatorService().improveSkill(null);
                    ServicePlatform.get().getService().convertToNull();
                    ServicePlatform.get().getService().release();
                });
                ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(activeInvestigatorId);
                ServicePlatform.get().getInvestigatorService().showActiveInvestigator(false);
                ServicePlatform.get().getService().convertToNull();
                ServicePlatform.get().getService().release();
            });
        }

        @Override
        public Class<Void> getDataClass() {
            return Void.class;
        }
    }

    private class TheActressPassiveListener extends EventListenerImpl<TestData> {

        @Override
        public void onNotify(TestData eventData) {
            if (!isActiveInvestigatorWithAbility()) {
                return;
            }
            if (eventData.hasReachedMinScoreToEndTest()) {
                return;
            }
            if (eventData.getCalculatedDicePool() <= eventData.getScore()) {
                return;
            }
            InvestigatorRead active = ServicePlatform.get().getInvestigators().getActiveInvestigator();
            if (active == null || eventData.getStat() == null || active.getStatBonus(eventData.getStat()) <= 0) {
                return;
            }

            askQuestion(active.getInfo().getInvestigatorId(), eventData.getStat(),
                    FreeRerollPolicy.canAutoAccept(eventData, 1)).subscribe(answer -> {
                if (Boolean.TRUE.equals(answer.getResponseData())) {
                    ServicePlatform.get().getTestService().rerollDie(eventData);
                } else {
                    ServicePlatform.get().getService().convertTo(TestData.class, () -> eventData);
                }
            });
        }

        private Single<Answer<Boolean, Object>> askQuestion(InvestigatorId ownerId, Stat stat, boolean safeReroll) {
            Question<Boolean> question = new Question<>();
            question.setTitle("Improved " + stat.prettyString() + ": reroll 1 die?");
            question.setPortraitBeforeTitle(ownerId);
            question.setOptions(Arrays.asList(
                    new Question.Option<>("No", false, 0x800000ff),
                    new Question.Option<>("Yes", true, 0x008000ff).autoAcceptFreeReroll(safeReroll)
            ));
            return ServicePlatform.get().getGameService().ask(question);
        }

        @Override
        public Class<TestData> getDataClass() {
            return TestData.class;
        }
    }

}

package sk.sivak.eldritchhorror.core.eventlistener.investigator;

import rx.Single;
import sk.sivak.eldritchhorror.core.constants.asset.AssetId;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.question.Answer;
import sk.sivak.eldritchhorror.core.constants.question.Question;
import sk.sivak.eldritchhorror.core.constants.spell.SpellId;
import sk.sivak.eldritchhorror.core.eventlistener.EventListenerImpl;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventtype.BeforeAfterEvent;
import sk.sivak.eldritchhorror.core.eventtype.data.test.TestData;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;

import java.util.Collections;

/**
 * @author msivak
 */
public class TheEntertainerInitListener extends AbstractInvestigatorInitListener {

    private AfterConfirmTestResultListener afterConfirmTestResultListener;

    @Override
    protected InvestigatorId getInvestigatorId() {
        return InvestigatorId.THE_ENTERTAINER;
    }

    @Override
    protected void initInvestigator() {
        justRegisterListeners();

        getService().hold();
        getService().gainAssetFromDeck(getInvestigatorId(), AssetId.RITUAL_DAGGER);
        getService().gainSpellFromDeck(getInvestigatorId(), SpellId.VOICE_OF_RA);
        getService().convertTo(InvestigatorId.class, () -> eventData);
        getService().registerNewInvestigatorAction(getInvestigatorId());
        getService().release();
    }

    @Override
    public void justRegisterListeners() {
        afterConfirmTestResultListener = new AfterConfirmTestResultListener();
        getEventQueue().addAfterEventListener(afterConfirmTestResultListener, BeforeAfterEvent.CONFIRM_TEST_RESULT);
    }

    @Override
    public void unregisterInvestigator() {
        getEventQueue().unregisterListener(afterConfirmTestResultListener);
        getEventQueue().unregisterListener(this);
    }

    private Single<Answer<Boolean, Object>> askNotice(String title) {
        Question<Boolean> question = new Question<>();
        question.setTitle(title);
        question.setPortraitBeforeTitle(getActiveInvestigatorId());
        question.setOptions(Collections.singletonList(new Question.Option<>("OK", true)));
        return ServicePlatform.get().getGameService().ask(question);
    }

    private class AfterConfirmTestResultListener extends EventListenerImpl<TestData> {

        @Override
        public void onNotify(TestData eventData) {
            if (!isActiveInvestigatorWithAbility() || eventData == null) {
                return;
            }
            Stat stat = eventData.getStat();
            if (stat != Stat.INFLUENCE && stat != Stat.LORE) {
                return;
            }
            if (eventData.getScore() < 2) {
                return;
            }
            InvestigatorRead active = ServicePlatform.get().getInvestigators().getActiveInvestigator();
            if (active == null || active.getFocusTokens() >= 2) {
                return;
            }
            askNotice("Standing Ovation: gain 1 Focus").subscribe(answer -> {
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getTokenService().gainFocus();
                ServicePlatform.get().getService().convertTo(TestData.class, () -> eventData);
                ServicePlatform.get().getService().release();
            });
        }

        @Override
        public Class<TestData> getDataClass() {
            return TestData.class;
        }
    }
}

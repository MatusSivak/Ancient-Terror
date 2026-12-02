package sk.sivak.eldritchhorror.core.eventlistener.investigator;

import rx.Single;
import sk.sivak.eldritchhorror.core.constants.asset.AssetId;
import sk.sivak.eldritchhorror.core.constants.encounter.EncounterType;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.question.Answer;
import sk.sivak.eldritchhorror.core.constants.question.Question;
import sk.sivak.eldritchhorror.core.constants.test.TestFlavorType;
import sk.sivak.eldritchhorror.core.eventlistener.EventListenerImpl;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventqueue.EventListener;
import sk.sivak.eldritchhorror.core.eventtype.BeforeAfterEvent;
import sk.sivak.eldritchhorror.core.eventtype.DirectEvent;
import sk.sivak.eldritchhorror.core.eventtype.data.encounter.Encounter;
import sk.sivak.eldritchhorror.core.eventtype.data.test.TestData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TheExplorerInitListener extends AbstractInvestigatorInitListener {
    private final List<EventListener> listeners = new ArrayList<>();

    @Override protected InvestigatorId getInvestigatorId() { return InvestigatorId.THE_EXPLORER; }

    @Override protected void initInvestigator() {
        justRegisterListeners();
        getService().hold();
        getService().gainAssetFromDeck(getInvestigatorId(), AssetId.MINERALOGY_RESEARCH);
        registerStartingImprovement();
        getService().convertTo(Object.class, () -> eventData);
        getService().registerNewInvestigatorAction(getInvestigatorId());
        getService().release();
    }

    @Override public void justRegisterListeners() {
        EventListener<TestData> bonusDice = new EventListenerImpl<TestData>() {
            @Override public Class<TestData> getDataClass() { return TestData.class; }
            @Override public void onNotify(TestData data) { grantExpeditionDie(data); }
        };
        EventListener<Object> endOfEncounter = new EventListenerImpl<Object>() {
            @Override public Class<Object> getDataClass() { return Object.class; }
            @Override public void onNotify(Object data) { grantExpeditionClue(data); }
        };
        listeners.add(bonusDice);
        listeners.add(endOfEncounter);
        getEventQueue().addDirectEventListener(bonusDice, DirectEvent.REGISTER_BONUS_DICE);
        getEventQueue().addBeforeEventListener(endOfEncounter, BeforeAfterEvent.END_OF_ENCOUNTER);
    }

    @Override public void unregisterInvestigator() {
        for (EventListener listener : listeners) getEventQueue().unregisterListener(listener);
        listeners.clear();
        getEventQueue().unregisterListener(this);
    }

    private void registerStartingImprovement() {
        EventListener<Void> setup = new EventListenerImpl<Void>() {
            @Override public Class<Void> getDataClass() { return Void.class; }
            @Override public void onNotify(Void data) {
                getEventQueue().unregisterListener(this);
                getService().addEventCommand(in -> {
                    InvestigatorId previous = ServicePlatform.get().getInvestigators().getActiveInvestigatorId();
                    getService().hold();
                    ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(getInvestigatorId());
                    ServicePlatform.get().getInvestigatorService().showActiveInvestigator(false);
                    Question<Object> question = new Question<>();
                    question.setTitle("The Explorer starts with one skill improved.");
                    question.setPortraitBeforeTitle(getInvestigatorId());
                    question.setOptions(Question.Option.okOption);
                    ServicePlatform.get().getGameService().ask(question).subscribe(answer -> {
                        getService().hold();
                        ServicePlatform.get().getInvestigatorService().improveSkill(null);
                        getService().convertToNull();
                        getService().release();
                    });
                    ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(previous);
                    ServicePlatform.get().getInvestigatorService().showActiveInvestigator(false);
                    getService().convertToNull();
                    getService().release();
                });
            }
        };
        listeners.add(setup);
        getEventQueue().addAfterEventListener(setup, BeforeAfterEvent.SHOW_PHASE);
    }

    private void grantExpeditionDie(TestData data) {
        if (!isActiveInvestigatorWithAbility()) return;
        if (ServicePlatform.get().getTestFlavor().getFlavorType() != TestFlavorType.EXPEDITION) return;
        askNotice("Expedition Master: roll 1 extra die").subscribe(answer -> {
            data.setAdditionalDicesCount(data.getAdditionalDicesCount() + 1);
            ServicePlatform.get().getService().convertTo(TestData.class, () -> data);
        });
    }

    private void grantExpeditionClue(Object input) {
        if (!isActiveInvestigatorWithAbility()) return;
        if (!(input instanceof Encounter) || ((Encounter) input).getEncounterType() != EncounterType.EXPEDITION) return;
        InvestigatorId activeId = getActiveInvestigatorId();
        askNotice("Expedition Master: gain 1 Clue").subscribe(answer -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getTokenService().gainClueFromPool(activeId);
            ServicePlatform.get().getService().convertTo(Object.class, () -> input);
            ServicePlatform.get().getService().release();
        });
    }

    private Single<Answer<Boolean, Object>> askNotice(String title) {
        Question<Boolean> question = new Question<>();
        question.setTitle(title);
        question.setPortraitBeforeTitle(getActiveInvestigatorId());
        question.setOptions(Collections.singletonList(new Question.Option<>("OK", true)));
        return ServicePlatform.get().getGameService().ask(question);
    }
}

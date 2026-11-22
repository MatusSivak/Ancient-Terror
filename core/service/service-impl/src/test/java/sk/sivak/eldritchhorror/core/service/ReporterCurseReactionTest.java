package sk.sivak.eldritchhorror.core.service;

import org.junit.After;
import org.junit.Test;
import rx.Completable;
import rx.Single;
import rx.subjects.PublishSubject;
import java.util.*;
import sk.sivak.eldritchhorror.core.action.*;
import sk.sivak.eldritchhorror.core.action.impl.action.investigator.ChangeActiveInvestigatorAction;
import sk.sivak.eldritchhorror.core.action.impl.card.*;
import sk.sivak.eldritchhorror.core.action.impl.game.AskAction;
import sk.sivak.eldritchhorror.core.action.provider.*;
import sk.sivak.eldritchhorror.core.commandqueue.*;
import sk.sivak.eldritchhorror.core.constants.condition.*;
import sk.sivak.eldritchhorror.core.constants.condition.cursed.CursedCondition;
import sk.sivak.eldritchhorror.core.constants.investigator.*;
import sk.sivak.eldritchhorror.core.constants.question.*;
import sk.sivak.eldritchhorror.core.controller.GameController;
import sk.sivak.eldritchhorror.core.eventlistener.condition.AbstractConditionListener;
import sk.sivak.eldritchhorror.core.eventlistener.investigator.*;
import sk.sivak.eldritchhorror.core.eventlistener.provider.ConditionListenerProvider;
import sk.sivak.eldritchhorror.core.eventqueue.EventQueueImpl;
import sk.sivak.eldritchhorror.core.eventtype.BeforeAfterEvent;
import sk.sivak.eldritchhorror.core.eventtype.data.DiscardConditionFromInvestigatorData;
import sk.sivak.eldritchhorror.core.model.*;
import sk.sivak.eldritchhorror.core.service.command.ActionCommand;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class ReporterCurseReactionTest {
    private InvestigatorId active = InvestigatorId.THE_SAILOR;
    private final List<Throwable> errors = new ArrayList<>();

    @After public void cleanup() {
        CommandQueueImpl.nullifyInstance();
        ServicePlatform.nullifyInstance();
        sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform.nullifyInstance();
    }

    @Test @SuppressWarnings({"rawtypes", "unchecked"})
    public void reCurseDisplaysCardThenOffersPsychicReactionAndRestoresTurnOwner() {
        CommandQueueImpl queue = CommandQueueImpl.get();
        queue.setThrowableConsumer(errors::add);
        CommandQueueFacadeImpl facade = new CommandQueueFacadeImpl();
        EventQueueImpl events = new EventQueueImpl();
        ActionProvider actions = mock(ActionProvider.class);
        when(actions.getInitValueAction(any())).thenAnswer(c -> new InitValueActionImpl<>(c.getArgument(0)));
        when(actions.getBeforeEventAction(any())).thenAnswer(c -> {
            BeforeEventActionImpl<Object> a = new BeforeEventActionImpl<>();
            a.setBeforeAfterEvent(c.getArgument(0)); return a;
        });
        when(actions.getAfterEventAction(any())).thenAnswer(c -> {
            AfterEventActionImpl<Object> a = new AfterEventActionImpl<>();
            a.setBeforeAfterEvent(c.getArgument(0)); return a;
        });
        ServiceImpl service = new ServiceImpl();
        service.setActionProvider(actions); service.setCommandQueueFacade(facade);
        GameActionProvider gameActions = mock(GameActionProvider.class);
        when(gameActions.ask()).thenAnswer(c -> new AskAction<>());
        when(gameActions.selectCardToGain()).thenAnswer(c -> new SelectCardToGainAction());
        when(gameActions.registerGainedCard()).thenAnswer(c -> new RegisterGainedCardAction());
        GameServiceImpl game = new GameServiceImpl();
        game.setActionProvider(actions); game.setCommandQueueFacade(facade); game.setGameActionProvider(gameActions);
        InvestigatorsWrite investigators = mock(InvestigatorsWrite.class);
        InvestigatorWrite reporter = mock(InvestigatorWrite.class, RETURNS_DEEP_STUBS);
        when(reporter.getInfo().getInvestigatorId()).thenReturn(InvestigatorId.THE_REPORTER);
        when(reporter.getCurrentHealth()).thenReturn(5); when(reporter.getCurrentSanity()).thenReturn(5);
        doReturn(Collections.singletonList(reporter)).when(investigators).getOnBoardInvestigators();
        when(investigators.getInvestigator(InvestigatorId.THE_REPORTER)).thenReturn(reporter);
        when(investigators.getInvestigator(InvestigatorId.THE_PSYCHIC)).thenReturn(mock(InvestigatorWrite.class));
        when(investigators.getActiveInvestigatorId()).thenAnswer(c -> active);
        doAnswer(c -> { active = c.getArgument(0); return null; }).when(investigators).changeActiveInvestigator(any());
        InvestigatorService switcher = mock(InvestigatorService.class);
        doAnswer(c -> {
            facade.execute(new ActionCommand<>(new ChangeActiveInvestigatorAction(c.getArgument(0)), "OWNER"));
            return null;
        }).when(switcher).changeActiveInvestigator(any());
        ConditionsDeckWrite deck = mock(ConditionsDeckWrite.class);
        CursedCondition curse = new CursedCondition();
        when(deck.canGetConditionId(InvestigatorId.THE_REPORTER, ConditionId.CURSED)).thenReturn(true);
        when(deck.gainCondition(ConditionId.CURSED, InvestigatorId.THE_REPORTER)).thenReturn(curse);
        ConditionListenerProvider conditionListeners = mock(ConditionListenerProvider.class);
        when(conditionListeners.getConditionListener(curse)).thenReturn(mock(AbstractConditionListener.class));
        GameController controller = mock(GameController.class);
        PublishSubject<Void> cardAcknowledgement = PublishSubject.create();
        when(controller.gainCard(curse)).thenAnswer(c -> {
            assertEquals(InvestigatorId.THE_REPORTER, active);
            return cardAcknowledgement.toCompletable();
        });
        List<String> questions = new ArrayList<>();
        when(controller.ask(any())).thenAnswer(c -> {
            Question question = c.getArgument(0); questions.add(question.getTitle());
            Answer answer = new Answer(); answer.setResponseData(false);
            if (questions.size() == 2) assertEquals(InvestigatorId.THE_PSYCHIC, active);
            return Single.just(answer);
        });
        ServicePlatform p = ServicePlatform.get();
        p.setService(service); p.setEventQueue(events); p.setInvestigators(investigators);
        p.setConditionsDeck(deck); p.setGameController(controller); p.setGameService(game);
        p.setConditionListenerProvider(conditionListeners);
        sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform l = sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform.get();
        l.setService(service); l.setEventQueue(events); l.setInvestigators(investigators);
        l.setConditionsDeck(deck); l.setGameService(game); l.setInvestigatorService(switcher);
        l.setTokenService(mock(TokenService.class));
        new TheReporterInitListener().justRegisterListeners();
        new ThePsychicInitListener().justRegisterListeners();
        service.addEventCommand(in -> { events.fireAfterEvent(BeforeAfterEvent.DISCARD_CONDITION_FROM_INVESTIGATOR,
                new DiscardConditionFromInvestigatorData(InvestigatorId.THE_REPORTER, curse)); });
        tick(queue);
        verify(controller).gainCard(curse);
        assertEquals(1, questions.size());
        cardAcknowledgement.onCompleted();
        tick(queue);
        assertEquals(2, questions.size());
        assertTrue(questions.get(1).startsWith("Look at the back"));
        verify(deck).gainCondition(ConditionId.CURSED, InvestigatorId.THE_REPORTER);
        assertEquals(InvestigatorId.THE_SAILOR, active);
    }

    private void tick(CommandQueueImpl queue) {
        for (int i = 0; i < 500 && errors.isEmpty(); i++) queue.tick();
        assertTrue(errors.toString(), errors.isEmpty());
    }
}

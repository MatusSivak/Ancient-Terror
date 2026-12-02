package sk.sivak.eldritchhorror.core.action.impl.action.investigator;

import org.junit.After;
import org.junit.Test;
import rx.Single;
import sk.sivak.eldritchhorror.core.action.ServicePlatform;
import sk.sivak.eldritchhorror.core.constants.card.CardInfo;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorInfo;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.controller.CardController;
import sk.sivak.eldritchhorror.core.eventlistener.provider.ActionListenerProvider;
import sk.sivak.eldritchhorror.core.eventlistener.provider.EventListenerProvider;
import sk.sivak.eldritchhorror.core.eventqueue.EventQueueWrite;
import sk.sivak.eldritchhorror.core.model.InvestigatorWrite;
import sk.sivak.eldritchhorror.core.model.InvestigatorsWrite;
import sk.sivak.eldritchhorror.core.service.InvestigatorService;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class LearnNewSkillActionTest {

    @After
    public void cleanup() {
        ServicePlatform.nullifyInstance();
    }

    @Test
    @SuppressWarnings("unchecked")
    public void offersThreeUnownedSkillsDirectlyViaControllerAndGrantsChosenSkill() {
        ServicePlatform platform = ServicePlatform.get();
        List<SkillId> owned = new ArrayList<>(Arrays.asList(SkillId.THE_SPY_ACTION, SkillId.THE_SPY_ABILITY));
        InvestigatorInfo spyInfo = proxy(InvestigatorInfo.class, (m, a) ->
                "getInvestigatorId".equals(m) ? InvestigatorId.THE_SPY : null);
        InvestigatorWrite active = proxy(InvestigatorWrite.class, (m, a) -> {
            if ("getInfo".equals(m)) return spyInfo;
            if ("getSkills".equals(m)) return new ArrayList<>(owned);
            if ("learnSkill".equals(m)) {
                SkillId id = (SkillId) a[0];
                if (!owned.contains(id)) owned.add(id);
                return null;
            }
            return null;
        });
        InvestigatorsWrite investigators = proxy(InvestigatorsWrite.class, (m, a) -> {
            if ("getActiveInvestigator".equals(m) || "getInvestigator".equals(m)) return active;
            return null;
        });

        List<CardInfo> offered = new ArrayList<>();
        platform.setInvestigators(investigators);
        platform.setEventQueue(proxy(EventQueueWrite.class, (m, a) -> null));
        platform.setActionListenerProvider(proxy(ActionListenerProvider.class, (m, a) -> null));
        platform.setEventListenerProvider(proxy(EventListenerProvider.class, (m, a) -> null));
        platform.setCardController(proxy(CardController.class, (m, a) -> {
            assertEquals("selectSingleCard", m);
            List<CardInfo> cards = (List<CardInfo>) a[0];
            offered.addAll(cards);
            return Single.just(cards.get(0));
        }));

        SkillId[] result = {null};
        new LearnNewSkillAction().execute().subscribe(skill -> result[0] = skill);

        assertEquals(3, offered.size());
        for (CardInfo card : offered) {
            assertTrue(card.getId() instanceof SkillId);
            assertFalse("Must not offer already-owned skill",
                    card.getId() == SkillId.THE_SPY_ACTION || card.getId() == SkillId.THE_SPY_ABILITY);
        }
        assertNotNull(result[0]);
        assertEquals(offered.get(0).getId(), result[0]);
        assertTrue(owned.contains(result[0]));
    }

    @Test
    public void fallsBackToImproveSkillWhenAllSkillsAreAlreadyOwned() {
        ServicePlatform platform = ServicePlatform.get();
        List<SkillId> owned = new ArrayList<>(Arrays.asList(SkillId.values()));
        InvestigatorInfo spyInfo = proxy(InvestigatorInfo.class, (m, a) ->
                "getInvestigatorId".equals(m) ? InvestigatorId.THE_SPY : null);
        InvestigatorWrite active = proxy(InvestigatorWrite.class, (m, a) -> {
            if ("getInfo".equals(m)) return spyInfo;
            if ("getSkills".equals(m)) return new ArrayList<>(owned);
            return null;
        });
        InvestigatorsWrite investigators = proxy(InvestigatorsWrite.class, (m, a) ->
                "getActiveInvestigator".equals(m) ? active : null);

        int[] improved = {0};
        platform.setInvestigators(investigators);
        platform.setInvestigatorService(proxy(InvestigatorService.class, (m, a) -> {
            if ("improveSkill".equals(m)) improved[0]++;
            return null;
        }));

        SkillId[] result = {SkillId.THE_SPY_ACTION};
        new LearnNewSkillAction().execute().subscribe(skill -> result[0] = skill);

        assertNull(result[0]);
        assertEquals(1, improved[0]);
    }

    private <T> T proxy(Class<T> type, BiFunction<String, Object[], Object> handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class[]{type},
                (p, m, a) -> handler.apply(m.getName(), a)));
    }
}

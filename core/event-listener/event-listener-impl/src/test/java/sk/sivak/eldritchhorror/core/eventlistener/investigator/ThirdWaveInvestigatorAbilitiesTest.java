package sk.sivak.eldritchhorror.core.eventlistener.investigator;

import org.junit.Test;
import sk.sivak.eldritchhorror.core.constants.action.ActionButtonData;
import sk.sivak.eldritchhorror.core.constants.action.ActionPhaseAction;
import sk.sivak.eldritchhorror.core.constants.asset.AssetId;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorInfo;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventqueue.EventQueueImpl;
import sk.sivak.eldritchhorror.core.eventtype.BeforeAfterEvent;
import sk.sivak.eldritchhorror.core.eventtype.data.action.RestData;
import sk.sivak.eldritchhorror.core.model.Investigators;
import sk.sivak.eldritchhorror.core.service.Service;
import sk.sivak.eldritchhorror.core.service.TokenService;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class ThirdWaveInvestigatorAbilitiesTest {

    private static InvestigatorInfo find(List<InvestigatorInfo> list, InvestigatorId id) {
        for (InvestigatorInfo info : list) {
            if (info.getInvestigatorId() == id) {
                return info;
            }
        }
        throw new AssertionError("Missing investigator " + id);
    }

    @Test
    public void doctorAndAviatorStartingGearAndPassiveAbilitiesWork() {
        Investigators investigators = new Investigators();
        investigators.initAvailableInvestigators(true);
        investigators.initWithPlayers(2);
        investigators.initSelectedInvestigators(new InvestigatorInfo[]{
                find(investigators.getAvailableInvestigators(), InvestigatorId.THE_DOCTOR),
                find(investigators.getAvailableInvestigators(), InvestigatorId.THE_AVIATOR)
        });
        investigators.initActiveInvestigator();

        EventQueueImpl events = new EventQueueImpl();
        Map<InvestigatorId, List<AssetId>> gainedAssets = new HashMap<>();
        int[] focusGained = {0};

        ServicePlatform platform = ServicePlatform.get();
        platform.setInvestigators(investigators);
        platform.setEventQueue(events);
        platform.setService((Service) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[]{Service.class},
                (proxy, method, args) -> {
                    if ("gainAssetFromDeck".equals(method.getName())) {
                        gainedAssets.computeIfAbsent((InvestigatorId) args[0], k -> new ArrayList<>())
                                .add((AssetId) args[1]);
                    }
                    return null;
                }));
        platform.setTokenService((TokenService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[]{TokenService.class},
                (proxy, method, args) -> {
                    if ("gainFocus".equals(method.getName())) {
                        focusGained[0]++;
                    }
                    return null;
                }));

        new TheDoctorInitListener().onNotify(InvestigatorId.THE_DOCTOR);
        new TheAviatorInitListener().onNotify(InvestigatorId.THE_AVIATOR);

        assertEquals(Arrays.asList(AssetId.MEDICAL_JOURNAL, AssetId.BANDAGES), gainedAssets.get(InvestigatorId.THE_DOCTOR));
        assertEquals(Arrays.asList(AssetId.EXPEDITION_MAP, AssetId.POCKET_WATCH), gainedAssets.get(InvestigatorId.THE_AVIATOR));
        assertEquals(Arrays.asList(SkillId.THE_DOCTOR_ACTION, SkillId.THE_DOCTOR_ABILITY),
                investigators.getInvestigator(InvestigatorId.THE_DOCTOR).getSkills());
        assertEquals(Arrays.asList(SkillId.THE_AVIATOR_ACTION, SkillId.THE_AVIATOR_ABILITY),
                investigators.getInvestigator(InvestigatorId.THE_AVIATOR).getSkills());

        // Doctor's Field Triage boosts Rest on her space (Buenos Aires), not on Sydney.
        investigators.changeActiveInvestigator(InvestigatorId.THE_DOCTOR);
        RestData restOnDoctorSpace = new RestData(1, 1);
        events.fireBeforeEvent(BeforeAfterEvent.REST, restOnDoctorSpace);
        assertEquals(2, restOnDoctorSpace.getHealthGained());
        assertEquals(2, restOnDoctorSpace.getSanityGained());

        investigators.changeActiveInvestigator(InvestigatorId.THE_AVIATOR);
        RestData restElsewhere = new RestData(1, 1);
        events.fireBeforeEvent(BeforeAfterEvent.REST, restElsewhere);
        assertEquals(1, restElsewhere.getHealthGained());
        assertEquals(1, restElsewhere.getSanityGained());

        // Aviator's Aerial Recon grants 1 Focus after arriving via a Travel action (without interrupting Travel).
        ActionButtonData travelButton = (ActionButtonData) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[]{ActionButtonData.class},
                (proxy, method, args) -> "getActionButtonId".equals(method.getName())
                        ? ActionButtonData.ActionButtonId.TRAVEL : null);
        ActionPhaseAction travelAction = (ActionPhaseAction) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[]{ActionPhaseAction.class},
                (proxy, method, args) -> "getActionButtonData".equals(method.getName()) ? travelButton : null);
        events.fireBeforeEvent(BeforeAfterEvent.EXECUTE_ACTION, travelAction);
        assertEquals(0, focusGained[0]);
        events.fireAfterEvent(BeforeAfterEvent.TRAVEL_TO_LOCATION, InvestigatorId.THE_AVIATOR);
        assertEquals(1, focusGained[0]);
        // Second step via ticket in the same Travel action does not grant a second Focus.
        events.fireAfterEvent(BeforeAfterEvent.TRAVEL_TO_LOCATION, InvestigatorId.THE_AVIATOR);
        assertEquals(1, focusGained[0]);
    }
}

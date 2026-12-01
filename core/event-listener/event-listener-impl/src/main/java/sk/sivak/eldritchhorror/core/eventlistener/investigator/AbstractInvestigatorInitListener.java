package sk.sivak.eldritchhorror.core.eventlistener.investigator;

import java8.features.stream.Stream;
import java8.features.util.IterableUtils;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import sk.sivak.eldritchhorror.core.constants.encounter.EncounterButtonData;
import sk.sivak.eldritchhorror.core.constants.encounter.EncounterType;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.constants.skill.SkillTrait;
import sk.sivak.eldritchhorror.core.eventlistener.EventListenerImpl;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventtype.DirectEvent;
import sk.sivak.eldritchhorror.core.eventqueue.EventQueueRead;
import sk.sivak.eldritchhorror.core.eventlistener.card.InvestigatorCardEventQueue;
import sk.sivak.eldritchhorror.core.eventtype.data.encounter.AvailableEncounters;
import sk.sivak.eldritchhorror.core.eventtype.data.encounter.ConditionEncounter;
import sk.sivak.eldritchhorror.core.eventtype.data.encounter.DefeatedInvestigatorEncounter;
import sk.sivak.eldritchhorror.core.eventtype.data.encounter.Encounter;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;
import sk.sivak.eldritchhorror.core.model.InvestigatorsRead;
import sk.sivak.eldritchhorror.core.service.Service;

import java.util.Collections;
import java.util.List;

/**
 * @author msivak
 */
public abstract class AbstractInvestigatorInitListener extends EventListenerImpl<InvestigatorId> {

    private static final Logger logger = LogManager.getLogger(AbstractInvestigatorInitListener.class);

    protected InvestigatorId eventData;
    private AddEncounterListener defeatedListener;

    @Override
    public Class<InvestigatorId> getDataClass() {
        return InvestigatorId.class;
    }

    protected abstract InvestigatorId getInvestigatorId();

    protected SkillId getAbilitySkillId() {
        return SkillId.forInvestigator(getInvestigatorId(), SkillTrait.ABILITY);
    }

    protected boolean hasAbilitySkill(InvestigatorRead investigator) {
        if (investigator == null) {
            return false;
        }
        SkillId abilitySkill = getAbilitySkillId();
        if (abilitySkill != null && investigator.getSkills() != null && !investigator.getSkills().isEmpty()) {
            return investigator.hasSkill(abilitySkill);
        }
        return investigator.getInfo() != null && investigator.getInfo().getInvestigatorId() == getInvestigatorId();
    }

    protected boolean isActiveInvestigatorWithAbility() {
        InvestigatorsRead investigators = ServicePlatform.get().getInvestigators();
        InvestigatorRead active = null;
        try {
            active = investigators.getActiveInvestigator();
        } catch (ClassCastException ignored) {
            // Broad Proxy mocks in unit tests may only stub getActiveInvestigatorId().
        }
        if (active != null) {
            return hasAbilitySkill(active);
        }
        return investigators.getActiveInvestigatorId() == getInvestigatorId();
    }

    protected boolean hasAbilitySkill(InvestigatorId investigatorId) {
        if (investigatorId == null) {
            return false;
        }
        InvestigatorRead investigator = ServicePlatform.get().getInvestigators().getInvestigator(investigatorId);
        return investigator != null ? hasAbilitySkill(investigator) : investigatorId == getInvestigatorId();
    }

    protected InvestigatorRead getAbilityOwner() {
        List<? extends InvestigatorRead> owners = getAbilityOwners();
        return owners.isEmpty() ? null : owners.get(0);
    }

    protected InvestigatorId ownerId(InvestigatorRead owner) {
        return owner != null && owner.getInfo() != null ? owner.getInfo().getInvestigatorId() : getInvestigatorId();
    }

    protected InvestigatorId getAbilityOwnerId() {
        return ownerId(getAbilityOwner());
    }

    protected InvestigatorId getActiveInvestigatorId() {
        return ServicePlatform.get().getInvestigators().getActiveInvestigatorId();
    }

    protected List<? extends InvestigatorRead> getAbilityOwners() {
        InvestigatorsRead investigators = ServicePlatform.get().getInvestigators();
        SkillId abilitySkill = getAbilitySkillId();
        if (abilitySkill != null) {
            List<? extends InvestigatorRead> owners = investigators.getInvestigatorsWithSkill(abilitySkill);
            if (owners != null && !owners.isEmpty()) {
                return owners;
            }
        }
        InvestigatorRead fallback = investigators.getInvestigator(getInvestigatorId());
        return fallback == null ? Collections.emptyList() : Collections.singletonList(fallback);
    }

    private EventQueueRead abilityEventQueue;

    protected EventQueueRead getEventQueue() {
        if (abilityEventQueue == null) {
            abilityEventQueue = new InvestigatorCardEventQueue(
                    ServicePlatform.get().getEventQueue(), this::getInvestigatorId, this::getAbilitySkillId);
        }
        return abilityEventQueue;
    }

    @Override
    public void onNotify(InvestigatorId eventData) {
        if (eventData != getInvestigatorId()) {
            return;
        }
        this.eventData = eventData;
        logger.info("Registering new investigator: " + eventData);
        initInvestigator();
    }

    public abstract void justRegisterListeners();

    protected abstract void initInvestigator();

    protected Service getService() {
        return ServicePlatform.get().getService();
    }

    public abstract void unregisterInvestigator();

    public void registerDefeatedListener(boolean health) {
        defeatedListener = new AddEncounterListener(health);
        ServicePlatform.get().getEventQueue().addDirectEventListener(defeatedListener, DirectEvent.COLLECT_COMMON_ENCOUNTERS);
    }

    public void unregisterDefeatedListener() {
        ServicePlatform.get().getEventQueue().unregisterListener(defeatedListener);
    }

    private class AddEncounterListener extends EventListenerImpl<AvailableEncounters> {

        private final boolean health;

        public AddEncounterListener(boolean health) {
            this.health = health;
        }

        @Override
        public void onNotify(AvailableEncounters eventData) {
            InvestigatorRead investigator = Stream.findFirstOrException(ServicePlatform.get().getInvestigators().getDefeatedInvestigators(),
                    in -> in.getInfo().getInvestigatorId() == getInvestigatorId());

            if (ServicePlatform.get().getInvestigators().getActiveInvestigator().getCurrentLocationId() != investigator.getCurrentLocationId()) {
                return;
            }
            eventData.addEncounter(new DefeatedInvestigatorEncounter(getInvestigatorId(), health));
        }

        @Override
        public Class<AvailableEncounters> getDataClass() {
            return AvailableEncounters.class;
        }
    }
}
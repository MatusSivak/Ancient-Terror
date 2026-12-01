package sk.sivak.eldritchhorror.core.eventlistener.investigator;

import java8.features.stream.Stream;
import sk.sivak.eldritchhorror.core.constants.artifact.ArtifactId;
import sk.sivak.eldritchhorror.core.constants.asset.AssetId;
import sk.sivak.eldritchhorror.core.constants.displayasset.DisplayAssetResponseType;
import sk.sivak.eldritchhorror.core.constants.displayasset.HideType;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardRequest;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardResponse;
import sk.sivak.eldritchhorror.core.constants.encounter.EncounterType;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.question.Answer;
import sk.sivak.eldritchhorror.core.constants.question.Question;
import sk.sivak.eldritchhorror.core.eventlistener.EventListenerImpl;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.artifact.PallidMaskListener;
import sk.sivak.eldritchhorror.core.eventtype.BeforeAfterEvent;
import sk.sivak.eldritchhorror.core.eventtype.data.CollectAvailableActionsData;
import sk.sivak.eldritchhorror.core.eventtype.data.GainAssetFromDeckData;
import sk.sivak.eldritchhorror.core.eventtype.data.encounter.AvailableEncounters;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;

import static sk.sivak.eldritchhorror.core.eventlistener.encounter.utils.EncounterUtils.getActiveInvestigatorId;

/**
 * @author msivak
 */
public class TheRookieCopInitListener extends AbstractInvestigatorInitListener {

    private HideCombatEncountersListener hideCombatEncountersListener;
    private ImproveWillListener improveWillListener;

    @Override
    protected InvestigatorId getInvestigatorId() {
        return InvestigatorId.THE_ROOKIE_COP;
    }


    @Override
    protected void initInvestigator() {
        improveWillListener = new ImproveWillListener();
        hideCombatEncountersListener = new HideCombatEncountersListener();

        getEventQueue().addAfterEventListener(improveWillListener, BeforeAfterEvent.SHOW_PHASE);
        getEventQueue().addBeforeEventListener(hideCombatEncountersListener, BeforeAfterEvent.DISABLE_EPIC_COMBAT_ENCOUNTERS);

        getService().hold();
        getService().gainAssetFromDeck(getInvestigatorId(), AssetId.DOT_38_REVOLVER);
        getService().gainAssetFromDeck(getInvestigatorId(), AssetId.POLICE_LEDGER);
        getService().convertFromTo(GainAssetFromDeckData.class, InvestigatorId.class, (in) -> eventData);
        getService().registerNewInvestigatorAction(getInvestigatorId());
        getService().release();
    }

    @Override
    public void justRegisterListeners() {
        hideCombatEncountersListener = new HideCombatEncountersListener();
        getEventQueue().addBeforeEventListener(hideCombatEncountersListener, BeforeAfterEvent.DISABLE_EPIC_COMBAT_ENCOUNTERS);
    }

    @Override
    public void unregisterInvestigator() {
        getEventQueue().unregisterListener(improveWillListener);
        getEventQueue().unregisterListener(hideCombatEncountersListener);
        getEventQueue().unregisterListener(this);
    }

    private class ImproveWillListener extends EventListenerImpl<Void> {

        @Override
        public void onNotify(Void eventData) {
            ServicePlatform.get().getService().addEventCommand(in -> {
                InvestigatorId activeInvestigatorId = ServicePlatform.get().getInvestigators().getActiveInvestigatorId();
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(InvestigatorId.THE_ROOKIE_COP);
                ServicePlatform.get().getInvestigatorService().showActiveInvestigator(true);
                Question<Object> question = new Question<>();
                question.setTitle("The Rookie Cop starts with improved Will.");
                question.setPortraitBeforeTitle(InvestigatorId.THE_ROOKIE_COP);
                question.setOptions(Question.Option.okOption);
                ServicePlatform.get().getGameService().ask(question).subscribe(answer -> {
                    ServicePlatform.get().getService().hold();
                    ServicePlatform.get().getInvestigatorService().improveSkill(Stat.WILL);
                    getEventQueue().unregisterListener(this);
                    ServicePlatform.get().getService().convertTo(Void.class, () -> null);
                    ServicePlatform.get().getService().release();
                });
                ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(activeInvestigatorId);
                ServicePlatform.get().getService().release();
            });
        }

        @Override
        public Class<Void> getDataClass() {
            return Void.class;
        }
    }

    private class HideCombatEncountersListener extends EventListenerImpl<AvailableEncounters> {

        @Override
        public void onNotify(AvailableEncounters eventData) {
            ServicePlatform.get().getService().addEventCommand(in -> {
                ServicePlatform.get().getService().hold();
                getEventAction(eventData).run();
                ServicePlatform.get().getService().release();
            });
        }

        private Runnable getEventAction(AvailableEncounters input) {
            return () -> {
                if (!Stream.anyMatch(input.getEncounters(), encounter -> encounter.getEncounterType() == EncounterType.COMBAT)) {
                    return;
                }
                InvestigatorRead activeInvestigator = ServicePlatform.get().getInvestigators().getActiveInvestigator();
                if (ServicePlatform.get().getPerformedEncounters().hasEncounteredAnything(activeInvestigator.getInfo().getInvestigatorId())) {
                    return;
                }
                InvestigatorId activeId = activeInvestigator.getInfo().getInvestigatorId();
                InvestigatorRead protector = null;
                for (InvestigatorRead owner : getAbilityOwners()) {
                    if (owner != null && owner.getInfo().getInvestigatorId() != activeId
                            && owner.getCurrentLocationId() == activeInvestigator.getCurrentLocationId()) {
                        protector = owner;
                        break;
                    }
                }
                if (protector == null) {
                    return;
                }

                Question<Boolean> question = new Question<>();
                question.setOptions(Question.Option.noYesOptions);
                question.setTitle("Ignore Monsters?");
                question.setPortraitBeforeTitle(protector.getInfo().getInvestigatorId());
                ServicePlatform.get().getGameService().ask(question).subscribe(answer -> withAnswer(answer, input));
            };
        }

        private void withAnswer(Answer<Boolean, Object> response, AvailableEncounters input) {
            if (!response.getResponseData()) {
                ServicePlatform.get().getService().convertTo(AvailableEncounters.class, () -> input);
                return;
            }
            input.removeEncounters(encounter -> encounter.getEncounterType() == EncounterType.COMBAT);
            ServicePlatform.get().getService().convertTo(AvailableEncounters.class, () -> input);
        }

        @Override
        public Class<AvailableEncounters> getDataClass() {
            return AvailableEncounters.class;
        }
    }


}

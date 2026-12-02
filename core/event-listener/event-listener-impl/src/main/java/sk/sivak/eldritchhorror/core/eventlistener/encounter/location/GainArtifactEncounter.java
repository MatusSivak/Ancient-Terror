package sk.sivak.eldritchhorror.core.eventlistener.encounter.location;

import sk.sivak.eldritchhorror.core.constants.condition.ConditionId;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionTrait;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.encounter.template.TestPassFlavorInfoFailFlavorInfoTemplate;
import sk.sivak.eldritchhorror.core.eventtype.data.encounter.LocationEncounter;
import sk.sivak.eldritchhorror.core.eventtype.data.investigator.DelayedData;

import static sk.sivak.eldritchhorror.core.eventlistener.encounter.utils.EncounterUtils.getActiveInvestigatorId;

/**
 * 16 high-stakes encounters for the "Gain Artifact" Special City.
 * Passing the test awards an Artifact from the Artifact deck.
 */
public class GainArtifactEncounter extends AbstractLocationEncounter {

    private final int page;

    public GainArtifactEncounter(int page) {
        super(page, LocationEncounter.LocationEncounterType.GAIN_ARTIFACT);
        this.page = page;
    }

    @Override
    protected void execute() {
        Stat stat;
        int modifier;
        Runnable onFail;
        switch (page) {
            case 1:
                stat = Stat.LORE; modifier = -1;
                onFail = () -> ServicePlatform.get().getTokenService().loseSanity(2);
                break;
            case 2:
                stat = Stat.OBSERVATION; modifier = -1;
                onFail = () -> ServicePlatform.get().getGameService().gainCondition(ConditionId.DETAINED);
                break;
            case 3:
                stat = Stat.INFLUENCE; modifier = -1;
                onFail = () -> ServicePlatform.get().getGameService().gainCondition(ConditionId.DEBT);
                break;
            case 4:
                stat = Stat.STRENGTH; modifier = -1;
                onFail = () -> ServicePlatform.get().getTokenService().loseHealth(2);
                break;
            case 5:
                stat = Stat.WILL; modifier = -1;
                onFail = () -> ServicePlatform.get().getGameService().gainCondition(ConditionTrait.MADNESS);
                break;
            case 6:
                stat = Stat.LORE; modifier = -1;
                onFail = () -> ServicePlatform.get().getGameService().gainCondition(ConditionId.CURSED);
                break;
            case 7:
                stat = Stat.OBSERVATION; modifier = -1;
                onFail = () -> ServicePlatform.get().getTokenService().loseHealth(2);
                break;
            case 8:
                stat = Stat.INFLUENCE; modifier = -1;
                onFail = () -> ServicePlatform.get().getInvestigatorService().becomeDelayed(new DelayedData(getActiveInvestigatorId(), true));
                break;
            case 9:
                stat = Stat.STRENGTH; modifier = -1;
                onFail = () -> ServicePlatform.get().getGameService().gainCondition(ConditionTrait.INJURY);
                break;
            case 10:
                stat = Stat.WILL; modifier = -1;
                onFail = () -> ServicePlatform.get().getTokenService().loseSanity(2);
                break;
            case 11:
                stat = Stat.LORE; modifier = 0;
                onFail = () -> ServicePlatform.get().getTokenService().loseSanity(1);
                break;
            case 12:
                stat = Stat.OBSERVATION; modifier = 0;
                onFail = () -> ServicePlatform.get().getTokenService().loseHealth(1);
                break;
            case 13:
                stat = Stat.INFLUENCE; modifier = 0;
                onFail = () -> ServicePlatform.get().getGameService().gainCondition(ConditionId.DEBT);
                break;
            case 14:
                stat = Stat.STRENGTH; modifier = 0;
                onFail = () -> ServicePlatform.get().getTokenService().loseHealth(1);
                break;
            case 15:
                stat = Stat.WILL; modifier = 0;
                onFail = () -> ServicePlatform.get().getGameService().gainCondition(ConditionId.CURSED);
                break;
            default:
                stat = Stat.LORE; modifier = -1;
                onFail = () -> ServicePlatform.get().getInvestigatorService().becomeDelayed(new DelayedData(getActiveInvestigatorId(), true));
                break;
        }

        new TestPassFlavorInfoFailFlavorInfoTemplate(
                getTextBuilder(),
                stat,
                modifier,
                () -> ServicePlatform.get().getGameService().gainArtifact(),
                onFail
        ).withOutcomeFlavors().execute();
    }
}

package sk.sivak.eldritchhorror.core.eventlistener.action.character;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import sk.sivak.eldritchhorror.core.constants.action.ActionButtonData;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.location.LocationInfo;
import sk.sivak.eldritchhorror.core.constants.monster.MonsterInfo;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseAction;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseListener;
import sk.sivak.eldritchhorror.core.eventtype.SelectMonsterData;

import java.util.LinkedList;
import java.util.List;

/**
 * @author msivak
 */
public class TheSoldierActionListener extends AbstractActionPhaseListener<TheSoldierActionListener.TheSoldierAction> {

    private static final Logger logger = LogManager.getLogger(TheSoldierActionListener.class);

    public TheSoldierActionListener() {
        name = "Attack\nMonster";
    }

    private List<MonsterInfo> getTargetableMonsters() {
        LocationId currentLocationId = getActiveInvestigator().getCurrentLocationId();
        List<MonsterInfo> monsters = new LinkedList<>();
        List<MonsterInfo> here = ServicePlatform.get().getMonsterCup().getMonstersAtLocation(currentLocationId);
        if (here != null) {
            monsters.addAll(here);
        }
        LocationInfo locationInfo = ServicePlatform.get().getLocationMap().getLocationInfo(currentLocationId);
        if (locationInfo != null && locationInfo.getConnections() != null) {
            for (LocationInfo.Connection connection : locationInfo.getConnections()) {
                List<MonsterInfo> adjacent = ServicePlatform.get().getMonsterCup().getMonstersAtLocation(connection.getLocationId());
                if (adjacent != null) {
                    monsters.addAll(adjacent);
                }
            }
        }
        return monsters;
    }

    @Override
    protected String getAdditionalInfo() {
        if (isDisabled()) {
            return null;
        }
        List<MonsterInfo> monstersAtLocation = getTargetableMonsters();
        StringBuilder sb = new StringBuilder();
        for (MonsterInfo monsterAtLocation : monstersAtLocation) {
            sb
                    .append(monsterAtLocation.getName())
                    .append(" (")
                    .append(monsterAtLocation.getCurrentHealth())
                    .append(")")
                    .append("\n");
        }
        return sb.toString();
    }

    @Override
    protected String getGeneralDescription() {
        return SkillId.THE_SOLDIER_ACTION.getDescriptionKey();
    }

    @Override
    protected TheSoldierAction createAction() {
        return new TheSoldierAction();
    }

    @Override
    protected SkillId getSkillId() { return SkillId.THE_SOLDIER_ACTION; }
    @Override protected boolean isVisible() {
        return hasActiveInvestigatorSkill(SkillId.THE_SOLDIER_ACTION);
    }

    @Override
    protected boolean isDisabled() {
        List<MonsterInfo> monstersAtLocation = getTargetableMonsters();
        if (monstersAtLocation == null || monstersAtLocation.isEmpty()) {
            disabledReason = "There are no Monsters here or adjacent.";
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
        return "investigator/THE_SOLDIER.png";
    }

    @Override
    protected float getScaleDownPercentage() {
        return 0.75f;
    }

    @Override
    protected boolean isNotRecommended() {
        return false;
    }

    protected class TheSoldierAction extends AbstractActionPhaseAction {

        @Override
        public void execute() {
            logger.info("Executing soldier action...");
            List<MonsterInfo> monstersAtLocation = getTargetableMonsters();
            SelectMonsterData selectMonsterData = new SelectMonsterData();
            selectMonsterData.setAvailableMonsters(monstersAtLocation);
            selectMonsterData.setHideText("Display Monsters?");
            selectMonsterData.setTitleText("Select Monster");
            ServicePlatform.get().getMonsterService().selectSingleMonster(selectMonsterData).subscribe(this::onMonsterSelect);
        }

        private void onMonsterSelect(MonsterInfo monsterInfo) {
            ServicePlatform.get().getService().hold();
            if (monsterInfo == null) {
                ServicePlatform.get().getTokenService().loseHealth(1);
                ServicePlatform.get().getService().convertToNull();
                ServicePlatform.get().getService().release();
                return;
            }
            ServicePlatform.get().getTokenService().loseHealth(1);
            ServicePlatform.get().getMonsterService().dealDamageToMonster(monsterInfo,1);
            ServicePlatform.get().getService().convertToNull();
            ServicePlatform.get().getService().release();
        }

    }
}

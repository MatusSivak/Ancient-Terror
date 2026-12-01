package sk.sivak.eldritchhorror.core.action.impl.initgame;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import rx.Single;
import sk.sivak.eldritchhorror.core.action.Action;
import sk.sivak.eldritchhorror.core.action.ServicePlatform;
import sk.sivak.eldritchhorror.core.action.impl.investigator.SkillLifecycleHelper;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;

import java.util.List;

/**
 * @author msivak
 */
public class RegisterNewInvestigatorActionAction implements Action<InvestigatorId, InvestigatorId> {

    private static final Logger logger = LogManager.getLogger(RegisterNewInvestigatorActionAction.class);

    private InvestigatorId input;

    @Override
    public Single<InvestigatorId> execute() {
        return Single.create(sub -> {
            logger.info("Registering skills for: " + input);
            InvestigatorRead investigator = ServicePlatform.get().getInvestigators().getInvestigator(input);
            List<SkillId> skills = investigator != null && investigator.getSkills() != null && !investigator.getSkills().isEmpty()
                    ? investigator.getSkills()
                    : SkillId.startingSkills(input);
            for (SkillId skillId : skills) {
                SkillLifecycleHelper.registerSkill(skillId);
            }
            sub.onSuccess(input);
        });
    }

    @Override
    public void setInput(InvestigatorId input) {
        this.input = input;
    }
}

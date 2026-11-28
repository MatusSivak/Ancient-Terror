package sk.sivak.eldritchhorror.core.eventlistener.back.condition.cursed;

import sk.sivak.eldritchhorror.core.constants.condition.ConditionId;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionInfo;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils;
import sk.sivak.eldritchhorror.core.eventtype.data.investigator.InvestigatorRestriction;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;

import java.util.LinkedList;
import java.util.List;

public class CursedConditionBackListener3 extends AbstractCursedConditionBackListener {

    public CursedConditionBackListener3(ConditionInfo conditionInfo) {
        super(conditionInfo);
    }

    @Override
    protected void execute() {
        List<? extends InvestigatorRead> investigators = ServicePlatform.get().getInvestigators().getOnBoardInvestigators();
        List<InvestigatorId> notCursedInvestigators = new LinkedList<>();
        for (InvestigatorRead investigator : investigators) {
            InvestigatorId investigatorId = investigator.getInfo().getInvestigatorId();
            if (investigatorId == getActiveInvestigatorId()) {
                continue;
            }
            if (ServicePlatform.get().getConditionsDeck().hasCondition(investigatorId, ConditionId.CURSED)) {
                continue;
            }
            notCursedInvestigators.add(investigatorId);
        }


        TypewriterUtils.confirmInfos("[#BAD]Another investigator of your choice\n" +
                "that does not have a Cursed Condition\n" +
                "gains a Cursed Condition[]").subscribe(() -> {
            if (notCursedInvestigators.isEmpty()) {
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getEncounterService().typeFlavor("The creeping shadow coils hungrily across the room, only to recoil; every companion beside you is already marked by the same black hex.");
                TypewriterUtils.confirmInfos("Everyone has Cursed Condition.").subscribe(() -> {
                    ServicePlatform.get().getEncounterService().finishTypewriterPaper();
                });
                ServicePlatform.get().getService().release();
                return;
            }
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            InvestigatorRestriction investigatorRestriction = new InvestigatorRestriction(true);
            investigatorRestriction.addAllowedInvestigators(notCursedInvestigators);
            ServicePlatform.get().getInvestigatorService().selectInvestigator(investigatorRestriction).subscribe(selectedInvestigator -> {
                ServicePlatform.get().getService().hold();
                InvestigatorRead activeInvestigator = ServicePlatform.get().getInvestigators().getActiveInvestigator();
                ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(selectedInvestigator);
                ServicePlatform.get().getInvestigatorService().showActiveInvestigator(true);
                ServicePlatform.get().getGameService().gainCondition(ConditionId.CURSED);
                ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(activeInvestigator.getInfo().getInvestigatorId());
                ServicePlatform.get().getInvestigatorService().showActiveInvestigator(true);
                ServicePlatform.get().getService().release();
            });
            ServicePlatform.get().getService().release();
        });
    }
}

package sk.sivak.eldritchhorror.core.eventlistener.back.spell.astraltravel;

import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.location.TeleportConnection;
import sk.sivak.eldritchhorror.core.constants.spell.SpellInfo;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.back.spell.AbstractGlamourSpellBackListener;
import sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils;
import sk.sivak.eldritchhorror.core.eventtype.data.investigator.DelayedData;
import sk.sivak.eldritchhorror.core.eventtype.data.investigator.InvestigatorRestriction;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;

import java.util.LinkedList;
import java.util.List;

public class AstralTravelSpellBackListener4 extends AbstractGlamourSpellBackListener {

    public AstralTravelSpellBackListener4(SpellInfo spellInfo) {
        super(spellInfo, 0);
    }

    @Override
    protected void fillSpellBackEffectList(List<ConcreteSpellBackEffect> spellBackEffectList) {
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::on0));
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::loseSanity1));
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::on2));
    }

    private void on0() {
        ServicePlatform.get().getEncounterService().typeInfo(TypewriterUtils.CHOOSE_ONE);
        ServicePlatform.get().getEncounterService().displayButtons(
                "[#BAD]Discard this card[]",
                "[#BAD]Become Delayed[]").subscribe(choice -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            if (choice == 0) {
                justDiscard();
            } else {
                ServicePlatform.get().getInvestigatorService().becomeDelayed(new DelayedData(getActiveInvestigatorId(), true));
            }
            ServicePlatform.get().getService().release();
        });
    }

    private void on2() {
        InvestigatorId ownerId = getActiveInvestigatorId();
        LocationId ownerLocation = ServicePlatform.get().getInvestigators().getActiveInvestigator().getCurrentLocationId();
        List<InvestigatorId> otherInvestigators = new LinkedList<>();
        for (InvestigatorRead inv : ServicePlatform.get().getInvestigators().getOnBoardInvestigators()) {
            InvestigatorId invId = inv.getInfo().getInvestigatorId();
            if (invId != ownerId && inv.getCurrentLocationId() != ownerLocation) {
                otherInvestigators.add(invId);
            }
        }
        if (otherInvestigators.isEmpty()) {
            confirmNoEffect();
            return;
        }
        TypewriterUtils.noYesQuestion("[#GOOD]Move another investigator\nto your space[]?", () -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            ServicePlatform.get().getService().release();
        }, () -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            InvestigatorRestriction restriction = new InvestigatorRestriction(false);
            restriction.setTitle("Select investigator to move to your space");
            restriction.addAllowedInvestigators(otherInvestigators);
            ServicePlatform.get().getInvestigatorService().selectInvestigator(restriction).subscribe(selected -> {
                if (selected == null) {
                    return;
                }
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(selected);
                ServicePlatform.get().getInvestigatorService().showActiveInvestigator(false);
                ServicePlatform.get().getBasicActionService().travelToLocation(new TeleportConnection(ownerLocation));
                ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(ownerId);
                ServicePlatform.get().getInvestigatorService().showActiveInvestigator(false);
                ServicePlatform.get().getService().release();
            });
            ServicePlatform.get().getService().release();
        });
    }
}

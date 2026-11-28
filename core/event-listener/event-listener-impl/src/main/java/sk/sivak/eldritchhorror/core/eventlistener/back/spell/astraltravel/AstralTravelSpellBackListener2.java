package sk.sivak.eldritchhorror.core.eventlistener.back.spell.astraltravel;

import sk.sivak.eldritchhorror.core.constants.spell.SpellInfo;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.back.spell.AbstractGlamourSpellBackListener;
import sk.sivak.eldritchhorror.core.eventlistener.back.spell.util.DiscardThisSpellUnless;
import sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils;

import java.util.List;

public class AstralTravelSpellBackListener2 extends AbstractGlamourSpellBackListener {

    public AstralTravelSpellBackListener2(SpellInfo spellInfo) {
        super(spellInfo, 0);
    }

    @Override
    protected void fillSpellBackEffectList(List<ConcreteSpellBackEffect> spellBackEffectList) {
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::on0to1));
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::on2));
    }

    private void on0to1() {
        new DiscardThisSpellUnless(getSpellInfo(), getActiveInvestigatorId()).lose2Sanity();
    }

    private void on2() {
        boolean delayed = ServicePlatform.get().getInvestigators().getActiveInvestigator().isDelayed();
        String message = delayed
                ? "[#GOOD]You are no longer Delayed\nand gain one Focus[]"
                : "[#GOOD]Gain one Focus[]";
        TypewriterUtils.confirmInfos(message).subscribe(() -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            if (delayed) {
                ServicePlatform.get().getInvestigatorService().endDelayed(getActiveInvestigatorId());
            }
            ServicePlatform.get().getTokenService().gainFocus();
            ServicePlatform.get().getService().release();
        });
    }
}

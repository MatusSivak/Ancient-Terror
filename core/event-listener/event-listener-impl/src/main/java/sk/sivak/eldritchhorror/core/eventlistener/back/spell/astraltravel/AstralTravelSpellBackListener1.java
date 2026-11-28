package sk.sivak.eldritchhorror.core.eventlistener.back.spell.astraltravel;

import sk.sivak.eldritchhorror.core.constants.spell.SpellInfo;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.back.spell.AbstractGlamourSpellBackListener;
import sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils;
import sk.sivak.eldritchhorror.core.eventtype.data.basic.TravelData;

import java.util.List;

public class AstralTravelSpellBackListener1 extends AbstractGlamourSpellBackListener {

    public AstralTravelSpellBackListener1(SpellInfo spellInfo) {
        super(spellInfo, 0);
    }

    @Override
    protected void fillSpellBackEffectList(List<ConcreteSpellBackEffect> spellBackEffectList) {
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::discardIfRolledAny1));
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::loseSanity1));
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::on2));
    }

    private void on2() {
        TypewriterUtils.noYesQuestion("[#GOOD]Move to an adjacent space\nof your choice[]?", () -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            ServicePlatform.get().getService().release();
        }, () -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            ServicePlatform.get().getBasicActionService().moveSpaces(new TravelData(true), 1);
            ServicePlatform.get().getService().release();
        });
    }
}

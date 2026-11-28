package sk.sivak.eldritchhorror.core.eventlistener.back.spell.markingsofisis;

import sk.sivak.eldritchhorror.core.constants.condition.ConditionTrait;
import sk.sivak.eldritchhorror.core.constants.spell.SpellInfo;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.back.spell.AbstractGlamourSpellBackListener;
import sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils;

import java.util.List;

public class MarkingsOfIsisSpellBackListener3 extends AbstractGlamourSpellBackListener {

    public MarkingsOfIsisSpellBackListener3(SpellInfo spellInfo) {
        super(spellInfo, -1);
    }

    @Override
    protected void fillSpellBackEffectList(List<ConcreteSpellBackEffect> spellBackEffectList) {
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::on0to2));
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::on3));
    }

    private void on0to2() {
        ServicePlatform.get().getEncounterService().typeInfo(TypewriterUtils.CHOOSE_ONE);
        ServicePlatform.get().getEncounterService().displayButtons(
                "[#BAD]Discard this card[]",
                "[#BAD]Lose one Health and one Sanity[]").subscribe(choice -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            if (choice == 0) {
                justDiscard();
            } else {
                ServicePlatform.get().getTokenService().loseHealth(1);
                ServicePlatform.get().getTokenService().loseSanity(1);
            }
            ServicePlatform.get().getService().release();
        });
    }

    private void on3() {
        if (ServicePlatform.get().getConditionsDeck().hasTrait(getActiveInvestigatorId(), ConditionTrait.BOON)) {
            confirmNoEffect();
            return;
        }
        TypewriterUtils.confirmInfos("[#GOOD]Gain a Boon Condition[]").subscribe(() -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            ServicePlatform.get().getGameService().gainCondition(ConditionTrait.BOON);
            ServicePlatform.get().getService().release();
        });
    }
}

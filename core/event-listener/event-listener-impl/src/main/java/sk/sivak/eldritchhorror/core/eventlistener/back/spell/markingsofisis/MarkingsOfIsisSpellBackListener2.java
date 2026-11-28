package sk.sivak.eldritchhorror.core.eventlistener.back.spell.markingsofisis;

import sk.sivak.eldritchhorror.core.constants.spell.SpellInfo;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.back.spell.AbstractGlamourSpellBackListener;
import sk.sivak.eldritchhorror.core.eventlistener.back.spell.util.DiscardThisSpellUnless;
import sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils;

import java.util.List;

public class MarkingsOfIsisSpellBackListener2 extends AbstractGlamourSpellBackListener {

    public MarkingsOfIsisSpellBackListener2(SpellInfo spellInfo) {
        super(spellInfo, -1);
    }

    @Override
    protected void fillSpellBackEffectList(List<ConcreteSpellBackEffect> spellBackEffectList) {
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::on0));
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::on1));
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::on2));
    }

    private void on0() {
        new DiscardThisSpellUnless(getSpellInfo(), getActiveInvestigatorId()).spendOneFocus();
    }

    private void on1() {
        ServicePlatform.get().getTokenService().canSpend(0, 1, 0, 0).subscribe(canSpend -> {
            ServicePlatform.get().getService().hold();
            if (!canSpend.hasEnough()) {
                loseSanity1();
            } else {
                ServicePlatform.get().getEncounterService().typeInfo(TypewriterUtils.CHOOSE_ONE);
                ServicePlatform.get().getEncounterService().displayButtons(
                        "[#BAD]Lose one Sanity[]",
                        "[#BAD]Spend one Focus[]").subscribe(choice -> {
                    ServicePlatform.get().getService().hold();
                    ServicePlatform.get().getEncounterService().finishTypewriterPaper();
                    if (choice == 0) {
                        ServicePlatform.get().getTokenService().loseSanity(1);
                    } else {
                        ServicePlatform.get().getTokenService().spend(0, 1, 0, 0).subscribe(spend -> {
                            if (spend.hasEnough()) {
                                spend.pay();
                            } else {
                                ServicePlatform.get().getTokenService().loseSanity(1);
                            }
                        });
                    }
                    ServicePlatform.get().getService().release();
                });
            }
            ServicePlatform.get().getService().release();
        });
    }

    private void on2() {
        TypewriterUtils.confirmInfos("[#GOOD]Gain one Focus[]").subscribe(() -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            ServicePlatform.get().getTokenService().gainFocus();
            ServicePlatform.get().getService().release();
        });
    }
}

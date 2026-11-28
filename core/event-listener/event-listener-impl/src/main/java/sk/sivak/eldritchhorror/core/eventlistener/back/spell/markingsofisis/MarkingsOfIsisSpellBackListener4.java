package sk.sivak.eldritchhorror.core.eventlistener.back.spell.markingsofisis;

import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.spell.SpellInfo;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.back.spell.AbstractGlamourSpellBackListener;
import sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils;
import sk.sivak.eldritchhorror.core.eventtype.data.investigator.LoseImprovementData;

import java.util.List;

public class MarkingsOfIsisSpellBackListener4 extends AbstractGlamourSpellBackListener {

    public MarkingsOfIsisSpellBackListener4(SpellInfo spellInfo) {
        super(spellInfo, -1);
    }

    @Override
    protected void fillSpellBackEffectList(List<ConcreteSpellBackEffect> spellBackEffectList) {
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::on0));
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::on1));
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::on2));
    }

    private void on0() {
        if (getTotalImprovements() <= 0) {
            TypewriterUtils.confirmInfos("[#BAD]Discard this card[]").subscribe(() -> {
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getEncounterService().finishTypewriterPaper();
                justDiscard();
                ServicePlatform.get().getService().release();
            });
            return;
        }
        ServicePlatform.get().getEncounterService().typeInfo(TypewriterUtils.CHOOSE_ONE);
        ServicePlatform.get().getEncounterService().displayButtons(
                "[#BAD]Discard this card[]",
                "[#BAD]Discard one Improvement token[]").subscribe(choice -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            if (choice == 0) {
                justDiscard();
            } else {
                ServicePlatform.get().getInvestigatorService().loseImprovement(new LoseImprovementData(null, 1));
            }
            ServicePlatform.get().getService().release();
        });
    }

    private void on1() {
        if (getTotalImprovements() <= 0) {
            loseSanity1();
            return;
        }
        ServicePlatform.get().getEncounterService().typeInfo(TypewriterUtils.CHOOSE_ONE);
        ServicePlatform.get().getEncounterService().displayButtons(
                "[#BAD]Lose one Sanity[]",
                "[#BAD]Discard one Improvement token[]").subscribe(choice -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            if (choice == 0) {
                ServicePlatform.get().getTokenService().loseSanity(1);
            } else {
                ServicePlatform.get().getInvestigatorService().loseImprovement(new LoseImprovementData(null, 1));
            }
            ServicePlatform.get().getService().release();
        });
    }

    private void on2() {
        boolean canImproveAny = false;
        for (Stat stat : Stat.values()) {
            if (ServicePlatform.get().getInvestigators().getActiveInvestigator().getStatBonus(stat) < 2) {
                canImproveAny = true;
                break;
            }
        }
        if (!canImproveAny) {
            confirmNoEffect();
            return;
        }
        ServicePlatform.get().getTokenService().canSpend(0, 0, 0, 1).subscribe(canSpend -> {
            if (!canSpend.hasEnough()) {
                confirmNoEffect();
                return;
            }
            TypewriterUtils.noYesQuestion("[#BAD]Spend one Sanity[] to\n[#GOOD]improve one skill[]?", () -> {
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getEncounterService().finishTypewriterPaper();
                ServicePlatform.get().getService().release();
            }, () -> {
                ServicePlatform.get().getTokenService().spend(0, 0, 0, 1).subscribe(spend -> {
                    ServicePlatform.get().getService().hold();
                    ServicePlatform.get().getEncounterService().finishTypewriterPaper();
                    if (spend.hasEnough()) {
                        spend.pay();
                        ServicePlatform.get().getService().convertTo(Stat.class, () -> null);
                        ServicePlatform.get().getInvestigatorService().improveSkill(null);
                    }
                    ServicePlatform.get().getService().release();
                });
            });
        });
    }
}

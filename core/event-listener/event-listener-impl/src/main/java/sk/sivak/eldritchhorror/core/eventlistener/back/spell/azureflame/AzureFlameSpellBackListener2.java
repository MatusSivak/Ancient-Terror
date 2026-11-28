package sk.sivak.eldritchhorror.core.eventlistener.back.spell.azureflame;

import sk.sivak.eldritchhorror.core.constants.condition.ConditionTrait;
import sk.sivak.eldritchhorror.core.constants.monster.MonsterInfo;
import sk.sivak.eldritchhorror.core.constants.spell.SpellInfo;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.back.spell.AbstractGlamourSpellBackListener;
import sk.sivak.eldritchhorror.core.eventlistener.back.spell.util.DiscardThisSpellUnless;
import sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils;
import sk.sivak.eldritchhorror.core.eventtype.SelectMonsterData;

import java.util.List;

public class AzureFlameSpellBackListener2 extends AbstractGlamourSpellBackListener {

    public AzureFlameSpellBackListener2(SpellInfo spellInfo) {
        super(spellInfo, 0);
    }

    @Override
    protected void fillSpellBackEffectList(List<ConcreteSpellBackEffect> spellBackEffectList) {
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::on0));
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::on1to2));
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::on3));
    }

    private void on0() {
        new DiscardThisSpellUnless(getSpellInfo(), getActiveInvestigatorId()).gainCondition(ConditionTrait.INJURY);
    }

    private void on1to2() {
        if (!ServicePlatform.get().getConditionsDeck().canGetTrait(getActiveInvestigatorId(), ConditionTrait.INJURY)) {
            TypewriterUtils.confirmInfos("[#BAD]Lose one Health[]").subscribe(() -> {
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getEncounterService().finishTypewriterPaper();
                ServicePlatform.get().getTokenService().loseHealth(1);
                ServicePlatform.get().getService().release();
            });
            return;
        }
        ServicePlatform.get().getEncounterService().typeInfo(TypewriterUtils.CHOOSE_ONE);
        ServicePlatform.get().getEncounterService().displayButtons(
                "[#BAD]Lose one Health[]",
                "[#BAD]Gain an Injury Condition[]").subscribe(choice -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            if (choice == 0) {
                ServicePlatform.get().getTokenService().loseHealth(1);
            } else {
                ServicePlatform.get().getGameService().gainCondition(ConditionTrait.INJURY);
            }
            ServicePlatform.get().getService().release();
        });
    }

    private void on3() {
        List<MonsterInfo> nearestMonsters = findNearestMonsters(monster -> true);
        if (nearestMonsters.isEmpty()) {
            confirmNoEffect();
            return;
        }
        TypewriterUtils.confirmInfos("[#GOOD]The nearest Monster loses two Health[]").subscribe(() -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            if (nearestMonsters.size() == 1) {
                ServicePlatform.get().getMonsterService().dealDamageToMonster(nearestMonsters.get(0), 2);
            } else {
                SelectMonsterData selectMonsterData = new SelectMonsterData();
                selectMonsterData.setAvailableMonsters(nearestMonsters);
                ServicePlatform.get().getMonsterService().selectSingleMonster(selectMonsterData).subscribe(monster -> {
                    ServicePlatform.get().getService().hold();
                    ServicePlatform.get().getMonsterService().dealDamageToMonster(monster, 2);
                    ServicePlatform.get().getService().release();
                });
            }
            ServicePlatform.get().getService().release();
        });
    }
}

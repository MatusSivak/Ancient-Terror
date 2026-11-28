package sk.sivak.eldritchhorror.core.eventlistener.back.spell.azureflame;

import sk.sivak.eldritchhorror.core.constants.spell.SpellInfo;
import sk.sivak.eldritchhorror.core.eventlistener.back.spell.AbstractGlamourSpellBackListener;

import java.util.List;

public class AzureFlameSpellBackListener1 extends AbstractGlamourSpellBackListener {

    public AzureFlameSpellBackListener1(SpellInfo spellInfo) {
        super(spellInfo, 0);
    }

    @Override
    protected void fillSpellBackEffectList(List<ConcreteSpellBackEffect> spellBackEffectList) {
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::discardIfRolledAny1));
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::loseSanity1));
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::confirmNoEffect));
    }
}

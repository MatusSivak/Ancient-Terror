package sk.sivak.eldritchhorror.core.constants.condition.headinjury;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class HeadInjuryConditionBack2 extends AbstractConditionBack {

    public HeadInjuryConditionBack2() {
        title = "Fractured Perception";
        flavorText = "A white-hot spear of agony lances behind your optic nerve, turning gaslamps into blinding suns and passersby into smeared wax figures speaking backward. " +
                "You press your palms against your temples, terrified the world will never right itself.";
        effectText = "[#BAD]Lose 3 Sanity.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}

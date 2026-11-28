package sk.sivak.eldritchhorror.core.eventlistener.back.spell.markingsofisis;

import java8.features.stream.Stream;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionInfo;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionTrait;
import sk.sivak.eldritchhorror.core.constants.displayasset.DisplayAssetResponseType;
import sk.sivak.eldritchhorror.core.constants.displayasset.HideType;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardRequest;
import sk.sivak.eldritchhorror.core.constants.spell.SpellInfo;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.back.spell.AbstractGlamourSpellBackListener;
import sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils;
import sk.sivak.eldritchhorror.core.eventtype.SelectCardData;

import java.util.List;

public class MarkingsOfIsisSpellBackListener1 extends AbstractGlamourSpellBackListener {

    public MarkingsOfIsisSpellBackListener1(SpellInfo spellInfo) {
        super(spellInfo, -1);
    }

    @Override
    protected void fillSpellBackEffectList(List<ConcreteSpellBackEffect> spellBackEffectList) {
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::discardIfRolledAny1));
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::loseSanity1));
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::on2));
    }

    private void on2() {
        List<ConditionInfo> conditions = Stream.collectToList(
                ServicePlatform.get().getConditionsDeck().getConditions(getActiveInvestigatorId()),
                c -> c.getTraits().contains(ConditionTrait.ILLNESS)
                        || c.getTraits().contains(ConditionTrait.INJURY)
                        || c.getTraits().contains(ConditionTrait.MADNESS));
        if (conditions.isEmpty()) {
            confirmNoEffect();
            return;
        }
        TypewriterUtils.noYesQuestion("[#GOOD]Discard one Illness, Injury,\nor Madness Condition[]?", () -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            ServicePlatform.get().getService().release();
        }, () -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            if (conditions.size() == 1) {
                discardCondition(conditions.get(0));
            } else {
                SelectCardData selectCardData = new SelectCardData();
                selectCardData.setAvailableCards(conditions);
                selectCardData.setHideText("Display conditions?");
                selectCardData.setTitleText("Select Condition to discard");
                ServicePlatform.get().getCardService().selectSingleCard(selectCardData).subscribe(cardInfo -> {
                    if (cardInfo instanceof ConditionInfo) {
                        discardCondition((ConditionInfo) cardInfo);
                    }
                });
            }
            ServicePlatform.get().getService().release();
        });
    }

    private void discardCondition(ConditionInfo conditionInfo) {
        ShowCardRequest request = new ShowCardRequest();
        request.setHideType(HideType.DISCARD_ALWAYS);
        request.setConditionInfo(conditionInfo);
        request.setTitle("Discard " + conditionInfo.getName());
        request.setDisplayAssetResponseType(DisplayAssetResponseType.NOTHING);
        ServicePlatform.get().getGameService().showCard(request).subscribe(out ->
                ServicePlatform.get().getService().discardConditionFromInvestigator(getActiveInvestigatorId(), conditionInfo));
    }
}

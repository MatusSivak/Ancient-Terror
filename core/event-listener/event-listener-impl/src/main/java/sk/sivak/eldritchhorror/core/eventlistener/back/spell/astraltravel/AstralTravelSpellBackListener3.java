package sk.sivak.eldritchhorror.core.eventlistener.back.spell.astraltravel;

import sk.sivak.eldritchhorror.core.constants.condition.ConditionId;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionInfo;
import sk.sivak.eldritchhorror.core.constants.displayasset.DisplayAssetResponseType;
import sk.sivak.eldritchhorror.core.constants.displayasset.HideType;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardRequest;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.location.TeleportConnection;
import sk.sivak.eldritchhorror.core.constants.spell.SpellInfo;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.back.spell.AbstractGlamourSpellBackListener;
import sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils;

import java.util.List;

public class AstralTravelSpellBackListener3 extends AbstractGlamourSpellBackListener {

    public AstralTravelSpellBackListener3(SpellInfo spellInfo) {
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
                "[#BAD]Move to a random space[]").subscribe(choice -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            if (choice == 0) {
                justDiscard();
            } else {
                LocationId randomLocation = LocationId.getRandomLocations(1).get(0);
                ServicePlatform.get().getBasicActionService().travelToLocation(new TeleportConnection(randomLocation));
            }
            ServicePlatform.get().getService().release();
        });
    }

    private void on2() {
        if (!ServicePlatform.get().getConditionsDeck().hasCondition(getActiveInvestigatorId(), ConditionId.DETAINED)) {
            confirmNoEffect();
            return;
        }
        TypewriterUtils.confirmInfos("[#GOOD]Discard a Detained Condition[]").subscribe(() -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            ConditionInfo detained = ServicePlatform.get().getConditionsDeck().getCondition(
                    getActiveInvestigatorId(), ConditionId.DETAINED);
            ShowCardRequest request = new ShowCardRequest();
            request.setHideType(HideType.DISCARD_ALWAYS);
            request.setConditionInfo(detained);
            request.setTitle("Discard Detained Condition");
            request.setDisplayAssetResponseType(DisplayAssetResponseType.NOTHING);
            ServicePlatform.get().getGameService().showCard(request).subscribe(out ->
                    ServicePlatform.get().getService().discardConditionFromInvestigator(getActiveInvestigatorId(), detained));
            ServicePlatform.get().getService().release();
        });
    }
}

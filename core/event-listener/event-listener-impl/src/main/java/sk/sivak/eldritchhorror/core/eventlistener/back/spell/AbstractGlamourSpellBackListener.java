package sk.sivak.eldritchhorror.core.eventlistener.back.spell;

import java8.features.function.Predicate;
import rx.Single;
import sk.sivak.eldritchhorror.core.constants.displayasset.DisplayAssetResponseType;
import sk.sivak.eldritchhorror.core.constants.displayasset.HideType;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardRequest;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardResponse;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.location.FindNearestData;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.monster.MonsterInfo;
import sk.sivak.eldritchhorror.core.constants.spell.SpellInfo;
import sk.sivak.eldritchhorror.core.constants.test.TestFlavorType;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils;
import sk.sivak.eldritchhorror.core.eventtype.data.test.TestFlavorRequest;

import java.util.LinkedList;
import java.util.List;

public abstract class AbstractGlamourSpellBackListener extends AbstractSpellBackListener {

    private final int loreModifier;

    protected AbstractGlamourSpellBackListener(SpellInfo spellInfo, int loreModifier) {
        super(spellInfo);
        this.loreModifier = loreModifier;
    }

    @Override
    public void executeWhole() {
        ShowCardRequest request = new ShowCardRequest();
        request.setHideType(HideType.RETURN);
        request.setSpellInfo(getSpellInfo());
        request.setTitle(loreModifier == 0
                ? "Test Lore and flip this card."
                : "Test Lore" + loreModifier + " and flip this card.");
        request.setDisplayAssetResponseType(DisplayAssetResponseType.OK);
        ServicePlatform.get().getGameService().showCard(request).subscribe(this::onTest);
    }

    private void onTest(ShowCardResponse showCardResponse) {
        ServicePlatform.get().getTestService().test(Stat.LORE, loreModifier, 1,
                new TestFlavorRequest(TestFlavorType.SPELL, getSpellInfo())).subscribe(testResult -> {
            setTestData(testResult);
            super.executeWhole();
        });
    }

    protected void confirmNoEffect() {
        TypewriterUtils.confirmInfos("No additional effect.").subscribe(() -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            ServicePlatform.get().getService().release();
        });
    }

    protected void loseSanity1() {
        TypewriterUtils.confirmInfos("[#BAD]Lose one Sanity[]").subscribe(() -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            ServicePlatform.get().getTokenService().loseSanity(1);
            ServicePlatform.get().getService().release();
        });
    }

    protected void discardIfRolledAny1() {
        if (getTestData().hasRolledAny1()) {
            TypewriterUtils.confirmInfos("[#BAD]Discard this card[]").subscribe(() -> {
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getEncounterService().finishTypewriterPaper();
                justDiscard();
                ServicePlatform.get().getService().release();
            });
        } else {
            confirmNoEffect();
        }
    }

    protected void justDiscard() {
        ShowCardRequest showCardRequest = new ShowCardRequest();
        showCardRequest.setSpellInfo(getSpellInfo());
        showCardRequest.setHideType(HideType.DISCARD_ALWAYS);
        showCardRequest.setTitle("Discard " + getSpellInfo().getName() + " Spell");
        showCardRequest.setDisplayAssetResponseType(DisplayAssetResponseType.OK);
        Single<ShowCardResponse> displaySpell = ServicePlatform.get().getGameService().showCard(showCardRequest);
        displaySpell.subscribe(response ->
                ServicePlatform.get().getService().discardSpellFromInvestigator(getActiveInvestigatorId(), getSpellInfo()));
    }

    protected List<MonsterInfo> findNearestMonsters(Predicate<MonsterInfo> filter) {
        LocationId currentLocationId = ServicePlatform.get().getInvestigators().getActiveInvestigator().getCurrentLocationId();
        List<MonsterInfo> nearest = new LinkedList<>();
        int minDistance = Integer.MAX_VALUE;
        for (MonsterInfo monster : ServicePlatform.get().getMonsterCup().getMonsters()) {
            if (!filter.test(monster)) {
                continue;
            }
            FindNearestData data = ServicePlatform.get().getLocationMap().findNearest(
                    currentLocationId, loc -> loc.getLocationId() == monster.getCurrentLocation());
            if (data == null) {
                continue;
            }
            if (data.getDistance() < minDistance) {
                minDistance = data.getDistance();
                nearest.clear();
                nearest.add(monster);
            } else if (data.getDistance() == minDistance) {
                nearest.add(monster);
            }
        }
        return nearest;
    }

    protected int getTotalImprovements() {
        int total = 0;
        for (Stat stat : Stat.values()) {
            total += ServicePlatform.get().getInvestigators().getActiveInvestigator().getStatBonus(stat);
        }
        return total;
    }
}

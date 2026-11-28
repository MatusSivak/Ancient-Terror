package sk.sivak.eldritchhorror.core.eventlistener.back.spell.azureflame;

import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.location.LocationInfo;
import sk.sivak.eldritchhorror.core.constants.monster.MonsterInfo;
import sk.sivak.eldritchhorror.core.constants.spell.SpellInfo;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.back.spell.AbstractGlamourSpellBackListener;
import sk.sivak.eldritchhorror.core.eventlistener.back.spell.util.DiscardThisSpellUnless;
import sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils;

import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

public class AzureFlameSpellBackListener4 extends AbstractGlamourSpellBackListener {

    public AzureFlameSpellBackListener4(SpellInfo spellInfo) {
        super(spellInfo, 0);
    }

    @Override
    protected void fillSpellBackEffectList(List<ConcreteSpellBackEffect> spellBackEffectList) {
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::on0to1));
        spellBackEffectList.add(new ConcreteSpellBackEffect(this::on2));
    }

    private void on0to1() {
        new DiscardThisSpellUnless(getSpellInfo(), getActiveInvestigatorId()).lose2Health();
    }

    private void on2() {
        LocationId currentLocationId = ServicePlatform.get().getInvestigators().getActiveInvestigator().getCurrentLocationId();
        Set<LocationId> affectedLocations = new LinkedHashSet<>();
        affectedLocations.add(currentLocationId);
        LocationInfo currentLocation = ServicePlatform.get().getLocationMap().getLocationInfo(currentLocationId);
        if (currentLocation != null && currentLocation.getConnections() != null) {
            for (LocationInfo.Connection connection : currentLocation.getConnections()) {
                affectedLocations.add(connection.getLocationId());
            }
        }
        List<MonsterInfo> affectedMonsters = new LinkedList<>();
        for (LocationId locationId : affectedLocations) {
            affectedMonsters.addAll(ServicePlatform.get().getMonsterCup().getMonstersAtLocation(locationId));
        }
        if (affectedMonsters.isEmpty()) {
            confirmNoEffect();
            return;
        }
        TypewriterUtils.confirmInfos("[#GOOD]Each Monster on your space or an\nadjacent space loses one Health[]").subscribe(() -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            for (MonsterInfo monster : affectedMonsters) {
                ServicePlatform.get().getMonsterService().dealDamageToMonster(monster, 1);
            }
            ServicePlatform.get().getService().release();
        });
    }
}

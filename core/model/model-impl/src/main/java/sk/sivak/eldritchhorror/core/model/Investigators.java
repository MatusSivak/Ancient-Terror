package sk.sivak.eldritchhorror.core.model;

import java8.features.function.Predicate;
import java8.features.stream.Stream;
import java8.features.util.IterableUtils;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorInfo;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.model.save.InvestigatorsSaveData;
import sk.sivak.eldritchhorror.core.model.save.InvestigatorsSaveDataRead;
import sk.sivak.eldritchhorror.core.model.util.InvestigatorsHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static java8.features.stream.Stream.findFirstOrException;

/**
 * @author msivak
 */
public class Investigators implements InvestigatorsWrite {

    private InvestigatorWrite activeInvestigator;

    private List<InvestigatorWrite> selectedInvestigators;
    private List<InvestigatorInfo> availableInvestigators;
    private List<InvestigatorWrite> defeatedInvestigators;
    private List<InvestigatorId> investigatorOrder;
    private int defeatedOrDevouredCount = 0;
    private List<InvestigatorId> playedInvestigators = new ArrayList<>();

    @Override
    public List<InvestigatorId> getPlayedInvestigators() {
        return new ArrayList<>(playedInvestigators);
    }

    public List<InvestigatorWrite> getOnBoardInvestigators() {
        return Stream.collectToList(selectedInvestigators,
                investigatorWrite -> !investigatorWrite.isLostInTimeAndSpace());
    }

    @Override
    public List<InvestigatorWrite> getSelectedInvestigators() {
        return new ArrayList<>(selectedInvestigators);
    }

    @Override
    public List<InvestigatorInfo> getAvailableInvestigators() {
        return new LinkedList<>(availableInvestigators);
    }

    @Override
    public void initAvailableInvestigators(boolean bonusInvestigatorsPurchased) {
        activeInvestigator = null;
        selectedInvestigators = new ArrayList<>();
        availableInvestigators = null;
        defeatedInvestigators = new LinkedList<>();
        investigatorOrder = new LinkedList<>();
        playedInvestigators = new ArrayList<>();
        defeatedOrDevouredCount = 0;

        availableInvestigators = InvestigatorsHelper.initAvailableInvestigators(bonusInvestigatorsPurchased);
    }

    @Override
    public void addLockedToAvailable() {
        availableInvestigators.addAll(InvestigatorsHelper.initLockedInvestigators());
        Collections.shuffle(availableInvestigators);
    }

    @Override
    public void initSelectedInvestigators(InvestigatorInfo[] selected) {
        InvestigatorsHelper.initSelectedInvestigators(selectedInvestigators, selected);
        InvestigatorsHelper.removeFromAvailable(selected, availableInvestigators);

        for (InvestigatorWrite selectedInvestigator : selectedInvestigators) {
            investigatorOrder.add(selectedInvestigator.getInfo().getInvestigatorId());
            playedInvestigators.add(selectedInvestigator.getInfo().getInvestigatorId());
        }
    }

    @Override
    public void initReplacingInvestigator(InvestigatorId removedInvestigator, InvestigatorInfo replacing) {
        if (!playedInvestigators.contains(replacing.getInvestigatorId())) {
            playedInvestigators.add(replacing.getInvestigatorId());
        }
        int indexOfRemovedInvestigator = investigatorOrder.indexOf(removedInvestigator);
        if (indexOfRemovedInvestigator < 0) {
            indexOfRemovedInvestigator = investigatorOrder.size();
        } else {
            investigatorOrder.remove(removedInvestigator);
        }
        investigatorOrder.add(indexOfRemovedInvestigator, replacing.getInvestigatorId());
        int selectedInsertIndex = Math.min(indexOfRemovedInvestigator, selectedInvestigators.size());
        InvestigatorWrite newInvestigator = new Investigator();
        selectedInvestigators.add(selectedInsertIndex, newInvestigator);
        InvestigatorsHelper.initSelectedInvestigators(
                Collections.singletonList(newInvestigator), new InvestigatorInfo[]{replacing});

        IterableUtils.removeIf(availableInvestigators,
                investigator -> investigator == replacing);
        if (activeInvestigator == null) {
            activeInvestigator = selectedInvestigators.get(selectedInsertIndex);
        }
    }

    @Override
    public int getPlayers() {
        return selectedInvestigators.size();
    }

    @Override
    public void initWithPlayers(int players) {
        selectedInvestigators = InvestigatorsHelper.initWithPlayers(players);
    }

    public InvestigatorWrite getActiveInvestigator() {
        return activeInvestigator;
    }

    @Override
    public InvestigatorWrite getInvestigator(InvestigatorId investigatorId) {
        return findFirstOrException(selectedInvestigators, investigator -> investigatorId == investigator.getInfo().getInvestigatorId());
    }

    @Override
    public InvestigatorId getActiveInvestigatorId() {
        if (getActiveInvestigator() == null) {
            return null;
        }
        return getActiveInvestigator().getInfo().getInvestigatorId();
    }

    @Override
    public boolean isActiveLast() {
        if (activeInvestigator == null) {
            return true;
        }
        Map<InvestigatorId, InvestigatorWrite> map = new HashMap<>();
        for (InvestigatorWrite selectedInvestigator : selectedInvestigators) {
            map.put(selectedInvestigator.getInfo().getInvestigatorId(), selectedInvestigator);
        }
        int indexOfActiveInvestigator = investigatorOrder.indexOf(activeInvestigator.getInfo().getInvestigatorId());
        for (int i = indexOfActiveInvestigator + 1; i < investigatorOrder.size(); i++) {
            if (map.containsKey(investigatorOrder.get(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public List<InvestigatorId> getInvestigatorIdsInTurnOrder() {
        List<InvestigatorId> result = new ArrayList<>();
        for (InvestigatorId investigatorId : investigatorOrder) {
            for (InvestigatorWrite selectedInvestigator : selectedInvestigators) {
                if (selectedInvestigator.getInfo().getInvestigatorId() == investigatorId) {
                    result.add(investigatorId);
                    break;
                }
            }
        }
        return result;
    }

    @Override
    public List<InvestigatorId> getInvestigatorOrder() {
        return new ArrayList<>(investigatorOrder);
    }

    /** Draw independently for each effect; no target is retained between calls. */
    @Override
    public InvestigatorWrite getRandomInvestigator() {
        return getRandomInvestigator(new Random());
    }

    InvestigatorWrite getRandomInvestigator(Random random) {
        List<InvestigatorWrite> eligible = getOnBoardInvestigators();
        return eligible.isEmpty() ? null : eligible.get(random.nextInt(eligible.size()));
    }

    @Override
    public void initActiveInvestigator() {
        List<InvestigatorId> order = getInvestigatorIdsInTurnOrder();
        activeInvestigator = order.isEmpty() ? null : getInvestigator(order.get(0));
    }

    @Override
    public void changeActiveInvestigator() {
        if (activeInvestigator == null) {
            return;
        }

        int indexOfActiveInvestigator = investigatorOrder.indexOf(activeInvestigator.getInfo().getInvestigatorId());
        Map<InvestigatorId, InvestigatorWrite> map = new HashMap<>();
        for (InvestigatorWrite selectedInvestigator : selectedInvestigators) {
            map.put(selectedInvestigator.getInfo().getInvestigatorId(), selectedInvestigator);
        }
        for (int i = indexOfActiveInvestigator+1; i < investigatorOrder.size(); i++) {
            if (map.containsKey(investigatorOrder.get(i))) {
                activeInvestigator = map.get(investigatorOrder.get(i));
                return;
            }
        }
        for (int i = 0; i <= indexOfActiveInvestigator; i++) {
            if (map.containsKey(investigatorOrder.get(i))) {
                activeInvestigator = map.get(investigatorOrder.get(i));
                return;
            }
        }
        activeInvestigator = null;
    }

    @Override
    public void changeActiveInvestigator(InvestigatorId targetInvestigatorId) {
        Predicate<InvestigatorWrite> predicate = investigatorWrite -> investigatorWrite.getInfo().getInvestigatorId() == targetInvestigatorId;
        if (Stream.anyMatch(selectedInvestigators, predicate)) {
            activeInvestigator = Stream.findFirstOrException(selectedInvestigators, predicate);
        }

    }

    @Override
    public void lostInTimeAndSpace(InvestigatorId investigatorId) {
        getInvestigator(investigatorId).setLostInTimeAndSpace(true);
    }

    @Override
    public void unsetActiveInvestigator() {
        activeInvestigator = null;
    }

    @Override
    public void defeatInvestigator(InvestigatorId defeatedInvestigatorId) {
        InvestigatorWrite defeatedInvestigator = Stream.findFirstOrException(selectedInvestigators,
                investigatorWrite -> investigatorWrite.getInfo().getInvestigatorId() == defeatedInvestigatorId);
        defeatedInvestigators.add(defeatedInvestigator);

        devourInvestigator(defeatedInvestigatorId);
    }

    @Override
    public void removeDefeatedInvestigator(InvestigatorId investigatorId) {
        InvestigatorWrite defeatedInvestigator = Stream.findFirstOrException(defeatedInvestigators,
                investigatorWrite -> investigatorWrite.getInfo().getInvestigatorId() == investigatorId);
        defeatedInvestigators.remove(defeatedInvestigator);
    }

    @Override
    public void devourInvestigator(InvestigatorId devouredInvestigatorId) {
        IterableUtils.removeIf(availableInvestigators,
                investigator -> investigator.getInvestigatorId() == devouredInvestigatorId);
        IterableUtils.removeIf(selectedInvestigators,
                investigatorWrite -> investigatorWrite.getInfo().getInvestigatorId() == devouredInvestigatorId);

        defeatedOrDevouredCount++;
    }

    @Override
    public int getDefeatedOrDevouredCount() {
        return defeatedOrDevouredCount;
    }

    @Override
    public boolean isOnBoard(InvestigatorId investigatorId) {
        return Stream.anyMatch(getOnBoardInvestigators(),
                investigatorWrite -> investigatorWrite.getInfo().getInvestigatorId() == investigatorId);
    }

    @Override
    public List<InvestigatorId> getToBeReplacedInvestigators() {
        List<InvestigatorId> toBeReplacedInvestigators = new LinkedList<>();
        Map<InvestigatorId, InvestigatorWrite> map = new HashMap<>();
        for (InvestigatorWrite selectedInvestigator : selectedInvestigators) {
            map.put(selectedInvestigator.getInfo().getInvestigatorId(), selectedInvestigator);
        }
        for (InvestigatorId investigatorId : investigatorOrder) {
            if (map.containsKey(investigatorId)) {
                continue;
            }
            toBeReplacedInvestigators.add(investigatorId);
        }
        return toBeReplacedInvestigators;
    }

    @Override
    public List<InvestigatorWrite> getDefeatedInvestigators() {
        return defeatedInvestigators;
    }

    @Override
    public List<InvestigatorWrite> getInvestigatorsWithSkill(SkillId skillId) {
        if (skillId == null || selectedInvestigators == null) {
            return Collections.emptyList();
        }
        List<InvestigatorWrite> owners = new ArrayList<>();
        for (InvestigatorWrite investigator : selectedInvestigators) {
            if (investigator.hasSkill(skillId)) {
                owners.add(investigator);
            }
        }
        return owners;
    }

    @Override
    public InvestigatorsSaveData save() {
        InvestigatorsSaveData investigatorsSaveData = new InvestigatorsSaveData();
        investigatorsSaveData.setPlayedInvestigators(getPlayedInvestigators());
        investigatorsSaveData.setAvailableInvestigators(Stream.collectToList(Stream.map(availableInvestigators, InvestigatorInfo::getInvestigatorId)));
        investigatorsSaveData.setInvestigatorOrder(investigatorOrder);
        investigatorsSaveData.setDefeatedOrDevouredCount(defeatedOrDevouredCount);

        LinkedList<InvestigatorsSaveData.InvestigatorSaveData> savedSelectedInvestigators = new LinkedList<>();
        for (InvestigatorWrite selectedInvestigator : selectedInvestigators) {
            InvestigatorsSaveData.InvestigatorSaveData savedSelectedInvestigator = new InvestigatorsSaveData.InvestigatorSaveData();

            savedSelectedInvestigator.setInvestigatorId(selectedInvestigator.getInfo().getInvestigatorId());
            savedSelectedInvestigator.setHealth(selectedInvestigator.getCurrentHealth());
            savedSelectedInvestigator.setSanity(selectedInvestigator.getCurrentSanity());
            savedSelectedInvestigator.setLocationId(selectedInvestigator.getCurrentLocationId());
            savedSelectedInvestigator.setTrainTickets(selectedInvestigator.getTrainTickets());
            savedSelectedInvestigator.setShipTickets(selectedInvestigator.getShipTickets());
            savedSelectedInvestigator.setFocusTokens(selectedInvestigator.getFocusTokens());
            savedSelectedInvestigator.setDelayed(selectedInvestigator.isDelayed());
            savedSelectedInvestigator.setLostInTimeAndSpace(selectedInvestigator.isLostInTimeAndSpace());
            savedSelectedInvestigator.setPassiveAbilityDisabled(selectedInvestigator.isPassiveAbilityDisabled());
            savedSelectedInvestigator.setSkills(new ArrayList<>(selectedInvestigator.getSkills()));

            HashMap<String, Integer> saveDataBonusMap = new HashMap<>();
            for (Map.Entry<Stat, Integer> statMap : selectedInvestigator.getStatBonusMap().entrySet()) {
                saveDataBonusMap.put(statMap.getKey().name(), statMap.getValue());
            }
            savedSelectedInvestigator.setStatBonusMap(saveDataBonusMap);

            savedSelectedInvestigators.add(savedSelectedInvestigator);
        }

        investigatorsSaveData.setSelectedInvestigators(savedSelectedInvestigators);

        LinkedList<InvestigatorsSaveDataRead.DefeatedInvestigatorSaveDataRead> savedDefeatedInvestigatorList = new LinkedList<>();
        for (InvestigatorWrite defeatedInvestigator : defeatedInvestigators) {
            InvestigatorsSaveData.DefeatedInvestigatorSaveData savedDefeatedInvestigator = new InvestigatorsSaveData.DefeatedInvestigatorSaveData();
            if (defeatedInvestigator.getCurrentHealth() <= 0 && defeatedInvestigator.getCurrentSanity() <= 0) {
                savedDefeatedInvestigator.setDefeatedByHealth(new Random().nextBoolean());
            } else {
                savedDefeatedInvestigator.setDefeatedByHealth(defeatedInvestigator.getCurrentHealth() <= 0);
            }
            savedDefeatedInvestigator.setInvestigatorId(defeatedInvestigator.getInfo().getInvestigatorId());
            savedDefeatedInvestigator.setLocationId(defeatedInvestigator.getCurrentLocationId());
            savedDefeatedInvestigator.setShipTickets(defeatedInvestigator.getShipTickets());
            savedDefeatedInvestigator.setTrainTickets(defeatedInvestigator.getTrainTickets());
            savedDefeatedInvestigatorList.add(savedDefeatedInvestigator);
        }
        investigatorsSaveData.setDefeatedInvestigators(savedDefeatedInvestigatorList);

        return investigatorsSaveData;
    }

    @Override
    public void load(InvestigatorsSaveDataRead saveData, boolean hasPurchasedBonusInvestigators) {
        initAvailableInvestigators(hasPurchasedBonusInvestigators);

        if (saveData.getPlayedInvestigators() != null) {
            playedInvestigators.addAll(saveData.getPlayedInvestigators());
        } else {
            // Legacy saves tracked participation only by removal from the eligible pool.
            // Locked bonus investigators were never in that pool.
            for (InvestigatorInfo investigator : availableInvestigators) {
                if (!saveData.getAvailableInvestigators().contains(investigator.getInvestigatorId())) {
                    playedInvestigators.add(investigator.getInvestigatorId());
                }
            }
        }

        investigatorOrder = saveData.getInvestigatorOrder();
        defeatedOrDevouredCount = saveData.getDefeatedOrDevouredCount();
        List<InvestigatorInfo> allInvestigators = null;
        for (InvestigatorsSaveDataRead.InvestigatorSaveDataRead savedSelectedInvestigator : saveData.getSelectedInvestigators()) {
            InvestigatorInfo savedInvestigatorInfo = findInvestigatorInfo(availableInvestigators, savedSelectedInvestigator.getInvestigatorId());
            if (savedInvestigatorInfo == null) {
                if (allInvestigators == null) {
                    allInvestigators = InvestigatorsHelper.initAvailableInvestigators(true);
                }
                savedInvestigatorInfo = findInvestigatorInfo(allInvestigators, savedSelectedInvestigator.getInvestigatorId());
            }
            if (savedInvestigatorInfo == null) {
                continue;
            }
            Investigator investigator = new Investigator();
            investigator.setInfo(savedInvestigatorInfo);
            investigator.setCurrentHealth(savedSelectedInvestigator.getHealth());
            investigator.setCurrentSanity(savedSelectedInvestigator.getSanity());
            investigator.setCurrentLocationId(savedSelectedInvestigator.getLocationId());
            investigator.setTrainTickets(savedSelectedInvestigator.getTrainTickets());
            investigator.setShipTickets(savedSelectedInvestigator.getShipTickets());
            investigator.setFocusTokens(savedSelectedInvestigator.getFocusTokens());
            investigator.setLostInTimeAndSpace(savedSelectedInvestigator.isLostInTimeAndSpace());
            investigator.setPassiveAbilityDisabled(savedSelectedInvestigator.isPassiveAbilityDisabled());
            if (savedSelectedInvestigator.getSkills() != null && !savedSelectedInvestigator.getSkills().isEmpty()) {
                investigator.setSkills(savedSelectedInvestigator.getSkills());
            }
            if (savedSelectedInvestigator.isDelayed()) {
                investigator.startDelayed();
            }
            for (Map.Entry<String, Integer> statValueEntry : savedSelectedInvestigator.getStatBonusMap().entrySet()) {
                for (Integer i = 0; i < statValueEntry.getValue(); i++) {
                    investigator.improveStat(Stat.valueOf(statValueEntry.getKey()));
                }
            }
            selectedInvestigators.add(investigator);
        }

        for (InvestigatorsSaveDataRead.DefeatedInvestigatorSaveDataRead defeatedInvestigator : saveData.getDefeatedInvestigators()) {
            InvestigatorInfo savedInvestigatorInfo = findInvestigatorInfo(availableInvestigators, defeatedInvestigator.getInvestigatorId());
            if (savedInvestigatorInfo == null) {
                if (allInvestigators == null) {
                    allInvestigators = InvestigatorsHelper.initAvailableInvestigators(true);
                }
                savedInvestigatorInfo = findInvestigatorInfo(allInvestigators, defeatedInvestigator.getInvestigatorId());
            }
            if (savedInvestigatorInfo == null) {
                continue;
            }
            Investigator investigator = new Investigator();
            investigator.setShipTickets(defeatedInvestigator.getShipTickets());
            investigator.setTrainTickets(defeatedInvestigator.getTrainTickets());
            investigator.setCurrentLocationId(defeatedInvestigator.getLocationId());
            if (defeatedInvestigator.getDefeatedByHealth()) {
                investigator.setCurrentHealth(0);
                investigator.setCurrentSanity(1);
            } else {
                investigator.setCurrentHealth(1);
                investigator.setCurrentSanity(0);
            }
            investigator.setInfo(savedInvestigatorInfo);
            defeatedInvestigators.add(investigator);
        }

        IterableUtils.removeIf(availableInvestigators,
                ai -> !saveData.getAvailableInvestigators().contains(ai.getInvestigatorId()));

    }

    private static InvestigatorInfo findInvestigatorInfo(List<InvestigatorInfo> pool, InvestigatorId investigatorId) {
        if (pool == null || investigatorId == null) {
            return null;
        }
        for (InvestigatorInfo info : pool) {
            if (info.getInvestigatorId().equals(investigatorId)) {
                return info;
            }
        }
        return null;
    }
}

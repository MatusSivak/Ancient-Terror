package sk.sivak.eldritchhorror.core.eventlistener.spell;

import java8.features.stream.Stream;
import java8.features.util.IterableUtils;
import sk.sivak.eldritchhorror.core.constants.displayasset.DisplayAssetResponseType;
import sk.sivak.eldritchhorror.core.constants.displayasset.HideType;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardRequest;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardResponse;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.spell.azureflame.AzureFlameSpell;
import sk.sivak.eldritchhorror.core.constants.test.DiceRoll;
import sk.sivak.eldritchhorror.core.constants.test.TestFlavorType;
import sk.sivak.eldritchhorror.core.eventlistener.EventListenerImpl;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventqueue.EventListener;
import sk.sivak.eldritchhorror.core.eventtype.DirectEvent;
import sk.sivak.eldritchhorror.core.eventtype.data.test.TestData;

import java.util.Arrays;
import java.util.List;

public class AzureFlameListener extends AbstractSpellListener<AzureFlameSpell> {

    private UpdateScoreListener updateScoreListener;
    private SpellReckoningListener reckoningListener;

    @Override
    protected List<EventListener> getEventListeners() {
        return Arrays.asList(updateScoreListener, reckoningListener);
    }

    @Override
    protected void register() {
        updateScoreListener = new UpdateScoreListener();
        getEventQueue().addDirectEventListener(updateScoreListener, DirectEvent.UPDATE_SCORE_USING_ASSETS);

        reckoningListener = new SpellReckoningListener(this);
        getEventQueue().addDirectEventListener(reckoningListener, DirectEvent.RECKONING_CARDS_2);
    }

    private class UpdateScoreListener extends EventListenerImpl<TestData> {

        @Override
        public void onNotify(TestData eventData) {
            if (!spellOwnerId.equals(ServicePlatform.get().getInvestigators().getActiveInvestigatorId())) {
                return;
            }
            ServicePlatform.get().getService().<TestData>addEventCommand(input -> {
                if (input.hasReachedMinScoreToEndTest()) {
                    return;
                }
                if (input.getStat() != Stat.STRENGTH) {
                    return;
                }
                if (ServicePlatform.get().getTestFlavor().getFlavorType() != TestFlavorType.COMBAT) {
                    return;
                }
                if (!Stream.anyMatch(input.getDiceRolls(), dr -> dr.getDiceValue() == 6)) {
                    return;
                }
                ShowCardRequest request = new ShowCardRequest();
                request.setSpellInfo(spellInfo);
                request.setHideType(HideType.RETURN);
                request.setDisplayAssetResponseType(DisplayAssetResponseType.OK);
                request.setTitle("Each 6 counts as 2 successes");
                ServicePlatform.get().getGameService().showCard(request)
                        .subscribe(showCardResponse -> onAnswer(showCardResponse, input));
            });
        }

        private void onAnswer(ShowCardResponse response, TestData input) {
            IterableUtils.forEach(input.getDiceRolls(), diceRoll -> {
                if (diceRoll.getDiceValue() == 6) {
                    diceRoll.setScore(DiceRoll.Score.VERY_GOOD);
                }
            });
            ServicePlatform.get().getService().convertTo(TestData.class, () -> input);
        }

        @Override
        public Class<TestData> getDataClass() {
            return TestData.class;
        }
    }
}

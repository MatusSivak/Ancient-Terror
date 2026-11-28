package sk.sivak.eldritchhorror.core.eventlistener.asset;

import sk.sivak.eldritchhorror.core.constants.asset.GatlingGunAsset;
import sk.sivak.eldritchhorror.core.constants.displayasset.DisplayAssetResponseType;
import sk.sivak.eldritchhorror.core.constants.displayasset.HideType;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardRequest;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardResponse;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.test.DiceRoll;
import sk.sivak.eldritchhorror.core.constants.test.TestFlavorType;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventqueue.EventListener;
import sk.sivak.eldritchhorror.core.eventtype.DirectEvent;
import sk.sivak.eldritchhorror.core.eventtype.data.test.CountRerollDiceData;
import sk.sivak.eldritchhorror.core.eventtype.data.test.TestData;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class GatlingGunListener extends AbstractAssetListener<GatlingGunAsset> {

    private RegisterUsableAssetListener registerUsableAssetListener;
    private RerollUsingAssetListener rerollUsingAssetListener;

    @Override
    protected void register() {
        registerUsableAssetListener = new RegisterUsableAssetListener();
        getEventQueue().addDirectEventListener(registerUsableAssetListener, DirectEvent.REGISTER_USABLE_ASSETS);
        rerollUsingAssetListener = new RerollUsingAssetListener();
        getEventQueue().addDirectEventListener(rerollUsingAssetListener, DirectEvent.REROLL_USING_ASSETS_2);
    }

    @Override
    protected List<EventListener> getEventListeners() {
        return Arrays.asList(registerUsableAssetListener, rerollUsingAssetListener);
    }

    private class RegisterUsableAssetListener extends AbstractAssetEventListener<TestData> {

        public RegisterUsableAssetListener() {
            super(GatlingGunListener.this);
        }

        @Override
        protected Runnable getEventAction(TestData input) {
            return () -> {
                if (input.getStat() != Stat.STRENGTH) {
                    return;
                }
                if (!isTestFlavorOfType(TestFlavorType.COMBAT)) {
                    return;
                }
                addUsableAsset(input, getAssetInfo(), 5);
            };
        }

        @Override
        public Class<TestData> getDataClass() {
            return TestData.class;
        }
    }

    private class RerollUsingAssetListener extends AbstractAssetEventListener<TestData> {

        public RerollUsingAssetListener() {
            super(GatlingGunListener.this);
        }

        @Override
        protected Runnable getEventAction(TestData input) {
            return () -> {
                if (input.hasReachedMinScoreToEndTest()) {
                    return;
                }
                if (input.getStat() != Stat.STRENGTH) {
                    return;
                }
                if (!isTestFlavorOfType(TestFlavorType.COMBAT)) {
                    return;
                }
                if (input.getCalculatedDicePool() <= input.getScore()) {
                    return;
                }

                TreeMap<Integer, List<Integer>> diceValueDiceNrsMap = new TreeMap<>();
                for (DiceRoll diceRoll : input.getDiceRolls()) {
                    if (diceRoll.getScore() != DiceRoll.Score.BAD) {
                        continue;
                    }
                    if (!diceValueDiceNrsMap.containsKey(diceRoll.getDiceValue())) {
                        diceValueDiceNrsMap.put(diceRoll.getDiceValue(), new LinkedList<>());
                    }
                    diceValueDiceNrsMap.get(diceRoll.getDiceValue()).add(diceRoll.getDiceNr());
                }
                for (Map.Entry<Integer, List<Integer>> entry : diceValueDiceNrsMap.entrySet()) {
                    if (entry.getValue().size() >= 2) {
                        reroll(entry.getValue().get(0), entry.getValue().get(1), input);
                        break;
                    }
                }
            };
        }

        private void reroll(Integer diceOne, int diceTwo, TestData input) {
            ShowCardRequest showCardRequest = new ShowCardRequest();
            showCardRequest.setAssetInfo(getAssetInfo());
            showCardRequest.setHideType(HideType.RETURN);
            showCardRequest.setTitle("Reroll two dice with matching results?");
            showCardRequest.setDisplayAssetResponseType(DisplayAssetResponseType.YES_NO);
            showCardRequest.setAutoAcceptMatchingFailures(true);

            ServicePlatform.get().getGameService().showCard(showCardRequest)
                    .subscribe(showCardResponse -> onAnswer(diceOne, diceTwo, showCardResponse, input));
        }

        private void onAnswer(Integer diceOne, int diceTwo, ShowCardResponse showCardResponse, TestData input) {
            if (ShowCardResponse.YES == showCardResponse) {
                ServicePlatform.get().getService().hold();
                List<DiceRoll> dicesToReroll = new LinkedList<>();
                for (DiceRoll diceRoll : input.getDiceRolls()) {
                    if (diceRoll.getDiceNr() == diceOne || diceRoll.getDiceNr() == diceTwo) {
                        dicesToReroll.add(diceRoll);
                    }
                }

                CountRerollDiceData countRerollDiceData = new CountRerollDiceData();
                countRerollDiceData.setCount(2);
                countRerollDiceData.setCountRerollDiceType(CountRerollDiceData.CountRerollDiceType.OTHER);
                countRerollDiceData.setTestData(input);

                ServicePlatform.get().getService().convertTo(CountRerollDiceData.class, () -> countRerollDiceData);
                ServicePlatform.get().getTestService().rerollDice(dicesToReroll);
                ServicePlatform.get().getService().release();
            } else {
                ServicePlatform.get().getService().convertFromTo(ShowCardResponse.class, TestData.class, response -> input);
            }
        }

        @Override
        public Class<TestData> getDataClass() {
            return TestData.class;
        }
    }
}

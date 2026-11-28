package sk.sivak.eldritchhorror.core.eventlistener.spell;

import sk.sivak.eldritchhorror.core.constants.displayasset.DisplayAssetResponseType;
import sk.sivak.eldritchhorror.core.constants.displayasset.HideType;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardRequest;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardResponse;
import sk.sivak.eldritchhorror.core.constants.spell.markingsofisis.MarkingsOfIsisSpell;
import sk.sivak.eldritchhorror.core.constants.test.UsableAsset;
import sk.sivak.eldritchhorror.core.eventlistener.EventListenerImpl;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.card.EnableCardListener;
import sk.sivak.eldritchhorror.core.eventqueue.EventListener;
import sk.sivak.eldritchhorror.core.eventtype.DirectEvent;
import sk.sivak.eldritchhorror.core.eventtype.data.test.TestData;

import java.util.Arrays;
import java.util.List;

public class MarkingsOfIsisListener extends AbstractSpellListener<MarkingsOfIsisSpell> {

    private RegisterUsableAssetListener registerUsableAssetListener;
    private RerollUsingAssetsListener rerollUsingAssetsListener;
    private EnableCardListener enableCardListener;
    private SpellReckoningListener reckoningListener;

    @Override
    protected List<EventListener> getEventListeners() {
        return Arrays.asList(registerUsableAssetListener, rerollUsingAssetsListener, enableCardListener, reckoningListener);
    }

    @Override
    protected void register() {
        registerUsableAssetListener = new RegisterUsableAssetListener();
        getEventQueue().addDirectEventListener(registerUsableAssetListener, DirectEvent.REGISTER_USABLE_ASSETS);

        rerollUsingAssetsListener = new RerollUsingAssetsListener();
        getEventQueue().addDirectEventListener(rerollUsingAssetsListener, DirectEvent.REROLL_USING_ASSETS_2);

        enableCardListener = new EnableCardListener(spellInfo);
        getEventQueue().addDirectEventListener(enableCardListener, DirectEvent.REENABLE_DISABLED_ABILITIES);

        reckoningListener = new SpellReckoningListener(this);
        getEventQueue().addDirectEventListener(reckoningListener, DirectEvent.RECKONING_CARDS_2);
    }

    private class RegisterUsableAssetListener extends EventListenerImpl<TestData> {

        @Override
        public void onNotify(TestData eventData) {
            if (!spellOwnerId.equals(ServicePlatform.get().getInvestigators().getActiveInvestigatorId())) {
                return;
            }
            ServicePlatform.get().getService().<TestData>addEventCommand(input -> {
                UsableAsset usableAsset = new UsableAsset();
                usableAsset.setCardInfo(spellInfo);
                usableAsset.setStatBonus(1);
                usableAsset.setDicePoolBonus(0);
                usableAsset.setUpByDefault(true);
                usableAsset.setIgnoreDisabled(true);
                input.addUsableAsset(usableAsset);
            });
        }

        @Override
        public Class<TestData> getDataClass() {
            return TestData.class;
        }
    }

    private class RerollUsingAssetsListener extends EventListenerImpl<TestData> {

        @Override
        public void onNotify(TestData eventData) {
            if (!spellOwnerId.equals(ServicePlatform.get().getInvestigators().getActiveInvestigatorId())) {
                return;
            }
            ServicePlatform.get().getService().<TestData>addEventCommand(input -> {
                if (!enabled) {
                    return;
                }
                if (input.hasReachedMinScoreToEndTest()) {
                    return;
                }
                if (input.getCalculatedDicePool() <= input.getScore()) {
                    return;
                }
                ShowCardRequest showCardRequest = new ShowCardRequest();
                showCardRequest.setSpellInfo(spellInfo);
                showCardRequest.setTitle("Reroll 1 die?");
                showCardRequest.setHideType(HideType.DISABLE_ON_YES);
                showCardRequest.setDisplayAssetResponseType(DisplayAssetResponseType.YES_NO);

                ServicePlatform.get().getGameService().showCard(showCardRequest)
                        .subscribe(showCardResponse -> onAnswer(showCardResponse, input));
            });
        }

        private void onAnswer(ShowCardResponse showCardResponse, TestData input) {
            if (ShowCardResponse.YES == showCardResponse) {
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getService().disableCard(spellInfo);
                ServicePlatform.get().getTestService().rerollDie(input);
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

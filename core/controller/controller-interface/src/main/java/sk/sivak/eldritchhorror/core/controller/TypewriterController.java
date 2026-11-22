package sk.sivak.eldritchhorror.core.controller;

import rx.Completable;
import rx.Single;
import sk.sivak.eldritchhorror.core.constants.firebase.HallOfFameData;

public interface TypewriterController {


    Completable showPaper(boolean newPaper);

    Completable showVictoryPaper(sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneId ancientOne);

    Completable showCardResolutionPaper(sk.sivak.eldritchhorror.core.constants.card.CardInfo card);

    Completable finishPaper();

    Completable hidePaper();

    Completable hidePaper(boolean forDiceCheck);

    Completable typeHeader(String header);

    Completable typeFlavor(String flavor);

    Completable typeInfo(String info);

    Single<Integer> displayButtons(String[] buttonTexts);

    Single<String> readInput(String label);

    void recordHallOfFame(HallOfFameData hallOfFameData);
}

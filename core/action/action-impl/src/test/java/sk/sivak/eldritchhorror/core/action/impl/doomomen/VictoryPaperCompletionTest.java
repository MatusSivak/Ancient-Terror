package sk.sivak.eldritchhorror.core.action.impl.doomomen;

import java.lang.reflect.Proxy;
import java8.features.function.Function;
import org.junit.After;
import org.junit.Test;
import rx.Single;
import rx.observers.TestSubscriber;
import rx.subjects.PublishSubject;
import sk.sivak.eldritchhorror.core.action.ServicePlatform;
import sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneId;
import sk.sivak.eldritchhorror.core.controller.TypewriterController;
import sk.sivak.eldritchhorror.core.service.Service;

import static org.junit.Assert.*;

public class VictoryPaperCompletionTest {
    @After public void cleanup() { ServicePlatform.nullifyInstance(); }

    @Test public void nullQueueInputWaitsForPaperAndCompletesWithoutCrashing() {
        checkCompletion(null);
    }

    @Test public void queueInputIsPreservedAfterPaperFinishes() {
        checkCompletion(new Object());
    }

    @SuppressWarnings("unchecked")
    private void checkCompletion(Object input) {
        ServicePlatform.nullifyInstance();
        PublishSubject<Void> paper = PublishSubject.create();
        TestSubscriber<Object> result = new TestSubscriber<>();
        ServicePlatform.get().setTypewriterController((TypewriterController) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class[]{TypewriterController.class}, (p, method, args) -> {
                    assertEquals("showVictoryPaper", method.getName());
                    assertEquals(AncientOneId.AZATHOTH, args[0]);
                    return paper.toCompletable();
                }));
        ServicePlatform.get().setService((Service) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class[]{Service.class}, (p, method, args) -> {
                    assertEquals("addEventCommand", method.getName());
                    ((Function<Object, Single<Object>>) args[0]).apply(input).subscribe(result);
                    return null;
                }));
        DisplayVictoryPaperAction.showVictoryPaper(AncientOneId.AZATHOTH);
        result.assertNoValues();
        result.assertNotCompleted();
        paper.onCompleted();
        result.assertNoErrors();
        result.assertValue(input);
        result.assertCompleted();
    }
}


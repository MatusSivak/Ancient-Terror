package sk.sivak.eldritchhorror.core.view.components.typewriter;

import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

/** Verifies typewriter view calls complete gracefully instead of throwing EmptyStackException when no paper is open. */
public class TypewriterEmptyStackTest {

    @Test
    public void emptyStackOperationsCompleteWithoutThrowing() {
        TypewriterViewImpl view = new TypewriterViewImpl();

        assertNull(view.getTable());
        assertNull(view.getTablePosition());
        view.increaseOffset(10f);
        view.updateTablePosition(null);

        AtomicBoolean headerDone = new AtomicBoolean();
        view.typeHeader("Header").subscribe(() -> headerDone.set(true));
        assertTrue(headerDone.get());

        AtomicBoolean flavorDone = new AtomicBoolean();
        view.typeFlavor("Flavor").subscribe(() -> flavorDone.set(true));
        assertTrue(flavorDone.get());

        AtomicBoolean infoDone = new AtomicBoolean();
        view.typeInfo("Info").subscribe(() -> infoDone.set(true));
        assertTrue(infoDone.get());

        AtomicBoolean newLineDone = new AtomicBoolean();
        view.newLine().subscribe(() -> newLineDone.set(true));
        assertTrue(newLineDone.get());

        AtomicReference<Integer> buttonResult = new AtomicReference<>();
        view.displayButtons("OK").subscribe(buttonResult::set);
        assertEquals(Integer.valueOf(0), buttonResult.get());

        AtomicBoolean hideDone = new AtomicBoolean();
        view.hidePaper().subscribe(() -> hideDone.set(true));
        assertTrue(hideDone.get());

        AtomicBoolean finishDone = new AtomicBoolean();
        view.finishPaper().subscribe(() -> finishDone.set(true));
        assertTrue(finishDone.get());

        AtomicReference<String> inputResult = new AtomicReference<>();
        view.readInput("Name").subscribe(inputResult::set);
        assertEquals("", inputResult.get());
    }
}

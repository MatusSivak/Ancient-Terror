package sk.sivak.eldritchhorror.core.commandqueue;

import org.junit.Before;
import org.junit.Test;
import rx.Single;
import rx.SingleSubscriber;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class CommandQueueRobustnessTest {

    private CommandQueueImpl commandQueue;

    @Before
    public void setUp() {
        CommandQueueImpl.nullifyInstance();
        commandQueue = CommandQueueImpl.get();
    }

    @Test
    public void exceptionDoesNotStallSubsequentCommands() {
        List<String> executed = new ArrayList<>();
        List<Throwable> errors = new ArrayList<>();
        commandQueue.setThrowableConsumer(errors::add);

        Command<Object, Object> failing = new AbstractCommand<Object, Object>() {
            @Override
            public Single<Object> execute() {
                return Single.error(new IllegalStateException("boom"));
            }

            @Override
            public String getName() {
                return "FAIL";
            }
        };
        Command<Object, Object> after = new AbstractCommand<Object, Object>() {
            @Override
            public Single<Object> execute() {
                executed.add("AFTER");
                return Single.just("ok");
            }

            @Override
            public String getName() {
                return "AFTER";
            }
        };

        commandQueue.addCommands(new Command[]{failing, after});
        commandQueue.tick();

        assertEquals(1, errors.size());
        assertEquals(Arrays.asList("AFTER"), executed);
    }

    @Test
    public void emptyHoldReleaseAndExtraReleaseDoNotCrash() {
        CommandQueueFacadeImpl facade = new CommandQueueFacadeImpl();
        facade.hold();
        facade.release();
        facade.release(); // underflow guard

        List<String> executed = new ArrayList<>();
        facade.hold();
        facade.execute(new AbstractCommand<Object, Object>() {
            @Override
            public Single<Object> execute() {
                executed.add("RAN");
                return Single.just("ok");
            }

            @Override
            public String getName() {
                return "RAN";
            }
        });
        facade.release();
        commandQueue.tick();

        assertEquals(Arrays.asList("RAN"), executed);
    }

    @Test
    public void onEmptyQueueEnqueuingAsyncCommandIsNotDoubleExecuted() {
        AtomicInteger runs = new AtomicInteger(0);
        final SingleSubscriber<? super Object>[] pending = new SingleSubscriber[1];
        commandQueue.addQueueListener(new QueueListener() {
            private boolean triggered;

            @Override
            public void onEmptyQueue() {
                if (triggered) return;
                triggered = true;
                commandQueue.addCommand(new AbstractCommand<Object, Object>() {
                    @Override
                    public Single<Object> execute() {
                        runs.incrementAndGet();
                        return Single.create(sub -> pending[0] = sub);
                    }

                    @Override
                    public String getName() {
                        return "ASYNC_FOLLOWUP";
                    }
                });
            }

            @Override public void onCommandAdded(Command command) { }
            @Override public void onException(Throwable throwable) { }
        });

        commandQueue.addCommand(new SimpleSyncCommand<>("FIRST", "done"));
        commandQueue.tick();
        commandQueue.tick();

        assertEquals(1, runs.get());
        pending[0].onSuccess("finished");
        commandQueue.tick();
        assertEquals(1, runs.get());
    }

    @Test
    public void skipToMissingCommandPreservesQueue() {
        List<String> executed = new ArrayList<>();
        final SingleSubscriber<? super Object>[] firstPending = new SingleSubscriber[1];
        Command<Object, Object> first = new AbstractCommand<Object, Object>() {
            @Override
            public Single<Object> execute() {
                return Single.create(sub -> firstPending[0] = sub);
            }

            @Override
            public String getName() {
                return "FIRST";
            }
        };
        Command<Object, Object> second = new AbstractCommand<Object, Object>() {
            @Override
            public Single<Object> execute() {
                executed.add("SECOND");
                return Single.just("ok");
            }

            @Override
            public String getName() {
                return "SECOND";
            }
        };

        commandQueue.addCommands(new Command[]{first, second});
        try {
            commandQueue.skipToCommand("DOES_NOT_EXIST");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // Queue must remain intact
        }
        firstPending[0].onSuccess("done");
        commandQueue.tick();

        assertEquals(Arrays.asList("SECOND"), executed);
    }

    @Test
    public void primitiveArrayOutputDoesNotThrowClassCastException() {
        List<Throwable> errors = new ArrayList<>();
        commandQueue.setThrowableConsumer(errors::add);
        commandQueue.addCommand(new AbstractCommand<Object, int[]>() {
            @Override
            public Single<int[]> execute() {
                return Single.just(new int[]{1, 2, 3});
            }

            @Override
            public String getName() {
                return "PRIM_ARRAY";
            }
        });
        commandQueue.tick();
        assertTrue(errors.isEmpty());
    }
}

package sk.sivak.eldritchhorror.core.commandqueue;

import java8.features.function.Consumer;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import rx.Subscription;

import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @author msivak
 */
public class CommandQueueImpl implements CommandQueue {

    private static final int MAX_LAST_COMMANDS = 100;

    private List<String> lastCommandsInQueue;
    private static CommandQueueImpl instance;
    private static final Logger logger = LogManager.getLogger(CommandQueueImpl.class);

    private List<Command> queue;
    private int currentIndex;

    private Consumer<Throwable> throwableConsumer;

    private List<QueueListener> queueListeners = new LinkedList<>();
    private Subscription subscription;

    private Command<Object, Object> currentCommand = null;
    private Object lastResponse = null;

    private CommandQueueImpl() {
        queue = new LinkedList<>();
        lastCommandsInQueue = new LinkedList<>();
        currentIndex = 0;
        lastResponse = null;
        currentCommand = null;

    }

    public static CommandQueueImpl get() {
        if (instance == null) {
            instance = new CommandQueueImpl();
        }
        return instance;
    }

    private int insertingPoint = 0;


    public List<String> getLastCommandsInQueue() {
        return lastCommandsInQueue;
    }

    public static void nullifyInstance() {
        instance = null;
    }

    @Override
    public void startInsertingAtCommand(String commandName) {
        int foundIndex = 0;
        for (Command command : queue) {
            if (!commandName.equals(command.getName())) {
                foundIndex++;
                continue;
            }
            insertingPoint = Math.max(0, foundIndex - 1);
            return;
        }
        insertingPoint = 0;
    }

    @Override
    public void endInsertingAtCommand() {
        insertingPoint = 0;
    }

    public void addCommands(Command<?, ?>[] commands) {
        if (commands == null || commands.length == 0) {
            return;
        }
        int insertIndex = currentIndex;
        for (Command<?, ?> command : commands) {
            logger.debug("Adding command '" + command.getName() + "' to queue on index=" + insertIndex);
            queue.add(insertingPoint + insertIndex++, command);
            notifyOnCommandAdded(command);
        }

        initEmptyQueue(commands);
    }

    @Override
    public void addCommand(Command<?, ?> command) {
        addCommands(new Command[]{command});
    }

    private void initEmptyQueue(Command<?, ?>[] commands) {
        if (currentIndex != 0 || commands.length == 0) {
            return;
        }
        logger.debug("Queue is empty, initializing...");
        increaseCurrentIndex();
        currentCommand = (Command<Object, Object>) commands[0];
        tickInternal();
//        initCommand(commands[0], null);
    }

    @Override
    public void skipToCommand(String commandName) {
        logger.info("Skipping to command '" + commandName + "'");
        int targetIndex = -1;
        for (int i = 0; i < queue.size(); i++) {
            if (commandName.equals(queue.get(i).getName())) {
                targetIndex = i;
                break;
            }
        }
        if (targetIndex < 0) {
            logger.error("Skip failed, command '" + commandName + "' not found!");
            throw new IllegalArgumentException("Skip failed, command '" + commandName + "' not found!");
        }
        Iterator<Command> iterator = queue.iterator();
        Command lastRemovedCommand = null;
        for (int i = 0; i < targetIndex && iterator.hasNext(); i++) {
            Command command = iterator.next();
            logger.info("Command '" + command.getName() + "' will be skipped");
            lastRemovedCommand = command;
            iterator.remove();
        }
        if (commandName.startsWith("BEFORE_") && lastRemovedCommand != null) {
            queue.add(0, lastRemovedCommand);
        }
    }

    public void addQueueListener(QueueListener listener) {
        queueListeners.add(listener);
    }

    private static String formatValue(Object value) {
        if (value instanceof Object[]) {
            return Arrays.toString((Object[]) value);
        }
        if (value instanceof int[]) {
            return Arrays.toString((int[]) value);
        }
        if (value instanceof long[]) {
            return Arrays.toString((long[]) value);
        }
        if (value instanceof boolean[]) {
            return Arrays.toString((boolean[]) value);
        }
        if (value instanceof byte[]) {
            return Arrays.toString((byte[]) value);
        }
        if (value instanceof short[]) {
            return Arrays.toString((short[]) value);
        }
        if (value instanceof char[]) {
            return Arrays.toString((char[]) value);
        }
        if (value instanceof float[]) {
            return Arrays.toString((float[]) value);
        }
        if (value instanceof double[]) {
            return Arrays.toString((double[]) value);
        }
        return String.valueOf(value);
    }

    private <In, Out> void logInput(Command<In, Out> command, In input) {
        if (input == null) {
            logger.info("Executing '" + command.getName() + "' without input");
        } else {
            logger.info("Executing '" + command.getName() + "' with input '" + formatValue(input) + "'");
        }
        lastCommandsInQueue.add(0, command.getName());
        if (lastCommandsInQueue.size() > MAX_LAST_COMMANDS) {
            lastCommandsInQueue.remove(lastCommandsInQueue.size() - 1);
        }
    }

    private <In, Out> void logOutput(Command<In, Out> command, Out out) {
        logger.info("Executed '" + command.getName() + "' with output '" + formatValue(out) + "'");
    }

    private void failCommand(Command<Object, Object> failedCommand, Throwable ex) {
        if (currentCommand == failedCommand) {
            if (!queue.isEmpty() && queue.get(0) == failedCommand) {
                queue.remove(0);
            }
            currentCommand = null;
            if (queue.isEmpty()) {
                currentIndex = 0;
            }
        }
        notifyOnException(ex);
    }

    private void notifyOnException(Throwable ex) {
        logger.error("Exception while executing command", ex);
        for (QueueListener queueListener : new LinkedList<>(queueListeners)) {
            queueListener.onException(ex);
        }
        if (throwableConsumer != null) {
            throwableConsumer.accept(ex);
        }
    }

    private void increaseCurrentIndex() {
        currentIndex++;
        logger.debug("Increasing current index to " + currentIndex);
    }

    private void notifyOnCommandAdded(Command command) {
        for (QueueListener queueListener : new LinkedList<>(queueListeners)) {
            queueListener.onCommandAdded(command);
        }
    }

    private void notifyOnEmptyQueue() {
        for (QueueListener queueListener : new LinkedList<>(queueListeners)) {
            queueListener.onEmptyQueue();
        }
    }


    public void tick() {
        if (currentCommand != null) {
            return;
        }


        tickInternal();
    }

    private void tickInternal() {
        if (queue.isEmpty()) {
            return;
        }
        Command<Object, Object> executingCommand = queue.get(0);
        currentCommand = executingCommand;
        try {
            currentCommand.setInput(lastResponse);

            logInput(currentCommand, lastResponse);
            AtomicBoolean completed = new AtomicBoolean();
            subscription = currentCommand.execute().subscribe(out -> {
                // UI callbacks may arrive again after their command has finished.
                // They must never complete whichever command is now at the head.
                if (currentCommand != executingCommand || !completed.compareAndSet(false, true)) {
                    return;
                }
                if (queue.isEmpty()) {
                    currentCommand = null;
                    return;
                }
                logOutput(currentCommand, out);
                currentCommand.doWhenCompleted(out);

                if (!queue.isEmpty()) {
                    queue.remove(0);
                }
                lastResponse = out;
                currentCommand = null;
                if (queue.isEmpty()) {
                    currentIndex = 0;
                    notifyOnEmptyQueue();
                }
                logger.debug("Queue size: " + queue.size());
            }, ex -> {
                if (completed.compareAndSet(false, true)) {
                    failCommand(executingCommand, ex);
                }
            });
        } catch (Exception e) {
            failCommand(executingCommand, e);
        }
    }

    public void setThrowableConsumer(Consumer<Throwable> throwableConsumer) {
        this.throwableConsumer = throwableConsumer;
    }

    @Override
    public void clearQueue() {
        queue.clear();
        if (subscription != null) {
            subscription.unsubscribe();
            subscription = null;
        }
        currentCommand = null;
        lastResponse = null;
        currentIndex = 0;
        insertingPoint = 0;
        instance = new CommandQueueImpl();
        instance.throwableConsumer = throwableConsumer;
        instance.queueListeners = new LinkedList<>(queueListeners);
    }

}

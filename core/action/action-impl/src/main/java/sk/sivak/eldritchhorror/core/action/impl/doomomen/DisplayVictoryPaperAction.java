package sk.sivak.eldritchhorror.core.action.impl.doomomen;

import rx.Single;
import sk.sivak.eldritchhorror.core.action.Action;
import sk.sivak.eldritchhorror.core.action.ServicePlatform;
import sk.sivak.eldritchhorror.core.constants.MysteryCardId;
import sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneId;
import sk.sivak.eldritchhorror.core.constants.firebase.HallOfFameData;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils;
import sk.sivak.eldritchhorror.core.model.InvestigatorsRead;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.LinkedList;
import java.util.Locale;
import java.util.List;
import java.util.Properties;

public class DisplayVictoryPaperAction implements Action<Object, Void> {

    @Override
    public Single<Void> execute() {
        return Single.create(onSub -> {
            ServicePlatform.get().getModel().finishPlayTime();
            final long playTimeMillis = ServicePlatform.get().getModel().getPlayTimeMillis();
            AncientOneId ancientOne = ServicePlatform.get().getModel().getAncientOne().getAncientOneInfo().getAncientOneId();
            MysteryCardId mysteryCardId = ServicePlatform.get().getMysteryDeck().getCurrentMysteryCard().getMysteryCardId();
            Properties epilogue = loadEpilogue();
            ServicePlatform.get().getService().hold();
            showVictoryPaper(ancientOne);
            ServicePlatform.get().getEncounterService().typeHeader(epilogue.getProperty(mysteryCardId + ".title", toString(mysteryCardId) + " ending"));
            ServicePlatform.get().getEncounterService().typeFlavor(epilogue.getProperty(mysteryCardId.toString()));
            TypewriterUtils.confirmInfos(epilogue.getProperty("victory.congratulations", "[#GOOD]Congratulations!\nYou banished the Ancient One.[]")).subscribe(()-> {
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getEncounterService().finishTypewriterPaper();

                showVictoryPaper(ancientOne);
                ServicePlatform.get().getEncounterService().typeHeader(" \n" + epilogue.getProperty("victory.hallOfFame", "The Hall of Fame welcomes you!"));
                ServicePlatform.get().getEncounterService().readInput(epilogue.getProperty("victory.yourName", "Your name:")).subscribe(name -> {
                    ServicePlatform.get().getService().hold();

                    HallOfFameData hallOfFameData = new HallOfFameData();
                    hallOfFameData.setTimestamp(69);
                    hallOfFameData.setDifficulty(ServicePlatform.get().getModel().getDifficulty());
                    hallOfFameData.setDoom(ServicePlatform.get().getDoomTrack().getCurrentDoom());
                    hallOfFameData.setName(name);
                    hallOfFameData.setRounds(ServicePlatform.get().getModel().getCurrentRound());
                    hallOfFameData.setPlayTimeMillis(playTimeMillis);
                    hallOfFameData.setInvestigatorsCount(ServicePlatform.get().getModel().getReferenceCard().getPlayers());
                    recordInvestigators(hallOfFameData, ServicePlatform.get().getInvestigators());
                    AncientOneId ancientOneId = ServicePlatform.get().getModel().getAncientOne().getAncientOneInfo().getAncientOneId();
                    hallOfFameData.setAncientOneId(ancientOneId);
                    hallOfFameData.setSolvedMysteries(ServicePlatform.get().getMysteryDeck().getSolvedMysteries(ancientOneId));

                    ServicePlatform.get().getTypewriterController().recordHallOfFame(hallOfFameData);
                    ServicePlatform.get().getEncounterService().finishTypewriterPaper();
                    ServicePlatform.get().getService().release();
                });

                ServicePlatform.get().getService().release();
            });
            ServicePlatform.get().getService().release();
            onSub.onSuccess(null);
        });
    }

    @Override
    public void setInput(Object input) {

    }

    static void showVictoryPaper(AncientOneId ancientOne) {
        ServicePlatform.get().getService().addEventCommand(
                (java8.features.function.Function<Object, Single<Object>>) input ->
                        ServicePlatform.get().getTypewriterController().showVictoryPaper(ancientOne)
                                .andThen(Single.just(input)));
    }

    static void recordInvestigators(HallOfFameData record, InvestigatorsRead roster) {
        List<InvestigatorId> survivors = new LinkedList<>();
        // Selected includes living investigators Lost in Time and Space.
        for (InvestigatorRead investigator : roster.getSelectedInvestigators()) {
            survivors.add(investigator.getInfo().getInvestigatorId());
        }
        List<String> investigators = new LinkedList<>();
        List<String> defeated = new LinkedList<>();
        for (InvestigatorId id : roster.getPlayedInvestigators()) {
            investigators.add(id.toString());
            // Also includes devoured investigators and defeated tokens already recovered.
            if (!survivors.contains(id)) defeated.add(id.toString());
        }
        record.setInvestigators(investigators);
        record.setDefeatedInvestigators(defeated);
    }

    static Properties loadEpilogue() {
        String fileName = "epilogue.properties";
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        URL resource = classLoader.getResource(fileName);
        if (resource == null) {
            throw new IllegalArgumentException("Resource was null");
        }
        Properties properties = load(resource);
        // Localized epilogues may cover only some mysteries; missing keys fall back to English.
        URL localized = getLocalizedResource(fileName);
        if (localized != null) {
            properties.putAll(load(localized));
        }
        return properties;
    }

    private static Properties load(URL resource) {
        Properties properties = new Properties();
        try (InputStreamReader reader = new InputStreamReader(resource.openStream(), StandardCharsets.UTF_8)) {
            properties.load(reader);
        } catch (IOException e) {
            throw new IllegalArgumentException(e);
        }
        return properties;
    }

    private static URL getLocalizedResource(String fileName) {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        String uiLanguage = System.getProperty("ui.language");
        String language = uiLanguage != null && !uiLanguage.trim().isEmpty()
                ? Locale.forLanguageTag(uiLanguage.trim()).getLanguage()
                : Locale.getDefault().getLanguage();
        if (language != null && !language.trim().isEmpty()) {
            int extension = fileName.lastIndexOf('.');
            String localizedName = extension >= 0
                    ? fileName.substring(0, extension) + "_" + language + fileName.substring(extension)
                    : fileName + "_" + language;
            return classLoader.getResource(localizedName);
        }
        return null;
    }


    private static String toString(MysteryCardId mysteryCardId) {
        String[] words = mysteryCardId.toString().split("_");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            word = word.toLowerCase();
            result.append(word.substring(0, 1).toUpperCase()).append(word.substring(1).toLowerCase()).append(" ");
        }
        return new StringBuilder(result.substring(0, result.length() - 1)).toString();
    }
}

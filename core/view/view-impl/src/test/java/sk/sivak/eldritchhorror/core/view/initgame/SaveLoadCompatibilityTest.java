package sk.sivak.eldritchhorror.core.view.initgame;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.lang.reflect.Proxy;
import org.junit.Test;
import sk.sivak.eldritchhorror.core.constants.investigator.*;
import sk.sivak.eldritchhorror.core.model.Investigators;
import sk.sivak.eldritchhorror.core.model.save.InvestigatorsSaveData;
import static org.junit.Assert.*;

public class SaveLoadCompatibilityTest {
    @Test public void savedDurationRoundTripsAndMissingLegacyDurationDefaultsToZero() {
        com.badlogic.gdx.utils.Json json = new com.badlogic.gdx.utils.Json();
        sk.sivak.eldritchhorror.core.model.save.ModelSaveData model =
                new sk.sivak.eldritchhorror.core.model.save.ModelSaveData();
        model.setPlayTimeMillis(86_400_123L);
        assertEquals(86_400_123L, json.fromJson(model.getClass(), json.toJson(model)).getPlayTimeMillis());
        assertEquals(0L, json.fromJson(model.getClass(), "{currentRound:5,investigatorCount:2}").getPlayTimeMillis());
    }
    @Test public void olderSavesIgnoreRetiredFieldsAndRewriteOnlyCurrentState() {
        Files previous = Gdx.files;
        String[] contents = {null};
        FileHandle file = new FileHandle("memory-save.json") {
            @Override public boolean exists() { return contents[0] != null; }
            @Override public String readString() { return contents[0]; }
            @Override public void writeString(String text, boolean append) { contents[0] = text; }
        };
        Gdx.files = (Files) Proxy.newProxyInstance(Files.class.getClassLoader(), new Class[]{Files.class},
                (proxy, method, args) -> file);
        try {
            Investigators investigators = new Investigators();
            investigators.initAvailableInvestigators(true);
            investigators.initWithPlayers(1);
            InvestigatorInfo info = investigators.getAvailableInvestigators().stream()
                    .filter(i -> i.getInvestigatorId() == InvestigatorId.THE_SPY).findFirst().get();
            investigators.initSelectedInvestigators(new InvestigatorInfo[]{info});
            SaveLoadGameHelper helper = new SaveLoadGameHelper();
            helper.save(investigators.save());
            contents[0] = contents[0].replace("health:", "retiredRoleFlag:true,health:");
            assertTrue(contents[0].contains("retiredRoleFlag"));
            InvestigatorsSaveData saved = helper.load(InvestigatorsSaveData.class);
            assertNotNull(saved);
            Investigators restored = new Investigators();
            restored.load(saved, true);
            restored.initActiveInvestigator();
            assertEquals(InvestigatorId.THE_SPY, restored.getActiveInvestigatorId());
            assertEquals(investigators.getInvestigatorIdsInTurnOrder(), restored.getInvestigatorIdsInTurnOrder());
            helper.save(restored.save());
            assertFalse(contents[0].contains("retiredRoleFlag"));
        } finally { Gdx.files = previous; }
    }

    @Test public void atomicSaveWritesViaTempAndFallsBackToBackupWhenPrimaryIsCorrupt() throws Exception {
        Files previous = Gdx.files;
        java.io.File tempDir = java.nio.file.Files.createTempDirectory("save-load-atomic").toFile();
        Gdx.files = (Files) Proxy.newProxyInstance(Files.class.getClassLoader(), new Class[]{Files.class},
                (proxy, method, args) -> {
                    if ("local".equals(method.getName()) && args != null && args.length == 1) {
                        return new FileHandle(new java.io.File(tempDir, (String) args[0]));
                    }
                    return null;
                });
        try {
            SaveLoadGameHelper helper = new SaveLoadGameHelper();
            sk.sivak.eldritchhorror.core.model.save.ModelSaveData first = new sk.sivak.eldritchhorror.core.model.save.ModelSaveData();
            first.setCurrentRound(4);
            first.setInvestigatorCount(2);
            helper.save(first);

            sk.sivak.eldritchhorror.core.model.save.ModelSaveData second = new sk.sivak.eldritchhorror.core.model.save.ModelSaveData();
            second.setCurrentRound(5);
            second.setInvestigatorCount(2);
            helper.save(second);

            // Corrupt primary save.json and verify load() recovers from save.json.bak.
            new FileHandle(new java.io.File(tempDir, "save.json")).writeString("{corrupt", false);
            sk.sivak.eldritchhorror.core.model.save.ModelSaveData recovered =
                    helper.load(sk.sivak.eldritchhorror.core.model.save.ModelSaveData.class);
            assertNotNull(recovered);
            assertEquals(4, recovered.getCurrentRound());
        } finally {
            Gdx.files = previous;
            for (java.io.File f : tempDir.listFiles()) f.delete();
            tempDir.delete();
        }
    }
}

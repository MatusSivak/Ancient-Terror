package sk.sivak.eldritchhorror.core.service;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Base64Coder;
import sk.sivak.eldritchhorror.core.constants.asset.AssetId;
import sk.sivak.eldritchhorror.core.constants.tracker.AnalyticsCategory;
import sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public class UnlockedAssetsRepository  {


    private static final String UNLOCKED_ASSETS = "unlockedAssets";
    private final Preferences preferences;

    private List<AssetId> unlockedAssets;

    public UnlockedAssetsRepository() {
        preferences = Gdx.app.getPreferences("AncientTerror.xml");
        List<AssetId> defaultUnlockedAssets = getDefaultUnlockedAssets();
        if (preferences.getString(UNLOCKED_ASSETS).isEmpty()) {
            saveData(defaultUnlockedAssets);
        } else {
            List<AssetId> unlockedAssets = loadData();
            List<AssetId> newUnlockedAssets = new LinkedList<>();

            for (AssetId defaultUnlockedAsset : defaultUnlockedAssets) {
                if (!unlockedAssets.contains(defaultUnlockedAsset)) {
                    newUnlockedAssets.add(defaultUnlockedAsset);
                }
            }
            if (!newUnlockedAssets.isEmpty()) {
                unlockedAssets.addAll(newUnlockedAssets);
                saveData(unlockedAssets);
            }
        }

    }

    public void saveData(List<AssetId> unlockedAssets) {
        StringBuilder sb = new StringBuilder("NEW:");
        for (int i = 0; i < unlockedAssets.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(unlockedAssets.get(i).ordinal());
        }
        preferences.putString(UNLOCKED_ASSETS, sb.toString());
        preferences.flush();
        this.unlockedAssets = new LinkedList<>(unlockedAssets);
    }

    public List<AssetId> getUnlockedAssets() {
        if (preferences.getBoolean("full_game", false)) {
            return new LinkedList<>(Arrays.asList(AssetId.values()));
        }
        if (unlockedAssets == null) {
            loadData();
        }
        GoogleServicesHolder.getAnalyticsTracker().trackInteraction(AnalyticsCategory.LOCKED_COUNT, "Assets", String.valueOf(AssetId.values().length - unlockedAssets.size()));
        return unlockedAssets;
    }

    public List<AssetId> loadData() {
        String unlockedAssets = preferences.getString(UNLOCKED_ASSETS);
        List<AssetId> assetIds = new LinkedList<>();
        if (unlockedAssets == null || unlockedAssets.isEmpty()) {
            this.unlockedAssets = assetIds;
            return assetIds;
        }
        AssetId[] values = AssetId.values();

        if (unlockedAssets.startsWith("NEW:")) {
            unlockedAssets = unlockedAssets.substring(4);
            if (!unlockedAssets.isEmpty()) {
                for (String oneAsset : unlockedAssets.split(",")) {
                    if (oneAsset.isEmpty()) {
                        continue;
                    }
                    int ordinal = Integer.parseInt(oneAsset);
                    if (ordinal >= 0 && ordinal < values.length) {
                        assetIds.add(values[ordinal]);
                    }
                }
            }
            this.unlockedAssets = assetIds;
            return assetIds;
        }

        for (byte raw : Base64Coder.decode(unlockedAssets)) {
            int index = raw & 0xFF;
            if (index < values.length) {
                assetIds.add(values[index]);
            }
        }
        this.unlockedAssets = assetIds;
        return assetIds;
    }

    public static List<AssetId> getDefaultUnlockedAssets() {
        return Arrays.asList(
                AssetId.BANK_LOAN,
                AssetId.ARCANE_MANUSCRIPTS,
                AssetId.BANDAGES,
                AssetId.BULL_WHIP,
                AssetId.CAT_BURGLAR,
                AssetId.CHARTER_FLIGHT,
                AssetId.DELIVERY_SERVICE,
                AssetId.DOT_18_DERRINGER,
                AssetId.DOT_38_REVOLVER,
                AssetId.KEROSENE,
                AssetId.LUCKY_RABBITS_FOOT,
                AssetId.POCKET_WATCH,
                AssetId.PROTECTIVE_AMULET,
                AssetId.WHISKEY,
                AssetId.WIRELESS_REPORT,
                AssetId.ARCANE_SCHOLAR,
                AssetId.AXE,
                AssetId.DOT_45_AUTOMATIC,
                AssetId.FINE_CLOTHES,
                AssetId.FISHING_NET,
                AssetId.HIRED_MUSCLE,
                AssetId.HOLY_CROSS,
                AssetId.HOLY_WATER,
                AssetId.KING_JAMES_BIBLE,
                AssetId.LUCKY_CIGARETTE_CASE,
                AssetId.PERSONAL_ASSISTANT,
                AssetId.PRIVATE_CARE,
                AssetId.PRIVATE_INVESTIGATOR,
                AssetId.SANCTUARY,
                AssetId.SPIRIT_DAGGER,
                AssetId.VATICAN_MISSIONARY,
                AssetId.ARCANE_TOME,
                AssetId.CARBINE_RIFLE,
                AssetId.DYNAMITE,
                AssetId.LODGE_RESEARCHER,
                AssetId.PUZZLE_BOX,
                AssetId.SILVER_TWILIGHT_RITUAL,
                AssetId.WITCH_DOCTOR,
                AssetId.AGENCY_QUARANTINE,
                AssetId.DOUBLE_BARRELED_SHOTGUN,
                AssetId.URBAN_GUIDE,
                AssetId.RITUAL_DAGGER,
                AssetId.HANDCUFFS,
                AssetId.BLUNDERBUSS,
                AssetId.PROFANE_TOME
        );
    }
}

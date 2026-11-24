package sk.sivak.eldritchhorror.core.constants.artifact;

import sk.sivak.eldritchhorror.core.constants.card.CardId;
import sk.sivak.eldritchhorror.core.constants.card.CardIdUtils;

public enum ArtifactId implements CardId{
    BONE_PIPES,
    CULTES_DES_GOULES,
    CURSED_SPHERE,
    DE_VERMIS_MYSTERIIS,
    DRAGON_IDOL,
    ELIXIR_OF_LIFE,
    FLUTE_OF_THE_OUTER_GODS("The Last Breath Flute"),
    GATE_BOX("Threshold Casket"),
    GLASS_OF_MORTLAN("Mirror of Spent Hours"),
    GROTESQUE_STATUE,
    KHOPESH_OF_THE_ABYSS("The Hollow Crescent"),
    LIGHTNING_GUN,
    MASK_OF_THE_WATCHER("Face of Still Waters"),
    REQUIEM_PER_SHUGGAY("The Unfinished Lament"),
    MI_GO_BRAIN_CASE,
    MILK_OF_SHUB_NIGGURATH("Sap of the Black Orchard"),
    NECRONOMICON,
    PALLID_MASK,
    RUBY_OF_RLYEH("Ember of the Drowned City"),
    SATCHEL_OF_THE_VOID("The Bottomless Dispatch Bag"),
    SERPENT_CROWN("Diadem of Coiled Wills"),
    THE_SILVER_KEY,
    SWORD_OF_SAINT_JEROME("Oathkeeper's Edge"),
    SWORD_OF_YHA_TALLA("The Undertow Blade"),
    TTKA_HALOT("The Ashen Palimpsest"),
    ZANTHU_TABLETS,
    ALIEN_DEVICE,
    HYPERBOREAN_CRYSTAL,
    ELTDOWN_SHARDS,
    CRYSTAL_OF_THE_ELDER_THINGS("Prism of Buried Winters"),
    DHOL_CHANTS,
    PNAKOTIC_MANUSCRIPTS,
    LIVRE_D_IVON;

    // Keep enum identifiers stable for saved games and reflective class lookup.
    private final String displayName;

    ArtifactId() {
        this(null);
    }

    ArtifactId(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String asString() {
        return displayName != null ? displayName : CardIdUtils.asString(this);
    }

    public String getArtifactClassName() {
        String[] split = name().toLowerCase().split("_");
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("sk.sivak.eldritchhorror.core.constants.artifact.");
        for (String s : split) {
            stringBuilder.append(s.substring(0, 1).toUpperCase() + s.substring(1));
        }
        stringBuilder.append("Artifact");
        return stringBuilder.toString();
    }

    public String getArtifactListenerClassName() {
        String[] split = name().toLowerCase().split("_");
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("sk.sivak.eldritchhorror.core.eventlistener.artifact.");
        for (String s : split) {
            stringBuilder.append(s.substring(0, 1).toUpperCase() + s.substring(1));
        }
        stringBuilder.append("Listener");
        return stringBuilder.toString();
    }
}

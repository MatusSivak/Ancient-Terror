package sk.sivak.eldritchhorror.core.constants.spell;

import sk.sivak.eldritchhorror.core.constants.card.CardId;
import sk.sivak.eldritchhorror.core.constants.card.CardIdUtils;

public enum SpellId implements CardId {
    VOICE_OF_RA("Borrowed Radiance"),
    FEED_THE_MIND("Kindle Recollection"),
    PLUMB_THE_VOID("Fold the Distance"),
    WITHER,
    SHRIVELING,
    MISTS_OF_RELEH("Veil of Unseen Steps"),
    POISON_MIST,
    HEALING_WORDS("Litany of Mending"),
    FLESH_WARD("Mantle of Quiet Iron"),
    CONJURATION,
    INSTILL_BRAVERY("Steady the Heart"),
    BLESSING_OF_ISIS("Dawnkeeper's Grace"),
    CLAIRVOYANCE,
    BANISHMENT,
    STORM_OF_SPIRITS("Chorus of the Unburied"),
    ARCANE_INSIGHT("Read the Hidden Pattern"),
    INTERVENE;

    // Keep enum identifiers stable for saved games and reflective class lookup.
    private final String displayName;

    SpellId() {
        this(null);
    }

    SpellId(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String asString() {
        return displayName != null ? displayName : CardIdUtils.asString(this);
    }

    public static void main(String[] args) throws ClassNotFoundException, IllegalAccessException, InstantiationException {
        for (SpellId spellId : SpellId.values()) {
            String className = spellId.getSpellClassName();
            String backSpellClassName = spellId.getSpellBackClassName(3);
            Class.forName(className).newInstance();
            System.out.println(className);
            System.out.println(backSpellClassName);
        }
    }

    public String getSpellClassName() {
        String[] split = name().toLowerCase().split("_");
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("sk.sivak.eldritchhorror.core.constants.spell.")
                .append(name().replaceAll("_", "").toLowerCase())
                .append(".");
        for (String s : split) {
            stringBuilder.append(s.substring(0, 1).toUpperCase()).append(s.substring(1));
        }
        stringBuilder.append("Spell");
        return stringBuilder.toString();
    }

    public String getSpellBackClassName(int suffix) {
        String[] split = name().toLowerCase().split("_");
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("sk.sivak.eldritchhorror.core.constants.spell.")
                .append(name().replaceAll("_", "").toLowerCase())
                .append(".");
        for (String s : split) {
            stringBuilder.append(s.substring(0, 1).toUpperCase()).append(s.substring(1));
        }
        stringBuilder.append("SpellBack");
        stringBuilder.append(suffix);
        return stringBuilder.toString();
    }
}

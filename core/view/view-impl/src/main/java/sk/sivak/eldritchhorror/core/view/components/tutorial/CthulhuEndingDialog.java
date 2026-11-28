package sk.sivak.eldritchhorror.core.view.components.tutorial;

public final class CthulhuEndingDialog extends AncientOneEndingDialog {
    public static final String TEXT_KEY = "ancientOne.cthulhu.endGame";

    public CthulhuEndingDialog() {
        super("CTHULHU", TEXT_KEY, "ancientOne.cthulhu",
                "ancient_one/cthulhu-ending-art.jpg", "sounds/ancient_one_ending.ogg");
    }
}

package sk.sivak.eldritchhorror.core.view.components.tutorial;

public final class YogSothothEndingDialog extends AncientOneEndingDialog {
    public static final String TEXT_KEY = "ancientOne.yogSothoth.endGame";

    public YogSothothEndingDialog() {
        super("YOG-SOTHOTH", TEXT_KEY, "ancientOne.yogSothoth",
                "ancient_one/yog-sothoth-ending-art.jpg", "sounds/ancient_one_ending.ogg");
    }
}

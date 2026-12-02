package sk.sivak.eldritchhorror.core.view.components.sheet.investigator;

import com.kotcrab.vis.ui.widget.VisTable;
import sk.sivak.eldritchhorror.core.view.components.skill.SkillButtonsTable;

public class SpecialTable extends VisTable {

    private static final float ART_ASPECT = 700f / 340f;
    private static final float BUTTON_HEIGHT = 108f;
    private static final float BUTTON_WIDTH = Math.round((BUTTON_HEIGHT - 4f) * ART_ASPECT + 4f);

    private final SkillButtonsTable skillButtonsTable;

    public SpecialTable() {
        pad(0);
        top().center();

        skillButtonsTable = new SkillButtonsTable(3, BUTTON_WIDTH, BUTTON_HEIGHT, 16f, 12f, true, true);
        add(skillButtonsTable).center();
    }

    public void init(SpecialTableData data) {
        skillButtonsTable.init(data == null ? null : data.getSkills());
    }
}

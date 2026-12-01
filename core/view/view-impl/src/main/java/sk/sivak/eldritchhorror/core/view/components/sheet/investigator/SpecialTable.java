package sk.sivak.eldritchhorror.core.view.components.sheet.investigator;

import com.kotcrab.vis.ui.widget.VisTable;
import sk.sivak.eldritchhorror.core.view.components.skill.SkillButtonsTable;

public class SpecialTable extends VisTable {

    private final SkillButtonsTable skillButtonsTable;

    public SpecialTable() {
        pad(0);
        top().left();

        skillButtonsTable = new SkillButtonsTable(2, 100f, 20f, 15f, true);
        add(skillButtonsTable).growX().minWidth(0);
    }

    public void init(SpecialTableData data) {
        skillButtonsTable.init(data == null ? null : data.getSkills());
    }
}

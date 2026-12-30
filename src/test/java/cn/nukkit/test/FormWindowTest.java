package cn.nukkit.test;

import cn.nukkit.form.element.ElementButton;
import cn.nukkit.form.element.ElementToggle;
import cn.nukkit.form.window.FormWindow;
import cn.nukkit.form.window.FormWindowCustom;
import cn.nukkit.form.window.FormWindowModal;
import cn.nukkit.form.window.FormWindowSimple;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FormWindowTest {

    @Test
    void closingSettingsDoesNotReapplyAnEarlierAnswer() {
        FormWindowCustom settings = new FormWindowCustom("Settings");
        ElementToggle toggle = new ElementToggle("Show hints");
        settings.addElement(toggle);

        settings.setResponse("[true]");
        settings.setResponse("null");
        settings.setElementsFromResponse();

        assertFalse(toggle.isDefaultValue());
        assertNull(settings.getResponse());
        assertTrue(settings.wasClosed());
    }

    @Test
    void reusedWindowsReportOnlyTheLatestResponse() {
        FormWindowSimple simple = new FormWindowSimple("Menu", "");
        simple.addButton(new ElementButton("Open"));
        checkReuse(simple, "0");
        checkReuse(new FormWindowModal("Confirm", "", "Yes", "No"), "false");
        checkReuse(new FormWindowCustom("Settings"), "[]");
    }

    private static void checkReuse(FormWindow window, String answer) {
        window.setResponse("null");
        assertTrue(window.wasClosed());

        window.setResponse(answer);
        assertFalse(window.wasClosed());
        assertNotNull(window.getResponse());

        window.setResponse("null");
        assertTrue(window.wasClosed());
        assertNull(window.getResponse());
    }
}

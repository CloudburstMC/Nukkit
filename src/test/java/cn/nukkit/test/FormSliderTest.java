package cn.nukkit.test;

import cn.nukkit.form.element.ElementSlider;
import cn.nukkit.form.window.FormWindowCustom;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FormSliderTest {
    @Test
    void serializesPositiveBoundsWithAUsableDefaultAndStep() {
        JsonObject slider = serialize(new ElementSlider("Volume", 10, 30));

        assertEquals(10, slider.get("min").getAsFloat());
        assertEquals(30, slider.get("max").getAsFloat());
        assertEquals(10, slider.get("default").getAsFloat());
        assertEquals(1, slider.get("step").getAsInt());
    }

    @Test
    void preservesNegativeBoundsAndAnExplicitNegativeDefault() {
        JsonObject slider = serialize(new ElementSlider("Offset", -5, 5, 2, -1));

        assertEquals(-5, slider.get("min").getAsFloat());
        assertEquals(5, slider.get("max").getAsFloat());
        assertEquals(-1, slider.get("default").getAsFloat());
        assertEquals(2, slider.get("step").getAsInt());
    }

    @Test
    void clampsAnExplicitDefaultOutsideTheRange() {
        assertEquals(10, serialize(new ElementSlider("Volume", 10, 30, 2, 0)).get("default").getAsFloat());
        assertEquals(30, serialize(new ElementSlider("Volume", 10, 30, 2, 50)).get("default").getAsFloat());
    }

    private static JsonObject serialize(ElementSlider slider) {
        FormWindowCustom form = new FormWindowCustom("Settings");
        form.addElement(slider);
        return JsonParser.parseString(form.getJSONData()).getAsJsonObject()
                .getAsJsonArray("content").get(0).getAsJsonObject();
    }
}

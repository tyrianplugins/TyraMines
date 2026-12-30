package com.tyrianplugins.tyramines.hologram;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OldHologramTest {

    @Test
    void rowsKeepTheirLook() {
        Component text = MiniMessage.miniMessage().deserialize("<red>a<br>b<bold>c<br>d</bold><br>");
        Component red = Component.text("", NamedTextColor.RED);
        List<Component> rows = OldHologram.split(text);
        assertEquals(List.of("a", "bc", "d", ""),
                rows.stream().map(PlainTextComponentSerializer.plainText()::serialize).toList());
        assertEquals(red.color(), rows.get(0).compact().color());
        Component d = rows.get(2).compact();
        assertEquals(red.color(), d.color());
        assertTrue(d.hasDecoration(TextDecoration.BOLD));
        assertFalse(rows.get(0).compact().hasDecoration(TextDecoration.BOLD));
    }
}

package com.lulan.shincolle.client.gui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GuiDeskMoraleIconTest {

    @Test
    void moraleThresholdsMapToTheFiveMoraleSprites() {
        assertEquals(0, GuiDesk.moraleIconU(5101));   // Excited
        assertEquals(11, GuiDesk.moraleIconU(5100));  // Happy at the boundary
        assertEquals(11, GuiDesk.moraleIconU(3901));
        assertEquals(22, GuiDesk.moraleIconU(3900));  // Normal at the boundary
        assertEquals(22, GuiDesk.moraleIconU(2101));
        assertEquals(33, GuiDesk.moraleIconU(2100));  // Tired at the boundary
        assertEquals(33, GuiDesk.moraleIconU(901));
        assertEquals(44, GuiDesk.moraleIconU(900));   // Exhausted at the boundary
        assertEquals(44, GuiDesk.moraleIconU(0));
    }
}

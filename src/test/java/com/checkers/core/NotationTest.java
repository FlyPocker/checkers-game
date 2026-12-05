package com.checkers.core;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NotationTest {

    @Test
    void shouldParseValidMoveNotation() {
        Move move = Move.fromNotation("a3-b4");
        assertEquals(2, move.getFrom().getRow());
        assertEquals(0, move.getFrom().getCol());
        assertEquals(3, move.getTo().getRow());
        assertEquals(1, move.getTo().getCol());
        assertEquals("A3", move.getFrom().toNotation());
        assertEquals("B4", move.getTo().toNotation());
    }

    @Test
    void shouldRejectInvalidMoveNotation() {
        assertThrows(IllegalArgumentException.class, () -> Move.fromNotation("Z9-A1"));
        assertThrows(IllegalArgumentException.class, () -> Move.fromNotation("A3B4"));
    }
}
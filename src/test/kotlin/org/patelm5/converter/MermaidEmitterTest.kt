package org.patelm5.converter

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class MermaidEmitterTest {

    private val emitter = MermaidEmitter()

    @Test
    fun `emitSheet starts with mindmap and includes root title`() {
        val sheet = Sheet(Topic("Root", emptyList()))
        val out = emitter.emitSheet(sheet)
        assertTrue(out.startsWith("mindmap"))
        assertTrue(out.contains("Root"))
    }

    @Test
    fun `emitSheet uses 4 spaces per level`() {
        val sheet = Sheet(
            Topic(
                "R",
                listOf(
                    Topic("A", listOf(Topic("B", emptyList())))
                )
            )
        )
        val out = emitter.emitSheet(sheet)
        val lines = out.lines()
        assertTrue(lines[0] == "mindmap")
        assertTrue(lines[1].startsWith("    R"))
        assertTrue(lines[2].startsWith("        A"))
        assertTrue(lines[3].startsWith("            B"))
    }

    @Test
    fun `emitFirstSheet returns mindmap only when no sheets`() {
        assertEquals("mindmap", emitter.emitFirstSheet(emptyList()))
    }

    @Test
    fun `emitFirstSheet emits first sheet`() {
        val sheet = Sheet(Topic("First", emptyList()))
        val out = emitter.emitFirstSheet(listOf(sheet))
        assertTrue(out.contains("First"))
    }

    @Test
    fun `sanitizeTitle leaves plain text unchanged`() {
        assertEquals("Hello", emitter.sanitizeTitle("Hello"))
    }

    @Test
    fun `sanitizeTitle removes only quotes from node names`() {
        assertEquals("Use [optional]", emitter.sanitizeTitle("Use [optional]"))
        assertEquals("(untitled)", emitter.sanitizeTitle("(untitled)"))
        assertEquals("say (hello)", emitter.sanitizeTitle("\u0022say\u0022 (hello)"))
        assertFalse(emitter.sanitizeTitle("x").contains('"'))
    }

    @Test
    fun `sanitizeTitle replaces newlines with space`() {
        val out = emitter.sanitizeTitle("Line1\nLine2")
        assertFalse(out.contains("\n"))
        assertTrue(out.contains("Line1"))
        assertTrue(out.contains("Line2"))
    }

    @Test
    fun `sanitizeTitle returns untitled for empty`() {
        assertEquals("(untitled)", emitter.sanitizeTitle(""))
        assertEquals("(untitled)", emitter.sanitizeTitle("   "))
    }

    @Test
    fun `sanitizeTitle returns placeholder when title is blank after removing quotes`() {
        assertEquals("(untitled)", emitter.sanitizeTitle("\u0022"))
        assertEquals("(untitled)", emitter.sanitizeTitle("  \u0022  "))
    }

    @Test
    fun emitSheet_with_blank_root_emits_untitled_with_no_quotes_in_node_names() {
        val sheet = Sheet(Topic("", emptyList()))
        val out = emitter.emitSheet(sheet)
        assertTrue(out.contains("(untitled)"))
        val firstNodeLine = out.lines().getOrNull(1)?.trim() ?: ""
        assertFalse(firstNodeLine.contains("\""))
    }

    @Test
    fun emitSheet_sanitizes_child_title_by_removing_quotes() {
        val titleWithQuotes = "\u0022optional\u0022"
        val sheet = Sheet(Topic("Root", listOf(Topic(titleWithQuotes, emptyList()))))
        val out = emitter.emitSheet(sheet)
        assertTrue(out.contains("optional"))
        assertFalse(out.contains("\""))
    }

}

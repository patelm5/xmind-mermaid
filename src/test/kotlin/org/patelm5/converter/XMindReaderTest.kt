package org.patelm5.converter

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class XMindReaderTest {

    private val reader = XMindReader()

    @Test
    fun `parseContentJson returns empty list for non-array`() {
        val result = reader.parseContentJson("{}")
        assertTrue(result.isEmpty())
    }

    @Test
    fun `parseContentJson parses minimal sheet with root only`() {
        val json = """[{"class":"sheet","rootTopic":{"title":"Root"}}]"""
        val sheets = reader.parseContentJson(json)
        assertEquals(1, sheets.size)
        assertEquals("Root", sheets[0].rootTopic.title)
        assertTrue(sheets[0].rootTopic.children.isEmpty())
    }

    @Test
    fun `parseContentJson parses root with one level of children`() {
        val json = """
            [{"class":"sheet","rootTopic":{"title":"Root","children":{"attached":[
                {"title":"A"},
                {"title":"B"}
            ]}}}]
        """.trimIndent()
        val sheets = reader.parseContentJson(json)
        assertEquals(1, sheets.size)
        assertEquals("Root", sheets[0].rootTopic.title)
        assertEquals(2, sheets[0].rootTopic.children.size)
        assertEquals("A", sheets[0].rootTopic.children[0].title)
        assertEquals("B", sheets[0].rootTopic.children[1].title)
    }

    @Test
    fun `parseContentJson parses nested children`() {
        val json = """
            [{"class":"sheet","rootTopic":{"title":"R","children":{"attached":[
                {"title":"A","children":{"attached":[{"title":"B"}]}}
            ]}}}]
        """.trimIndent()
        val sheets = reader.parseContentJson(json)
        assertEquals(1, sheets[0].rootTopic.children[0].children.size)
        assertEquals("B", sheets[0].rootTopic.children[0].children[0].title)
    }

    @Test
    fun `read extracts content json from zip`() {
        val zipBytes = createMinimalXmindZip()
        val sheets = reader.read(java.io.ByteArrayInputStream(zipBytes))
        assertEquals(1, sheets.size)
        assertEquals("GS AI Guidelines", sheets[0].rootTopic.title)
        assertTrue(sheets[0].rootTopic.children.isNotEmpty())
    }

    private fun createMinimalXmindZip(): ByteArray {
        val baos = java.io.ByteArrayOutputStream()
        java.util.zip.ZipOutputStream(baos).use { zos ->
            zos.putNextEntry(java.util.zip.ZipEntry("content.json"))
            val json = """[{"class":"sheet","rootTopic":{"title":"GS AI Guidelines","children":{"attached":[{"title":"One"}]}}}]"""
            zos.write(json.toByteArray(Charsets.UTF_8))
            zos.closeEntry()
        }
        return baos.toByteArray()
    }
}

package org.patelm5.converter

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class XMindXmlParserTest {

    @Test
    fun `parseContentXml parses minimal sheet with root only`() {
        val xml = """
            <?xml version="1.0"?>
            <xmap-content xmlns="urn:xmind:xmap:xmlns:content:2.0">
                <sheet><topic><title>Root</title></topic></sheet>
            </xmap-content>
        """.trimIndent()
        val sheets = XMindXmlParser.parseContentXml(xml)
        assertEquals(1, sheets.size)
        assertEquals("Root", sheets[0].rootTopic.title)
        assertEquals(0, sheets[0].rootTopic.children.size)
    }

    @Test
    fun `parseContentXml parses attached children`() {
        val xml = """
            <?xml version="1.0"?>
            <xmap-content xmlns="urn:xmind:xmap:xmlns:content:2.0">
                <sheet>
                    <topic>
                        <title>R</title>
                        <children><topics type="attached">
                            <topic><title>A</title></topic>
                            <topic><title>B</title></topic>
                        </topics></children>
                    </topic>
                </sheet>
            </xmap-content>
        """.trimIndent()
        val sheets = XMindXmlParser.parseContentXml(xml)
        assertEquals(2, sheets[0].rootTopic.children.size)
        assertEquals("A", sheets[0].rootTopic.children[0].title)
        assertEquals("B", sheets[0].rootTopic.children[1].title)
    }

    @Test
    fun `read from path uses content xml when json missing`() {
        val zipBytes = createMinimalXmindZipXmlOnly()
        val tempFile = java.io.File.createTempFile("xmind", ".xmind")
        tempFile.deleteOnExit()
        tempFile.writeBytes(zipBytes)
        val sheets = XMindReader().read(tempFile.toPath())
        assertEquals(1, sheets.size)
        assertEquals("XmlRoot", sheets[0].rootTopic.title)
        assertEquals(1, sheets[0].rootTopic.children.size)
        assertEquals("Child", sheets[0].rootTopic.children[0].title)
    }

    private fun createMinimalXmindZipXmlOnly(): ByteArray {
        val xml = """
            <?xml version="1.0"?>
            <xmap-content xmlns="urn:xmind:xmap:xmlns:content:2.0">
                <sheet>
                    <topic>
                        <title>XmlRoot</title>
                        <children><topics type="attached">
                            <topic><title>Child</title></topic>
                        </topics></children>
                    </topic>
                </sheet>
            </xmap-content>
        """.trimIndent()
        val baos = java.io.ByteArrayOutputStream()
        java.util.zip.ZipOutputStream(baos).use { zos ->
            zos.putNextEntry(java.util.zip.ZipEntry("content.xml"))
            zos.write(xml.toByteArray(Charsets.UTF_8))
            zos.closeEntry()
        }
        return baos.toByteArray()
    }
}

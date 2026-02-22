package org.patelm5.converter

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import java.io.InputStream
import java.nio.file.Path
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream

class XMindReader(private val objectMapper: ObjectMapper = ObjectMapper()) {

    fun read(path: Path): List<Sheet> =
        ZipFile(path.toFile()).use { readFromZip(it) }

    fun read(input: InputStream): List<Sheet> {
        ZipInputStream(input).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (entry.name == ZIP_ENTRY_CONTENT_JSON && !entry.isDirectory)
                    return parseContentJson(zis.readAllBytes().toString(Charsets.UTF_8))
                entry = zis.nextEntry
            }
        }
        return emptyList()
    }

    private fun readFromZip(zip: ZipFile): List<Sheet> {
        zip.getEntry(ZIP_ENTRY_CONTENT_JSON)?.takeIf { !it.isDirectory }?.let { e ->
            zip.getInputStream(e).use { return parseContentJson(it.readAllBytes().toString(Charsets.UTF_8)) }
        }
        zip.getEntry(ZIP_ENTRY_CONTENT_XML)?.takeIf { !it.isDirectory }?.let { e ->
            zip.getInputStream(e).use { return XMindXmlParser.parseContentXml(it.readAllBytes().toString(Charsets.UTF_8)) }
        }
        return emptyList()
    }

    internal fun parseContentJson(json: String): List<Sheet> {
        val root = objectMapper.readTree(json)
        return if (root.isArray) root.map { parseSheet(it) } else emptyList()
    }

    private fun parseSheet(node: JsonNode): Sheet =
        Sheet(node.get(JSON_KEY_ROOT_TOPIC)?.let { parseTopic(it) } ?: Topic(EMPTY_STRING, emptyList()))

    private fun parseTopic(node: JsonNode): Topic {
        val title = node.get(JSON_KEY_TITLE)?.asText() ?: EMPTY_STRING
        val children = node.get(JSON_KEY_CHILDREN)?.get(JSON_KEY_ATTACHED)?.takeIf { it.isArray }?.map { parseTopic(it) } ?: emptyList()
        return Topic(title, children)
    }

    companion object {
        const val ZIP_ENTRY_CONTENT_JSON = "content.json"
        const val ZIP_ENTRY_CONTENT_XML = "content.xml"
        private const val JSON_KEY_ROOT_TOPIC = "rootTopic"
        private const val JSON_KEY_TITLE = "title"
        private const val JSON_KEY_CHILDREN = "children"
        private const val JSON_KEY_ATTACHED = "attached"
        private const val EMPTY_STRING = ""
    }
}

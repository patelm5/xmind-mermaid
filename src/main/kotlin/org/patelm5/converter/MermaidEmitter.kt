package org.patelm5.converter

class MermaidEmitter {

    companion object {
        private const val INDENT_SPACES_PER_LEVEL = 4
        private const val MINDMAP_KEYWORD = "mindmap"
        private const val TITLE_PLACEHOLDER_UNTITLED = "(untitled)"
        private const val INVALID_NODE_CHAR = '"'
    }

    fun emitSheet(sheet: Sheet): String =
        buildString {
            appendLine(MINDMAP_KEYWORD)
            emitTopic(sheet.rootTopic, 0)
        }.trimEnd()

    fun emitFirstSheet(sheets: List<Sheet>): String =
        sheets.firstOrNull()?.let { emitSheet(it) } ?: MINDMAP_KEYWORD

    private fun StringBuilder.emitTopic(topic: Topic, depth: Int) {
        val safe = sanitizeTitle(topic.title.ifBlank { TITLE_PLACEHOLDER_UNTITLED })
        append(" ".repeat(INDENT_SPACES_PER_LEVEL * (depth + 1))).appendLine(safe)
        topic.children.forEach { emitTopic(it, depth + 1) }
    }

    internal fun sanitizeTitle(title: String): String {
        val s = title.replace('\n', ' ').replace('\r', ' ').trim()
            .filter { it != INVALID_NODE_CHAR }
        if (s.isBlank()) return TITLE_PLACEHOLDER_UNTITLED
        return s.trim()
    }
}

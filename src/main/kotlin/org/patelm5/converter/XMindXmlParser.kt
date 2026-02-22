package org.patelm5.converter

import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

object XMindXmlParser {

    fun parseContentXml(xml: String): List<Sheet> {
        val factory = DocumentBuilderFactory.newDefaultInstance().apply { isNamespaceAware = true }
        val doc = factory.newDocumentBuilder().parse(ByteArrayInputStream(xml.toByteArray(Charsets.UTF_8)))
        return parseSheets(doc)
    }

    private fun parseSheets(doc: Document): List<Sheet> {
        val root = doc.documentElement ?: return emptyList()
        return children(root)
            .filterIsInstance<Element>()
            .filter { isTag(it, XML_TAG_SHEET) }
            .mapNotNull { firstChildElement(it, XML_TAG_TOPIC)?.let { Sheet(parseTopic(it)) } }
    }

    private fun parseTopic(topicEl: Element): Topic {
        val title = firstChildElement(topicEl, XML_TAG_TITLE)?.textContent?.trim() ?: EMPTY_STRING
        val childrenEl = firstChildElement(topicEl, XML_TAG_CHILDREN) ?: return Topic(title, emptyList())
        val topicsEl = firstChildElement(childrenEl, XML_TAG_TOPICS) ?: return Topic(title, emptyList())
        if (topicsEl.getAttribute(XML_ATTR_TYPE) != XML_ATTR_VALUE_ATTACHED) return Topic(title, emptyList())
        val children = children(topicsEl).filterIsInstance<Element>().filter { isTag(it, XML_TAG_TOPIC) }.map { parseTopic(it) }
        return Topic(title, children)
    }

    private fun firstChildElement(parent: Element, localName: String): Element? =
        children(parent).filterIsInstance<Element>().firstOrNull { isTag(it, localName) }

    private fun isTag(el: Element, localName: String): Boolean =
        el.localName == localName || el.tagName == localName

    private fun children(element: Element): List<Node> =
        (0 until element.childNodes.length).mapNotNull { element.childNodes.item(it) }

    private const val XML_TAG_SHEET = "sheet"
    private const val XML_TAG_TOPIC = "topic"
    private const val XML_TAG_TITLE = "title"
    private const val XML_TAG_CHILDREN = "children"
    private const val XML_TAG_TOPICS = "topics"
    private const val XML_ATTR_TYPE = "type"
    private const val XML_ATTR_VALUE_ATTACHED = "attached"
    private const val EMPTY_STRING = ""
}

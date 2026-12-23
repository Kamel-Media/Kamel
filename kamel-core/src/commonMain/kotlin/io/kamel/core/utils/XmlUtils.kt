package io.kamel.core.utils

import io.kamel.core.decoder.PeekableContent

// Skips comments, since they can contain tags too, and namespace prefixes, as in <ns0:svg>.
// The content can be cut off anywhere, so comments may not end, and names only count if something follows them.
private val commentOrElement = Regex("<!--[\\s\\S]*?(?:-->|$)|<(?:[\\w.-]+:)?([A-Za-z_][\\w.-]*)(?=[\\s/>])")

/**
 * Finds the name of the root element of an XML file, without its namespace prefix.
 * @return `null` if [content] isn't XML, or if the root element isn't within the first 64 KB.
 */
public suspend fun findXmlRootElement(content: PeekableContent): String? {
    val start = content.peek().decodeToString().trimXmlStart()
    if (start.isNotEmpty() && !start.startsWith('<')) return null

    // The root element is usually near the start, but there can be a long comment before it
    return findRootElement(start)
        ?: findRootElement(content.peek(PeekableContent.MaxPeekSize).decodeToString().trimXmlStart())
}

private fun String.trimXmlStart() = trimStart('\uFEFF', ' ', '\t', '\r', '\n')

private fun findRootElement(xml: String): String? {
    if (!xml.startsWith('<')) return null
    return commentOrElement.findAll(xml).map { it.groupValues[1] }.firstOrNull { it.isNotEmpty() }
}

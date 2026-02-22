package org.patelm5.converter

data class Sheet(val rootTopic: Topic)

data class Topic(val title: String, val children: List<Topic> = emptyList())

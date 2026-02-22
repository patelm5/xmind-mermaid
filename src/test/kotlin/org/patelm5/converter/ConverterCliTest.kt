package org.patelm5.converter

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ConverterCliTest {

    @Test
    fun `parseArgsWithSpaces joins input path split by shell`() {
        val (input, output) = ConverterCli.parseArgsWithSpaces(arrayOf("--input=My", "File.xmind"))
        assertEquals("My File.xmind", input)
        assertEquals(null, output)
    }

    @Test
    fun `parseArgsWithSpaces joins output path split by shell`() {
        val (input, output) = ConverterCli.parseArgsWithSpaces(arrayOf("--input=in.xmind", "--output=Out", "Dir.mmd"))
        assertEquals("in.xmind", input)
        assertEquals("Out Dir.mmd", output)
    }

    @Test
    fun `parseArgsWithSpaces joins positional args as input when no options`() {
        val (input, output) = ConverterCli.parseArgsWithSpaces(arrayOf("GS", "AI", "Guidelines.xmind"))
        assertEquals("GS AI Guidelines.xmind", input)
        assertEquals(null, output)
    }

    @Test
    fun `parseArgsWithSpaces supports separate flag and value`() {
        val (input, output) = ConverterCli.parseArgsWithSpaces(arrayOf("--input", "Path", "With Spaces.xmind"))
        assertEquals("Path With Spaces.xmind", input)
        assertEquals(null, output)
    }
}

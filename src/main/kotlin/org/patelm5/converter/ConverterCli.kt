package org.patelm5.converter

import org.springframework.boot.ApplicationArguments
import java.nio.file.Path
import java.nio.file.Paths

object ConverterCli {

    private const val INPUT_ARG_NAME = "input"
    private const val OUTPUT_ARG_NAME = "output"
    private const val ERR_NO_CONTENT_FMT = "No %s found in %s"
    private const val ERR_MESSAGE_FMT = "Error: %s"
    private const val MSG_WRITTEN_TO_FMT = "Written to %s"

    fun run(args: ApplicationArguments): Boolean {
        val (input, output) = parseArgsWithSpaces(args.sourceArgs)
        val inputPath = input?.trim()?.takeIf { it.isNotBlank() } ?: return false
        val outputPath = output?.trim()?.takeIf { it.isNotBlank() }?.let { Paths.get(it) }
        return convert(Paths.get(inputPath), outputPath)
    }

    internal fun parseArgsWithSpaces(rawArgs: Array<String>): Pair<String?, String?> {
        var input: String? = null
        var output: String? = null
        var current: String? = null
        var positional = mutableListOf<String>()
        for (arg in rawArgs) {
            when {
                arg.startsWith("--input=") -> {
                    input = arg.removePrefix("--input=").trim()
                    current = "input"
                }
                arg.startsWith("--output=") -> {
                    output = arg.removePrefix("--output=").trim()
                    current = "output"
                }
                arg == "--input" || arg == "-input" -> {
                    current = "input"
                    input = null
                }
                arg == "--output" || arg == "-output" -> {
                    current = "output"
                    output = null
                }
                arg.startsWith("-") -> current = null
                else -> when (current) {
                    "input" -> input = if (input == null) arg else "$input $arg"
                    "output" -> output = if (output == null) arg else "$output $arg"
                    else -> positional.add(arg)
                }
            }
        }
        val resolvedInput = input ?: positional.joinToString(" ").trim().takeIf { it.isNotBlank() }
        val resolvedOutput = output
        return Pair(resolvedInput, resolvedOutput)
    }

    fun convert(inputPath: Path, outputPath: Path?): Boolean = runCatching {
        val sheets = XMindReader().read(inputPath)
        val mermaid = sheets.firstOrNull()?.let { MermaidEmitter().emitFirstSheet(sheets) }
        when {
            mermaid == null -> {
                System.err.println(ERR_NO_CONTENT_FMT.format(XMindReader.ZIP_ENTRY_CONTENT_JSON, inputPath.fileName))
                false
            }
            else -> {
                outputPath?.let { it.toFile().writeText(mermaid); println(MSG_WRITTEN_TO_FMT.format(it)) }
                    ?: println(mermaid)
                true
            }
        }
    }.fold(
        onSuccess = { it },
        onFailure = { e ->
            System.err.println(ERR_MESSAGE_FMT.format(e.message))
            e.printStackTrace()
            false
        }
    )
}

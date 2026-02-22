package org.patelm5.converter

import org.springframework.boot.ApplicationArguments
import org.springframework.boot.CommandLineRunner
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component

@Component
@Order(1)
class XmindMermaidConverterRunner(
    private val applicationArguments: ApplicationArguments,
) : CommandLineRunner {

    override fun run(vararg args: String) {
        ConverterCli.run(applicationArguments)
    }
}

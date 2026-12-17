package ru.sirius.kii

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class ContextGateApplication

fun main(args: Array<String>) {
    runApplication<ContextGateApplication>(*args)
}

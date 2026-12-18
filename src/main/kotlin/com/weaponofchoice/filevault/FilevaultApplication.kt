package com.weaponofchoice.filevault

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class FilevaultApplication

fun main(args: Array<String>) {
    runApplication<FilevaultApplication>(*args)
}

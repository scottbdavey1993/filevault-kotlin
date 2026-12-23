package com.weaponofchoice.mcp

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class FileVaultMcpApplication

fun main(args: Array<String>) {
    runApplication<FileVaultMcpApplication>(*args)
}

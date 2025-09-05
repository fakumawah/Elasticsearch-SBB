package ch.sbb.elasticsearch.openshift

import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.Socket

class OcCommandExecutor {
    fun executeOcCommands(token: String, projectName: String, server: String) {
        try {
            // 1) login and project commands
            val commandLogin = "oc login --token=$token --server=$server"
            val output = executeCommand(commandLogin)
            println("Oc Login successfully: $output")

            // 2)Change the project
            val command = "oc project $projectName"
            //val output = executeCommand(command)
            //println("Project changed successfully: $output")

            // 3)Start port-forward (in a new Terminal window?)
            // portForward()

            if (isPortForwardingActive()) {
                println("Port-forwarding is active.")
            } else {
                println("Port-forwarding is not active.")
            }
        } catch (e: Exception) {
            throw RuntimeException("Failed to execute OpenShift commands: ${e.message}", e)
        }
    }

    fun login(token: String, server: String): String {
        val commandLogin = "oc login --token=$token --server=$server"
        return executeCommand(commandLogin)
    }

    private fun portForward() {
        try {
            val localPort = 9200
            val remoteHost = "127.0.0.1" // service name
            val remotePort = 9200 // target port

            val portForwarder = PortForwarder(localPort, remoteHost, remotePort)
            portForwarder.start()

            if (isPortForwardingActive()) {
                println("Port-forwarding is active.")
            } else {
                println("Port-forwarding is not active.")
            }
        } catch (e: Exception) {
            throw RuntimeException("Failed to start port-forwarding: ${e.message}", e)
        }
    }

    fun isPortForwardingActive(): Boolean {
        return try {
            Socket("localhost", 9200).use { true }
        } catch (e: Exception) {
            false
        }
    }

    fun executeCommand(command: String): String {
        val processBuilder = ProcessBuilder(*command.split(" ").toTypedArray())
        processBuilder.redirectErrorStream(true)

        val process = processBuilder.start()
        val reader = BufferedReader(InputStreamReader(process.inputStream))

        val output = StringBuilder()
        reader.lines().forEach { line ->
            output.appendLine(line)
        }

        process.waitFor()
        return output.toString()
    }
}
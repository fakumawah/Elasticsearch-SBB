package ch.sbb.elasticsearch.openshift

import java.io.InputStream
import java.io.OutputStream
import java.net.ServerSocket
import java.net.Socket

class PortForwarder(private val localPort: Int, private val remoteHost: String, private val remotePort: Int) {

    fun start() {
        Thread {
            try {
                val serverSocket = ServerSocket(localPort)
                println("Listening on port $localPort and forwarding to $remoteHost:$remotePort")

                while (true) {
                    try {
                        val clientSocket = serverSocket.accept()
                        println("Accepted connection from ${clientSocket.inetAddress.hostAddress}")

                        // Start a new thread for each connection
                        Thread {
                            handleConnection(clientSocket)
                        }.start()
                    } catch (e: Exception) {
                        println("Error accepting connection: ${e.message}")
                    }
                }
            } catch (e: Exception) {
                println("Failed to start port forwarding: ${e.message}")
            }
        }.start() // Start the server in a new thread
    }

    private fun handleConnection(clientSocket: Socket) {
        try {
            Socket(remoteHost, remotePort).use { remoteSocket ->
                println("Connected to remote host $remoteHost on port $remotePort")

                // Start threads to handle data transfer
                Thread { forwardData(clientSocket.inputStream, remoteSocket.outputStream) }.start()
                Thread { forwardData(remoteSocket.inputStream, clientSocket.outputStream) }.start()
            }
        } catch (e: Exception) {
            println("Error in connection: ${e.message}")
        } finally {
            clientSocket.close()
        }
    }

    private fun forwardData(input: InputStream, output: OutputStream) {
        try {
            input.copyTo(output)
        } catch (e: Exception) {
            println("Data forwarding error: ${e.message}")
        }
    }
}
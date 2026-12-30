package com.codeair.mhe.runtime

import java.net.ServerSocket
import java.io.File
import java.net.InetSocketAddress
import java.security.MessageDigest
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class RuntimeReleaseTest {
    @Test fun publishedNamesMatchPackagedManifest() {
        val manifest = RuntimeEnvironment.getApplication().assets.open("runtime/manifest.json")
            .bufferedReader().use { JSONObject(it.readText()) }
        for (id in listOf("core", "android", "python", "php", "cpp")) {
            val item = manifest.getJSONObject(id)
            assertEquals(item.getString("file"), "${runtimeAssetPrefix(id)}${item.getString("version")}.tar.zst")
        }
    }

    @Test fun rejectedRangeVerifiesCompletedFileOrRestartsStaleFile() {
        val context = RuntimeEnvironment.getApplication()
        val installer = RuntimeInstaller(context)
        val bytes = "verified archive".toByteArray()
        val hash = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
        val requests = java.util.concurrent.CopyOnWriteArrayList<String>()
        val server = ServerSocket().apply { bind(InetSocketAddress("127.0.0.1", 0)) }
        val worker = kotlin.concurrent.thread(isDaemon = true) {
            while (!server.isClosed) {
                val client = try { server.accept() } catch (_: java.net.SocketException) { break }
                client.use {
                    val headers = it.getInputStream().bufferedReader().lineSequence().takeWhile(String::isNotEmpty)
                    val range = headers.toList().firstOrNull { line -> line.startsWith("Range:", true) }
                    requests.add(range?.substringAfter(':')?.trim() ?: "full")
                    val status = if (range != null) "416 Range Not Satisfiable" else "200 OK"
                    val body = if (range != null) byteArrayOf() else bytes
                    val output = it.getOutputStream()
                    output.write("HTTP/1.1 $status\r\nContent-Length: ${body.size}\r\nConnection: close\r\n\r\n".toByteArray())
                    output.write(body)
                }
            }
        }
        try {
            for (name in listOf("complete", "stale")) {
                val target = File(context.cacheDir, name)
                File(context.cacheDir, "$name.part").writeBytes(if (name == "complete") bytes else bytes.reversedArray())
                runBlocking { installer.downloadVerified("http://127.0.0.1:${server.localPort}/", target, hash) { _, _ -> } }
                assertArrayEquals(bytes, target.readBytes())
            }
            val range = "bytes=${bytes.size}-"
            assertEquals(listOf(range, range, "full"), requests)
        } finally {
            server.close()
            worker.join(1000)
        }
    }
}

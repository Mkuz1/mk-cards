package app.mkcards

import android.content.Context
import android.util.AtomicFile
import android.webkit.CookieManager
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Talks to the MK Cards server. The sign-in cookie lives in the WebView cookie store, so native screens and the
 * pages opened in [WebActivity] share one session. Every call runs off the main thread.
 */
object Api {
    // The server address. Tests point it at a local stand-in.
    var site: String = BuildConfig.SITE_URL

    /** The public address of card pages, as printed in links and QR codes. */
    val publicSite: String = BuildConfig.SITE_URL

    class Offline : Exception("You're offline. Check your connection and try again.")
    class Failed(val status: Int, message: String) : Exception(message)

    data class Reply(val status: Int, val body: String, val location: String?)

    fun request(path: String, method: String = "GET", json: JSONObject? = null, timeoutMs: Int = 20_000): Reply {
        val url = URL(if (path.startsWith("http")) path else site + path)
        val c = url.openConnection() as HttpURLConnection
        try {
            c.instanceFollowRedirects = false
            c.connectTimeout = 12_000
            c.readTimeout = timeoutMs
            c.requestMethod = method
            c.setRequestProperty("Accept", "application/json")
            c.setRequestProperty("User-Agent", "MKCardsAndroid/${BuildConfig.VERSION_NAME}")
            CookieManager.getInstance().getCookie(site)?.let { c.setRequestProperty("Cookie", it) }
            if (json != null) {
                c.doOutput = true
                c.setRequestProperty("Content-Type", "application/json")
                c.outputStream.use { it.write(json.toString().toByteArray()) }
            }
            val status = c.responseCode
            val cookies = CookieManager.getInstance()
            c.headerFields.filterKeys { it != null && it.equals("Set-Cookie", ignoreCase = true) }.values.flatten()
                .forEach { cookies.setCookie(site, it) }
            cookies.flush()
            val stream = if (status >= 400) c.errorStream else c.inputStream
            val body = stream?.bufferedReader()?.use { it.readText() } ?: ""
            return Reply(status, body, c.getHeaderField("Location"))
        } catch (e: IOException) {
            throw Offline()
        } finally {
            c.disconnect()
        }
    }

    /** A JSON call that throws [Failed] with the server's message when it does not succeed. */
    fun call(path: String, method: String = "GET", json: JSONObject? = null, timeoutMs: Int = 20_000): JSONObject {
        val r = request(path, method, json, timeoutMs)
        if (r.status !in 200..299) {
            val message = runCatching { JSONObject(r.body).optString("error") }.getOrNull().orEmpty()
            throw Failed(r.status, message.ifBlank { "Something went wrong. Please try again." })
        }
        return if (r.body.isBlank()) JSONObject() else runCatching { JSONObject(r.body) }.getOrDefault(JSONObject())
    }

    fun hasSession(): Boolean = CookieManager.getInstance().getCookie(site)?.contains("mk_session=") == true

    fun clearSession() {
        val cookies = CookieManager.getInstance()
        cookies.setCookie(site, "mk_session=; Max-Age=0; Path=/")
        cookies.flush()
    }
}

/** What the app keeps on the phone so it works offline: the last copy of each list, and contacts not yet sent. */
class LocalStore(context: Context) {
    private val dir = File(context.filesDir, "offline").apply { mkdirs() }

    /** Writes to a second file first, so closing the app half-way never leaves a broken list behind. */
    @Synchronized
    fun save(name: String, value: String) {
        val file = AtomicFile(File(dir, "$name.json"))
        val out = file.startWrite()
        try {
            out.write(value.toByteArray())
            file.finishWrite(out)
        } catch (e: IOException) {
            file.failWrite(out)
            throw e
        }
    }

    @Synchronized
    fun load(name: String): String? = try {
        AtomicFile(File(dir, "$name.json")).readFully().toString(Charsets.UTF_8)
    } catch (_: IOException) {
        null
    }

    fun pending(): JSONArray = load("pending")?.let { runCatching { JSONArray(it) }.getOrNull() } ?: JSONArray()

    /** Adds a contact to the waiting list, with a number of its own. */
    @Synchronized
    fun addPending(item: JSONObject) {
        val list = pending()
        val last = (0 until list.length()).maxOfOrNull { list.getJSONObject(it).optLong("localId") } ?: 0
        list.put(item.put("localId", maxOf(System.currentTimeMillis(), last + 1)))
        save("pending", list.toString())
    }

    @Synchronized
    fun removePending(localId: Long) {
        val list = pending()
        val left = JSONArray()
        for (i in 0 until list.length()) list.getJSONObject(i).let { if (it.optLong("localId") != localId) left.put(it) }
        save("pending", left.toString())
    }

    @Synchronized
    fun clear() {
        dir.listFiles()?.forEach { it.delete() }
    }
}

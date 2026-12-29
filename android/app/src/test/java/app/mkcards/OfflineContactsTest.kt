package app.mkcards

import android.os.Looper
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.net.ServerSocket
import java.util.Collections
import kotlin.concurrent.thread

/** Contacts saved offline, refused by the server, or uploaded twice at once, against a small local server. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w393dp-h852dp-xxhdpi")
class OfflineContactsTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private lateinit var server: ServerSocket
    private val posted: MutableList<String> = Collections.synchronizedList(mutableListOf())
    @Volatile private var refuse = false
    private val realSite = Api.site

    @Before
    fun startServer() {
        server = ServerSocket(0)
        thread(isDaemon = true) {
            while (!server.isClosed) {
                val s = runCatching { server.accept() }.getOrNull() ?: break
                thread(isDaemon = true) {
                    s.use {
                        val input = it.getInputStream().buffered()
                        fun line(): String { val b = StringBuilder(); while (true) { val c = input.read(); if (c < 0 || c == 10) return b.toString().trim(); b.append(c.toChar()) } }
                        val first = line()
                        var length = 0
                        while (true) { val h = line(); if (h.isEmpty()) break; if (h.startsWith("content-length", true)) length = h.substringAfter(':').trim().toInt() }
                        val body = ByteArray(length).also { b -> var n = 0; while (n < length) n += input.read(b, n, length - n) }.decodeToString()
                        var status = "200 OK"; var reply = "{\"contacts\":[]}"
                        if (first.startsWith("POST /api/contacts")) {
                            Thread.sleep(100)
                            if (refuse) { status = "400 Bad Request"; reply = "{\"error\":\"Please check the email address.\"}" }
                            else posted += JSONObject(body).getString("name")
                        }
                        it.getOutputStream().write("HTTP/1.1 $status\r\nContent-Type: application/json\r\nContent-Length: ${reply.length}\r\nConnection: close\r\n\r\n$reply".toByteArray())
                    }
                }
            }
        }
        rule.waitUntil(15_000) { rule.activity.state.phase != Phase.Loading }
    }

    @After
    fun stop() { Api.site = realSite; server.close() }

    private fun online() { Api.site = "http://127.0.0.1:${server.localPort}" }
    private fun offline() { Api.site = "http://127.0.0.1:1" }

    /** The app's work ends on the main thread, which is the test's own thread: run it elsewhere and keep that one free. */
    private fun inBackground(work: suspend CoroutineScope.(AppState) -> Unit) {
        val state = rule.activity.state
        val job = CoroutineScope(Dispatchers.IO).async { work(state) }
        rule.waitUntil(20_000) { shadowOf(Looper.getMainLooper()).idle(); job.isCompleted }
        runBlocking { job.await() }
    }

    @Test
    fun waitingContactsAreSentOnceEvenWhenTwoUploadsStart() = inBackground { state ->
        offline()
        assertEquals(SaveResult.Waiting, state.saveContact(Draft(name = "Layla")))
        assertEquals(SaveResult.Waiting, state.saveContact(Draft(name = "Omar")))
        assertEquals(2, state.pendingCount)
        online()
        listOf(async { state.flushPending() }, async { state.flushPending() }).awaitAll()
        state.loadContacts()
        assertEquals(listOf("Layla", "Omar"), posted.toList())
        assertEquals(0, state.pendingCount)
    }

    @Test
    fun aRefusedContactStaysAndCanBeDeleted() = inBackground { state ->
        offline()
        state.saveContact(Draft(name = "Layla"))
        online(); refuse = true
        state.flushPending(); state.loadContacts()
        assertEquals(1, state.pendingCount)
        state.deleteWaiting(state.contacts.first { it.waiting })
        assertEquals(0, state.pendingCount)
    }

    @Test
    fun aRefusalKeepsTheFormOpenWithTheReason() {
        online(); refuse = true
        rule.runOnUiThread {
            rule.activity.state.me = Me(User("demo", "demo@example.com", true, emptyList(), null, null), emptyList(),
                appleWallet = false, googleWallet = false, googleSignIn = false, microsoftSignIn = false)
            rule.activity.state.phase = Phase.SignedIn
            rule.activity.state.tab = Tab.Scan
        }
        rule.onNodeWithText("Type it in").performClick()
        rule.onNodeWithText("Name").performTextInput("Layla")
        rule.onNodeWithText("Save").performClick()
        rule.waitUntil(10_000) { runCatching { rule.onNodeWithText("Please check the email address.").assertExists() }.isSuccess }
        rule.onNodeWithText("Layla").assertExists()
    }

    @Test
    fun feedbackIsOnTheAccountScreen() {
        rule.runOnUiThread {
            rule.activity.state.me = Me(User("demo", "demo@example.com", true, emptyList(), null, null), emptyList(),
                appleWallet = false, googleWallet = false, googleSignIn = false, microsoftSignIn = false)
            rule.activity.state.phase = Phase.SignedIn
            rule.activity.state.tab = Tab.Account
        }
        rule.onNodeWithText("Send feedback").performScrollTo().assertExists()
        val mail = android.net.Uri.decode(feedbackEmail().data.toString())
        assertTrue(mail, mail.startsWith("mailto:$FEEDBACK_EMAIL?subject=MK Cards feedback") && mail.contains("MK Cards ${BuildConfig.VERSION_NAME}"))
    }
}

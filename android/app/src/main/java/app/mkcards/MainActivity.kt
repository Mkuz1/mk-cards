package app.mkcards

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.tech.Ndef
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.launch
import org.json.JSONObject

/**
 * The native MK Cards app: welcome and sign-in screens, then Cards, Share, Scan, Contacts and Account tabs.
 * It keeps the latest cards and contacts on the phone so it works offline.
 */
class MainActivity : ComponentActivity() {

    lateinit var state: AppState
    private lateinit var updateManager: AppUpdateManager
    var nfcWaiting by mutableStateOf(false)
        private set
    /** A downloaded update waits for the person's yes: finishing it restarts the app. */
    var updateReady by mutableStateOf(false)
    private var lastRefresh = 0L

    private val updateFlow = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {}
    private val installListener = InstallStateUpdatedListener { s ->
        if (s.installStatus() == InstallStatus.DOWNLOADED) updateReady = true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // The cookie store is shared with the web pages; start it here, on the main thread, before any call uses it.
        android.webkit.CookieManager.getInstance().setAcceptCookie(true)
        state = AppState(applicationContext)
        setContent { MKTheme { AppRoot(state, this) } }
        updateManager = AppUpdateManagerFactory.create(this)
        updateManager.registerListener(installListener)
        // Only a fresh start opens the link: not when Android rebuilds the screen, nor when reopened from recent apps.
        val reopened = intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0
        if (savedInstanceState == null && !reopened) handle(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handle(intent)
    }

    override fun onResume() {
        super.onResume()
        // Back from the editor or another page: show what changed (at most every few seconds).
        if (System.currentTimeMillis() - lastRefresh > 3000) {
            lastRefresh = System.currentTimeMillis()
            lifecycleScope.launch { state.refresh() }
        }
        checkForUpdate()
    }

    override fun onPause() {
        stopNfc()
        super.onPause()
    }

    override fun onDestroy() {
        updateManager.unregisterListener(installListener)
        super.onDestroy()
    }

    /** mkcards://auth (back from signing in in the browser) or a link to the site. */
    private fun handle(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "mkcards" && data.host == "auth") {
            val next = data.getQueryParameter("next")?.takeIf { it.startsWith("/") && !it.startsWith("//") } ?: "/"
            val error = data.getQueryParameter("error")
            val code = data.getQueryParameter("code")
            lifecycleScope.launch {
                when {
                    error != null -> state.message = error
                    code != null -> state.handoff(code, next)
                    else -> {
                        state.refresh()
                        if (next != "/" && !next.startsWith("/account")) WebActivity.open(this@MainActivity, "MK Cards", next)
                        else state.message = "Connected."
                    }
                }
            }
        } else if (data.scheme == "https" && data.host == BuildConfig.SITE_HOST) {
            WebActivity.open(this, "MK Cards", (data.encodedPath ?: "/") + (data.encodedQuery?.let { "?$it" } ?: ""))
        }
    }

    /** Signs in, or connects an account, with Microsoft or Google in the phone's browser. */
    fun browserSignIn(provider: String, ticket: String? = null) {
        val q = if (ticket != null) "mode=link&ticket=${Uri.encode(ticket)}&app=android" else "app=android"
        open(Uri.parse("${Api.site}/api/auth/sso/$provider/start?$q"))
    }

    fun open(uri: Uri) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_app_for_link, Toast.LENGTH_SHORT).show()
        }
    }

    /** Opens the person's own email app with a message to MK Apps; nothing is sent until they press send. */
    fun sendFeedback() {
        try {
            startActivity(feedbackEmail())
        } catch (_: ActivityNotFoundException) {
            state.message = "No email app is set up. Please write to $FEEDBACK_EMAIL."
        }
    }

    fun share(text: String, link: String) {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, "$text\n$link")
        startActivity(Intent.createChooser(send, getString(R.string.share_chooser)))
    }

    // ---------- writing NFC tags ----------

    /** Waits for a tag and writes the card's address to it. */
    fun writeNfc(link: String) {
        val adapter = NfcAdapter.getDefaultAdapter(this)
        if (adapter == null) { state.message = "This phone has no NFC."; return }
        if (!adapter.isEnabled) { state.message = "Turn on NFC in Settings first."; return }
        nfcWaiting = true
        val message = NdefMessage(arrayOf(NdefRecord.createUri(link)))
        adapter.enableReaderMode(this, { tag ->
            val result = runCatching {
                val ndef = Ndef.get(tag) ?: error("This tag cannot hold a link.")
                ndef.connect()
                try {
                    if (!ndef.isWritable) error("This tag is locked.")
                    if (ndef.maxSize < message.toByteArray().size) error("This tag is too small.")
                    ndef.writeNdefMessage(message)
                } finally { runCatching { ndef.close() } }
            }
            runOnUiThread {
                state.message = result.fold({ "Tag written. Tapping it now opens your card." }, { it.message ?: "Writing failed. Try again." })
                stopNfc()
            }
        }, NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_NFC_B or NfcAdapter.FLAG_READER_NFC_F or NfcAdapter.FLAG_READER_NFC_V or
            NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK, null)
    }

    fun stopNfc() {
        if (!nfcWaiting) return
        nfcWaiting = false
        NfcAdapter.getDefaultAdapter(this)?.disableReaderMode(this)
    }

    // ---------- Google Play updates ----------

    private fun checkForUpdate() {
        updateManager.appUpdateInfo.addOnSuccessListener { info ->
            if (info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE && info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)) {
                updateManager.startUpdateFlowForResult(info, { sender, _, fill, mask, values, _, _ ->
                    updateFlow.launch(IntentSenderRequest.Builder(sender).setFillInIntent(fill).setFlags(values, mask).build())
                }, AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build(), 0)
            }
        }
    }

    fun finishUpdate() { updateManager.completeUpdate() }

    /** Gets the Google Wallet address for a card and opens it. */
    fun addToGoogleWallet(cardId: String) = openGoogleWallet("/api/cards/$cardId/wallet/google", "card")

    /** The same for a pass the person made. */
    fun addPassToGoogleWallet(passId: String) = openGoogleWallet("/api/passes/$passId/wallet/google", "pass")

    private fun openGoogleWallet(path: String, what: String) {
        lifecycleScope.launch {
            val link = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching { Api.request(path).location }.getOrNull()
            }
            if (link != null && link.startsWith("https://pay.google.com")) open(Uri.parse(link))
            else state.message = if (state.offline) "Connect to the internet to add the $what to Google Wallet." else "Google Wallet is not available right now."
        }
    }

    @Suppress("unused")
    private fun json(vararg pairs: Pair<String, Any>) = JSONObject().apply { pairs.forEach { put(it.first, it.second) } }
}

const val FEEDBACK_EMAIL = "mkoussa1989@gmail.com"

/** The version and device lines help us find a problem; the person sees them and can delete them. */
fun feedbackEmail(): Intent {
    val body = "\n\n\n---\nMK Cards ${BuildConfig.VERSION_NAME}\nAndroid ${Build.VERSION.RELEASE}\n${Build.MANUFACTURER} ${Build.MODEL}"
    return Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$FEEDBACK_EMAIL?subject=${Uri.encode("MK Cards feedback")}&body=${Uri.encode(body)}"))
}

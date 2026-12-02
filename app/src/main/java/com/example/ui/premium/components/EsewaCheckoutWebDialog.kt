package com.example.ui.premium.components

import android.annotation.SuppressLint
import android.net.Uri
import android.text.TextUtils
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.EsewaSignedCheckoutSession
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun EsewaCheckoutWebDialog(
  session: EsewaSignedCheckoutSession,
  onSuccessRedirect: (transactionUuid: String, encodedData: String?) -> Unit,
  onFailureRedirect: (transactionUuid: String, reason: String) -> Unit,
  onCancel: (transactionUuid: String) -> Unit,
) {
  var isPageLoading by remember { mutableStateOf(true) }
  var handledCallback by remember(session.transactionUuid) { mutableStateOf(false) }

  Dialog(
    onDismissRequest = {
      if (!handledCallback) {
        handledCallback = true
        onCancel(session.transactionUuid)
      }
    },
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      color = StudioBlack,
      modifier = Modifier
        .fillMaxSize()
        .padding(10.dp)
        .clip(RoundedCornerShape(22.dp))
        .border(1.dp, StudioCardBorder, RoundedCornerShape(22.dp))
        .testTag("esewa_webview_dialog"),
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(StudioSurface)
            .padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
          ) {
            Icon(
              imageVector = Icons.Rounded.Lock,
              contentDescription = null,
              tint = StudioSuccess,
            )
            Column {
              Text(
                text = "eSewa Checkout (${session.environment.label})",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = StudioTextPrimary,
              )
              Text(
                text = "Tx: ${session.transactionUuid} · NPR ${session.totalAmount}",
                style = MaterialTheme.typography.labelSmall,
                color = StudioTextSecondary,
              )
            }
          }

          IconButton(
            onClick = {
              if (!handledCallback) {
                handledCallback = true
                onCancel(session.transactionUuid)
              }
            },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("esewa_webview_close"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Cancel eSewa payment",
              tint = StudioGoldBright,
            )
          }
        }

        if (isPageLoading) {
          LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            color = StudioGoldBright,
            trackColor = StudioSurface,
          )
        }

        val formHtml = remember(session) { buildEsewaAutoSubmitFormHtml(session) }
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
          AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
              WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                webViewClient = object : WebViewClient() {
                  override fun onPageFinished(view: WebView?, url: String?) {
                    isPageLoading = false
                  }

                  override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?,
                  ): Boolean {
                    val url = request?.url?.toString().orEmpty()
                    if (url.isBlank()) return false

                    if (matchesCallbackUrl(url, session.successUrl)) {
                      if (!handledCallback) {
                        handledCallback = true
                        val dataParam = runCatching { Uri.parse(url).getQueryParameter("data") }.getOrNull()
                        onSuccessRedirect(session.transactionUuid, dataParam)
                      }
                      return true
                    }

                    if (matchesCallbackUrl(url, session.failureUrl)) {
                      if (!handledCallback) {
                        handledCallback = true
                        onFailureRedirect(
                          session.transactionUuid,
                          "Payment was declined or canceled at eSewa checkout.",
                        )
                      }
                      return true
                    }
                    return false
                  }

                  override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?,
                  ) {
                    if (request?.isForMainFrame == true && !handledCallback) {
                      handledCallback = true
                      onFailureRedirect(
                        session.transactionUuid,
                        error?.description?.toString() ?: "Failed to load eSewa checkout page.",
                      )
                    }
                  }
                }
                loadDataWithBaseURL(session.formUrl, formHtml, "text/html", "UTF-8", null)
              }
            },
          )
        }
      }
    }
  }
}

private fun matchesCallbackUrl(currentUrl: String, targetBase: String): Boolean {
  val cleanCurrent = currentUrl.substringBefore("?").trimEnd('/')
  val cleanTarget = targetBase.substringBefore("?").trimEnd('/')
  return cleanCurrent.equals(cleanTarget, ignoreCase = true) ||
    currentUrl.startsWith(targetBase, ignoreCase = true)
}

private fun buildEsewaAutoSubmitFormHtml(session: EsewaSignedCheckoutSession): String {
  val escapedAction = TextUtils.htmlEncode(session.formUrl)
  val hiddenInputs = session.toOrderedFormFields().entries.joinToString("\n") { (name, value) ->
    """<input type="hidden" name="${TextUtils.htmlEncode(name)}" value="${TextUtils.htmlEncode(value)}" />"""
  }
  return """
    <!DOCTYPE html>
    <html>
      <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0" />
      </head>
      <body style="background:#0B0B10;color:#F8FAFC;font-family:sans-serif;display:flex;align-items:center;justify-content:center;height:100vh;margin:0;">
        <div style="text-align:center;padding:20px;">
          <p style="font-size:15px;">Redirecting to official eSewa checkout...</p>
          <form id="esewaForm" action="$escapedAction" method="POST">
            $hiddenInputs
            <noscript><button type="submit">Continue to eSewa</button></noscript>
          </form>
        </div>
        <script>document.getElementById('esewaForm').submit();</script>
      </body>
    </html>
  """.trimIndent()
}

package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.OmniTvDefaults
import com.example.ui.OmniTvUiState
import com.example.ui.components.UrlInputDialog
import com.example.ui.components.isAndroidTv
import com.example.ui.components.tvFocusableCard
import com.example.ui.theme.LiveEmerald

private const val TV_SPATIAL_NAV_JS = """
(function() {
  if (window.__omnitvSpatialNavReady) {
    if (window.__omnitvEnhanceTargets) window.__omnitvEnhanceTargets();
    return;
  }
  window.__omnitvSpatialNavReady = true;

  var style = document.createElement('style');
  style.id = 'omnitv-tv-focus-style';
  style.textContent = [
    '*:focus, *:focus-visible {',
    '  outline: 3px solid #22d3ee !important;',
    '  outline-offset: 2px !important;',
    '  box-shadow: 0 0 0 5px rgba(34, 211, 238, 0.32) !important;',
    '  border-radius: 6px;',
    '}'
  ].join('\n');
  (document.head || document.documentElement).appendChild(style);

  var TARGET_SELECTOR = [
    'a[href]',
    'button:not([disabled])',
    '[role="button"]',
    '[role="tab"]',
    '[role="menuitem"]',
    '[role="link"]',
    '[role="option"]',
    '[onclick]',
    'input:not([type="hidden"]):not([disabled])',
    'select:not([disabled])',
    'textarea:not([disabled])',
    'summary',
    '[tabindex]:not([tabindex="-1"])',
    '[class*="channel"]',
    '[class*="favorite"]',
    '[class*="fav"]',
    '[class*="card"]',
    '[class*="tile"]',
    '[class*="stream"]',
    '[class*="btn"]',
    '[class*="play"]'
  ].join(',');

  function isVisible(el) {
    if (!el || !el.isConnected) return false;
    var rect = el.getBoundingClientRect();
    return rect.width >= 4 && rect.height >= 4;
  }

  function enhanceTargets(root) {
    var scope = root && root.querySelectorAll ? root : document;
    var nodes = scope.querySelectorAll(TARGET_SELECTOR);
    for (var i = 0; i < nodes.length; i++) {
      var el = nodes[i];
      if (el.hasAttribute('tabindex')) continue;
      var tag = el.tagName;
      if (tag === 'A' || tag === 'BUTTON' || tag === 'INPUT' || tag === 'SELECT' || tag === 'TEXTAREA') continue;
      if (el.closest('a[href], button')) continue;
      el.setAttribute('tabindex', '0');
    }
  }

  window.__omnitvEnhanceTargets = enhanceTargets;
  enhanceTargets(document);

  var scanPending = false;
  var observer = new MutationObserver(function(mutations) {
    var hasAdditions = false;
    for (var i = 0; i < mutations.length; i++) {
      if (mutations[i].addedNodes && mutations[i].addedNodes.length > 0) {
        hasAdditions = true;
        break;
      }
    }
    if (!hasAdditions || scanPending) return;
    scanPending = true;
    requestAnimationFrame(function() {
      scanPending = false;
      enhanceTargets(document);
    });
  });
  if (document.body) {
    observer.observe(document.body, { childList: true, subtree: true });
  }

  function getFocusableList() {
    var raw = document.querySelectorAll(TARGET_SELECTOR);
    var result = [];
    for (var i = 0; i < raw.length; i++) {
      var el = raw[i];
      if (!isVisible(el)) continue;
      if (el.parentElement && el.parentElement.closest('a[href], button') && el.tagName !== 'BUTTON' && el.tagName !== 'A') continue;
      result.push(el);
    }
    return result;
  }

  function findNextInDirection(current, dir) {
    var list = getFocusableList();
    if (!list.length) return null;
    if (!current || current === document.body || current === document.documentElement) {
      return list[0];
    }

    var cr = current.getBoundingClientRect();
    var cx = cr.left + cr.width / 2;
    var cy = cr.top + cr.height / 2;
    var best = null;
    var bestScore = Infinity;

    for (var i = 0; i < list.length; i++) {
      var cand = list[i];
      if (cand === current) continue;
      var r = cand.getBoundingClientRect();
      var x = r.left + r.width / 2;
      var y = r.top + r.height / 2;
      var dx = x - cx;
      var dy = y - cy;

      var valid = false;
      var primary = 0;
      var secondary = 0;

      if (dir === 'ArrowDown') {
        valid = dy > 6;
        primary = dy;
        secondary = Math.abs(dx) * 2.2;
      } else if (dir === 'ArrowUp') {
        valid = dy < -6;
        primary = -dy;
        secondary = Math.abs(dx) * 2.2;
      } else if (dir === 'ArrowRight') {
        valid = dx > 6 && Math.abs(dy) < Math.max(cr.height, r.height) * 1.4;
        primary = dx;
        secondary = Math.abs(dy) * 3.0;
      } else if (dir === 'ArrowLeft') {
        valid = dx < -6 && Math.abs(dy) < Math.max(cr.height, r.height) * 1.4;
        primary = -dx;
        secondary = Math.abs(dy) * 3.0;
      }

      if (!valid) continue;
      var score = primary + secondary;
      if (score < bestScore) {
        bestScore = score;
        best = cand;
      }
    }
    return best;
  }

  document.addEventListener('keydown', function(e) {
    var key = e.key;
    var active = document.activeElement;
    var isTextInput = active && (active.tagName === 'INPUT' || active.tagName === 'TEXTAREA') && active.type !== 'button' && active.type !== 'submit';

    if (key === 'Enter' || key === ' ' || e.keyCode === 23) {
      if (!isTextInput && active && active !== document.body && active !== document.documentElement) {
        e.preventDefault();
        active.click();
        return;
      }
    }

    if (key === 'ArrowUp' || key === 'ArrowDown' || key === 'ArrowLeft' || key === 'ArrowRight') {
      if (isTextInput && (key === 'ArrowLeft' || key === 'ArrowRight')) return;

      var next = findNextInDirection(active, key);
      if (next) {
        e.preventDefault();
        next.focus({ preventScroll: true });
        next.scrollIntoView({ block: 'nearest', inline: 'nearest' });
        return;
      }

      // Smoothly scroll page if user presses Down/Up and more scrollable content exists
      if (key === 'ArrowDown') {
        var maxScroll = document.documentElement.scrollHeight - window.innerHeight;
        if (window.scrollY < maxScroll - 4) {
          e.preventDefault();
          window.scrollBy(0, 220);
        }
      } else if (key === 'ArrowUp' && window.scrollY > 4) {
        e.preventDefault();
        window.scrollBy(0, -220);
      }
    }
  }, true);
})();
"""

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PortalScreen(
    uiState: OmniTvUiState,
    onPageStarted: (String?) -> Unit,
    onProgressChanged: (Int) -> Unit,
    onTitleReceived: (String?) -> Unit,
    onPageFinished: (String?, Boolean, Boolean) -> Unit,
    onError: (String?) -> Unit,
    onLoadUrl: (String) -> Unit,
    onRetry: () -> Unit,
    onToggleDesktop: (Boolean) -> Unit,
    onToggleImmersive: () -> Unit,
    onBookmarkPage: () -> Unit,
    onSwitchToChannels: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isTv = remember(context) { context.isAndroidTv() }
    val portal = uiState.portal
    var showMenu by remember { mutableStateOf(false) }
    var showUrlDialog by remember { mutableStateOf(false) }
    var fullscreenView by remember { mutableStateOf<View?>(null) }
    var fullscreenCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    var lastLoadedUrl by remember { mutableStateOf("") }
    var lastReloadNonce by remember { mutableIntStateOf(-1) }
    var lastDesktopMode by remember { mutableStateOf(uiState.desktopMode) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var initialTvFocusGiven by remember { mutableStateOf(false) }

    // Handle fullscreen HTML5 video back press first
    BackHandler(enabled = fullscreenView != null) {
        fullscreenCallback?.onCustomViewHidden()
        fullscreenView = null
        fullscreenCallback = null
    }

    // Handle WebView back navigation
    BackHandler(enabled = fullscreenView == null && portal.canGoBack) {
        webViewRef?.goBack()
    }

    val bookmarkedMsg = stringResource(R.string.portal_bookmarked_toast)

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            AnimatedVisibility(visible = !portal.immersiveMode && !uiState.compactChrome) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            IconButton(
                                onClick = { webViewRef?.let { if (it.canGoBack()) it.goBack() } },
                                enabled = portal.canGoBack,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("portal_back_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.portal_cd_back),
                                )
                            }

                            IconButton(
                                onClick = { webViewRef?.let { if (it.canGoForward()) it.goForward() } },
                                enabled = portal.canGoForward,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("portal_forward_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = stringResource(R.string.portal_cd_forward),
                                )
                            }

                            // Address & Live Status Pill
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .tvFocusableCard(
                                        shape = RoundedCornerShape(14.dp),
                                        onClick = { showUrlDialog = true },
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("portal_url_pill"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                val statusColor = when {
                                    portal.hasError -> MaterialTheme.colorScheme.error
                                    portal.isLoading -> MaterialTheme.colorScheme.secondary
                                    else -> LiveEmerald
                                }
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(statusColor)
                                )
                                Text(
                                    text = portal.currentUrl
                                        .removePrefix("https://")
                                        .removePrefix("http://")
                                        .trimEnd('/'),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = stringResource(R.string.portal_action_edit_url),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                            }

                            IconButton(
                                onClick = {
                                    if (portal.isLoading) {
                                        webViewRef?.stopLoading()
                                    } else {
                                        onRetry()
                                    }
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("portal_reload_button"),
                            ) {
                                Icon(
                                    imageVector = if (portal.isLoading) Icons.Filled.Close else Icons.Filled.Refresh,
                                    contentDescription = stringResource(
                                        if (portal.isLoading) R.string.portal_cd_stop else R.string.portal_cd_reload
                                    ),
                                )
                            }

                            Box {
                                IconButton(
                                    onClick = { showMenu = true },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("portal_more_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MoreVert,
                                        contentDescription = stringResource(R.string.portal_cd_more),
                                    )
                                }
                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false },
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.portal_cd_bookmark)) },
                                        leadingIcon = {
                                            Icon(Icons.Filled.BookmarkAdd, contentDescription = null)
                                        },
                                        onClick = {
                                            showMenu = false
                                            onBookmarkPage()
                                            onShowMessage(bookmarkedMsg)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                if (uiState.desktopMode) {
                                                    "Desktop Mode: On"
                                                } else {
                                                    "Desktop Mode: Off"
                                                }
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Filled.Computer, contentDescription = null)
                                        },
                                        onClick = {
                                            showMenu = false
                                            onToggleDesktop(!uiState.desktopMode)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.portal_cd_fullscreen)) },
                                        leadingIcon = {
                                            Icon(Icons.Filled.Fullscreen, contentDescription = null)
                                        },
                                        onClick = {
                                            showMenu = false
                                            onToggleImmersive()
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.portal_action_open_browser)) },
                                        leadingIcon = {
                                            Icon(Icons.Filled.OpenInBrowser, contentDescription = null)
                                        },
                                        onClick = {
                                            showMenu = false
                                            runCatching {
                                                context.startActivity(
                                                    Intent(Intent.ACTION_VIEW, Uri.parse(portal.currentUrl))
                                                )
                                            }
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.portal_action_share)) },
                                        leadingIcon = {
                                            Icon(Icons.Filled.Share, contentDescription = null)
                                        },
                                        onClick = {
                                            showMenu = false
                                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                putExtra(Intent.EXTRA_TEXT, portal.currentUrl)
                                                type = "text/plain"
                                            }
                                            context.startActivity(Intent.createChooser(sendIntent, null))
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.portal_action_reset_home)) },
                                        leadingIcon = {
                                            Icon(Icons.Filled.RestartAlt, contentDescription = null)
                                        },
                                        onClick = {
                                            showMenu = false
                                            onLoadUrl(OmniTvDefaults.DEFAULT_PORTAL_URL)
                                        },
                                    )
                                }
                            }
                        }

                        if (portal.isLoading) {
                            LinearProgressIndicator(
                                progress = { portal.progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.5.dp),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT,
                            )
                            isFocusable = true
                            isFocusableInTouchMode = true
                            descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                databaseEnabled = true
                                cacheMode = WebSettings.LOAD_DEFAULT
                                mediaPlaybackRequiresUserGesture = false
                                useWideViewPort = true
                                loadWithOverviewMode = true
                                builtInZoomControls = true
                                displayZoomControls = false
                                setSupportZoom(true)
                                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                allowFileAccess = false
                            }
                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(
                                    view: WebView?,
                                    url: String?,
                                    favicon: Bitmap?,
                                ) {
                                    onPageStarted(url)
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    view?.evaluateJavascript(TV_SPATIAL_NAV_JS, null)
                                    if (isTv && !initialTvFocusGiven && !portal.hasError) {
                                        initialTvFocusGiven = true
                                        view?.requestFocus()
                                    }
                                    onPageFinished(
                                        url,
                                        view?.canGoBack() == true,
                                        view?.canGoForward() == true,
                                    )
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?,
                                ) {
                                    if (request?.isForMainFrame == true) {
                                        onError(error?.description?.toString())
                                    }
                                }

                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                ): Boolean {
                                    val targetUri = request?.url ?: return false
                                    val scheme = targetUri.scheme?.lowercase()
                                    if (scheme == "http" || scheme == "https") {
                                        return false
                                    }
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, targetUri))
                                    }
                                    return true
                                }
                            }

                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    onProgressChanged(newProgress)
                                }

                                override fun onReceivedTitle(view: WebView?, title: String?) {
                                    onTitleReceived(title)
                                }

                                override fun onShowCustomView(
                                    view: View?,
                                    callback: CustomViewCallback?,
                                ) {
                                    if (view != null) {
                                        fullscreenView = view
                                        fullscreenCallback = callback
                                    }
                                }

                                override fun onHideCustomView() {
                                    fullscreenCallback?.onCustomViewHidden()
                                    fullscreenView = null
                                    fullscreenCallback = null
                                }
                            }
                            webViewRef = this
                        }
                    },
                    update = { view ->
                        webViewRef = view
                        if (lastDesktopMode != uiState.desktopMode) {
                            lastDesktopMode = uiState.desktopMode
                            view.settings.userAgentString = if (uiState.desktopMode) {
                                "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36"
                            } else {
                                null
                            }
                            view.reload()
                        }

                        if (lastLoadedUrl != portal.currentUrl || lastReloadNonce != portal.reloadNonce) {
                            lastLoadedUrl = portal.currentUrl
                            lastReloadNonce = portal.reloadNonce
                            view.loadUrl(portal.currentUrl)
                        }
                    },
                    onRelease = { view ->
                        fullscreenCallback?.onCustomViewHidden()
                        fullscreenView = null
                        fullscreenCallback = null
                        if (webViewRef === view) {
                            webViewRef = null
                        }
                        view.stopLoading()
                        view.destroy()
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("portal_webview"),
                )

                // Polished Native Fallback Overlay when portal domain is offline / unreachable
                if (portal.hasError) {
                    PortalOfflineFallback(
                        url = portal.currentUrl,
                        errorDetail = portal.errorDescription,
                        onRetry = onRetry,
                        onEditUrl = { showUrlDialog = true },
                        onOpenChannels = onSwitchToChannels,
                    )
                }

                // Floating exit-immersive chip when chrome is hidden
                if (portal.immersiveMode || uiState.compactChrome) {
                    FilledTonalButton(
                        onClick = {
                            if (portal.immersiveMode) onToggleImmersive() else showUrlDialog = true
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .testTag("portal_show_bar_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.portal_exit_immersive))
                    }
                }
            }
        }

        // Fullscreen HTML5 Video Container
        val activeFullscreenView = fullscreenView
        if (activeFullscreenView != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                AndroidView(
                    factory = {
                        FrameLayout(context).apply {
                            (activeFullscreenView.parent as? ViewGroup)?.removeView(activeFullscreenView)
                            addView(
                                activeFullscreenView,
                                FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                ),
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }

    if (showUrlDialog) {
        UrlInputDialog(
            title = stringResource(R.string.portal_edit_url_title),
            initialUrl = portal.currentUrl,
            label = stringResource(R.string.portal_edit_url_label),
            hint = stringResource(R.string.portal_edit_url_hint),
            onDismiss = { showUrlDialog = false },
            onConfirm = { validUrl ->
                showUrlDialog = false
                onLoadUrl(validUrl)
            },
        )
    }
}

@Composable
private fun PortalOfflineFallback(
    url: String,
    errorDetail: String?,
    onRetry: () -> Unit,
    onEditUrl: () -> Unit,
    onOpenChannels: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_omnitv_banner_1796462394258),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.25f,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.95f),
                        )
                    )
                )
        )

        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            shape = MaterialTheme.shapes.large,
            tonalElevation = 6.dp,
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = MaterialTheme.shapes.large,
                ),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.WifiOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp),
                    )
                }

                Text(
                    text = stringResource(R.string.portal_offline_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Text(
                    text = stringResource(R.string.portal_offline_subtitle, url),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (!errorDetail.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            text = errorDetail,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }

                Button(
                    onClick = onRetry,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("portal_retry_button"),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.portal_retry))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = onEditUrl,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("portal_fallback_edit_url"),
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit URL")
                    }

                    FilledTonalButton(
                        onClick = onOpenChannels,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("portal_fallback_channels"),
                    ) {
                        Icon(Icons.Filled.LiveTv, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.portal_switch_channels))
                    }
                }
            }
        }
    }
}

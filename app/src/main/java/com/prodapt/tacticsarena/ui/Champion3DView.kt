package com.prodapt.tacticsarena.ui

import android.annotation.SuppressLint
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.prodapt.tacticsarena.model.ChampionModels
import com.prodapt.tacticsarena.model.ChampionTemplate
import com.prodapt.tacticsarena.ui.theme.Palette

/**
 * Full-screen 3D viewer for a champion. Renders the class model (.glb from
 * assets/models) using Google's open-source <model-viewer> inside a WebView —
 * auto-rotating, drag-to-orbit. If the model file isn't present yet, shows a
 * friendly placeholder so the app always works.
 */
@Composable
fun Champion3DViewer(template: ChampionTemplate, onClose: () -> Unit) {
    val context = LocalContext.current
    val classKey = ChampionModels.classKey(template)
    val hasModel = remember(classKey) {
        classKey != null && runCatching {
            context.assets.list("models")?.any { it.equals("$classKey.glb", ignoreCase = true) } == true
        }.getOrDefault(false)
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF0B1020))) {
        if (hasModel && classKey != null) {
            ModelWebView("models/$classKey.glb", Modifier.fillMaxSize())
        } else {
            MissingModelPlaceholder(template)
        }

        // Header overlay: name + close
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(template.name, color = Palette.Text, fontWeight = FontWeight.Black, fontSize = 22.sp)
                Text(
                    template.traits.joinToString(" • ") { it.displayName },
                    color = Palette.TextMuted, fontSize = 12.sp
                )
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.clip(RoundedCornerShape(10.dp)).background(Palette.Surface)
                    .border(1.dp, Palette.Outline, RoundedCornerShape(10.dp))
                    .clickable { onClose() }.padding(horizontal = 16.dp, vertical = 8.dp)
            ) { Text("✕ Close", color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
        }

        if (hasModel) {
            Text(
                "drag to rotate",
                color = Palette.TextMuted, fontSize = 11.sp,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp)
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun ModelWebView(modelAssetPath: String, modifier: Modifier) {
    val html = """
        <!doctype html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no">
          <script type="module" src="https://unpkg.com/@google/model-viewer@3.5.0/dist/model-viewer.min.js"></script>
          <style>
            html, body { margin: 0; padding: 0; height: 100%; background: #0B1020; overflow: hidden; }
            model-viewer { width: 100%; height: 100%; --poster-color: transparent; }
          </style>
        </head>
        <body>
          <model-viewer
            src="$modelAssetPath"
            alt="champion model"
            auto-rotate
            rotation-per-second="30deg"
            camera-controls
            touch-action="pan-y"
            shadow-intensity="1"
            exposure="1.1"
            camera-orbit="0deg 75deg 105%"
            interaction-prompt="none">
          </model-viewer>
        </body>
        </html>
    """.trimIndent()

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.allowFileAccess = true
                @Suppress("DEPRECATION")
                settings.allowFileAccessFromFileURLs = true
                @Suppress("DEPRECATION")
                settings.allowUniversalAccessFromFileURLs = true
                setBackgroundColor(android.graphics.Color.parseColor("#0B1020"))
                loadDataWithBaseURL("file:///android_asset/", html, "text/html", "utf-8", null)
            }
        },
        onRelease = { it.destroy() }
    )
}

@Composable
private fun MissingModelPlaceholder(template: ChampionTemplate) {
    val classKey = ChampionModels.classKey(template) ?: "champion"
    Column(
        Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        ChampionToken(template, 1, modifier = Modifier.size(120.dp))
        Spacer(Modifier.height(20.dp))
        Text("No 3D model yet", color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(8.dp))
        Text(
            "Drop a model named \"$classKey.glb\" into\napp/src/main/assets/models/ and rebuild.\nSee that folder's README for free CC0 sources.",
            color = Palette.TextMuted, fontSize = 13.sp, textAlign = TextAlign.Center
        )
    }
}

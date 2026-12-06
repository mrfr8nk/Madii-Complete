package com.madii.app.ui.compose

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.madii.app.domain.MediaType
import com.madii.app.ui.components.Avatar
import com.madii.app.ui.components.GlassIconButton
import com.madii.app.ui.components.GlassSurface
import com.madii.app.ui.components.IiMark
import com.madii.app.ui.components.tappable
import com.madii.app.ui.navigation.Navigator
import com.madii.app.ui.theme.madii

@Composable
fun ComposerScreen(nav: Navigator, vm: ComposerViewModel = hiltViewModel()) {
    val ui by vm.state.collectAsStateWithLifecycle()
    val me by vm.me.collectAsStateWithLifecycle()
    val c = MaterialTheme.madii
    val context = LocalContext.current

    LaunchedEffect(ui.done) { if (ui.done) nav.back() }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val isVideo = context.contentResolver.getType(uri)?.startsWith("video") == true
            vm.onMedia(uri, if (isVideo) MediaType.Video else MediaType.Image)
        }
    }
    val progress by animateFloatAsState(ui.progress, label = "upload")

    Column(Modifier.fillMaxSize().imePadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).padding(top = 28.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassIconButton(Icons.Filled.Close, "Close", nav::back)
            Spacer(Modifier.weight(1f))
            Text("New post", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.height(44.dp).clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(c.accent, c.accentEnd)))
                    .tappable { vm.post() }.padding(horizontal = 22.dp),
                Alignment.Center,
            ) {
                if (ui.posting) IiMark(markSize = 20.dp, color = c.onAccent, animated = true)
                else Text("Post", style = MaterialTheme.typography.labelLarge, color = c.onAccent.copy(alpha = if (ui.canPost) 1f else 0.4f))
            }
        }
        if (ui.posting) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(3.dp).clip(CircleShape).background(c.glassTop)) {
                Box(Modifier.fillMaxWidth(progress).height(3.dp).background(c.accent))
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp)) {
            Row {
                Avatar(me?.photoUrl, me?.displayName.orEmpty(), 44.dp)
                Spacer(Modifier.width(14.dp))
                Box(Modifier.weight(1f).padding(top = 10.dp)) {
                    if (ui.text.isEmpty()) Text("What's on your mind?", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Light), color = c.textSecondary)
                    BasicTextField(
                        value = ui.text, onValueChange = vm::onText, enabled = !ui.posting,
                        textStyle = MaterialTheme.typography.headlineMedium.copy(color = c.textPrimary, fontWeight = androidx.compose.ui.text.font.FontWeight.Light),
                        cursorBrush = SolidColor(c.accent), modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            AnimatedVisibility(visible = ui.media != null) {
                Box(Modifier.padding(top = 20.dp).fillMaxWidth().aspectRatio(4f / 5f).clip(RoundedCornerShape(24.dp)).background(c.glassTop)) {
                    if (ui.mediaType == MediaType.Image) {
                        AsyncImage(ui.media, "Selected photo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    } else {
                        Icon(Icons.Filled.PlayCircle, "Selected video", tint = Color.White, modifier = Modifier.align(Alignment.Center).size(72.dp))
                        Text("Video ready", style = MaterialTheme.typography.labelMedium, color = Color.White, modifier = Modifier.align(Alignment.BottomStart).padding(16.dp))
                    }
                    GlassSurface(Modifier.align(Alignment.TopEnd).padding(12.dp).size(36.dp), shape = CircleShape) {
                        Box(Modifier.fillMaxSize().tappable { vm.onMedia(null, MediaType.None) }, Alignment.Center) {
                            Icon(Icons.Filled.Close, "Remove media", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            ui.error?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = c.danger, modifier = Modifier.padding(top = 16.dp))
            }
        }
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassIconButton(Icons.Outlined.PhotoLibrary, "Add photo or video", {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
            })
            Spacer(Modifier.weight(1f))
            Text("${ui.text.length}/$MAX_POST_LENGTH", style = MaterialTheme.typography.labelMedium, color = if (ui.text.length > MAX_POST_LENGTH - 40) c.accent else c.textSecondary)
        }
    }
}

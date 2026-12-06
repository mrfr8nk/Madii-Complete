package com.madii.app.ui.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.madii.app.ui.components.Avatar
import com.madii.app.ui.components.GlassSurface
import com.madii.app.ui.components.LoadingBox
import com.madii.app.ui.components.MadiiButton
import com.madii.app.ui.components.MadiiTextField
import com.madii.app.ui.components.ScreenHeader
import com.madii.app.ui.components.tappable
import com.madii.app.ui.navigation.Navigator
import com.madii.app.ui.theme.madii

@Composable
fun EditProfileScreen(nav: Navigator, vm: EditProfileViewModel = hiltViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    val c = MaterialTheme.madii
    LaunchedEffect(s.saved) { if (s.saved) nav.back() }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { vm.onPhoto(it) }

    Column(Modifier.fillMaxSize().imePadding()) {
        ScreenHeader("Edit profile", onBack = nav::back)
        if (!s.loaded) {
            LoadingBox()
        } else {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.size(112.dp).tappable { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                    if (s.newPhoto != null) {
                        AsyncImage(s.newPhoto, "New profile photo", contentScale = ContentScale.Crop, modifier = Modifier.size(112.dp).clip(CircleShape))
                    } else {
                        Avatar(s.currentPhoto, s.name, 112.dp)
                    }
                    GlassSurface(Modifier.align(Alignment.BottomEnd).size(38.dp), shape = CircleShape) {
                        Icon(Icons.Filled.CameraAlt, "Change photo", tint = c.textPrimary, modifier = Modifier.align(Alignment.Center).size(18.dp))
                    }
                }
                MadiiTextField(s.name, vm::onName, "Name", error = s.nameError, maxLength = 50)
                MadiiTextField(s.bio, vm::onBio, "Bio", singleLine = false, maxLength = 160)
                Text("${s.bio.length}/160", style = MaterialTheme.typography.labelMedium, color = c.textSecondary, modifier = Modifier.align(Alignment.End))
                s.error?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = c.danger) }
                Spacer(Modifier.height(4.dp))
                MadiiButton("Save", vm::save, loading = s.saving)
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

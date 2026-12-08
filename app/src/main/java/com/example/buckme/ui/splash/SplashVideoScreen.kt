package com.example.buckme.ui.splash

import android.net.Uri
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.buckme.ui.theme.DarkPurple
import com.example.buckme.ui.theme.PageBackground

@Composable
fun SplashVideoScreen(
    playSplashVideo: Boolean = true,
    onSplashFinished: () -> Unit
) {
    val context = LocalContext.current

    if (!playSplashVideo) {
        LaunchedEffect(Unit) {
            onSplashFinished()
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PageBackground)
        )
        return
    }

    val rawId = remember(context) {
        try {
            context.resources.getIdentifier("intro_video", "raw", context.packageName)
        } catch (e: Exception) {
            0
        }
    }

    if (rawId == 0) {
        LaunchedEffect(Unit) {
            onSplashFinished()
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PageBackground)
        )
        return
    }

    val videoUri = remember(rawId) {
        Uri.parse("android.resource://${context.packageName}/$rawId")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    setVideoURI(videoUri)
                    setOnCompletionListener {
                        onSplashFinished()
                    }
                    setOnErrorListener { _, _, _ ->
                        onSplashFinished()
                        true
                    }
                    start()
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        Button(
            onClick = onSplashFinished,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 48.dp, end = 24.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DarkPurple.copy(alpha = 0.7f),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(text = "跳过")
        }
    }
}

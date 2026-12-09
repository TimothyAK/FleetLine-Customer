package com.sgu.fleetline.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.sgu.fleetline.data.api.ApiClient
import com.sgu.fleetline.ui.theme.SurfaceSkeleton

/**
 * Loads a remote image with a skeleton while it downloads and a composable
 * fallback when the URL is missing or the request fails.
 */
@Composable
fun RemoteImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallback: @Composable BoxScope.() -> Unit,
) {
    val resolvedUrl = remember(url) { resolveImageUrl(url) }
    if (resolvedUrl == null) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center,
            content = fallback,
        )
        return
    }

    SubcomposeAsyncImage(
        model = resolvedUrl,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        loading = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SurfaceSkeleton),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        },
        error = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SurfaceSkeleton),
                contentAlignment = Alignment.Center,
            ) {
                fallback()
            }
        },
    )
}

/** Turns relative API image paths into absolute URLs; null when there is no image. */
private fun resolveImageUrl(url: String?): String? {
    val value = url?.trim().orEmpty()
    if (value.isEmpty()) return null
    return when {
        value.startsWith("http://") || value.startsWith("https://") -> value
        value.startsWith("content://") ||
            value.startsWith("file://") ||
            value.startsWith("android.resource://") ||
            value.startsWith("data:") -> value
        value.startsWith("/") -> ApiClient.BASE_URL.trimEnd('/') + value
        else -> ApiClient.BASE_URL + value
    }
}

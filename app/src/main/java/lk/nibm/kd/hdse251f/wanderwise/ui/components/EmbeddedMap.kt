package lk.nibm.kd.hdse251f.wanderwise.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import java.io.File

/** OpenRouteService API key — available for routing/geocoding features */
const val ORS_API_KEY =
    "eyJvcmciOiI1YjNjZTM1OTc4NTExMTAwMDFjZjYyNDgiLCJpZCI6ImIzODE5ZjU2NzU3ZDQ1YWZiOWE0OTZmOWVjZDYwYTQ1IiwiaCI6Im11cm11cjY0In0="

/**
 * Embeddable map using Leaflet inside a WebView.
 *
 * Writes the HTML to a local cache file and loads it via file:// URL
 * so the WebView can freely load external CDN scripts & tile images.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun EmbeddedMap(
    lat: Double,
    lng: Double,
    zoom: Int = 13,
    markerTitle: String = "Location",
    height: Dp = 220.dp,
    interactive: Boolean = false,
    onLocationPicked: ((Double, Double) -> Unit)? = null,
    showViewOnMapButton: Boolean = false
) {
    val context = LocalContext.current

    val safeTitle = remember(markerTitle) {
        markerTitle.replace("\\", "\\\\").replace("'", "\\'").replace("\"", "\\\"").replace("\n", " ")
    }

    // Write HTML to a cache file & get the file:// URL
    val fileUrl = remember(lat, lng, zoom, safeTitle, interactive, onLocationPicked != null) {
        val html = buildMapHtml(lat, lng, zoom, safeTitle, interactive, onLocationPicked != null)
        writeMapHtmlToCache(context, html)
    }

    Column {
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(16.dp)),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    settings.allowFileAccess = true
                    settings.allowContentAccess = true
                    @Suppress("DEPRECATION")
                    settings.allowFileAccessFromFileURLs = true
                    @Suppress("DEPRECATION")
                    settings.allowUniversalAccessFromFileURLs = true
                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                    setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)
                    setBackgroundColor(android.graphics.Color.parseColor("#e8e8e8"))

                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val url = request?.url?.toString() ?: return false
                            if (url.startsWith("wanderwise://pick") && onLocationPicked != null) {
                                val uri = Uri.parse(url)
                                val pickedLat = uri.getQueryParameter("lat")?.toDoubleOrNull()
                                val pickedLng = uri.getQueryParameter("lng")?.toDoubleOrNull()
                                if (pickedLat != null && pickedLng != null) {
                                    onLocationPicked(pickedLat, pickedLng)
                                }
                                return true
                            }
                            return false
                        }
                    }

                    // Load from file:// so external https CDN scripts work properly
                    loadUrl(fileUrl)
                }
            },
            update = { webView ->
                webView.evaluateJavascript(
                    """
                    if(typeof map !== 'undefined') {
                        map.setView([$lat, $lng], $zoom);
                        if(typeof marker !== 'undefined') {
                            marker.setLatLng([$lat, $lng]);
                            marker.setPopupContent('$safeTitle');
                        }
                        setTimeout(function(){ map.invalidateSize(); }, 200);
                    }
                    """.trimIndent(),
                    null
                )
            }
        )

        if (showViewOnMapButton) {
            Spacer(modifier = Modifier.height(8.dp))
            OpenGoogleMapsButton(
                lat = lat,
                lng = lng,
                label = markerTitle,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Button that opens the location in Google Maps (app or browser).
 */
@Composable
fun OpenGoogleMapsButton(
    lat: Double,
    lng: Double,
    label: String = "Location",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Button(
        onClick = {
            val browserIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lng")
            )
            context.startActivity(browserIntent)
        },
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            "View on Google Maps",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ── Private helpers ──

/** Write the map HTML to app cache and return the file:// URL */
private fun writeMapHtmlToCache(context: Context, html: String): String {
    val dir = File(context.cacheDir, "maps")
    if (!dir.exists()) dir.mkdirs()
    val file = File(dir, "map.html")
    file.writeText(html)
    return "file://${file.absolutePath}"
}

private fun buildMapHtml(
    lat: Double,
    lng: Double,
    zoom: Int,
    markerTitle: String,
    interactive: Boolean,
    pickable: Boolean
): String {
    val interactionJs = if (interactive) {
        "map.dragging.enable();map.touchZoom.enable();map.scrollWheelZoom.enable();map.doubleClickZoom.enable();"
    } else {
        "map.dragging.disable();map.touchZoom.disable();map.scrollWheelZoom.disable();map.doubleClickZoom.disable();map.boxZoom.disable();map.keyboard.disable();"
    }

    val clickHandler = if (pickable) """
        map.on('click', function(e) {
            var lat = e.latlng.lat.toFixed(4);
            var lng = e.latlng.lng.toFixed(4);
            if(marker) map.removeLayer(marker);
            marker = L.marker([lat, lng]).addTo(map).bindPopup('Selected: ' + lat + ', ' + lng).openPopup();
            window.location.href = 'wanderwise://pick?lat=' + lat + '&lng=' + lng;
        });
    """ else ""

    return """
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8"/>
<meta name="viewport" content="width=device-width,initial-scale=1.0,maximum-scale=1.0,user-scalable=no"/>
<link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"/>
<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
<style>
*{margin:0;padding:0;box-sizing:border-box;}
html,body{width:100%;height:100%;overflow:hidden;background:#e8e8e8;}
#map{width:100%;height:100%;position:absolute;top:0;left:0;}
.leaflet-control-attribution{font-size:9px !important;}
</style>
</head>
<body>
<div id="map"></div>
<script>
var map = L.map('map',{zoomControl:${interactive},attributionControl:true}).setView([$lat,$lng],$zoom);
L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png',{
    attribution:'&copy; <a href="https://www.openstreetmap.org/copyright">OSM</a> | <a href="https://openrouteservice.org/">ORS</a>',
    maxZoom:19
}).addTo(map);
var redIcon = L.icon({
    iconUrl:'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
    shadowUrl:'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
    iconSize:[25,41],iconAnchor:[12,41],popupAnchor:[1,-34],shadowSize:[41,41]
});
var marker = L.marker([$lat,$lng],{icon:redIcon}).addTo(map).bindPopup('$markerTitle');
$interactionJs
$clickHandler
setTimeout(function(){map.invalidateSize();},100);
setTimeout(function(){map.invalidateSize();},500);
setTimeout(function(){map.invalidateSize();},1500);
</script>
</body>
</html>
    """.trimIndent()
}

package com.maxrave.simpmusic.expect.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * "Play on HEOS device" button (Denon / Marantz receivers, HEOS speakers). Tapping it opens a
 * picker that discovers HEOS players on the local network and hands the queue to the chosen
 * one; while a device is active the same sheet offers to bring playback back to this device.
 *
 * Renders nothing on platforms without the HEOS integration (Desktop, for now).
 *
 * [tint] colours the icon — callers flip it to signal an active remote session.
 */
@Composable
expect fun PlatformRemoteDeviceButton(
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
)

/**
 * Whether [PlatformRemoteDeviceButton] would actually render anything. Layouts that give the
 * button its own container must hide the container too when this is false.
 */
expect fun isPlatformRemoteDeviceAvailable(): Boolean

/** A HEOS or DLNA device on the network playback can be handed to. [isConnected] while playback is on it. */
@Immutable
data class RemoteOutputDevice(
    val id: String,
    val name: String,
    /** Protocol label for the status line: "HEOS" or "DLNA". */
    val protocol: String,
    val isConnected: Boolean,
)

/** The network devices found, plus the two things a picker does with them — the shape [CastReceivers] has. */
@Stable
class RemoteDevices(
    val devices: List<RemoteOutputDevice>,
    val isSearching: Boolean,
    val connect: (id: String) -> Unit,
    val disconnect: () -> Unit,
    /** False where the integration is not built or not yet registered: the sheet then draws no section at all. */
    val isAvailable: Boolean = true,
    /** The last discovery or connection error, so an empty list can say why. */
    val error: String? = null,
    val rescan: () -> Unit = {},
    /**
     * Android 17+ blocks the local network per app, and because the manifest declares
     * ACCESS_LOCAL_NETWORK the implicit grant never applies: SSDP and the receiver links are
     * silently dropped until the user allows it. True while that grant is missing.
     */
    val needsLocalNetworkPermission: Boolean = false,
    val requestLocalNetworkPermission: () -> Unit = {},
)

/**
 * HEOS / DLNA devices for the unified output sheet, scanned only while [discover] is true — i.e.
 * while the list is on screen. Always empty where the integration is not built (desktop).
 */
@Composable
expect fun rememberRemoteDevices(discover: Boolean): RemoteDevices

/**
 * Controls for the receiver a connected network device belongs to (Denon / Marantz over port 23:
 * surround program, master volume, mute, power). Draws nothing while no such link is live, and
 * nothing at all where the integration is not built (desktop).
 */
@Composable
expect fun PlatformRemoteReceiverControls(modifier: Modifier = Modifier)

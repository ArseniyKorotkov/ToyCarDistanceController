package by.arsy.toycardistancecontroller

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@Composable
fun DriveScreen(
    status: String,
    sendCommand: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        DriveButtonGroup(
            sendCommand = sendCommand,
            modifier = Modifier.weight(weight = 1f)
        )
        Spacer(Modifier.padding(8.dp))
        Text("Status: $status")
    }
}

@Composable
private fun DriveButtonGroup(
    sendCommand: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(space = 2.dp),
        modifier = modifier
            .fillMaxSize()
    ) {
        DriveButton(
            onPress = { sendCommand("left") },
            onRelease = { sendCommand("right") },
            description = "left",
            modifier = Modifier.weight(weight = 1f)
        )
        DriveButton(
            onPress = { sendCommand("right") },
            onRelease = { sendCommand("left") },
            description = "right",
            modifier = Modifier.weight(weight = 1f)
        )
        DriveButton(
            onPress = { sendCommand("go") },
            onRelease = { sendCommand("stop") },
            description = "go!",
            modifier = Modifier.weight(weight = 2f)
        )
    }
}

@Composable
private fun DriveButton(
    onPress: () -> Unit,
    onRelease: () -> Unit,
    description: String,
    modifier: Modifier = Modifier
) {
    var isPressed by rememberSaveable { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
    )

    val containerColor by animateColorAsState(
        targetValue =
            if (isPressed) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.primary
    )

    Box(
        modifier = modifier
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .clip(shape = MaterialTheme.shapes.large)
            .fillMaxHeight()
            .background(color = containerColor)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    isPressed = true
                    onPress()

                    waitForUpOrCancellation()
                    isPressed = false
                    onRelease()
                }
            }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = description.uppercase(),
                fontSize = 32.sp
            )
        }
    }
}

@Preview(device = "spec:parent=pixel_5,orientation=landscape")
@Composable
private fun DriveScreenPreview() {
    DriveScreen(
        status = "ok",
        sendCommand = {}
    )
}
package dev.orgtd.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.orgtd.TaskUi
import dev.orgtd.projectPath
import kotlin.math.roundToInt

/**
 * 长按任务后打开：任务卡片可以拖到下面的分类上，也可以直接点分类。
 */
@Composable
fun TaskMoveDialog(
    task: TaskUi,
    destinations: List<Pair<Int?, String>>,
    onDismiss: () -> Unit,
    onMove: (Int?) -> Unit,
) {
    val strings = LocalStrings.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val width = constraints.maxWidth.toFloat()
            val height = constraints.maxHeight.toFloat()
            var cardOffset by remember(width, height) {
                mutableStateOf(Offset(width * 0.24f, height * 0.24f))
            }
            var cardSize by remember { mutableStateOf(IntSize.Zero) }
            var hover by remember { mutableIntStateOf(-1) }
            val chipBounds = remember { mutableStateMapOf<Int, Rect>() }
            val density = LocalDensity.current

            fun centerOfCard(): Offset =
                cardOffset + Offset(cardSize.width / 2f, cardSize.height / 2f)

            fun hitTest(): Int =
                chipBounds.entries.firstOrNull { it.value.contains(centerOfCard()) }?.key ?: -1

            Text(
                text = strings.dragToMoveHint,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 72.dp)
                    .background(
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        RoundedCornerShape(10.dp),
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            // 分类面板
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 20.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.moveToList, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text(strings.cancel) }
                }
                Spacer(Modifier.height(4.dp))
                var index = 0
                destinations.chunked(2).forEach { chunk ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        chunk.forEach { (line, label) ->
                            val chipIndex = index++
                            FilterChip(
                                selected = hover == chipIndex,
                                onClick = { onMove(line) },
                                label = { Text(label) },
                                modifier = Modifier
                                    .weight(1f)
                                    .onGloballyPositioned { coordinates ->
                                        chipBounds[chipIndex] = coordinates.boundsInRoot()
                                    },
                            )
                        }
                        if (chunk.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            // 被拖动的任务卡片（画在分类面板上面）
            Surface(
                modifier = Modifier
                    .offset { IntOffset(cardOffset.x.roundToInt(), cardOffset.y.roundToInt()) }
                    .width(with(density) { 280.dp })
                    .onGloballyPositioned { cardSize = it.size }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { hover = -1 },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                cardOffset += dragAmount
                                hover = hitTest()
                            },
                            onDragEnd = {
                                val target = hitTest()
                                hover = -1
                                if (target >= 0) {
                                    onMove(destinations[target].first)
                                }
                            },
                            onDragCancel = { hover = -1 },
                        )
                    },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(task.title, style = MaterialTheme.typography.titleMedium)
                    task.projectPath()?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

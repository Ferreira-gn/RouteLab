package org.ferreiragn.routelab.presentation.components
import org.ferreiragn.routelab.presentation.state.*

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import org.ferreiragn.routelab.domain.graph.StreetEdgeKind
import org.ferreiragn.routelab.domain.graph.StreetNodeKind

@Composable
fun CityMap(state: RouteLabState, onEvent: (RouteLabEvent) -> Unit, modifier: Modifier = Modifier) {
    val nodeById = state.nodes.associateBy { it.id }
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp))
            .border(1.dp, Color(0x66839BA0), RoundedCornerShape(28.dp))
            .pointerInput(state.selectedAlerts) {
            detectTapGestures { position ->
                val nearest = state.nodes.filter { it.selectableAlert }.minByOrNull { node ->
                    val point = Offset(size.width * node.x, size.height * node.y)
                    (point - position).getDistance()
                }
                if (nearest != null) {
                    val point = Offset(size.width * nearest.x, size.height * nearest.y)
                    if ((point - position).getDistance() < 28.dp.toPx()) onEvent(RouteLabEvent.ToggleAlert(nearest.id))
                }
            }
        },
    ) {
        val referenceGraph = state.activeMap != MapOption.SYNTHETIC_MANHATTAN
        drawRect(if (referenceGraph) Color(0xFFF9FAFC) else Color(0xFFE8EEF0))
        if (!referenceGraph) {
            drawUrbanZones()
            drawWaterways()
            drawParks()
        }

        state.edges.forEach { edge ->
            val from = nodeById.getValue(edge.from)
            val to = nodeById.getValue(edge.to)
            drawLine(
                when {
                    referenceGraph && state.activeMap == MapOption.FIVE_POINTS -> Color(0xFF4B5563)
                    referenceGraph -> Color(0xFF7A9CC6)
                    edge.kind == StreetEdgeKind.AVENUE -> Color(0xFF879AA2)
                    else -> Color(0xFFB8C4C9)
                },
                Offset(size.width * from.x, size.height * from.y),
                Offset(size.width * to.x, size.height * to.y),
                strokeWidth = if (referenceGraph) 2.5f else if (edge.kind == StreetEdgeKind.AVENUE) 5f else 2.5f,
                cap = StrokeCap.Round,
            )
        }
        state.roadPath.zipWithNext().forEach { (fromId, toId) ->
            val from = nodeById.getValue(fromId)
            val to = nodeById.getValue(toId)
            drawLine(
                Color(0xFFD94835),
                Offset(size.width * from.x, size.height * from.y),
                Offset(size.width * to.x, size.height * to.y),
                strokeWidth = 8f,
                cap = StrokeCap.Round,
            )
        }
        state.roadPath.zipWithNext().forEachIndexed { index, (fromId, toId) ->
            if (index % 2 == 0) drawDirectionArrow(nodeById.getValue(fromId), nodeById.getValue(toId))
        }
        state.nodes.forEach { node ->
            val point = Offset(size.width * node.x, size.height * node.y)
            val color = when {
                node.kind == StreetNodeKind.BASE -> Color(0xFF143E59)
                node.id in state.selectedAlerts -> Color(0xFFE04B3F)
                referenceGraph -> Color(0xFF28588A)
                node.kind == StreetNodeKind.ALERT -> Color(0xFF8D3E55)
                else -> Color(0xFF5C7680)
            }
            val radius = when (node.kind) {
                StreetNodeKind.BASE -> if (referenceGraph) 13f else 14f
                StreetNodeKind.ALERT -> if (referenceGraph) 11.5f else 10.5f
                StreetNodeKind.INTERSECTION -> 8f
            }
            if (node.id in state.selectedAlerts) drawCircle(Color(0x55E04B3F), radius + 6f, point)
            if (node.kind == StreetNodeKind.BASE) drawBaseMarker(point)
            else {
                if (referenceGraph) {
                    drawCircle(Color.White, radius + 2f, point)
                    drawCircle(color, radius, point, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))
                } else {
                    drawCircle(color, radius, point)
                    if (node.kind != StreetNodeKind.INTERSECTION) drawCircle(Color(0xFFEFF6F5), radius / 2.4f, point)
                }
            }
        }
    }
}
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawDirectionArrow(
    from: org.ferreiragn.routelab.domain.graph.StreetNode,
    to: org.ferreiragn.routelab.domain.graph.StreetNode,
) {
    val start = Offset(size.width * from.x, size.height * from.y)
    val end = Offset(size.width * to.x, size.height * to.y)
    val vector = end - start
    val length = vector.getDistance().coerceAtLeast(1f)
    val direction = vector / length
    val perpendicular = Offset(-direction.y, direction.x)
    val center = start + vector * .58f
    val tip = center + direction * 10f
    val left = center - direction * 7f + perpendicular * 5f
    val right = center - direction * 7f - perpendicular * 5f
    drawPath(
        Path().apply {
            moveTo(tip.x, tip.y)
            lineTo(left.x, left.y)
            lineTo(right.x, right.y)
            close()
        },
        Color(0xFFF8D6C1),
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBaseMarker(center: Offset) {
    drawCircle(Color(0xFF143E59), 17f, center)
    drawCircle(Color(0xFFFFC857), 14f, center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f))
    val roof = Path().apply {
        moveTo(center.x, center.y - 9f)
        lineTo(center.x + 9f, center.y)
        lineTo(center.x, center.y + 9f)
        lineTo(center.x - 9f, center.y)
        close()
    }
    drawPath(roof, Color(0xFFFFC857))
    drawCircle(Color(0xFF143E59), 3.5f, center)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawUrbanZones() {
    drawRoundRect(Color(0x223A7182), topLeft = Offset(size.width * .04f, size.height * .04f), size = androidx.compose.ui.geometry.Size(size.width * .35f, size.height * .29f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(28f))
    drawRoundRect(Color(0x226D7D55), topLeft = Offset(size.width * .40f, size.height * .05f), size = androidx.compose.ui.geometry.Size(size.width * .28f, size.height * .25f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(22f))
    drawRoundRect(Color(0x22B47A4C), topLeft = Offset(size.width * .07f, size.height * .49f), size = androidx.compose.ui.geometry.Size(size.width * .31f, size.height * .39f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(26f))
    drawRoundRect(Color(0x224B628C), topLeft = Offset(size.width * .43f, size.height * .53f), size = androidx.compose.ui.geometry.Size(size.width * .30f, size.height * .35f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(30f))
    drawRoundRect(Color(0x224E6C78), topLeft = Offset(size.width * .70f, size.height * .07f), size = androidx.compose.ui.geometry.Size(size.width * .17f, size.height * .18f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f))
    drawRoundRect(Color(0x22A66D54), topLeft = Offset(size.width * .03f, size.height * .35f), size = androidx.compose.ui.geometry.Size(size.width * .20f, size.height * .09f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f))
    drawRoundRect(Color(0x224A6C52), topLeft = Offset(size.width * .66f, size.height * .72f), size = androidx.compose.ui.geometry.Size(size.width * .21f, size.height * .16f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(24f))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWaterways() {
    val river = Path().apply {
        moveTo(size.width * .78f, 0f)
        cubicTo(size.width * .70f, size.height * .20f, size.width * .88f, size.height * .34f, size.width * .77f, size.height * .52f)
        cubicTo(size.width * .69f, size.height * .68f, size.width * .89f, size.height * .82f, size.width * .78f, size.height)
        lineTo(size.width, size.height)
        lineTo(size.width, 0f)
        close()
    }
    drawPath(river, Color(0xFFB8DCE0))
    val bay = Path().apply {
        moveTo(0f, size.height * .86f)
        cubicTo(size.width * .17f, size.height * .80f, size.width * .27f, size.height * .94f, size.width * .42f, size.height * .88f)
        lineTo(size.width * .50f, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(bay, Color(0xFFB8DCE0))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawParks() {
    drawRoundRect(Color(0x885C8C62), topLeft = Offset(size.width * .46f, size.height * .30f), size = androidx.compose.ui.geometry.Size(size.width * .17f, size.height * .12f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f))
    drawRoundRect(Color(0x886B9566), topLeft = Offset(size.width * .16f, size.height * .69f), size = androidx.compose.ui.geometry.Size(size.width * .14f, size.height * .13f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f))
    drawRoundRect(Color(0x885D8B68), topLeft = Offset(size.width * .73f, size.height * .43f), size = androidx.compose.ui.geometry.Size(size.width * .09f, size.height * .08f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f))
    drawRoundRect(Color(0x887E9D62), topLeft = Offset(size.width * .29f, size.height * .16f), size = androidx.compose.ui.geometry.Size(size.width * .08f, size.height * .06f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f))
}

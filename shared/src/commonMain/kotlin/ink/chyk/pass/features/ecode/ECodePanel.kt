package ink.chyk.pass.features.ecode

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tencent.tmm.kmmresource.compose.fontFamilyResource
import com.tencent.tmm.kmmresource.compose.painterResource
import ink.chyk.pass.resources.MR

@Composable
internal fun ECodePanel(
    state: ECodeUiState,
    onRefresh: () -> Unit,
    onShowFakeECode: () -> Unit,
    outline: Color,
    title: @Composable () -> Unit,
    description: @Composable (String) -> Unit,
    progress: @Composable () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        // 以手机宽度下的二维码尺寸为基准，避免在宽屏窗口继续放大。
        val minimumCodeSize = if (maxHeight < 420.dp) 120.dp else 210.dp
        val codeSize = minOf(maxWidth * 0.58f, maxHeight - 180.dp).coerceIn(minimumCodeSize, 220.dp)
        val logo = painterResource(if (isSystemInDarkTheme()) MR.images.logo_white else MR.images.logo_black)
        val logoHeight = 48.dp
        // 根据图片比例分配宽度，避免高 DPI 下 Fit 按图片的固有像素宽度缩小校徽。
        val logoWidth = (logoHeight * (logo.intrinsicSize.width / logo.intrinsicSize.height))
            .coerceAtMost((maxWidth - 112.dp).coerceAtLeast(0.dp))
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Image(
                    logo,
                    "Pass QR Code",
                    Modifier.size(width = logoWidth, height = logoHeight)
                        .clickable(onClick = onShowFakeECode),
                    contentScale = ContentScale.Fit,
                )
                Spacer(Modifier.width(16.dp))
                title()
            }
            Spacer(Modifier.height(32.dp))
            Box(
                Modifier.size(codeSize).border(1.dp, outline, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    state.hasCode -> state.matrix?.let { QrCodeDrawing(it, codeSize, onRefresh) }
                    // "加载中" 状态
                    state.loading -> progress()
                    // 断网
                    else -> Box(Modifier.matchParentSize().clickable(onClick = onRefresh), contentAlignment = Alignment.Center) {
                        Image(
                            painterResource(MR.images.no_internet),
                            "No Internet",
                            Modifier.size(48.dp),
                            contentScale = ContentScale.FillHeight,
                        )
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
            description(state.userDescription)
            description(state.timeDescription)
        }
    }
}

@Composable
private fun QrCodeDrawing(matrix: QrMatrix, codeSize: Dp, onClick: () -> Unit) {
    val primaryColor = Color(0xff006533)
    val backgroundColor = Color.White
    val customFont = fontFamilyResource(MR.fonts.iconfont.iconfont)
    Canvas(Modifier.size(codeSize).clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick)) {
        drawRect(backgroundColor)
        val cellWidth = size.width / matrix.width
        val cellHeight = size.height / matrix.height
        for (y in 0 until matrix.height) for (x in 0 until matrix.width) {
            if (matrix[x, y]) drawRect(
                primaryColor,
                topLeft = Offset(x * cellWidth, y * cellHeight),
                size = Size(cellWidth + 0.5f, cellHeight + 0.5f),
            )
        }
    }
    // 中间的点和背景图标
    val iconScale = codeSize.value / 210f
    BasicText("●", style = TextStyle(color = primaryColor, fontFamily = customFont, fontSize = 48.sp * iconScale))
    BasicText("\uE6BE", style = TextStyle(color = backgroundColor, fontFamily = customFont, fontSize = 32.sp * iconScale))
}

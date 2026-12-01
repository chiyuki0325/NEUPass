package ink.chyk.pass.features.courses.importer

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import com.tencent.tmm.kmmresource.compose.*
import ink.chyk.pass.components.MiuixPageTopBar
import ink.chyk.pass.components.*
import ink.chyk.pass.resources.*
import ink.chyk.pass.services.courses.*
import ink.chyk.pass.features.courses.CourseActionButton
import ink.chyk.pass.features.courses.CoursePanel
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle
import ink.chyk.pass.ui.platformScaffoldContentWindowInsets
import kotlinx.coroutines.*
import kotlin.time.Duration.Companion.milliseconds
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator as MiuixLinearProgressIndicator
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ImportCoursesScreen(
  viewModel: ImportCoursesViewModel,
  autoStart: Boolean,
  onClose: () -> Unit,
  onImported: () -> Unit,
) {
  // 课程表导入窗口

  LaunchedEffect(autoStart) {
    if (autoStart) viewModel.runImport(onImported)
  }

  val importing by viewModel.importing.collectAsState()
  val importCompleted by viewModel.importCompleted.collectAsState()
  val messages by viewModel.messages.collectAsState()
  val hasErrors by viewModel.hasErrors.collectAsState()

  // 渐显滚动日志组件
  var visibleCount by remember { mutableIntStateOf(0) }
  val listState = rememberLazyListState()
  LaunchedEffect(messages) {
    visibleCount = visibleCount.coerceAtMost(messages.size)
    while (visibleCount < messages.size) {
      visibleCount++
      delay(180.milliseconds)
    }
  }
  LaunchedEffect(visibleCount) {
    if (visibleCount > 0) listState.animateScrollToItem(0)
  }

  val state = ImportUiState(importing, importCompleted, hasErrors, messages.take(visibleCount))
  val onImport = { viewModel.runImport(onImported) }
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> ImportCoursesMaterialContent(state, listState, onClose, onImport)
    UiStyle.MIUIX -> ImportCoursesMiuixContent(state, listState, onClose, onImport)
  }
}

private data class ImportUiState(
  val importing: Boolean,
  val importCompleted: Boolean,
  val hasErrors: Boolean,
  val messages: List<CourseImportMessage>,
)

@Composable
private fun ImportCoursesMaterialContent(
  state: ImportUiState,
  listState: LazyListState,
  onClose: () -> Unit,
  onImport: () -> Unit,
) {
  Scaffold(contentWindowInsets = platformScaffoldContentWindowInsets()) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .padding(16.dp),
      contentAlignment = Alignment.Center
    ) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier
          .widthIn(max = 640.dp)
          .fillMaxWidth()
          .then(
            if (state.importing || state.importCompleted) Modifier.heightIn(max = 560.dp).fillMaxHeight(0.85f)
            else Modifier
          ),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
        ) {
          BackNavigationBar(
            onBack = onClose,
            title = stringResource(MR.strings.import_courses),
          )
          Spacer(modifier = Modifier.height(16.dp))
          if (state.importing || state.importCompleted) {
            ImportMessages(
              messages = state.messages,
              listState = listState,
              modifier = Modifier.weight(1f).fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
            Box(
              modifier = Modifier.fillMaxWidth().height(48.dp),
              contentAlignment = Alignment.Center,
            ) {
              if (state.importing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
              } else {
                Button(
                  onClick = onClose,
                  modifier = Modifier.fillMaxSize(),
                ) {
                  Text(stringResource(if (state.hasErrors) MR.strings.cancel else MR.strings.confirm))
                }
              }
            }
          } else {
            ImportContent(
              onClick = onImport,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ImportCoursesMiuixContent(
  state: ImportUiState,
  listState: LazyListState,
  onClose: () -> Unit,
  onImport: () -> Unit,
) {
  MiuixScaffold(
    contentWindowInsets = platformScaffoldContentWindowInsets(),
    topBar = {
      MiuixPageTopBar(
        title = stringResource(MR.strings.import_courses),
        onBack = onClose,
      )
    },
  ) { padding ->
    Box(
      Modifier.fillMaxSize().padding(padding).padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
      contentAlignment = Alignment.Center,
    ) {
      CoursePanel(
        Modifier.widthIn(max = 640.dp).fillMaxWidth().then(
          if (state.importing || state.importCompleted) Modifier.heightIn(max = 560.dp).fillMaxHeight(0.85f)
          else Modifier,
        ),
      ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
          if (state.importing || state.importCompleted) {
            ImportMessages(state.messages, listState, Modifier.weight(1f).fillMaxWidth())
            Spacer(Modifier.height(16.dp))
            if (state.importing) {
              MiuixLinearProgressIndicator(Modifier.fillMaxWidth())
            } else {
              CourseActionButton(
                stringResource(if (state.hasErrors) MR.strings.cancel else MR.strings.confirm),
                onClose,
                Modifier.fillMaxWidth(),
                primary = true,
              )
            }
          } else {
            ImportContent(onImport)
          }
        }
      }
    }
  }
}

@Composable
private fun ImportContent(
  onClick: () -> Unit
) {
  // 导入课表前的说明语
  val firstParagraph = stringResource(MR.strings.import_courses_content_1)
  val secondParagraph = buildAnnotatedString {
    append(stringResource(MR.strings.import_courses_content_2))
    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
      append(stringResource(MR.strings.import_courses_content_3))
    }
    append(stringResource(MR.strings.import_courses_content_4))
  }
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> {
      Text(firstParagraph)
      Text(secondParagraph)
    }
    UiStyle.MIUIX -> {
      MiuixText(firstParagraph)
      MiuixText(secondParagraph)
    }
  }

  Spacer(modifier = Modifier.height(16.dp))
  CourseActionButton(
    text = stringResource(MR.strings.confirm_import_courses),
    onClick = onClick,
    modifier = Modifier.fillMaxWidth(),
    primary = true,
  )
}

@Composable
private fun ImportMessages(
  messages: List<CourseImportMessage>,
  listState: LazyListState,
  modifier: Modifier = Modifier,
) {
  val isMiuix = LocalUiStyle.current == UiStyle.MIUIX
  val accent = if (isMiuix) MiuixTheme.colorScheme.primary else MaterialTheme.colorScheme.primary
  LazyColumn(
    state = listState,
    reverseLayout = true,
    verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.Bottom),
    contentPadding = PaddingValues(vertical = 8.dp),
    modifier = modifier,
  ) {
    items(
      count = messages.size,
      key = { index -> messages.lastIndex - index },
    ) { index ->
      val messageIndex = messages.lastIndex - index
      val message = messages[messageIndex]
      val visible = remember {
        MutableTransitionState(false).apply { targetState = true }
      }
      AnimatedVisibility(
        visibleState = visible,
        enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { height -> height },
        modifier = Modifier.animateItem(),
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(Modifier.width(8.dp)) {
            if (message.showBullet) {
              if (isMiuix) MiuixText("•", color = accent) else Text("•", color = accent)
            }
          }
          if (isMiuix) {
            MiuixText(message.text, style = MiuixTheme.textStyles.main, modifier = Modifier.weight(1f))
          } else {
            Text(
              text = message.text,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }
}

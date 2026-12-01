package ink.chyk.pass.features.courses.editor

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import com.tencent.tmm.kmmresource.compose.*
import com.tencent.tmm.kmmresource.resource.StringResource
import ink.chyk.pass.models.*
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme
import ink.chyk.pass.resources.*
import kotlinx.coroutines.*
import kotlin.math.roundToInt

@Composable
fun CourseEditScreen(
  viewModel: CourseEditViewModel,
  onBack: () -> Unit,
  onResult: (CourseEditResult) -> Unit = {},
) {
  val scrollState = rememberScrollState()
  val scope = rememberCoroutineScope()
  val saving by viewModel.saving.collectAsState()
  val title by viewModel.title.collectAsState()
  val courseKey by viewModel.courseKey.collectAsState()
  val genre by viewModel.courseGenre.collectAsState()
  val campus by viewModel.campus.collectAsState()
  val startTime by viewModel.startTime.collectAsState()
  val endTime by viewModel.endTime.collectAsState()

  val courseName by viewModel.courseName.collectAsState()
  val roomName by viewModel.location.collectAsState()
  val weeks by viewModel.weeks.collectAsState()
  val weekDayDelta by viewModel.dayOfWeek.collectAsState()
  val st by viewModel.startSection.collectAsState()
  val en by viewModel.endSection.collectAsState()
  val teacher by viewModel.teacher.collectAsState()
  val credit by viewModel.credit.collectAsState()
  val valueChanged by viewModel.valueChanged.collectAsState()

  val canSave by remember {
    derivedStateOf {
      valueChanged &&
          !courseName.isNullOrBlank() &&
          !roomName.isNullOrBlank() &&
          !teacher.isNullOrBlank() &&
          credit?.toDoubleOrNull() != null &&
          weeks != 0 &&
          weekDayDelta != null &&
          st in 1..12 &&
          en in 1..12 &&
          st <= en
    }
  }

  var showDeleteDialog by remember { mutableStateOf(false) }
  val state = CourseEditUiState(
    title = title,
    hasExistingCourse = courseKey != null,
    name = courseName.orEmpty(),
    location = roomName.orEmpty(),
    teacher = teacher.orEmpty(),
    credit = credit.orEmpty(),
    genre = genre ?: CourseGenre.OTHER,
    campus = campus,
    weeks = weeks,
    weekDayDelta = weekDayDelta,
    start = st,
    end = en,
    startTime = startTime,
    endTime = endTime,
    valueChanged = valueChanged,
    canSave = canSave,
    saving = saving,
  )
  val actions = CourseEditActions(
    onNameChange = viewModel::setCourseName,
    onRoomChange = viewModel::setRoomName,
    onTeacherChange = viewModel::setTeacher,
    onCreditChange = viewModel::setCredit,
    onCampusChange = viewModel::setCampus,
    onGenreChange = viewModel::setCourseGenre,
    onToggleWeek = viewModel::toggleWeek,
    onDayChange = viewModel::setWeekDayDelta,
    onSectionRangeChange = { range ->
      val startBoundary = range.start.roundToInt()
      val endBoundary = range.endInclusive.roundToInt()
      var newSt = startBoundary + 1
      var newEn = endBoundary
      if (newSt > newEn) {
        if (startBoundary != st - 1) {
          newSt = newEn
        } else {
          newEn = newSt
        }
      }
      if (newSt != st) viewModel.setSt(newSt)
      if (newEn != en) viewModel.setEn(newEn)
    },
    onBack = onBack,
    onShowDeleteDialog = { showDeleteDialog = true },
    onSave = {
      // 保存
      scope.launch {
        val result = viewModel.saveCourse()
        onResult(result)
        if (result == CourseEditResult.SAVED) onBack()
      }
    },
  )

  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> CourseEditMaterialContent(state, actions, scrollState)
    UiStyle.MIUIX -> CourseEditMiuixContent(state, actions, scrollState)
  }

  if (showDeleteDialog) {
    val onDismiss = { showDeleteDialog = false }
    val onDelete: () -> Unit = {
      scope.launch {
        val result = viewModel.deleteCourse()
        onResult(result)
        if (result == CourseEditResult.DELETED) onBack()
      }
      onDismiss()
    }
    when (LocalUiStyle.current) {
      UiStyle.MATERIAL3 -> DeleteCourseMaterialContent(onDismiss, onDelete)
      UiStyle.MIUIX -> DeleteCourseMiuixContent(onDismiss, onDelete)
    }
  }
}

internal data class CourseEditUiState(
  val title: StringResource,
  val hasExistingCourse: Boolean,
  val name: String,
  val location: String,
  val teacher: String,
  val credit: String,
  val genre: CourseGenre,
  val campus: Campus?,
  val weeks: Int,
  val weekDayDelta: Int?,
  val start: Int,
  val end: Int,
  val startTime: String?,
  val endTime: String?,
  val valueChanged: Boolean,
  val canSave: Boolean,
  val saving: Boolean,
)

internal data class CourseEditActions(
  val onNameChange: (String) -> Unit,
  val onRoomChange: (String) -> Unit,
  val onTeacherChange: (String) -> Unit,
  val onCreditChange: (String) -> Unit,
  val onCampusChange: (Campus?) -> Unit,
  val onGenreChange: (CourseGenre) -> Unit,
  val onToggleWeek: (Int) -> Unit,
  val onDayChange: (Int) -> Unit,
  val onSectionRangeChange: (ClosedFloatingPointRange<Float>) -> Unit,
  val onBack: () -> Unit,
  val onShowDeleteDialog: () -> Unit,
  val onSave: () -> Unit,
)

@Composable
private fun CourseEditMaterialContent(
  state: CourseEditUiState,
  actions: CourseEditActions,
  scrollState: ScrollState,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp)
  ) {
    EditHeader(state.title, state.valueChanged, actions.onBack)

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(scrollState)
    ) {
      // 基本信息卡片
      ItemGroup {
        CourseNameInput(state.name, actions.onNameChange)
        CourseGenreSelector(state.genre, actions.onGenreChange)
        RoomNameInput(state.location, actions.onRoomChange)
        TeacherInput(state.teacher, actions.onTeacherChange)
        CreditInput(state.credit, actions.onCreditChange)
        CampusSelector(state.campus, actions.onCampusChange)
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 时间信息卡片
      ItemGroup {
        WeekSelector(state.weeks, actions.onToggleWeek)
        Spacer(Modifier.height(4.dp))
        WeekDeltaSelector(state.weekDayDelta, actions.onDayChange)
      }

      Spacer(modifier = Modifier.height(16.dp))

      ItemGroup {
        StartEndTime(state.startTime, state.endTime)
        StartEndSelector(state.start, state.end, actions.onSectionRangeChange)
      }


      Spacer(modifier = Modifier.weight(1f))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        // 删除和保存按钮
        if (state.hasExistingCourse) {
          TextButton(
            enabled = !state.saving,
            onClick = actions.onShowDeleteDialog,
          ) {
            Text(stringResource(MR.strings.delete))
          }
          Spacer(modifier = Modifier.width(16.dp))
        }
        Button(
          onClick = actions.onSave,
          enabled = state.canSave && !state.saving
        ) {
          Text(stringResource(MR.strings.save))
        }
      }

    }

  }
}

@Composable
private fun DeleteCourseMaterialContent(
  onDismiss: () -> Unit,
  onDeleteConfirmed: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(MR.strings.delete_course)) },
    text = { Text(stringResource(MR.strings.delete_course_confirm)) },
    confirmButton = {
      TextButton(onClick = onDeleteConfirmed) {
        Text(stringResource(MR.strings.delete), color = Color.Red)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(MR.strings.cancel))
      }
    }
  )
}

@Composable
private fun ItemGroup(
  groupItems: @Composable ColumnScope.() -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
    ) {
      groupItems()
    }
  }
}

@Composable
private fun SmallText(
  text: String,
  modifier: Modifier = Modifier,
  fontFamily: FontFamily = FontFamily.Default,
) {
  if (LocalUiStyle.current == UiStyle.MIUIX) {
    MiuixText(
      text = text, modifier = modifier, style = MiuixTheme.textStyles.footnote1,
      color = MiuixTheme.colorScheme.onSurfaceVariantSummary, fontFamily = fontFamily,
    )
  } else {
    Text(
      text = text, modifier = modifier, style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant, fontFamily = fontFamily,
    )
  }
  Spacer(modifier = Modifier.height(8.dp))
}

@Composable
internal fun WeekSelector(weeks: Int, onToggleWeek: (Int) -> Unit) {
  // 课程周次选择器
  // 显示前 20 周，点击切换

  val weeksReadable = remember(weeks) {
    var result = ""
    var periodStart = -1
    var periodEnd = -1
    for (i in 1..20) {
      if (weeks and (1 shl (i - 1)) != 0) {
        if (periodStart == -1) {
          periodStart = i
          periodEnd = i
        } else {
          periodEnd = i
        }
      } else {
        if (periodStart != -1) {
          result += if (periodStart == periodEnd) {
            "$periodStart, "
          } else {
            "$periodStart-$periodEnd, "
          }
          periodStart = -1
          periodEnd = -1
        }
      }
    }
    if (periodStart != -1) {
      result += if (periodStart == periodEnd) {
        "$periodStart, "
      } else {
        "$periodStart-$periodEnd, "
      }
    }
    result.dropLast(2)
  }

  Row {
    SmallText(stringResource(MR.strings.course_weeks), Modifier.alignByBaseline())
    Spacer(Modifier.weight(1f))
    SmallText(weeksReadable, Modifier.alignByBaseline())
  }

  Spacer(modifier = Modifier.height(8.dp))

  for (i in 0..1) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      for (j in 1..10) {
        val k = i * 10 + j
        val selected = weeks and (1 shl (k - 1)) != 0
        EditDateTile(k.toString(), selected, Modifier.weight(1f), onClick = { onToggleWeek(k) })
      }
    }
  }
}

private fun weekDayName(i: Int): String {
  // 0 - 6: 周日 - 周六
  return when (i) {
    0 -> "日"
    1 -> "一"
    2 -> "二"
    3 -> "三"
    4 -> "四"
    5 -> "五"
    6 -> "六"
    else -> ""
  }
}

@Composable
internal fun WeekDeltaSelector(weekDayDelta: Int?, onDayChange: (Int) -> Unit) {
  // 选择周日到周六
  // 0 - 6: 周日 - 周六

  SmallText(stringResource(MR.strings.course_weekday))
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(4.dp)
  ) {
    for (i in 0..6) {
      val selected = weekDayDelta == i
      EditDateTile(weekDayName(i), selected, Modifier.weight(1f), weekday = i in 1..5, onClick = { onDayChange(i) })
    }
  }
}

@Composable
private fun EditDateTile(
  text: String,
  selected: Boolean,
  modifier: Modifier,
  weekday: Boolean = false,
  onClick: () -> Unit,
) {
  if (LocalUiStyle.current == UiStyle.MIUIX) {
    val colors = MiuixTheme.colorScheme
    Box(
      modifier.height(32.dp).clip(RoundedCornerShape(6.dp))
        .background(if (selected) colors.primary else colors.surfaceContainerHigh)
        .clickable(onClick = onClick),
      contentAlignment = Alignment.Center,
    ) {
      MiuixText(
        text = text,
        style = MiuixTheme.textStyles.footnote2,
        color = if (selected) colors.onPrimary else colors.onSurfaceContainerHigh,
      )
    }
  } else {
    Surface(
      modifier = modifier.height(32.dp).clip(RoundedCornerShape(4.dp)).clickable(onClick = onClick),
      shape = RoundedCornerShape(4.dp),
      color = when {
        selected -> MaterialTheme.colorScheme.primaryContainer
        weekday -> MaterialTheme.colorScheme.surfaceContainerHighest
        else -> MaterialTheme.colorScheme.surfaceVariant
      },
    ) {
      Box(contentAlignment = Alignment.Center) { SmallText(text) }
    }
  }
}

@Composable
private fun StartEndTime(startTime: String?, endTime: String?) {
  // 课程开始和结束时间显示
  // "08:00", "09:35"
  val timeFont = fontFamilyResource(MR.fonts.roboto_numeric.roboto_numeric)
  Row(
    modifier = Modifier.fillMaxWidth(),
  ) {
    SmallText(stringResource(MR.strings.course_start), Modifier.alignByBaseline())
    Spacer(Modifier.width(6.dp))
    SmallText(startTime ?: "--:--", Modifier.alignByBaseline(), fontFamily = timeFont)
    Spacer(Modifier.weight(1f))
    SmallText(endTime ?: "--:--", Modifier.alignByBaseline(), fontFamily = timeFont)
    Spacer(Modifier.width(6.dp))
    SmallText(stringResource(MR.strings.course_end), Modifier.alignByBaseline())
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StartEndSelector(st: Int, en: Int, onChange: (ClosedFloatingPointRange<Float>) -> Unit) {
  // 课程开始和结束节次选择器
  val startInteractionSource = remember { MutableInteractionSource() }
  val endInteractionSource = remember { MutableInteractionSource() }
  val colors = SliderDefaults.colors()

  Spacer(modifier = Modifier.height(8.dp))
  RangeSlider(
    value = (st - 1).toFloat()..en.toFloat(),
    onValueChange = onChange,
    modifier = Modifier.fillMaxWidth(),
    valueRange = 0f..12f,
    colors = colors,
    startInteractionSource = startInteractionSource,
    endInteractionSource = endInteractionSource,
    startThumb = {
      SliderDefaults.Thumb(
        interactionSource = startInteractionSource,
        colors = colors,
        thumbSize = DpSize(4.dp, 32.dp),
      )
    },
    endThumb = {
      SliderDefaults.Thumb(
        interactionSource = endInteractionSource,
        colors = colors,
        thumbSize = DpSize(4.dp, 32.dp),
      )
    },
    steps = 11,
  )
  SectionLabels(st, en)
  Spacer(modifier = Modifier.height(8.dp))
}

@Composable
internal fun SectionLabels(st: Int, en: Int, modifier: Modifier = Modifier) {
  val isMiuix = LocalUiStyle.current == UiStyle.MIUIX
  Row(modifier.fillMaxWidth()) {
    for (section in 1..12) {
      if (isMiuix) {
        MiuixText(
          text = section.toString(),
          modifier = Modifier.weight(1f),
          color = if (section in st..en) MiuixTheme.colorScheme.primary
          else MiuixTheme.colorScheme.onSurfaceVariantSummary,
          style = MiuixTheme.textStyles.footnote1,
          textAlign = TextAlign.Center,
        )
      } else {
        Text(
          text = section.toString(),
          modifier = Modifier.weight(1f),
          color = if (section in st..en) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurfaceVariant,
          style = MaterialTheme.typography.labelSmall,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
private fun CourseNameInput(courseName: String, onChange: (String) -> Unit) {
  // 课程名称输入框
  OutlinedTextField(
    value = courseName,
    onValueChange = onChange,
    label = { Text(stringResource(MR.strings.course_name)) },
    leadingIcon = {
      Icon(
        painter = painterResource(MR.images.ic_fluent_book_information_24_regular),
        contentDescription = "Course Name"
      )
    },
    modifier = Modifier
      .fillMaxWidth()
      .padding(bottom = 8.dp),
    singleLine = true,
  )
}

@Composable
private fun TeacherInput(teacher: String, onChange: (String) -> Unit) {
  // 授课教师输入框
  OutlinedTextField(
    value = teacher,
    onValueChange = onChange,
    label = { Text(stringResource(MR.strings.course_teacher)) },
    leadingIcon = {
      Icon(
        painter = painterResource(MR.images.ic_fluent_person_note_24_regular),
        contentDescription = "Teacher Name"
      )
    },
    modifier = Modifier
      .fillMaxWidth()
      .padding(bottom = 8.dp),
    singleLine = true,
  )
}

@Composable
private fun CreditInput(credit: String, onChange: (String) -> Unit) {
  // 课程学分输入框
  OutlinedTextField(
    value = credit,
    onValueChange = onChange,
    label = { Text(stringResource(MR.strings.course_credit)) },
    leadingIcon = {
      Icon(
        painter = painterResource(MR.images.ic_fluent_ribbon_star_24_regular),
        contentDescription = "Course Credit"
      )
    },
    modifier = Modifier
      .fillMaxWidth()
      .padding(bottom = 8.dp),
    singleLine = true,
  )
}

@Composable
private fun RoomNameInput(roomName: String, onChange: (String) -> Unit) {
  // 课程地点输入框
  OutlinedTextField(
    value = roomName,
    onValueChange = onChange,
    label = { Text(stringResource(MR.strings.course_location)) },
    leadingIcon = {
      Icon(
        painter = painterResource(MR.images.ic_fluent_location_24_regular),
        contentDescription = "Room Name"
      )
    },
    modifier = Modifier
      .fillMaxWidth()
      .padding(bottom = 8.dp),
    singleLine = true,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CampusSelector(campus: Campus?, onChange: (Campus?) -> Unit) {
  // 选择校区
  // NANHU, HUNNAN, null

  var expanded by remember { mutableStateOf(false) }

  ExposedDropdownMenuBox(
    expanded = expanded,
    onExpandedChange = { expanded = !expanded },
    modifier = Modifier
      .fillMaxWidth()
      .padding(bottom = 8.dp)
  ) {
    OutlinedTextField(
      readOnly = true,
      value = when (campus) {
        null -> ""
        else -> campus.campusName + stringResource(MR.strings.campus)
      },
      onValueChange = {},
      label = { Text(stringResource(MR.strings.campus)) },
      leadingIcon = {
        Icon(
          painter = painterResource(MR.images.ic_fluent_building_home_24_regular),
          contentDescription = "Campus"
        )
      },
      trailingIcon = {
        ExposedDropdownMenuDefaults.TrailingIcon(
          expanded = expanded
        )
      },
      modifier = Modifier
        .menuAnchor(MenuAnchorType.PrimaryNotEditable, true)
        .fillMaxWidth(),
      singleLine = true,
    )
    ExposedDropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      modifier = Modifier
        .menuAnchor(MenuAnchorType.PrimaryNotEditable, true)
    ) {
      DropdownMenuItem(
        text = { Text(Campus.NANHU.campusName) },
        onClick = {
          onChange(Campus.NANHU)
          expanded = false
        }
      )
      DropdownMenuItem(
        text = { Text(Campus.HUNNAN.campusName) },
        onClick = {
          onChange(Campus.HUNNAN)
          expanded = false
        }
      )
      DropdownMenuItem(
        text = { Text(stringResource(MR.strings.unknown)) },
        onClick = {
          onChange(null)
          expanded = false
        }
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CourseGenreSelector(displayedGenre: CourseGenre, onChange: (CourseGenre) -> Unit) {
  // 选择课群

  var expanded by remember { mutableStateOf(false) }

  ExposedDropdownMenuBox(
    expanded = expanded,
    onExpandedChange = { expanded = !expanded },
    modifier = Modifier
      .fillMaxWidth()
      .padding(bottom = 8.dp)
  ) {
    OutlinedTextField(
      readOnly = true,
      value = displayedGenre.displayName,
      onValueChange = {},
      label = { Text(stringResource(MR.strings.course_icon)) },
      leadingIcon = {
        Icon(
          painter = painterResource(displayedGenre.iconResource),
          contentDescription = "Course Genre"
        )
      },
      trailingIcon = {
        ExposedDropdownMenuDefaults.TrailingIcon(
          expanded = expanded
        )
      },
      modifier = Modifier
        .menuAnchor(MenuAnchorType.PrimaryNotEditable, true)
        .fillMaxWidth(),
      singleLine = true,
    )
    ExposedDropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      modifier = Modifier
        .menuAnchor(MenuAnchorType.PrimaryNotEditable, true)
    ) {
      CourseGenre.entries.forEach {
        DropdownMenuItem(
          text = { Text(it.displayName) },
          leadingIcon = {
            Icon(
              painter = painterResource(it.iconResource),
              contentDescription = it.displayName
            )
          },
          onClick = {
            onChange(it)
            expanded = false
          }
        )
      }
    }
  }
}

@Composable
private fun EditHeader(title: StringResource, valueChanged: Boolean, onBack: () -> Unit) {
  // 顶部间距和标题

  // Spacer(modifier = Modifier.height(32.dp))
  // 间距放不下了。
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
    modifier = Modifier.absoluteOffset(x = (-16).dp)
  ) {
    IconButton(
      onClick = onBack,
      modifier = Modifier.size(48.dp),
    ) {
      Icon(
        painter = painterResource(MR.images.ic_fluent_chevron_left_20_filled),
        contentDescription = "Back",
      )
    }
    Text(
      text = stringResource(title),
      style = MaterialTheme.typography.headlineMedium,
    )
    if (valueChanged) {
      Text(
        " *",
        style = MaterialTheme.typography.headlineMedium,
      )
      Spacer(modifier = Modifier.weight(1f))
      Text(stringResource(MR.strings.remember_to_save))
    }
  }
  Spacer(modifier = Modifier.height(16.dp))
}

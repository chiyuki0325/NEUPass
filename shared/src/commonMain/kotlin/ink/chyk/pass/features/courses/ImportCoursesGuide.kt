package ink.chyk.pass.features.courses

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import com.tencent.tmm.kmmresource.compose.painterResource
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.resources.MR
import ink.chyk.pass.ui.LocalUiStyle
import ink.chyk.pass.ui.UiStyle

import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme


// 用户首次进入课程表时的引导页

@Composable
fun ImportCoursesGuide(onImportCourses: () -> Unit, modifier: Modifier = Modifier) {
  when (LocalUiStyle.current) {
    UiStyle.MATERIAL3 -> ImportCoursesGuideMaterialContent(onImportCourses, modifier)
    UiStyle.MIUIX -> ImportCoursesGuideMiuixContent(onImportCourses, modifier)
  }
}

@Composable
private fun ImportCoursesGuideMaterialContent(onImportCourses: () -> Unit, modifier: Modifier) {
  Box(
    modifier = modifier
      .fillMaxSize()
      .padding(16.dp),
    contentAlignment = Alignment.Center
  ) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(16.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            painter = painterResource(MR.images.ic_fluent_arrow_download_24_regular),
            contentDescription = "Import Courses",
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            stringResource(MR.strings.import_courses),
            style = MaterialTheme.typography.headlineMedium
          )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(stringResource(MR.strings.import_courses_splash_1))
        Text(stringResource(MR.strings.import_courses_splash_2))
        Spacer(modifier = Modifier.height(16.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.Center
        ) {
          ImportCoursesButton(onImportCourses)
        }
      }
    }
  }
}

@Composable
private fun ImportCoursesGuideMiuixContent(onImportCourses: () -> Unit, modifier: Modifier) {
  Box(modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
    CoursePanel(Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
      Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          MiuixIcon(painterResource(MR.images.ic_fluent_arrow_download_24_regular), contentDescription = null)
          MiuixText(stringResource(MR.strings.import_courses), style = MiuixTheme.textStyles.title2)
        }
        MiuixText(stringResource(MR.strings.import_courses_splash_1))
        MiuixText(stringResource(MR.strings.import_courses_splash_2))
        ImportCoursesButton(onImportCourses, Modifier.fillMaxWidth())
      }
    }
  }
}

@Composable
fun ImportCoursesButton(onImportCourses: () -> Unit, modifier: Modifier = Modifier) {
  CourseActionButton(
    stringResource(MR.strings.import_courses),
    onImportCourses,
    modifier,
    primary = true,
  )
}

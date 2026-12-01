package ink.chyk.pass.features.apps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.LoadingState
import ink.chyk.pass.api.ecard.ECardBankRecord
import ink.chyk.pass.resources.MR
import ink.chyk.pass.utils.DateTimeUtils
import kotlinx.datetime.format

@Composable
internal fun ECardCard(components: AppsComponents, manager: ECardManager, onOpen: () -> Unit) {
  val loadingState by manager.loadingState.collectAsState()
  val records by manager.records.collectAsState()
  LaunchedEffect(manager) { manager.init() }
  val subtitle = stringResource(
    if (loadingState == LoadingState.FAILED) MR.strings.ecard_records_failed
    else MR.strings.ecard_records_description
  )

  components.ECardSummary(
    subtitle = subtitle,
    loading = loadingState == LoadingState.LOADING || loadingState == LoadingState.PARTIAL_SUCCESS,
    onOpen = onOpen,
    details = if (records.isNotEmpty() || loadingState == LoadingState.SUCCESS) {
      { ECardRecentRecords(components, records) }
    } else null,
  )
}

@Composable
private fun ECardRecentRecords(components: AppsComponents, records: List<ECardBankRecord>) {
  if (records.isEmpty()) {
    components.DetailsText(stringResource(MR.strings.ecard_records_empty))
    return
  }
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    ECardRecentRow(
      components = components,
      merchant = stringResource(MR.strings.ecard_records_machine),
      time = stringResource(MR.strings.ecard_records_time),
      amount = stringResource(MR.strings.ecard_records_amount),
      color = components.detailsColor(secondary = true),
    )
    records.forEach { record ->
      ECardRecentRow(
        components = components,
        merchant = record.machine.ifBlank { "—" },
        time = "${record.time.date.toString().substring(5).replace('-', '/')} ${record.time.time.format(DateTimeUtils.timeMinutesFormat)}",
        amount = if ("圈存划账成功" in record.description) "+${record.amount}" else record.amount,
        color = components.detailsColor(),
      )
    }
  }
}

@Composable
private fun ECardRecentRow(
  components: AppsComponents,
  merchant: String,
  time: String,
  amount: String,
  color: Color,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    components.DetailsText(
      text = merchant,
      color = color,
      fontSize = 15.sp,
      lineHeight = 18.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f).alignByBaseline(),
    )
    listOf(time, amount).forEachIndexed { index, value ->
      components.DetailsText(
        text = value,
        color = color,
        fontSize = 15.sp,
        lineHeight = 18.sp,
        textAlign = TextAlign.End,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.width(if (index == 0) 108.dp else 80.dp).alignByBaseline(),
      )
    }
  }
}

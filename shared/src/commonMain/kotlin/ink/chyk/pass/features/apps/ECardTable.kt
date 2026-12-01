package ink.chyk.pass.features.apps

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tencent.tmm.kmmresource.compose.stringResource
import ink.chyk.pass.api.ecard.ECardBankRecord
import ink.chyk.pass.resources.MR
import ink.chyk.pass.utils.DateTimeUtils
import kotlinx.datetime.format

@Composable
internal fun ECardTableContainer(
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  Column(modifier.fillMaxWidth(), content = content)
}

@Composable
internal fun ECardTableHeader(components: AppsComponents) {
  ECardTableRow(
    components = components,
    merchant = stringResource(MR.strings.ecard_records_machine),
    time = stringResource(MR.strings.ecard_records_time),
    amount = stringResource(MR.strings.ecard_records_amount),
    isHeader = true,
  )
}

@Composable
internal fun ECardTableRecord(components: AppsComponents, record: ECardBankRecord) {
  ECardTableRow(
    components = components,
    merchant = record.machine.ifBlank { "—" },
    time = "${record.time.date.toString().replace('-', '/')}\n${record.time.time.format(DateTimeUtils.timeMinutesFormat)}",
    amount = if ("圈存划账成功" in record.description) "+${record.amount}" else record.amount,
    description = record.description,
  )
}

@Composable
private fun ECardTableRow(
  components: AppsComponents,
  merchant: String,
  time: String,
  amount: String,
  description: String = "",
  isHeader: Boolean = false,
) {
  val color = components.detailsColor(secondary = isHeader)
  val secondaryColor = components.detailsColor(secondary = true)
  val fontWeight = if (isHeader) FontWeight.Medium else FontWeight.Normal
  val bodyStyle = components.tableTextStyle()
  val detailStyle = components.tableTextStyle(secondary = true)
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      components.DetailsText(
        merchant,
        style = bodyStyle,
        fontWeight = fontWeight,
        color = color,
      )
      if (description.isNotBlank()) {
        components.DetailsText(
          description,
          style = detailStyle,
          color = secondaryColor,
        )
      }
    }
    components.DetailsText(
      time,
      modifier = Modifier.width(88.dp),
      style = detailStyle,
      textAlign = TextAlign.Center,
      fontWeight = fontWeight,
      color = secondaryColor,
    )
    components.DetailsText(
      amount,
      modifier = Modifier.width(76.dp),
      style = bodyStyle,
      textAlign = TextAlign.End,
      fontWeight = if (isHeader) fontWeight else FontWeight.Medium,
      color = color,
    )
  }
  components.TableDivider()
}

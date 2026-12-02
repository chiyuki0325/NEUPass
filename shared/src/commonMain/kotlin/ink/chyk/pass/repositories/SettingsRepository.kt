package ink.chyk.pass.repositories

import com.ctrip.flight.mmkv.defaultMMKV
import ink.chyk.pass.ui.UiStyle
import ink.chyk.pass.utils.AppLog
import ink.chyk.pass.utils.ColorUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 用户设置统一入口。
 *
 * 设置项的 MMKV key、默认值和读写方式都集中在这里，
 * UI 与业务代码不再直接操作 MMKV。
 */
object SettingsRepository {
  internal val DEFAULT_THEME_COLOR = with(ColorUtils) {
    val argb = 0xFF204198.toInt()
    ThemeColorSelection(argb.toHSL()[0], argb)
  }

  private const val KEY_RAISE_ECODE_BRIGHTNESS = "ecode_raise_brightness"
  private const val KEY_CAMPUS_RUNNING_ALWAYS_DARK = "campus_running_always_dark"
  private const val KEY_REDACT_SENSITIVE_INFO = "redact_sensitive_info"
  private const val KEY_PRINT_RESPONSE_BODY = "print_response_body"
  private const val KEY_THEME_SEED_COLOR = "theme_seed_color"
  private const val KEY_THEME_HUE = "theme_hue"
  private const val KEY_USE_SYSTEM_DYNAMIC_COLOR = "use_system_dynamic_color"
  private const val KEY_UI_STYLE = "ui_style"

  private val mmkv by lazy { defaultMMKV() }
  private var loggingSettingsInitialized = false
  private val _redactSensitiveInfo by lazy {
    MutableStateFlow(mmkv.getBoolean(KEY_REDACT_SENSITIVE_INFO, false))
  }
  val redactSensitiveInfo get() = _redactSensitiveInfo.asStateFlow()
  private val _printResponseBody by lazy {
    MutableStateFlow(mmkv.getBoolean(KEY_PRINT_RESPONSE_BODY, false))
  }
  val printResponseBody get() = _printResponseBody.asStateFlow()
  private val _themeColor by lazy {
    val argb = mmkv.getInt(KEY_THEME_SEED_COLOR, DEFAULT_THEME_COLOR.argb)
    // 旧设置只有 RGB；新设置保留用户选的色相，即使 RGB 本身是无色的灰阶。
    val hue = with(ColorUtils) { mmkv.getFloat(KEY_THEME_HUE, argb.toHSL()[0]) }
    MutableStateFlow(ThemeColorSelection(hue, argb))
  }
  internal val themeColor get() = _themeColor.asStateFlow()
  private val _useSystemDynamicColor by lazy {
    MutableStateFlow(mmkv.getBoolean(KEY_USE_SYSTEM_DYNAMIC_COLOR, true))
  }
  val useSystemDynamicColor get() = _useSystemDynamicColor.asStateFlow()
  private val _uiStyle by lazy {
    val storedStyle = mmkv.getString(KEY_UI_STYLE)
    MutableStateFlow(UiStyle.entries.firstOrNull { it.id == storedStyle } ?: UiStyle.MATERIAL3)
  }
  val uiStyle get() = _uiStyle.asStateFlow()

  fun initializeLoggingSettings() {
    if (loggingSettingsInitialized) return
    AppLog.PRINT_RESPONSE_BODY = _printResponseBody.value
    loggingSettingsInitialized = true
  }

  fun setRedactSensitiveInfo(value: Boolean) {
    mmkv[KEY_REDACT_SENSITIVE_INFO] = value
    _redactSensitiveInfo.value = value
  }

  fun setPrintResponseBody(value: Boolean) {
    mmkv[KEY_PRINT_RESPONSE_BODY] = value
    _printResponseBody.value = value
  }

  internal fun setThemeHue(hue: Float) {
    val argb = with(ColorUtils) { _themeColor.value.argb.withHue(hue) }
    setThemeColor(ThemeColorSelection(hue, argb))
  }

  internal fun setThemeColor(value: ThemeColorSelection) {
    if (_themeColor.value == value) return
    mmkv[KEY_THEME_SEED_COLOR] = value.argb
    mmkv[KEY_THEME_HUE] = value.hue
    _themeColor.value = value
  }

  fun setUseSystemDynamicColor(value: Boolean) {
    mmkv[KEY_USE_SYSTEM_DYNAMIC_COLOR] = value
    _useSystemDynamicColor.value = value
  }

  fun setUiStyle(value: UiStyle) {
    mmkv[KEY_UI_STYLE] = value.id
    _uiStyle.value = value
  }

  /** 一码通页面是否主动调高屏幕亮度。 */
  var raiseECodeBrightness: Boolean
    get() = mmkv.getBoolean(KEY_RAISE_ECODE_BRIGHTNESS, false)
    set(value) {
      mmkv[KEY_RAISE_ECODE_BRIGHTNESS] = value
    }

  /** 校园跑页面是否始终使用深色模式。 */
  var campusRunningAlwaysDark: Boolean
    get() = mmkv.getBoolean(KEY_CAMPUS_RUNNING_ALWAYS_DARK, false)
    set(value) {
      mmkv[KEY_CAMPUS_RUNNING_ALWAYS_DARK] = value
    }
}

internal data class ThemeColorSelection(val hue: Float, val argb: Int)

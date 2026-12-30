package com.kokouliss.closetanything.core.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.kokouliss.closetanything.core.ui.R

/** Material Symbols (outlined) shipped as vector drawables in this module. */
object AppIcons {
    val Add = R.drawable.core_ui_ic_add
    val Alarm = R.drawable.core_ui_ic_alarm
    val Box = R.drawable.core_ui_ic_inventory_2
    val ArrowBack = R.drawable.core_ui_ic_arrow_back
    val Camera = R.drawable.core_ui_ic_photo_camera
    val Check = R.drawable.core_ui_ic_check
    val Checklist = R.drawable.core_ui_ic_checklist
    val Close = R.drawable.core_ui_ic_close
    val CloudOff = R.drawable.core_ui_ic_cloud_off
    val ContentCopy = R.drawable.core_ui_ic_content_copy
    val Delete = R.drawable.core_ui_ic_delete
    val DeleteSweep = R.drawable.core_ui_ic_delete_sweep
    val DragHandle = R.drawable.core_ui_ic_drag_handle
    val Draw = R.drawable.core_ui_ic_draw
    val Edit = R.drawable.core_ui_ic_edit
    val Event = R.drawable.core_ui_ic_event
    val Gift = R.drawable.core_ui_ic_gift
    val Group = R.drawable.core_ui_ic_group
    val GroupAdd = R.drawable.core_ui_ic_group_add
    val History = R.drawable.core_ui_ic_history
    val Image = R.drawable.core_ui_ic_image
    val Link = R.drawable.core_ui_ic_link
    val Location = R.drawable.core_ui_ic_location_on
    val Logout = R.drawable.core_ui_ic_logout
    val Mail = R.drawable.core_ui_ic_mail
    val Map = R.drawable.core_ui_ic_map
    val Mic = R.drawable.core_ui_ic_mic
    val MoreVert = R.drawable.core_ui_ic_more_vert
    val Notifications = R.drawable.core_ui_ic_notifications
    val NotificationsOff = R.drawable.core_ui_ic_notifications_off
    val OpenInNew = R.drawable.core_ui_ic_open_in_new
    val PersonAdd = R.drawable.core_ui_ic_person_add
    val Play = R.drawable.core_ui_ic_play_arrow
    val QrCodeScanner = R.drawable.core_ui_ic_qr_code_scanner
    val Refresh = R.drawable.core_ui_ic_refresh
    val Remove = R.drawable.core_ui_ic_remove
    val Repeat = R.drawable.core_ui_ic_repeat
    val Restore = R.drawable.core_ui_ic_restore_from_trash
    val Search = R.drawable.core_ui_ic_search
    val Send = R.drawable.core_ui_ic_send
    val Settings = R.drawable.core_ui_ic_settings
    val Widgets = R.drawable.core_ui_ic_widgets
    val PictureAsPdf = R.drawable.core_ui_ic_picture_as_pdf
    val Share = R.drawable.core_ui_ic_share
    val ShoppingCart = R.drawable.core_ui_ic_shopping_cart
    val Stop = R.drawable.core_ui_ic_stop
    val Undo = R.drawable.core_ui_ic_undo
    val Archive = R.drawable.core_ui_ic_archive
    val ArrowDropDown = R.drawable.core_ui_ic_arrow_drop_down
    val BugReport = R.drawable.core_ui_ic_bug_report
    val Calendar = R.drawable.core_ui_ic_calendar_month
    val CheckCircle = R.drawable.core_ui_ic_check_circle
    val ChevronRight = R.drawable.core_ui_ic_chevron_right
    val Circle = R.drawable.core_ui_ic_radio_button_unchecked
    val Download = R.drawable.core_ui_ic_download
    val Flight = R.drawable.core_ui_ic_flight
    val GridView = R.drawable.core_ui_ic_grid_view
    val Help = R.drawable.core_ui_ic_help
    val Home = R.drawable.core_ui_ic_home
    val Info = R.drawable.core_ui_ic_info
    val Lightbulb = R.drawable.core_ui_ic_lightbulb
    val NewReleases = R.drawable.core_ui_ic_new_releases
    val Person = R.drawable.core_ui_ic_person
    val Policy = R.drawable.core_ui_ic_policy
    val Label = R.drawable.core_ui_ic_label
    val Print = R.drawable.core_ui_ic_print
    val Sort = R.drawable.core_ui_ic_sort
    val Star = R.drawable.core_ui_ic_star
    val SwapHoriz = R.drawable.core_ui_ic_swap_horiz
    val Unarchive = R.drawable.core_ui_ic_unarchive
    val Visibility = R.drawable.core_ui_ic_visibility
    val VisibilityOff = R.drawable.core_ui_ic_visibility_off
}

/** Pass null as [contentDescription] only when the icon sits next to text that says the same. */
@Composable
fun AppIcon(
    @DrawableRes icon: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    Icon(painter = painterResource(icon), contentDescription = contentDescription, modifier = modifier, tint = tint)
}

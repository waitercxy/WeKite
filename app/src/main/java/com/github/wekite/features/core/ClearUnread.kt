package com.github.wekite.features.items.chat

import android.content.res.Resources
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import com.github.wekite.features.api.core.WeConversationApi
import com.github.wekite.features.api.ui.WeHomeScreenPopupMenuApi
import com.github.wekite.features.core.Feature
import com.github.wekite.features.core.SwitchFeature
import com.github.wekite.utils.HookParam
import com.github.wekite.utils.WeLogger
import com.github.wekite.utils.android.showToast

@Feature(name = "清除未读", categories = ["聊天"], description = "在首页右上角 + 菜单中添加“清除未读”, 一键将所有会话标为已读")
object ClearUnread : SwitchFeature(), WeHomeScreenPopupMenuApi.IMenuItemsProvider {

    private const val TAG = "ClearUnread"
    // 图标的假资源 ID = MENU_ID + 文字哈希, 结果必须是正数
    private const val MENU_ID = 0x10000001

    // 文字由微信原生菜单项渲染, 字号与上面几项一致
    override fun getMenuItems(param: HookParam) = listOf(
        WeHomeScreenPopupMenuApi.MenuItem(MENU_ID, "清除未读", CheckIcon()) { clearAll() }
    )

    override fun onEnable() = WeHomeScreenPopupMenuApi.addProvider(this)

    override fun onDisable() = WeHomeScreenPopupMenuApi.removeProvider(this)

    private fun clearAll() {
        try {
            WeConversationApi.markAllAsRead()
            showToast("已清除未读")
        } catch (ex: Exception) {
            WeLogger.e(TAG, "failed to mark all as read", ex)
            showToast("清除未读失败, 请查看日志")
        }
    }

    /** 白色圆圈加对勾, 与原生菜单图标风格接近 */
    private class CheckIcon : Drawable() {
        private val size = (24 * Resources.getSystem().displayMetrics.density).toInt()
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        override fun draw(canvas: Canvas) {
            val w = bounds.width().toFloat()
            val h = bounds.height().toFloat()
            val s = minOf(w, h)
            paint.strokeWidth = s * 0.08f
            canvas.save()
            canvas.translate(bounds.left + (w - s) / 2, bounds.top + (h - s) / 2)
            canvas.drawCircle(s / 2, s / 2, s * 0.42f, paint)
            canvas.drawPath(Path().apply {
                moveTo(s * 0.31f, s * 0.51f)
                lineTo(s * 0.45f, s * 0.64f)
                lineTo(s * 0.70f, s * 0.38f)
            }, paint)
            canvas.restore()
        }

        override fun getIntrinsicWidth() = size
        override fun getIntrinsicHeight() = size
        override fun setAlpha(alpha: Int) { paint.alpha = alpha }
        override fun setColorFilter(colorFilter: ColorFilter?) { paint.colorFilter = colorFilter }

        @Deprecated("Deprecated in Java")
        override fun getOpacity() = PixelFormat.TRANSLUCENT
    }
}

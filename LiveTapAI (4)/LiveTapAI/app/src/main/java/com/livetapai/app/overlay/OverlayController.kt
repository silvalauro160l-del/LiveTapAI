package com.livetapai.app.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.ViewTreeLifecycleOwner
import androidx.lifecycle.ViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.ViewTreeSavedStateRegistryOwner
import com.livetapai.app.session.SessionManager
import com.livetapai.app.session.SessionStatus
import com.livetapai.app.ui.OverlayContent
import com.livetapai.app.ui.theme.LiveTapTheme

/**
 * Janela flutuante (TYPE_APPLICATION_OVERLAY) com os controles da sessão.
 * Exige a permissão "Exibir sobre outros apps", concedida pelo usuário nas configurações do Android.
 */
class OverlayController(
    private val context: Context,
    private val onStop: () -> Unit,
) {
    private val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val owner = OverlayOwner()
    private var view: ComposeView? = null

    private val params = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
        PixelFormat.TRANSLUCENT,
    ).apply {
        gravity = Gravity.TOP or Gravity.START
        x = 24
        y = 220
    }

    fun show() {
        if (view != null) return
        owner.start()
        val v = ComposeView(context).apply {
            ViewTreeLifecycleOwner.set(this, owner)
            ViewTreeViewModelStoreOwner.set(this, owner)
            ViewTreeSavedStateRegistryOwner.set(this, owner)
            setContent {
                LiveTapTheme {
                    OverlayContent(
                        onToggle = {
                            if (SessionManager.state.value.status == SessionStatus.RUNNING) SessionManager.pause()
                            else SessionManager.resume()
                        },
                        onAction = { SessionManager.registerAction(1) },
                        onStop = onStop,
                        onDrag = { dx, dy -> move(dx, dy) },
                    )
                }
            }
        }
        wm.addView(v, params)
        view = v
    }

    private fun move(dx: Float, dy: Float) {
        val v = view ?: return
        params.x += dx.toInt()
        params.y += dy.toInt()
        runCatching { wm.updateViewLayout(v, params) }
    }

    fun hide() {
        view?.let { runCatching { wm.removeView(it) } }
        view = null
        owner.destroy()
    }
}

private class OverlayOwner : LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {
    private val registry = LifecycleRegistry(this)
    private val controller = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle get() = registry
    override val savedStateRegistry: SavedStateRegistry get() = controller.savedStateRegistry
    override val viewModelStore: ViewModelStore get() = store

    fun start() {
        controller.performAttach()
        controller.performRestore(null)
        registry.currentState = Lifecycle.State.RESUMED
    }

    fun destroy() {
        registry.currentState = Lifecycle.State.DESTROYED
        store.clear()
    }
}

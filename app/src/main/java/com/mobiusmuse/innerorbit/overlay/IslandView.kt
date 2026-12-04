package com.mobiusmuse.innerorbit.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Outline
import android.graphics.Typeface
import android.view.ViewOutlineProvider
import android.view.Gravity
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import com.mobiusmuse.innerorbit.R
import com.mobiusmuse.innerorbit.settings.IslandAppearance
import android.util.TypedValue
import android.view.HapticFeedbackConstants
import kotlin.math.max

/** One custom-drawn surface; native expanded text/button children stay inside its actual window. */
internal class IslandView(context: Context, initialContent: IslandContent) : FrameLayout(context) {
    private var hapticsEnabled = false
    fun setHaptics(enabled: Boolean) {
        hapticsEnabled = enabled
        isHapticFeedbackEnabled = enabled
        controls().forEach { it.isHapticFeedbackEnabled = enabled }
    }
    private fun feedback(long: Boolean = false) {
        if (hapticsEnabled) performHapticFeedback(if (long) HapticFeedbackConstants.LONG_PRESS else HapticFeedbackConstants.CLOCK_TICK)
    }
    private var appearance = IslandAppearance()
    fun setAppearance(value: IslandAppearance) {
        appearance = value.safe()
        controls().forEach {
            it.backgroundTintList = null
            it.background = GlassControlBackground.create(density, appearance.opacity)
        }
        refreshTypography()
    }
    private var thought = initialContent.shortText
    private val collectionText = TextView(context).apply {
        text = initialContent.collectionName
        setTextColor(Color.WHITE)
        textSize = 12f
    }
    private val affirmationText = TextView(context).apply {
        text = initialContent.text
        setTextColor(Color.WHITE)
        textSize = 16f
        setTypeface(typeface, Typeface.NORMAL)
        setPadding(0, dp(6), 0, dp(6))
    }

    override fun onInitializeAccessibilityNodeInfo(info: android.view.accessibility.AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        if (!stableExpanded && !inputBlocked) {
            info.className = Button::class.java.name
            info.addAction(android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction(
                android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK, "Expand thought"))
            info.addAction(android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction(
                android.view.accessibility.AccessibilityNodeInfo.ACTION_LONG_CLICK, "Open Workshop"))
        }
    }
    override fun performAccessibilityAction(action: Int, arguments: android.os.Bundle?): Boolean {
        if (!stableExpanded && !inputBlocked) when (action) {
            android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK -> return performClick()
            android.view.accessibility.AccessibilityNodeInfo.ACTION_LONG_CLICK -> return performLongClick()
        }
        return super.performAccessibilityAction(action, arguments)
    }

    val isGestureActive get() = gesture.state != IslandGesture.State.IDLE

    fun setContent(content: IslandContent) {
        thought = content.shortText
        collectionText.text = content.collectionName
        affirmationText.text = content.text
        contentDescription = if (stableExpanded) null else thought
        refreshTypography()
    }

    interface DragListener {
        fun onPress()
        fun onDrag(delta: IslandGesture.Delta)
        fun onRelease()
        fun onCancel()
    }

    var dragListener: DragListener? = null
    var onCollapse: (() -> Unit)? = null
    var onExpand: (() -> Unit)? = null
    var onNavigate: ((Int) -> Unit)? = null
    var onWorkshop: (() -> Unit)? = null
    private var pressedControl: Button? = null
    private var stableExpanded = false
    var inputBlocked = false
    private var reveal = 0f
    private var revealInitialized = false
    private var targetCardWidth = 0
    private var targetCardHeight = 0
    private val card = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(10), dp(14), dp(8))
        visibility = GONE
        addView(collectionText, LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        addView(affirmationText, LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f))
    }
    private val collapseButton = Button(context).apply {
        setText(R.string.collapse_island)
        setTextColor(Color.WHITE)
        textSize = 14f
        gravity = Gravity.CENTER
        minHeight = 0
        minimumHeight = 0
        setPadding(dp(8), 0, dp(8), 0)
        backgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(7, 26, 77))
        setOnClickListener { if (!inputBlocked) { feedback(); onCollapse?.invoke() } }
    }

    private val workshopButton = Button(context).apply {
        text = "Workshop"
        setTextColor(Color.WHITE)
        textSize = 14f
        minHeight = 0; minimumHeight = 0
        setPadding(dp(4), 0, dp(4), 0)
        backgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(7, 26, 77))
        setOnClickListener { if (!inputBlocked) { feedback(); onWorkshop?.invoke() } }
    }

    private fun navigationButton(label: String, direction: Int) = Button(context).apply {
        text = label; contentDescription = if (direction < 0) "Previous thought" else "Next thought"
        setTextColor(Color.WHITE); setPadding(0, 0, 0, 0)
        minWidth = 0; minimumWidth = 0; minHeight = 0; minimumHeight = 0
        backgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(7, 26, 77))
        setOnClickListener { if (!inputBlocked) { feedback(); onNavigate?.invoke(direction) } }
    }
    private val previousButton = navigationButton("‹", -1)
    private val nextButton = navigationButton("›", 1)
    private fun controls() = listOf(collapseButton, workshopButton, previousButton, nextButton)

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    fun collapsedSize(maxWidth: Int = Int.MAX_VALUE, maxHeight: Int = Int.MAX_VALUE): Pair<Int, Int> {
        val size = IslandSizing.collapsed(density, appearance.sizeScale, textPaint.measureText(thought), maxWidth, maxHeight)
        return size.width to size.height
    }

    fun expandedSize(maxWidth: Int, maxHeight: Int): Pair<Int, Int> {
        val size = IslandSurfaceGeometry.expandedSize(density * appearance.sizeScale, maxWidth, maxHeight)
        targetCardWidth = size.width
        targetCardHeight = size.height
        return targetCardWidth to targetCardHeight
    }

    fun renderReveal(fraction: Float, stableExpanded: Boolean) {
        val next = if (fraction.isFinite()) fraction.coerceIn(0f, 1f) else 0f
        if (revealInitialized && this.stableExpanded == stableExpanded && reveal == next) return
        revealInitialized = true
        this.stableExpanded = stableExpanded
        reveal = next
        card.visibility = if (reveal > 0f) VISIBLE else GONE
        card.alpha = IslandMotion.cardAlpha(reveal)
        card.importantForAccessibility = if (stableExpanded) IMPORTANT_FOR_ACCESSIBILITY_AUTO
            else IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        controls().forEach { it.isEnabled = stableExpanded }
        contentDescription = if (stableExpanded) null else thought
        importantForAccessibility = if (stableExpanded) IMPORTANT_FOR_ACCESSIBILITY_NO
            else IMPORTANT_FOR_ACCESSIBILITY_YES
        invalidateOutline()
        invalidate()
    }
    private val gesture = IslandGesture(
        ViewConfiguration.get(context).scaledTouchSlop.toFloat(),
        ViewConfiguration.getLongPressTimeout().toLong(),
        max(dp(32).toFloat(), ViewConfiguration.get(context).scaledTouchSlop * 3f),
    )
    private val armLongPress = Runnable { gesture.awaitLongPress() }

    // One classifier arbitrates the whole small surface, including the native button.
    // The button remains a native accessible click target; pointer taps call performClick.
    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_OUTSIDE) {
            cancelGesture()
            if (reveal > 0f || inputBlocked) onCollapse?.invoke()
            return true // WATCH_OUTSIDE_TOUCH observes one DOWN, not the underlying gesture.
        }
        if (inputBlocked) return true
        if (event.pointerCount > 1 || !event.rawX.isFinite() || !event.rawY.isFinite()) {
            cancelGesture()
            return true
        }
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                cancelGesture()
                pressedControl = controlAt(event.rawX, event.rawY)
                gesture.down(event.rawX, event.rawY, event.eventTime, stableExpanded, pressedControl != null)
                pressedControl?.isPressed = true
                dragListener?.onPress()
                postDelayed(armLongPress, ViewConfiguration.getTapTimeout().toLong())
            }
            MotionEvent.ACTION_MOVE -> {
                gesture.move(event.rawX, event.rawY)?.let {
                    removeCallbacks(armLongPress)
                    dragListener?.onDrag(it)
                }
                if (gesture.state == IslandGesture.State.DRAGGING || gesture.state == IslandGesture.State.SWIPING_DOWN) {
                    removeCallbacks(armLongPress)
                    pressedControl?.isPressed = false
                }
            }
            MotionEvent.ACTION_UP -> {
                removeCallbacks(armLongPress)
                gesture.move(event.rawX, event.rawY)?.let { dragListener?.onDrag(it) }
                val control = pressedControl
                control?.isPressed = false
                pressedControl = null
                val release = gesture.up(event.rawX, event.rawY, event.eventTime,
                    control != null && controlAt(event.rawX, event.rawY) === control)
                val target = when (control) {
                    previousButton -> IslandActionRouting.Control.PREVIOUS
                    nextButton -> IslandActionRouting.Control.NEXT
                    workshopButton -> IslandActionRouting.Control.WORKSHOP
                    collapseButton -> IslandActionRouting.Control.COLLAPSE
                    else -> IslandActionRouting.Control.NONE
                }
                val action = IslandActionRouting.resolve(release, stableExpanded, target)
                if (action == IslandActionRouting.Action.DRAG) dragListener?.onRelease()
                else {
                    dragListener?.onCancel() // Release bookkeeping without moving/saving.
                    when (action) {
                        IslandActionRouting.Action.PREVIOUS -> previousButton.performClick()
                        IslandActionRouting.Action.NEXT -> nextButton.performClick()
                        IslandActionRouting.Action.EXPAND -> performClick()
                        IslandActionRouting.Action.COLLAPSE -> if (target == IslandActionRouting.Control.COLLAPSE &&
                            release == IslandGesture.Release.COLLAPSE_CONTROL) collapseButton.performClick() else onCollapse?.invoke()
                        IslandActionRouting.Action.WORKSHOP -> if (stableExpanded) workshopButton.performClick() else performLongClick()
                        else -> Unit
                    }
                }
            }
            MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_POINTER_UP -> cancelGesture()
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        if (!inputBlocked && !stableExpanded) { feedback(); onExpand?.invoke() }
        return true
    }

    override fun performLongClick(): Boolean {
        if (inputBlocked || stableExpanded) return false
        super.performLongClick()
        feedback(long = true)
        onWorkshop?.invoke()
        return true
    }

    private val controlLocation = IntArray(2)
    private fun controlAt(rawX: Float, rawY: Float): Button? {
        if (!stableExpanded) return null
        return controls().firstOrNull { control ->
            control.getLocationOnScreen(controlLocation)
            control.isEnabled && rawX >= controlLocation[0] && rawX < controlLocation[0] + control.width &&
                rawY >= controlLocation[1] && rawY < controlLocation[1] + control.height
        }
    }

    fun cancelGesture() {
        pressedControl?.isPressed = false
        pressedControl = null
        removeCallbacks(armLongPress)
        val active = gesture.state != IslandGesture.State.IDLE
        gesture.cancel()
        if (active) dragListener?.onCancel()
    }

    override fun onDetachedFromWindow() {
        cancelGesture()
        super.onDetachedFromWindow()
    }

    private val controlMeasurePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glass = GlassMaterial(resources.displayMetrics.density)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
        typeface = IslandTypography.typeface(context)
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
    }
    private val density get() = resources.displayMetrics.density

    init {
        setWillNotDraw(false)
        clipToOutline = true
        outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(0, 0, view.width, view.height, cornerRadius())
            }
        }
        affirmationText.typeface = IslandTypography.typeface(context)
        affirmationText.includeFontPadding = false
        controls().forEach {
            it.minWidth = 0; it.minimumWidth = 0; it.setSingleLine(true)
            it.isAllCaps = false; it.includeFontPadding = false; it.letterSpacing = 0f
            it.stateListAnimator = null; it.elevation = 0f
            it.backgroundTintList = null
            it.background = GlassControlBackground.create(density, appearance.opacity)
        }
        val actions = LinearLayout(context).apply {
            addView(previousButton, LinearLayout.LayoutParams(dp(48), dp(48)))
            addView(nextButton, LinearLayout.LayoutParams(dp(48), dp(48)))
            addView(workshopButton, LinearLayout.LayoutParams(0, dp(48), 1f))
            addView(collapseButton, LinearLayout.LayoutParams(0, dp(48), 1f))
        }
        card.addView(actions, LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(48)))
        addView(card)
        renderReveal(0f, false)
        contentDescription = thought
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        // Input is confined to our tiny rectangular window; no keyboard focus.
        isClickable = true
        isLongClickable = true
        setHaptics(false)
        isFocusable = false
        refreshTypography()
    }

    fun refreshTypography() {
        fun pixels(base: Float) = IslandSizing.fontPixels(density, resources.displayMetrics.scaledDensity, appearance.fontScale, base)
        textPaint.textSize = pixels(13f)
        collectionText.setTextSize(TypedValue.COMPLEX_UNIT_PX, pixels(12f))
        affirmationText.setTextSize(TypedValue.COMPLEX_UNIT_PX, pixels(16f))
        collapseButton.setTextSize(TypedValue.COMPLEX_UNIT_PX, pixels(14f))
        workshopButton.setTextSize(TypedValue.COMPLEX_UNIT_PX, pixels(14f))
        previousButton.setTextSize(TypedValue.COMPLEX_UNIT_PX, pixels(20f))
        nextButton.setTextSize(TypedValue.COMPLEX_UNIT_PX, pixels(20f))
        requestLayout()
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val (desiredWidth, desiredHeight) = collapsedSize(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.getSize(heightMeasureSpec))
        setMeasuredDimension(resolveSize(desiredWidth, widthMeasureSpec), resolveSize(desiredHeight, heightMeasureSpec))
        card.measure(MeasureSpec.makeMeasureSpec(targetCardWidth.coerceAtLeast(1), MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(targetCardHeight.coerceAtLeast(1), MeasureSpec.EXACTLY))
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        card.layout(0, 0, targetCardWidth, targetCardHeight)
        controls().forEach { button ->
            val requested = IslandSizing.fontPixels(density, resources.displayMetrics.scaledDensity, appearance.fontScale,
                if (button === previousButton || button === nextButton) 20f else 14f)
            val measured = controlMeasurePaint.apply { textSize = requested; typeface = button.typeface }.measureText(button.text.toString())
            button.setTextSize(TypedValue.COMPLEX_UNIT_PX, IslandSizing.fittedFont(requested, measured,
                (button.width - button.paddingLeft - button.paddingRight).toFloat(), button.height.toFloat(), density))
        }
        if (changed) invalidateOutline()
    }

    private fun cornerRadius() = IslandMotion.radius(width, height, density, reveal)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val radius = cornerRadius()
        glass.draw(canvas, width, height, radius, appearance.opacity)
        textPaint.alpha = (IslandMotion.previewAlpha(reveal) * 255).toInt()
        val requested = textPaint.textSize
        val widthFit = IslandSizing.fittedFont(requested, textPaint.measureText(thought),
            (width - dp(24)).toFloat(), (height - dp(8)).toFloat(), density)
        textPaint.textSize = IslandTypography.fit(textPaint, widthFit, (height - dp(8)).toFloat(), density)
        val metrics = textPaint.fontMetrics
        canvas.drawText(thought, width / 2f, height / 2f - (metrics.ascent + metrics.descent) / 2, textPaint)
        textPaint.textSize = requested
    }
}

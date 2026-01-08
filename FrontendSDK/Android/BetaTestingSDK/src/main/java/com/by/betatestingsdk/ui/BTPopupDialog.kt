package com.by.betatestingsdk.ui

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.by.betatestingsdk.model.BTBetaInfo

/**
 * 默认弹窗对话框
 */
class BTPopupDialog(
    context: Context,
    private val betaInfo: BTBetaInfo,
    private val onAction: () -> Unit,
    private val onDismiss: () -> Unit
) : Dialog(context) {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        
        val contentView = createContentView()
        setContentView(contentView)
        
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        
        setCancelable(true)
        setCanceledOnTouchOutside(true)
        
        setOnDismissListener {
            onDismiss()
        }
    }
    
    private fun createContentView(): View {
        val context = context
        val density = context.resources.displayMetrics.density
        
        // 外层容器
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(
                (24 * density).toInt(),
                (24 * density).toInt(),
                (24 * density).toInt(),
                (24 * density).toInt()
            )
        }
        
        // 卡片背景
        val cardBackground = GradientDrawable().apply {
            setColor(Color.WHITE)
            cornerRadius = 16 * density
        }
        
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = cardBackground
            elevation = 8 * density
            setPadding(
                (24 * density).toInt(),
                (24 * density).toInt(),
                (24 * density).toInt(),
                (20 * density).toInt()
            )
        }
        
        // 图标
        val icon = ImageView(context).apply {
            setImageResource(android.R.drawable.btn_star_big_on)
            setColorFilter(Color.parseColor("#007AFF"))
            layoutParams = LinearLayout.LayoutParams(
                (60 * density).toInt(),
                (60 * density).toInt()
            ).apply {
                bottomMargin = (16 * density).toInt()
            }
        }
        card.addView(icon)
        
        // 标题
        val title = TextView(context).apply {
            text = betaInfo.title
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            setTextColor(Color.parseColor("#1A1A1A"))
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = (12 * density).toInt()
            }
        }
        card.addView(title)
        
        // 消息
        val message = TextView(context).apply {
            text = betaInfo.message
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            setTextColor(Color.parseColor("#666666"))
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = (24 * density).toInt()
            }
        }
        card.addView(message)
        
        // 操作按钮
        val actionButtonBackground = GradientDrawable().apply {
            setColor(Color.parseColor("#007AFF"))
            cornerRadius = 12 * density
        }
        
        val actionButton = Button(context).apply {
            text = betaInfo.buttonText
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            background = actionButtonBackground
            isAllCaps = false
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (50 * density).toInt()
            ).apply {
                bottomMargin = (12 * density).toInt()
            }
            setOnClickListener {
                dismiss()
                onAction()
            }
        }
        card.addView(actionButton)
        
        // 关闭按钮
        val closeButton = Button(context).apply {
            text = "稍后再说"
            setTextColor(Color.parseColor("#808080"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            background = null
            isAllCaps = false
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener {
                dismiss()
            }
        }
        card.addView(closeButton)
        
        container.addView(card, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            leftMargin = (8 * density).toInt()
            rightMargin = (8 * density).toInt()
        })
        
        return container
    }
}

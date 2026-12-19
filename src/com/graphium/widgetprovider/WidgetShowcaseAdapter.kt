package com.graphium.widgetprovider

import android.annotation.SuppressLint
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.graphium.widgetprovider.widget.PreviewAspect
import com.graphium.widgetprovider.widget.WidgetSpec
import com.graphium.widgetprovider.widget.clock.ClockAlarmHelper

class WidgetShowcaseAdapter(
    initialWidgets: List<WidgetSpec>,
    private val onAddClicked: (WidgetSpec) -> Unit,
) : RecyclerView.Adapter<WidgetShowcaseAdapter.WidgetViewHolder>() {

    private var widgets: List<WidgetSpec> = initialWidgets

    @SuppressLint("NotifyDataSetChanged")
    fun submitWidgets(newWidgets: List<WidgetSpec>) {
        widgets = newWidgets
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WidgetViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_widget_showcase, parent, false)
        return WidgetViewHolder(view)
    }

    override fun onBindViewHolder(holder: WidgetViewHolder, position: Int) {
        holder.bind(widgets[position], onAddClicked)
    }

    override fun getItemCount(): Int = widgets.size

    class WidgetViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val previewStage: FrameLayout = itemView.findViewById(R.id.preview_stage)
        private val previewHost: FrameLayout = itemView.findViewById(R.id.preview_host)
        private val futureTag: TextView = itemView.findViewById(R.id.widget_future_tag)
        private val titleText: TextView = itemView.findViewById(R.id.widget_title)
        private val sizeBadge: TextView = itemView.findViewById(R.id.widget_size_badge)
        private val descriptionText: TextView = itemView.findViewById(R.id.widget_description)
        private val addButton: MaterialButton = itemView.findViewById(R.id.btn_add_widget)

        fun bind(spec: WidgetSpec, onAddClicked: (WidgetSpec) -> Unit) {
            val context = itemView.context
            titleText.setText(spec.nameRes)
            sizeBadge.setText(spec.sizeBadgeRes)
            descriptionText.setText(spec.descriptionRes)
            futureTag.visibility = if (spec.isFutureLab) View.VISIBLE else View.GONE

            previewStage.setBackgroundResource(
                if (spec.useGlassBackdrop) R.drawable.bg_preview_stage_glass
                else R.drawable.bg_preview_stage
            )

            val density = context.resources.displayMetrics.density
            val params = when (spec.previewAspect) {
                PreviewAspect.SQUARE -> FrameLayout.LayoutParams(
                    (176 * density).toInt(),
                    (176 * density).toInt(),
                    Gravity.CENTER
                )
                PreviewAspect.CAPSULE -> FrameLayout.LayoutParams(
                    (168 * density).toInt(),
                    (198 * density).toInt(),
                    Gravity.CENTER
                )
                PreviewAspect.WIDE_COMPACT -> FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    (82 * density).toInt(),
                    Gravity.CENTER
                )
                PreviewAspect.WIDE_TALL -> FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    (152 * density).toInt(),
                    Gravity.CENTER
                )
            }
            previewHost.layoutParams = params
            previewHost.removeAllViews()
            val inflated = LayoutInflater.from(context).inflate(spec.previewLayoutRes, previewHost, true)

            // Bind the device's real next alarm into live gallery previews.
            inflated.findViewById<TextView>(R.id.clock_next_alarm)?.text =
                ClockAlarmHelper.getNextAlarmLabel(context)
            inflated.findViewById<TextView>(R.id.hud_next_alarm)?.text =
                ClockAlarmHelper.getHudAlarmLabel(context)
            inflated.findViewById<TextView>(R.id.alarm_next_time)?.text =
                ClockAlarmHelper.getNextAlarmLabel(context)

            addButton.setOnClickListener { onAddClicked(spec) }
        }
    }
}

package com.example.wellnessapp.fragments

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.example.wellnessapp.R
import com.example.wellnessapp.models.MoodEntry
import com.example.wellnessapp.utils.SharedPrefsHelper
import java.text.SimpleDateFormat
import java.util.*

class ChartFragment : Fragment(), OnChartValueSelectedListener {

    private lateinit var lineChart: LineChart
    private lateinit var sharedPrefsHelper: SharedPrefsHelper
    private lateinit var spinnerPeriod: Spinner
    private lateinit var tvChartTitle: TextView
    private lateinit var tvStats: TextView

    private val moodEntries = mutableListOf<Entry>()
    private val timeLabels = mutableListOf<String>()
    private val chartMoods = mutableListOf<MoodEntry>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_chart, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeViews(view)
        setupChart()
        setupPeriodSpinner()
        loadChartData(0) // Default to 7 days
    }

    private fun initializeViews(view: View) {
        sharedPrefsHelper = SharedPrefsHelper(requireContext())
        lineChart = view.findViewById(R.id.line_chart)
        spinnerPeriod = view.findViewById(R.id.spinner_period)
        tvChartTitle = view.findViewById(R.id.tv_chart_title)
        tvStats = view.findViewById(R.id.tv_stats)
    }

    private fun setupPeriodSpinner() {
        val periods = listOf("Last 7 Days", "Last 14 Days")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, periods)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPeriod.adapter = adapter

        spinnerPeriod.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                loadChartData(position)
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun setupChart() {
        lineChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            setDragEnabled(true)
            setScaleEnabled(true)
            setPinchZoom(true)
            setOnChartValueSelectedListener(this@ChartFragment)
            setDrawBorders(false)
            setDrawGridBackground(false)
            setViewPortOffsets(80f, 30f, 80f, 80f)

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(true)
                gridColor = Color.LTGRAY
                granularity = 1f
                setAvoidFirstLastClipping(true)
                textSize = 10f
                setLabelRotationAngle(-45f)
            }

            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = Color.LTGRAY
                textSize = 12f
                axisMinimum = 0f
                axisMaximum = 7f
                granularity = 1f
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        return when (value.toInt()) {
                            1 -> "Very Sad 😭"
                            2 -> "Sad 😢"
                            3 -> "Neutral 😐"
                            4 -> "Content 🙂"
                            5 -> "Happy 😊"
                            6 -> "Very Happy 😄"
                            else -> ""
                        }
                    }
                }
            }

            axisRight.isEnabled = false
            legend.isEnabled = false
        }
    }

    private fun loadChartData(periodIndex: Int) {
        val days = when (periodIndex) {
            0 -> 7
            1 -> 14
            2 -> 30
            else -> 7
        }

        val allMoods = sharedPrefsHelper.getMoods()
        val cutoffTime = System.currentTimeMillis() - (days * 24 * 60 * 60 * 1000L)
        val filteredMoods = allMoods
            .filter { it.timestamp >= cutoffTime }
            .sortedBy { it.timestamp }

        if (filteredMoods.isEmpty()) {
            showEmptyChart()
            return
        }

        prepareChartData(filteredMoods)
        displayChart()
        updateStats(filteredMoods)
    }

    private fun prepareChartData(moods: List<MoodEntry>) {
        moodEntries.clear()
        timeLabels.clear()
        chartMoods.clear()

        val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())

        moods.forEachIndexed { index, mood ->
            moodEntries.add(Entry(index.toFloat(), mood.intensity.toFloat()))
            timeLabels.add(dateFormat.format(Date(mood.timestamp)))
            chartMoods.add(mood)
        }
    }

    private fun displayChart() {
        val dataSet = LineDataSet(moodEntries, "Mood Intensity").apply {
            color = ContextCompat.getColor(requireContext(), R.color.chart_line)
            setCircleColor(ContextCompat.getColor(requireContext(), R.color.chart_circle))
            lineWidth = 3f
            circleRadius = 6f
            setDrawCircleHole(false)
            fillAlpha = 50
            setDrawFilled(true)
            fillColor = ContextCompat.getColor(requireContext(), R.color.chart_fill)
            mode = LineDataSet.Mode.CUBIC_BEZIER
            setDrawValues(false)
        }

        lineChart.xAxis.valueFormatter = IndexAxisValueFormatter(timeLabels)
        lineChart.data = LineData(dataSet)
        lineChart.animateXY(1000, 1000)
        lineChart.invalidate()
    }

    private fun showEmptyChart() {
        lineChart.data = null
        lineChart.invalidate()
        tvStats.text = "No mood data available for the selected period"
    }

    private fun updateStats(moods: List<MoodEntry>) {
        if (moods.isEmpty()) return

        val avgIntensity = moods.map { it.intensity }.average()
        val mostCommonMood = moods.groupBy { it.emoji }
            .maxByOrNull { it.value.size }?.key ?: ""

        val totalEntries = moods.size

        tvStats.text = """
            📊 Statistics:
            • Total entries: $totalEntries
            • Average mood: ${String.format("%.1f", avgIntensity)}/6
            • Most common: $mostCommonMood
        """.trimIndent()
    }

    override fun onValueSelected(e: Entry?, h: Highlight?) {
        e?.let { entry ->
            val index = entry.x.toInt()
            if (index in chartMoods.indices) {
                val mood = chartMoods[index]
                val dateTime = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
                    .format(Date(mood.timestamp))

                Toast.makeText(
                    requireContext(),
                    "${mood.emoji} ${mood.moodName}\n$dateTime\n${mood.note.ifEmpty { "No note" }}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onNothingSelected() {
        // Do nothing
    }

    override fun onResume() {
        super.onResume()
        loadChartData(spinnerPeriod.selectedItemPosition)
    }
}

package com.example.minotaur;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.example.minotaur.R;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.ArrayList;

public class StockActivity extends AppCompatActivity {

    private LineChart stockChart;
    private Button btn1D, btn5D, btn1M, btn1Y, btn5Y, btnMax;
    private TextView currentPrice, priceChange, openValue, highValue, lowValue, volumeValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_stock);

        // ✅ Toolbar setup
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Bind Views
        stockChart = findViewById(R.id.stockChart);
        btn1D = findViewById(R.id.btn1D);
        btn5D = findViewById(R.id.btn5D);
        btn1M = findViewById(R.id.btn1M);
        btn1Y = findViewById(R.id.btn1Y);
        btn5Y = findViewById(R.id.btn5Y);
        btnMax = findViewById(R.id.btnMax);

        currentPrice = findViewById(R.id.currentPrice);
        priceChange = findViewById(R.id.priceChange);
        openValue = findViewById(R.id.openValue);
        highValue = findViewById(R.id.highValue);
        lowValue = findViewById(R.id.lowValue);
        volumeValue = findViewById(R.id.volumeValue);

        // Chart setup
        setupChart();

        // Load default data
        loadChartData("1D");

        // Buttons
        btn1D.setOnClickListener(v -> loadChartData("1D"));
        btn5D.setOnClickListener(v -> loadChartData("5D"));
        btn1M.setOnClickListener(v -> loadChartData("1M"));
        btn1Y.setOnClickListener(v -> loadChartData("1Y"));
        btn5Y.setOnClickListener(v -> loadChartData("5Y"));
        btnMax.setOnClickListener(v -> loadChartData("Max"));
    }

    private void setupChart() {
        stockChart.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent));
        stockChart.setDrawGridBackground(false);
        stockChart.getDescription().setEnabled(false);
        stockChart.setNoDataText("No data yet");
        stockChart.setNoDataTextColor(ContextCompat.getColor(this, android.R.color.white));

        // X Axis
        XAxis xAxis = stockChart.getXAxis();
        xAxis.setDrawLabels(true);
        xAxis.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        xAxis.setTextSize(12f);
        xAxis.setDrawGridLines(true);
        xAxis.setDrawAxisLine(true);
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(6, true);

        // ✅ X-axis formatter
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.valueOf((int) value);
            }
        });

        // Y Axis
        YAxis leftAxis = stockChart.getAxisLeft();
        leftAxis.setDrawLabels(true);
        leftAxis.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        leftAxis.setTextSize(12f);
        leftAxis.setDrawGridLines(true);
        leftAxis.setDrawAxisLine(true);
        leftAxis.setGranularity(1f);

        // ✅ Y-axis formatter (currency ₹)
        leftAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return "₹" + (int) value;
            }
        });

        stockChart.getAxisRight().setEnabled(false);
    }

    private void loadChartData(String period) {
        ArrayList<Entry> entries = new ArrayList<>();
        int points = 0;

        switch (period) {
            case "1D": points = 8; break;
            case "5D": points = 20; break;
            case "1M": points = 30; break;
            case "1Y": points = 12; break;
            case "5Y": points = 60; break;
            case "Max": points = 120; break;
        }

        for (int i = 1; i <= points; i++) {
            float price = (float) (100 + Math.random() * 20);
            entries.add(new Entry(i, price));
        }

        LineDataSet dataSet = new LineDataSet(entries, "Stock Price " + period);
        dataSet.setColor(ContextCompat.getColor(this, R.color.teal_200));
        dataSet.setLineWidth(2f);
        dataSet.setDrawCircles(true);
        dataSet.setCircleRadius(3f);
        dataSet.setCircleColor(ContextCompat.getColor(this, R.color.teal_200));
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setDrawValues(true);
        dataSet.setValueTextColor(ContextCompat.getColor(this, android.R.color.white));
        dataSet.setValueTextSize(10f);

        LineData lineData = new LineData(dataSet);
        stockChart.setData(lineData);
        stockChart.animateX(800);
        stockChart.invalidate();

        // Dummy stats update
        currentPrice.setText("₹" + (100 + Math.random() * 20));
        priceChange.setText("+0.5 (0.5%)");
        openValue.setText("₹100.00");
        highValue.setText("₹105.00");
        lowValue.setText("₹95.00");
        volumeValue.setText("38.4K");
    }
}

package pl.marcinchwedczuk.fx98.browser.samples.charts;

import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;

import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.categorySeries;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.numberAxis;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.page;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.quarterAxis;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.still;

public class BarChartSample implements ComponentSample {
    @Override
    public String name() {
        return "BarChart";
    }

    @Override
    public Node createPreview() {
        return page(name(), BarChart.class,
                "Bars use .chart-bar with .series0, .series1... and .default-color0... classes.",
                BarChartSample::chart);
    }

    private static BarChart<String, Number> chart() {
        BarChart<String, Number> chart = still(new BarChart<>(quarterAxis(), numberAxis("Units sold")), "Sales");
        chart.getData().addAll(categorySeries());
        return chart;
    }
}

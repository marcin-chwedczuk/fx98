package pl.marcinchwedczuk.fx98.browser.samples.charts;

import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.StackedBarChart;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;

import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.categorySeries;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.numberAxis;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.page;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.quarterAxis;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.still;

public class StackedBarChartSample implements ComponentSample {
    @Override
    public String name() {
        return "StackedBarChart";
    }

    @Override
    public Node createPreview() {
        return page(name(), StackedBarChart.class,
                "Stacked bars use the same .chart-bar classes as BarChart.",
                StackedBarChartSample::chart);
    }

    private static StackedBarChart<String, Number> chart() {
        StackedBarChart<String, Number> chart = still(new StackedBarChart<>(quarterAxis(), numberAxis("Units sold")), "Sales");
        chart.getData().addAll(categorySeries());
        return chart;
    }
}

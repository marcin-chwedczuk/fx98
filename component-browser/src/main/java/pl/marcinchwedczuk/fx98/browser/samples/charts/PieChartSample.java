package pl.marcinchwedczuk.fx98.browser.samples.charts;

import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;

import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.page;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.still;

public class PieChartSample implements ComponentSample {
    @Override
    public String name() {
        return "PieChart";
    }

    @Override
    public Node createPreview() {
        return page(name(), PieChart.class,
                "Slices use .chart-pie with .default-color0...; labels are .chart-pie-label.",
                PieChartSample::chart);
    }

    private static PieChart chart() {
        PieChart chart = still(new PieChart(), "Disk usage");
        chart.getData().addAll(
                new PieChart.Data("System", 35),
                new PieChart.Data("Programs", 25),
                new PieChart.Data("Documents", 15),
                new PieChart.Data("Free space", 25));
        return chart;
    }
}

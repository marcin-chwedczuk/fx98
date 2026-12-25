package pl.marcinchwedczuk.fx98.browser.samples.charts;

import javafx.scene.Node;
import javafx.scene.chart.BubbleChart;
import javafx.scene.chart.XYChart;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;

import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.numberAxis;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.page;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.still;

public class BubbleChartSample implements ComponentSample {
    @Override
    public String name() {
        return "BubbleChart";
    }

    @Override
    public Node createPreview() {
        return page(name(), BubbleChart.class,
                "Bubbles use .chart-bubble; the third value of each point sets its size.",
                BubbleChartSample::chart);
    }

    private static BubbleChart<Number, Number> chart() {
        BubbleChart<Number, Number> chart = still(new BubbleChart<>(numberAxis("Price"), numberAxis("Rating")), "Products");
        XYChart.Series<Number, Number> games = new XYChart.Series<>();
        games.setName("Games");
        games.getData().addAll(new XYChart.Data<>(20, 7, 2), new XYChart.Data<>(45, 8, 4), new XYChart.Data<>(30, 5, 1.5));
        XYChart.Series<Number, Number> office = new XYChart.Series<>();
        office.setName("Office");
        office.getData().addAll(new XYChart.Data<>(60, 6, 3), new XYChart.Data<>(80, 9, 5));
        chart.getData().addAll(games, office);
        return chart;
    }
}

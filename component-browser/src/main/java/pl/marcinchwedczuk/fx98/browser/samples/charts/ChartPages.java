package pl.marcinchwedczuk.fx98.browser.samples.charts;

import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.Chart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.chart.XYChart;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;

/** Shared page layout and data for the chart samples. */
final class ChartPages {
    private static final List<String> QUARTERS = List.of("Q1", "Q2", "Q3", "Q4");

    private static final Random RANDOM = new Random();

    private ChartPages() { }

    /**
     * A chart page: the chart as it is, without a legend, with the legend on
     * the right, disabled, and a live animated copy.
     */
    static Node page(String name, Class<?> type, String note, Supplier<? extends Chart> factory) {
        SamplePage page = new SamplePage(name, type).note(note + " Charts have no disabled or hover "
                + "look of their own in modena.");

        page.states()
                .tile("Normal", sized(factory.get()))
                .tile("Disabled", disabled(sized(factory.get())));

        page.variants()
                .tile("No legend", sized(noLegend(factory.get())))
                .tile("Legend on the right", sized(legendRight(factory.get())))
                .tile("No title", sized(noTitle(factory.get())))
                .tile("No data", sized(empty(factory.get())));

        Chart live = sized(factory.get());
        live.setAnimated(true);
        Button change = new Button("Change data");
        change.setOnAction(e -> changeData(live));
        page.interactive()
                .tile("Animated when the data changes", new VBox(6, live, change));

        return page.build();
    }

    private static <T extends Chart> T sized(T chart) {
        chart.setPrefSize(320, 220);
        chart.setMinSize(320, 220);
        return chart;
    }

    private static Chart noLegend(Chart chart) {
        chart.setLegendVisible(false);
        return chart;
    }

    private static Chart legendRight(Chart chart) {
        chart.setLegendSide(Side.RIGHT);
        return chart;
    }

    private static Chart noTitle(Chart chart) {
        chart.setTitle(null);
        return chart;
    }

    /**
     * A chart built with its data and a title. Charts animate only data
     * changes made while they are showing; static tiles never change their
     * data, and the live tile turns animation on.
     */
    static <T extends Chart> T still(T chart, String title) {
        chart.setAnimated(false);
        chart.setTitle(title);
        return chart;
    }

    private static Chart empty(Chart chart) {
        if (chart instanceof XYChart<?, ?> xy) {
            xy.getData().clear();
        } else if (chart instanceof PieChart pie) {
            pie.getData().clear();
        }
        return chart;
    }

    /** New random values, so an animated chart shows its transitions. */
    private static void changeData(Chart chart) {
        if (chart instanceof XYChart<?, ?> xy) {
            for (XYChart.Series<?, ?> series : xy.getData()) {
                for (XYChart.Data<?, ?> data : series.getData()) {
                    randomizeY(data);
                }
            }
        } else if (chart instanceof PieChart pie) {
            pie.getData().forEach(slice -> slice.setPieValue(5 + RANDOM.nextInt(40)));
        }
    }

    @SuppressWarnings("unchecked")
    private static void randomizeY(XYChart.Data<?, ?> data) {
        // The samples all have numeric Y values.
        Number y = (Number) data.getYValue();
        double next = Math.max(1, y.doubleValue() * (0.5 + RANDOM.nextDouble()));
        ((XYChart.Data<Object, Number>) data).setYValue(Math.round(next));
    }

    static CategoryAxis quarterAxis() {
        CategoryAxis axis = new CategoryAxis();
        axis.setLabel("Quarter");
        return axis;
    }

    static NumberAxis numberAxis(String label) {
        NumberAxis axis = new NumberAxis();
        axis.setLabel(label);
        return axis;
    }

    /** Sales per quarter for three products. */
    static List<XYChart.Series<String, Number>> categorySeries() {
        return List.of(
                categorySeries("Office", 120, 150, 170, 210),
                categorySeries("Encarta", 80, 95, 70, 110),
                categorySeries("Flight Simulator", 40, 60, 90, 75));
    }

    private static XYChart.Series<String, Number> categorySeries(String name, Number... values) {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName(name);
        for (int i = 0; i < values.length; i++) {
            series.getData().add(new XYChart.Data<>(QUARTERS.get(i), values[i]));
        }
        return series;
    }

    /** Numeric series: x and y pairs, three series. */
    static List<XYChart.Series<Number, Number>> numberSeries() {
        return List.of(
                numberSeries("CPU", 0, 20, 1, 35, 2, 30, 3, 60, 4, 45, 5, 50),
                numberSeries("Memory", 0, 40, 1, 42, 2, 48, 3, 55, 4, 53, 5, 58),
                numberSeries("Disk", 0, 5, 1, 15, 2, 10, 3, 25, 4, 12, 5, 8));
    }

    static XYChart.Series<Number, Number> numberSeries(String name, double... xy) {
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName(name);
        for (int i = 0; i + 1 < xy.length; i += 2) {
            series.getData().add(new XYChart.Data<>(xy[i], xy[i + 1]));
        }
        return series;
    }
}

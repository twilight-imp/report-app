package com.diplom.report_backend.adapters.outbound.reportfile;

import com.diplom.report_backend.domain.report.model.Chart;
import com.diplom.report_backend.domain.report.model.ChartTemplate;
import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.CategorySeries.CategorySeriesRenderStyle;
import org.knowm.xchart.PieChart;
import org.knowm.xchart.PieChartBuilder;
import org.knowm.xchart.PieSeries.PieSeriesRenderStyle;
import org.knowm.xchart.style.CategoryStyler;
import org.knowm.xchart.style.PieStyler;
import org.knowm.xchart.style.Styler;
import org.knowm.xchart.style.lines.SeriesLines;
import org.knowm.xchart.style.markers.SeriesMarkers;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;


@Component
public class ChartImageRenderer {

    private static final int WIDTH = 900;
    private static final int HEIGHT = 500;

    public BufferedImage render(Chart chart) {
        return render(chart, null);
    }

    public BufferedImage render(Chart chart, ChartTemplate template) {
        List<ChartSeriesData> seriesData = ChartSeriesData.parse(chart.dataRef());
        String chartType = chart.chartType() == null ? "BAR" : chart.chartType().trim().toUpperCase();

        if ("DONUT".equals(chartType)) {
            return trimVerticalPadding(renderDonut(seriesData.get(0)), 12);
        }
        BufferedImage image = renderCategoryChart(chartType, seriesData, template);
        return seriesData.size() > 1 ? trimVerticalPadding(image, 8) : image;
    }

    public byte[] toPngBytes(BufferedImage image) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);
        return output.toByteArray();
    }

    private BufferedImage renderCategoryChart(String chartType, List<ChartSeriesData> seriesData, ChartTemplate template) {
        CategorySeriesRenderStyle style = resolveCategoryStyle(chartType);
        boolean stacked = "STACKED_BAR".equals(chartType);
        List<ChartSeriesData> aligned = alignSeriesOnCommonAxis(seriesData);
        List<String> xLabels = truncateXLabels(aligned.get(0).xLabels());
        CategoryChart chart = new CategoryChartBuilder()
                .width(WIDTH)
                .height(HEIGHT)
                .build();
        applyCategoryStyler(chart.getStyler(), aligned.size() > 1, stacked, chartType, aligned.size());
        chart.getStyler().setDefaultSeriesRenderStyle(style);
        ChartAxisLabels.apply(chart, template, aligned.size());

        for (int s = 0; s < aligned.size(); s++) {
            ChartSeriesData series = aligned.get(s);
            String name = seriesName(series, s);
            chart.addSeries(name, xLabels, series.yValues());
            if ("LINE".equals(chartType) && s % 2 == 1) {
                chart.getSeriesMap().get(name).setLineStyle(SeriesLines.DASH_DASH);
            }
            if ("LINE".equals(chartType) || "AREA".equals(chartType)) {
                chart.getSeriesMap().get(name).setMarker(SeriesMarkers.CIRCLE);
                chart.getSeriesMap().get(name).setMarkerColor(ChartRenderPalette.SERIES[s % ChartRenderPalette.SERIES.length]);
            }
        }
        try {
            return BitmapEncoder.getBufferedImage(chart);
        } catch (Exception exception) {
            throw new IllegalStateException("XChart category render failed", exception);
        }
    }

    private static CategorySeriesRenderStyle resolveCategoryStyle(String chartType) {
        return switch (chartType) {
            case "LINE" -> CategorySeriesRenderStyle.Line;
            case "AREA" -> CategorySeriesRenderStyle.Area;
            case "STACKED_BAR", "BAR" -> CategorySeriesRenderStyle.Bar;
            default -> CategorySeriesRenderStyle.Bar;
        };
    }

    private void applyCategoryStyler(
            CategoryStyler styler,
            boolean legendVisible,
            boolean stacked,
            String chartType,
            int seriesCount
    ) {
        styler.setChartTitleVisible(false);
        styler.setLegendVisible(legendVisible);
        styler.setLegendPosition(seriesCount > 1 ? Styler.LegendPosition.OutsideE : Styler.LegendPosition.InsideNW);
        styler.setPlotGridLinesVisible(true);
        styler.setPlotGridLinesColor(new Color(225, 229, 236));
        styler.setPlotBackgroundColor(Color.WHITE);
        styler.setChartBackgroundColor(Color.WHITE);
        styler.setPlotBorderVisible(false);
        styler.setSeriesColors(ChartRenderPalette.SERIES);
        boolean barLike = "BAR".equals(chartType) || "STACKED_BAR".equals(chartType);
        styler.setAvailableSpaceFill(barLike ? 0.22 : 0.12);
        styler.setOverlapped(true);
        styler.setStacked(stacked);
        styler.setXAxisLabelRotation(30);
        styler.setAxisTickLabelsColor(new Color(55, 65, 81));
        styler.setAxisTickLabelsFont(new Font("Arial", Font.PLAIN, 11));
        styler.setLegendFont(new Font("Arial", Font.PLAIN, 11));
        if (seriesCount > 1) {
            styler.setLegendBackgroundColor(Color.WHITE);
            styler.setLegendBorderColor(Color.WHITE);
        }
    }

    private BufferedImage renderDonut(ChartSeriesData series) {
        PieChart chart = new PieChartBuilder()
                .width(WIDTH)
                .height(440)
                .build();

        for (int i = 0; i < series.xLabels().size(); i++) {
            double value = Math.max(0d, series.yValues().get(i));
            if (value <= 0d) {
                continue;
            }
            String label = ReportContentUtils.truncateLegend(series.xLabels().get(i), 40);
            chart.addSeries(label, value);
        }
        if (chart.getSeriesMap().isEmpty()) {
            chart.addSeries("N/A", 0d);
        }

        PieStyler styler = chart.getStyler();
        styler.setChartTitleVisible(false);
        styler.setLegendVisible(true);
        styler.setLegendPosition(Styler.LegendPosition.OutsideE);
        styler.setPlotContentSize(0.82);
        styler.setChartPadding(4);
        styler.setStartAngleInDegrees(270);
        styler.setCircular(true);
        styler.setSumVisible(true);
        styler.setSumFont(new Font("Arial", Font.BOLD, 22));
        styler.setDonutThickness(0.44);
        styler.setSeriesColors(ChartRenderPalette.DONUT);
        styler.setLabelsVisible(true);
        styler.setLabelsFont(new Font("Arial", Font.BOLD, 14));
        styler.setLabelsFontColor(new Color(31, 41, 55));
        styler.setChartBackgroundColor(Color.WHITE);
        styler.setPlotBackgroundColor(Color.WHITE);
        styler.setPlotBorderVisible(false);
        styler.setLegendFont(new Font("Arial", Font.PLAIN, 12));
        styler.setLegendBackgroundColor(Color.WHITE);
        styler.setLegendBorderColor(new Color(255, 255, 255, 0));
        styler.setDecimalPattern("#0.00");
        styler.setDefaultSeriesRenderStyle(PieSeriesRenderStyle.Donut);

        try {
            return BitmapEncoder.getBufferedImage(chart);
        } catch (Exception exception) {
            throw new IllegalStateException("XChart donut render failed", exception);
        }
    }

    private static List<String> truncateXLabels(List<String> labels) {
        return labels.stream()
                .map(label -> ReportContentUtils.truncateLegend(label, 14))
                .toList();
    }

    private static List<ChartSeriesData> alignSeriesOnCommonAxis(List<ChartSeriesData> seriesData) {
        if (seriesData.size() <= 1) {
            return seriesData;
        }
        LinkedHashSet<String> axis = new LinkedHashSet<>();
        for (ChartSeriesData series : seriesData) {
            axis.addAll(series.xLabels());
        }
        List<String> commonLabels = new ArrayList<>(axis);
        List<ChartSeriesData> aligned = new ArrayList<>();
        for (ChartSeriesData series : seriesData) {
            Map<String, Double> byX = new LinkedHashMap<>();
            for (int i = 0; i < series.xLabels().size(); i++) {
                byX.put(series.xLabels().get(i), series.yValues().get(i));
            }
            List<Double> values = new ArrayList<>();
            for (String label : commonLabels) {
                values.add(byX.getOrDefault(label, 0d));
            }
            aligned.add(new ChartSeriesData(series.name(), commonLabels, values));
        }
        return aligned;
    }

    private static BufferedImage trimVerticalPadding(BufferedImage source, int keepMarginPx) {
        int top = 0;
        int bottom = source.getHeight() - 1;
        while (top < bottom && isBlankRow(source, top)) {
            top++;
        }
        while (bottom > top && isBlankRow(source, bottom)) {
            bottom--;
        }
        top = Math.max(0, top - keepMarginPx);
        bottom = Math.min(source.getHeight() - 1, bottom + keepMarginPx);
        int height = bottom - top + 1;
        if (height <= 0 || height >= source.getHeight()) {
            return source;
        }
        BufferedImage cropped = new BufferedImage(source.getWidth(), height, BufferedImage.TYPE_INT_ARGB);
        cropped.createGraphics().drawImage(source, 0, -top, null);
        return cropped;
    }

    private static boolean isBlankRow(BufferedImage image, int y) {
        for (int x = 0; x < image.getWidth(); x++) {
            int rgb = image.getRGB(x, y);
            int alpha = (rgb >> 24) & 0xff;
            if (alpha < 8) {
                continue;
            }
            int r = (rgb >> 16) & 0xff;
            int g = (rgb >> 8) & 0xff;
            int b = rgb & 0xff;
            if (r < 250 || g < 250 || b < 250) {
                return false;
            }
        }
        return true;
    }

    private static String seriesName(ChartSeriesData series, int index) {
        String name = series.name();
        if (name == null || name.isBlank() || "Y".equals(name)) {
            return "Показатель " + (index + 1);
        }
        return name;
    }
}

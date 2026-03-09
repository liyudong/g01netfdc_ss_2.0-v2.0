package com.data.common.FFT;

/**
 * @Description
 * @Author liuhaochen
 * @Date 2023/11/2 002
 */

import cn.hutool.core.convert.Convert;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.StandardChartTheme;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.nio.charset.Charset;

public class ChartExample {

    public static void main(String[] args) {
        System.out.println(Convert.hexToStr("AA1055", Charset.forName("ASCII")));
        showChart(createDataset());
    }

    public static void showChart(XYDataset dataset) {
        // 创建示例数据集
        // XYDataset dataset = createDataset();
        // 创建图表
        JFreeChart chart = createChart(dataset);

        // 创建图表窗口
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(1000, 400));
        // 修改ToolTipGenerator的配置,鼠标悬停时的小方框画面
        XYPlot plot = (XYPlot) chart.getPlot();
        // plot.setNoDataMessage("");
        plot.getRenderer().setDefaultToolTipGenerator((dataset1, series, item) -> {
            double y = dataset1.getYValue(series, item);
            double x = dataset1.getXValue(series, item);
            // DecimalFormat decimalFormat = new DecimalFormat("#.##");
            // return "Y: " + decimalFormat.format(y);
            return "Y: " + y + "主频值:" + x + "Hz";
        });
        // 添加鼠标移动事件监听器
        chartPanel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                // ChartEntity entity = chartPanel.getEntityForPoint(e.getX(), e.getY());
                // if (entity instanceof XYItemEntity) {
                //     XYItemEntity itemEntity = (XYItemEntity) entity;
                //     XYDataset dataset = itemEntity.getDataset();
                //     int seriesIndex = itemEntity.getSeriesIndex();
                //     int itemIndex = itemEntity.getItem();
                //     double x = dataset.getXValue(seriesIndex, itemIndex);
                //     double y = dataset.getYValue(seriesIndex, itemIndex);
                //
                //     DecimalFormat decimalFormat = new DecimalFormat("#.##");
                //     System.out.println("X value: " + decimalFormat.format(x));
                //     System.out.println("Y value: " + decimalFormat.format(y));
                // }
            }
        });

        JFrame frame = new JFrame("频谱图");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(chartPanel, BorderLayout.CENTER);
        frame.pack();
        frame.setVisible(true);
    }

    /***
     * 创建数据
     * @return
     */
    private static XYDataset createDataset() {
        XYSeries series = new XYSeries("测试数据");
        series.add(1, 5);
        series.add(2, 10);
        series.add(3, 8);
        series.add(4, 12);
        series.add(5, 6);

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(series);
        return dataset;
    }

    /***
     * 创建Chart图表
     * @param dataset
     * @return
     */
    private static JFreeChart createChart(XYDataset dataset) {
        // 创建主题样式
        ChartFactory.setChartTheme(createChartTheme());
        JFreeChart chart = ChartFactory.createXYLineChart(
                "自功率谱图——"+dataset.getSeriesKey(0),
                "X",
                "Y",
                dataset
        );

        XYPlot plot = chart.getXYPlot();

        XYItemRenderer renderer = plot.getRenderer();
        renderer.setDefaultItemLabelGenerator((dataset1, series, item) -> {
            return null; // 不显示数据点的标签
        });
        renderer.setDefaultItemLabelsVisible(true);
        renderer.setDefaultItemLabelPaint(new Color(255, 0, 0)); // 标签颜色设置为红色

        if (renderer instanceof XYLineAndShapeRenderer) {
            XYLineAndShapeRenderer xyRenderer = (XYLineAndShapeRenderer) renderer;
            xyRenderer.setDefaultShapesVisible(true);
            xyRenderer.setDefaultShapesFilled(true);
        }

        return chart;
    }

    /**
     * 生成主题
     *
     * @return
     */
    public static StandardChartTheme createChartTheme() {
        // 创建主题样式
        StandardChartTheme mChartTheme = new StandardChartTheme("CN");
        // 设置标题字体
        mChartTheme.setExtraLargeFont(new Font("黑体", Font.BOLD, 20));
        // 设置轴向字体
        mChartTheme.setLargeFont(new Font("宋体", Font.CENTER_BASELINE, 15));
        // 设置图例字体
        mChartTheme.setRegularFont(new Font("宋体", Font.CENTER_BASELINE, 15));
        return mChartTheme;
    }
}

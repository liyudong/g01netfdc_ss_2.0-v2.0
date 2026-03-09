package com.data.common.FFT;

import org.jfree.chart.*;
import org.jfree.chart.entity.ChartEntity;
import org.jfree.chart.entity.XYItemEntity;
import org.jfree.chart.labels.XYItemLabelGenerator;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.DecimalFormat;

public class SineWave {
    public static void main(String[] args) {
        XYSeries data = new XYSeries("采集仪");
        data.add(1.0, 1.0);
        data.add(2.0, 2.0);
        data.add(3.0, 3.0);
        data.add(4.0, 2.0);
        data.add(5.0, 1.0);
        data.add(6.0, 2.0);
        data.add(6.0, 3.0);
        data.add(7.0, 2.0);
        data.add(8.0, 1.0);
        data.add(9.0, 2.0);
        showChart(data);
    }

    /**
     * 显示图表
     *
     * @param data
     */
    public static void showChart(XYSeries data) {

        // 创建数据

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(data);

        // 创建主题样式
        ChartFactory.setChartTheme(createChartTheme());
        // 创建JFreeChart对象
        JFreeChart chart = ChartFactory.createXYLineChart("自功率谱图", "X横轴", "Y纵轴", dataset, PlotOrientation.VERTICAL, true, true, false);
        XYPlot plot = chart.getXYPlot();

        XYItemRenderer renderer = plot.getRenderer();
        renderer.setDefaultItemLabelGenerator(new XYItemLabelGenerator() {
            @Override
            public String generateLabel(XYDataset dataset, int series, int item) {
                return null; // 不显示数据点的标签
            }
        });
        renderer.setDefaultItemLabelsVisible(true);
        renderer.setDefaultItemLabelPaint(new Color(255, 0, 0)); // 标签颜色设置为红色

        if (renderer instanceof XYLineAndShapeRenderer) {
            XYLineAndShapeRenderer xyRenderer = (XYLineAndShapeRenderer) renderer;
            xyRenderer.setDefaultShapesVisible(true);
            xyRenderer.setDefaultShapesFilled(true);
        }

        // 利用awt进行显示
        ChartFrame frame = new ChartFrame("自功率谱图", chart);
        // 添加鼠标悬浮显示------------------------------
        // 创建图表窗口
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(500, 400));
        // 添加鼠标移动事件监听器
        chartPanel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                ChartEntity entity = chartPanel.getEntityForPoint(e.getX(), e.getY());
                if (entity instanceof XYItemEntity) {
                    XYItemEntity itemEntity = (XYItemEntity) entity;
                    XYDataset dataset = itemEntity.getDataset();
                    int seriesIndex = itemEntity.getSeriesIndex();
                    int itemIndex = itemEntity.getItem();
                    double x = dataset.getXValue(seriesIndex, itemIndex);
                    double y = dataset.getYValue(seriesIndex, itemIndex);

                    DecimalFormat decimalFormat = new DecimalFormat("#.##");
                    System.out.println("X value: " + decimalFormat.format(x));
                    System.out.println("Y value: " + decimalFormat.format(y));
                }
            }
        });
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(chartPanel, BorderLayout.CENTER);
        // end------------------------------
        frame.pack();
        frame.setVisible(true);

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

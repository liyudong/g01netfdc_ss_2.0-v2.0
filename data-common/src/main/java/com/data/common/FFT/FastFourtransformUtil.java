package com.data.common.FFT;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.FileWriter;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.jtransforms.fft.DoubleFFT_1D;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.stream.IntStream;

/**
 * @Description
 * @Author liuhaochen
 * @Date 2023/11/6 006
 */
public class FastFourtransformUtil {

    public static void main(String[] args) {
        String fileName = "C:\\Users\\root\\Desktop\\正弦信号数据\\5hz1.txt";
        List<List<BigDecimal>> chlList = FFTJTransformsUtil.getTxt(fileName, 610);
        // List<Double> ch1Data = chlList.get(0).stream().map(BigDecimal::doubleValue).collect(Collectors.toList());
        double fs = 199;// 采样率
        // double[] y = getData();
        double[] inputSignal = chlList.get(0).stream().mapToDouble(BigDecimal::doubleValue).toArray();
        ;  // 输入信号数据
        int N = inputSignal.length;  // 信号长度
        double sampleRate = 199.0;  // 采样率
        DoubleSummaryStatistics yDss = Arrays.stream(inputSignal).summaryStatistics();
        double mean = yDss.getAverage();
        // 窗函数数据
        double[] window = new double[N];  // 根据选择的窗函数进行赋值

        // 1、加窗后的信号数据
        double[] windowedSignal = new double[N];
        for (int i = 0; i < N; i++) {
            windowedSignal[i] = inputSignal[i] * window[i];
        }
        // 2、去直流处理
        double[] dcRemovedSignal = new double[N];  // 去直流后的信号
        for (int i = 0; i < N; i++) {
            dcRemovedSignal[i] = inputSignal[i] - mean;
        }
        // 2.2平方后的平均值
        DoubleSummaryStatistics meanDss = Arrays.stream(dcRemovedSignal).summaryStatistics();
        // 三、
        // 计算均方根(有效值):开方sqrt(数组每个平方的和/N)
        System.out.println("均方根值:" + Math.sqrt(meanDss.getSum() / N));
        System.out.println("峰峰值：" + (yDss.getMax() - yDss.getMin()));
        System.out.println("正向最大值：" + yDss.getMax());
        System.out.println("负向最大值：" + yDss.getMin());


        // 自功率分析
        DoubleFFT_1D fft = new DoubleFFT_1D(N);
        double[] transformedSignal = Arrays.copyOf(windowedSignal, N * 2);
        fft.realForward(transformedSignal);


        double[] freqs = new double[N];  // 频率数组
        double[] psd = new double[N];  // 自功率谱密度数组

        for (int i = 0; i < N; i++) {
            freqs[i] = i * sampleRate / N;
            psd[i] = Math.pow(transformedSignal[2 * i], 2) + Math.pow(transformedSignal[2 * i + 1], 2);
        }
        // -------------------------------------------------------------------------------------------
        // 将流转换为 IntStream
        int maxIndex = IntStream.range(0, psd.length).boxed() // 将 double 转换为 Double
                .reduce((i, j) -> psd[i] > psd[j] ? i : j) // 找到最大值索引
                .orElse(-1); // 如果流为空，指定默认值
        System.out.println("最大值索引：" + maxIndex);
        double mainFrequency = maxIndex * fs / N;
        System.out.println("主频率值：" + mainFrequency);

        // System.out.println("计算最大" + Arrays.stream(xf).summaryStatistics().getMax());
        // System.out.println("计算最小" + Arrays.stream(xf).summaryStatistics().getMin());
        // 填充
        XYSeries data = new XYSeries("采集仪通道1");
        for (int i = 0; i < freqs.length; i++) {
            data.add(freqs[i], psd[i]);
            // System.out.print(xf[i] + ",");
        }
        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(data);
        ChartExample.showChart(dataset);
        // 打印结果
        System.out.println("自功率谱度：");
        for (int i = 0; i < N; i++) System.out.println("频率：" + freqs[i] + "，功率密度：" + psd[i]);
    }

}

package com.data.common.FFT;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.FileReader;
import cn.hutool.core.io.file.FileWriter;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.data.common.utils.StringUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.LineIterator;
import org.apache.commons.math3.complex.Complex;
import org.apache.commons.math3.transform.DftNormalization;
import org.apache.commons.math3.transform.FastFourierTransformer;
import org.apache.commons.math3.transform.TransformType;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.jtransforms.fft.DoubleFFT_1D;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

/**
 * @Description
 * @Author liuhaochen
 * @Date 2023/11/1 001
 */
public class FFTJTransformsUtil {
    private static String formater = "yyyy/MM/dd HH:mm:ss.SSS";

    public static void main(String[] args) {
        System.out.println("FFTW");

        String fileName = "C:\\Users\\root\\Desktop\\正弦信号数据\\丰宁机组振动数据\\4-1\\20230822193423.txt";
        List<List<BigDecimal>> chlList = getTxt(fileName, 191.6);
        // List<Double> ch1Data = chlList.get(0).stream().map(BigDecimal::doubleValue).collect(Collectors.toList());
        double fs = 200;// 采样率
        // double[] y = getData();
        for (int c = 2; c < 3; c++) {
            // 准备： 是否去直流a?去直流 每个原始值的平方
            boolean isDDC = true;
            // 一、获取原始数据
            double[] y = chlList.get(c).stream().mapToDouble(BigDecimal::doubleValue).toArray();
            File jsonFile = FileUtil.file("C:\\Users\\root\\Desktop\\正弦信号数据\\ch" + (c + 1) + ".json");
            FileUtil.del(jsonFile);
            FileWriter.create(jsonFile).write(Arrays.toString(y));

            // 二、获取数据长度
            int N = y.length;
            // double[] freqs = linspace(0, fs / 2, N / 2 + 1);
            DoubleSummaryStatistics yDss = Arrays.stream(y).summaryStatistics();
            // 三、原始数据平均值
            double mean = yDss.getAverage();
            // 计算特征值数据
            getMathsEigenvalue(isDDC, y, N, yDss);

            // 四
            // 4.1对输入信号进行判断是否去去直流减均值
            double[] yMean = Arrays.copyOf(y, N);
            // System.out.println(yComplex);
            // yMean = isDDC ? Arrays.stream(yMean).map(x -> x - mean).toArray() : yMean;

            // 五、处理窗函数 加窗后的信号数据
            IntStream.range(0, N)
                    .forEach(i -> {
                        // 1、处理第四步去直流
                        yMean[i] = isDDC ? yMean[i] - mean : yMean[i];
                        // 2、处理加窗
                        // yMean[i] = yMean[i] * hammingWindow(i, N);
                    });

            // 数据示波
            pltShow(fs, c, N, yMean, linspace(0, N / fs, N));
            // todo 六、处理滤波事件
            // 要变换的长度,传入的参数为后面传入数组N长度的一倍
            double[] yk = Arrays.copyOf(yMean, N); // 复制输入数据到变换数组
            DoubleFFT_1D fft = new DoubleFFT_1D(N);
            // 执行正向变换，结果也是存在这个里面分别是虚数和实数的一半
            fft.realForward(yk);
            // FileWriter.create(FileUtil.file("C:\\Users\\root\\Desktop\\DoubleFFT_1D1.txt"))
            //         .write(Arrays.toString(yk));
            // 七、强制丢掉直流分量
            yk[0] = 0;
            yk[1] = 0;


            // todo 八、处理滤波事件
            // 1、频率间隔
            double meanHz = fs / N;// 频率间隔 0.001639Hz；
            double lowerFreq = 5; // 低频Hz
            double upperFreq = 10; // 高频Hz
            // 低频和高频个数，四舍五入
            int lowerCount = (int) Math.round(lowerFreq / meanHz);// 低频截止/频率间隔
            int upperCount = (int) Math.round(upperFreq / meanHz);// 高频截止/频率间隔
            // 2、计算滤波系数数组yk*ak
            double[] xn = new double[yk.length];
            double[] freqs = new double[yk.length];
            // 巴特沃斯滤波器
            // Butterworth bw = new Butterworth(fs);
            // xn= bw.bandPassFilter(yk,2,lowerFreq,upperFreq);
            // 3、执行滤波
            IntStream.range(0, yk.length)
                    .forEach(i -> {
                        // 1、设置fs/Hz 或T(s)值
                        freqs[i] = i * fs / N;
                        // 2、滤掉低频 2、滤掉高频
                        double ak = (i < lowerCount || i > upperCount) ? 0.0001 : 1;
                        xn[i] = yk[i] * ak;


                    });

            // 九、对频域数据进行逆FFT变换;如果为true，则在逆变换后对结果进行缩放以补偿FFT时的缩放。如果为false，则不进行缩放。
            fft.realInverse(xn, true);
            double[] finalXn = xn;
            // IntStream.range(0, yk.length)
            //         .forEach(i ->
            //                 System.out.println("  freqs:" + freqs[i] + "    xn:" + finalXn[i])
            //         );
            // System.out.println("xn:" + Arrays.toString(xn));
            // 1、计算频域中各个频率分量的幅度
            double[] psd = new double[N];
            // double[] freqs = linspace(0, fs, N);
            /*IntStream.range(0, psd.length)
                    .forEach(i -> {
                        // freqs[i] = i * fs / N;
                        double real = xn[2 * i];
                        double imag = xn[2 * i + 1];
                            // 公式：开根号(实部²+虚部²) / N ;需要归一化处理 =开根号(实部²+虚部²) / (N/2)
                        psd[i] = Math.sqrt(Math.pow(real, 2) + Math.pow(imag, 2)) / (N / 2);
                        // 计算相位角
                        // xf[i]  = Math.atan2(imag, real);
                    });*/
            // ○ 画波形
            pltShow(fs, c, N, xn, freqs);
            // 第二种计算方式
            // getFastFourierTransformer(fs, c, N, xn);

            // complex(yMean, N);
            // 五
            // 计算主频率值 取出最大值索引

        }

    }

    /***
     * 计算特征值
     * @param isDDC
     * @param y
     * @param N
     * @param yDss
     */
    private static void getMathsEigenvalue(boolean isDDC, double[] y, int N, DoubleSummaryStatistics yDss) {
        // 原始数据平均值
        double mean = yDss.getAverage();
        System.out.println("原始平均值" + mean);
        // 去直流(a-均值)²
        DoubleStream ySquaredDS = Arrays.stream(y).map(x -> Math.pow(isDDC ? x - mean : x, 2));
        // double[] ySquared = ySquaredDS.toArray();
        // 3.2平方后的平方和
        // 三、 计算均方根(有效值):开方sqrt(数组每个平方的和/N)
        System.out.println("均方根值:" + Math.sqrt(ySquaredDS.summaryStatistics().getSum() / N));
        System.out.println("峰峰值：" + (yDss.getMax() - yDss.getMin()));
        System.out.println("正向最大值：" + yDss.getMax());
        System.out.println("负向最大值：" + yDss.getMin());
    }


    private static void getFastFourierTransformer(double fs, int c, int N, double[] yComplex) {

        FastFourierTransformer transformer = new FastFourierTransformer(DftNormalization.STANDARD);
        int newSize = getNextPowerOfTwo(N); // 获取最接近原始数据长度的2的幂次方值
        System.out.println("2的幂次方值" + newSize);
        double[] paddedData = new double[newSize]; // 填充后的数据

        // 将原始数据复制到填充后的数组中
        System.arraycopy(yComplex, 0, paddedData, 0, N);

        // 执行傅里叶变换
        Complex[] transformedData = transformer.transform(paddedData, TransformType.INVERSE);
        FileWriter.create(FileUtil.file("C:\\Users\\root\\Desktop\\DoubleFFT_1D2.txt")).write(Arrays.toString(transformedData));
        // FileWriter.create(FileUtil.file("C:\\Users\\root\\Desktop\\FastFourierTransformer.txt")).write(Arrays.toString(transformedData));
        // todo
        double[] xf2 = new double[newSize / 2];
        // double[] freqs2 = new double[newSize / 2];
        double[] freqs = new double[newSize / 2];
        // linspace(0, fs / 2, newSize / 2);
        IntStream.range(0, newSize / 2)
                .forEach(i -> {
                    // System.out.println("变换后:" + transformedData[i]);
                    freqs[i] = i * fs / newSize; // 计算频率;
                    // xf2[i] = transformedData[i].abs()/ N; // 计算幅度值
                    xf2[i] = Math.sqrt(Math.pow(transformedData[i].getReal(), 2)
                            + Math.pow(transformedData[i].getImaginary(), 2))
                            / N; // 计算幅度值
                });

        // pltShow(fs, c, newSize, xf2, freqs);
    }

    /**
     * 画图
     *
     * @param fs
     * @param c
     * @param N
     * @param xf
     * @param freqs
     */
    private static void pltShow(double fs, int c, int N, double[] xf, double[] freqs) {
        // 将流转换为 IntStream
        int maxIndex = IntStream.range(0, xf.length).boxed() // 将 double 转换为 Int流
                .reduce((i, j) -> xf[i] > xf[j] ? i : j) // 找到最大值索引
                .orElse(-1); // 如果流为空，指定默认值
        System.out.println("最大值索引：" + maxIndex);
        double mainFrequency = maxIndex * fs / N;
        System.out.println("主频率值：" + mainFrequency);
        System.out.println("幅度值(频率索引)：" + xf[maxIndex]);
        System.out.println("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~主频计算~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~");

        // System.out.println("计算最大" + Arrays.stream(xf).summaryStatistics().getMax());
        // System.out.println("计算最小" + Arrays.stream(xf).summaryStatistics().getMin());
        // 六、画图填充
        XYSeries data = new XYSeries("通道" + (c + 1));
        for (int i = 0; i < freqs.length; i++) {
            data.add(freqs[i], xf[i]);
            // System.out.print(xf[i] + ",");
        }
        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(data);
        ChartExample.showChart(dataset);
        System.out.println((c + 1) + "通道=====================================================");
    }

    /**
     * 获取最接近给定数值的大于等于它的2的幂次方值
     *
     * @param n
     * @return
     */
    public static int getNextPowerOfTwo(int n) {
        n--; // 先将 n 减去 1
        n |= n >> 1; // 将 n 的二进制数向右移动 1 位，并与原值进行位逻辑或操作
        n |= n >> 2;
        n |= n >> 4;
        n |= n >> 8;
        n |= n >> 16;
        n++; // 最后将 n 加上 1
        return n;
    }

    /***
     * 带通滤波 <br>
     * 根据设定的截止频率，将低于或高于截止频率的频率对应的实部和虚部置零。然后，进行逆变换得到滤波后的信号。
     * @param y 数据点位数组
     * @param N 数据长度
     * @param fs 采样率
     * @param fft fft工具
     * @param lowerFrequency 低频截止频率
     * @param upperFrequency 高频截止频率
     * @return 滤波后数据
     */
    public static double[] bandPassFiltering(double[] y, int N, double fs, DoubleFFT_1D fft, double lowerFrequency, double upperFrequency) {
        // 带通滤波数组
        double[] filteredSignal = Arrays.copyOf(y, y.length);
        // 低频索引
        int lowerIndex = (int) Math.ceil(lowerFrequency * N / fs);
        // 高频索引
        int upperIndex = (int) Math.floor(upperFrequency * N / fs);

        for (int i = 0; i < y.length / 2; i++) {
            if (i < lowerIndex || i > upperIndex) {
                filteredSignal[2 * i] = 0;
                filteredSignal[2 * i + 1] = 0;
            }
        }
        // 逆变换
        fft.complexInverse(filteredSignal, true);
        // double[] outputSignal = Arrays.copyOf(filteredSignal, N);
        return filteredSignal;
    }

    /**
     * 哈明窗函数
     * 公式(0.54 + 0.46 * cos(πt/Tm)
     * (|t|≤Tm))
     *
     * @param t 索引
     * @param N 数据长度
     * @return
     */
    public static double hammingWindow(int t, int N) {
        // double window = 0.54 + 0.46 * Math.cos(Math.PI * t / (N - 1));
        double window = 0.54 - 0.46 * Math.cos((2 * Math.PI * t) / (N - 1));
        ;
        return window;
    }

    /**
     * 汉宁窗函数
     * 公式(0.5 * cos(1 + πt/Tm)
     * (|t|≤Tm))
     *
     * @param N
     * @return
     */
    public static double[] hanningWindow(int N) {
        double[] window = new double[N];
        for (int t = 0; t < N; t++) {
            window[t] = 0.5 * (1 + Math.cos(Math.PI * t / N));
        }
        return window;
    }

    /***
     * 模拟python写出时域x轴信息
     * @param start
     * @param end
     * @param N
     * @return
     */
    public static double[] linspace(double start, double end, int N) {
        double[] result = new double[N];
        double step = (end - start) / (N - 1);
        for (int i = 0; i < N; i++) {
            result[i] = start + i * step;
        }
        return result;
    }

    // public static void testFFT_2D() {
    //     System.out.println("FFT2D");
    //     // row和后面的数组长度一样 columns为传入数组长度的一半
    //     DoubleFFT_2D fft = new DoubleFFT_2D(10, 10);
    //     double[][] a = new double[10][20];
    //     for (int i = 0; i < a.length; i++) {
    //         int cnt = 1;
    //         for (int j = 0; j < a[0].length; j += 2) {
    //             a[i][j] = cnt;
    //             cnt++;
    //         }
    //     }
    //
    //     System.out.println("fftw之前");
    //     for (int i = 0; i < a.length; i++) {
    //         for (int j = 0; j < a[0].length; j++) {
    //             System.out.print(a[i][j] + " ");
    //         }
    //         System.out.println();
    //     }
    //
    //     fft.complexForward(a);
    //     System.out.println("---------------------------------------");
    //     System.out.println("fftw之后");
    //
    //     for (int i = 0; i < a.length; i++) {
    //         for (int j = 0; j < a[0].length; j++) {
    //             System.out.print(a[i][j] + " ");
    //         }
    //         System.out.println();
    //     }
    // }

    private static double[] getData() {
        String jsonData = FileReader.create(new File("D:\\python-work\\fre_plot\\dev\\data3.json")).readString();
        JSONArray jsonArr = JSONUtil.parseArray(jsonData);
        double[] res = (double[]) jsonArr.toArray(double.class);
        // double[] res2 =  res.stream().toArray(new double[0]);
        return res;

    }


    public static List<List<BigDecimal>> getTxt(String fileName, double dataLenTime) {

        List<LinkedHashMap<String, Object>> rsDataList = new ArrayList<>();

        List<List<BigDecimal>> chlList = new ArrayList<>();
        try {

            // 获取结果集
            LineIterator txtIteator = FileUtils.lineIterator(FileUtil.file(fileName), "GBK");
            final Boolean[] dataFlg = {false};

            // System.out.println("==================打印数据");
            // AtomicReference<String> ts = new AtomicReference<>("");
            Long[] ts = {0L};
            double[] initTs = {0D};
            AtomicReference<String> oneDataTime = new AtomicReference<>("");
            StringBuilder headStr = new StringBuilder();
            txtIteator.forEachRemaining(at -> {
                LinkedHashMap<String, Object> lineMap = new LinkedHashMap<>();
                // 获取采样率间隔时间
                if (ts[0] == 0L) {
                    initTs[0] = Double.valueOf(at.replace("t:", "").replace("s", ""));
                    ts[0] = (long) (Double.valueOf(at.replace("t:", "").replace("s", "")) * 1000L);
                }
                // 找到空行
                if (StringUtils.isEmpty(at.trim())) {
                    dataFlg[0] = true;
                } else if (!dataFlg[0]) {
                    if (headStr.length() / 30 >= 1) headStr.append("\r\n");
                    headStr.append("--->" + at);
                }
                // 找到采样率的时间

                if (StrUtil.contains(at, "绝对时间为")) {
                    String datetimeStr = at.replace("  ", " ");
                    if (StrUtil.contains(datetimeStr, "数据对应绝对时间为")) {
                        oneDataTime.set(StrUtil.subAfter(datetimeStr, "绝对时间为", false).trim());
                    } else if (StrUtil.contains(datetimeStr, "文件生成绝对时间为")) {
                        oneDataTime.set(StrUtil.subBetween(datetimeStr, "绝对时间为", "（").trim());
                    }

                    oneDataTime.set(StrUtil.sub(oneDataTime.get(), 0, StrUtil.lastIndexOfIgnoreCase(oneDataTime.get(), ".") + 4));
                    // 判断分钟少于2位加0;
                    if (StrUtil.subBetween(oneDataTime.get(), ":", ":").length() < 2) {
                        oneDataTime.set(StrUtil.replaceFirst(oneDataTime.get(), ":", ":0"));
                    }
                    // System.out.println(StrUtil.subBetween(oneDataTime.get(), " ", ":"));
                    if (StrUtil.subBetween(oneDataTime.get(), " ", ":").length() < 2) {
                        oneDataTime.set(StrUtil.replaceFirst(oneDataTime.get(), " ", " 0"));
                    }
                    oneDataTime.set(StrUtil.replaceLast(oneDataTime.get(), "/", ""));
                    String dayStr = StrUtil.sub(oneDataTime.get(),
                            StrUtil.lastIndexOfIgnoreCase(oneDataTime.get(), "/") + 1,
                            oneDataTime.get().indexOf(" "));

                    if (dayStr.length() < 2) {
                        oneDataTime.set(StrUtil.replaceLast(oneDataTime.get(), "/", "/0"));
                    }
                    String secondStr = StrUtil.sub(oneDataTime.get(), StrUtil.lastIndexOfIgnoreCase(oneDataTime.get(), ":") + 1, StrUtil.indexOf(oneDataTime.get(), '.'));
                    // System.out.println(secondStr);
                    if (secondStr.length() < 2) {
                        oneDataTime.set(StrUtil.replaceLast(oneDataTime.get(), ":", ":0"));
                    }
                    // 解决格式问题，'2023/03/23/ 12:41:05.168'
                    oneDataTime.set(StrUtil.replaceLast(oneDataTime.get(), "/ ", " "));

                    // 如果有往前移动时间，则偏移时间
                    String lastDatetime = StrUtil.subBetween(at, "绝对时间往回移动", "秒");
                    if (StrUtil.isNotEmpty(lastDatetime)) {
                        long number = (long) (Double.parseDouble(lastDatetime) * 1L);
                        LocalDateTime offset = LocalDateTimeUtil.offset(LocalDateTimeUtil.parse(oneDataTime.get(), DateTimeFormatter.ofPattern(formater)), (~(number - 1)), ChronoUnit.SECONDS);
                        oneDataTime.set(LocalDateTimeUtil.format(offset, DateTimeFormatter.ofPattern(formater)));
                    }
                }
                // System.out.println(at + dataFlg[0]);
                if (dataFlg[0] && StringUtils.isNotEmpty(at)) {
                    // 兼容替换tab制表符;
                    String line = StringUtils.replace(at, "\t", " ");

                    // System.out.println(line);
                    String[] lineList = StringUtils.split(line, " ");
                    int dataLen = (int) (dataLenTime / initTs[0]);
                    for (int i = 0; i < lineList.length; i++) {
                        if (chlList.size() == lineList.length) break;
                        chlList.add(new ArrayList<>());
                    }
                    // x轴时间
                    lineMap.put("datetime", new String(oneDataTime.get()));
                    for (int i = 0; i < lineList.length; i++) {
                        // 小于数据长度时不在填充
                        if (chlList.get(i).size() < dataLen) {
                            chlList.get(i).add(new BigDecimal(lineList[i]));
                        }
                        lineMap.put("channel" + (i + 1), lineList[i]);
                    }
                    rsDataList.add(lineMap);
                    // 处理x轴对应的时间，安采样率增加间隔
                    LocalDateTime offset = LocalDateTimeUtil.offset(LocalDateTimeUtil.parse(oneDataTime.get(), DateTimeFormatter.ofPattern("yyyy/M/d HH:mm:ss.SSS")), ts[0], ChronoUnit.MILLIS);
                    oneDataTime.set(LocalDateTimeUtil.format(offset, DateTimeFormatter.ofPattern(formater)));
                }
            });
            // System.out.println(rsDataList);
            txtIteator.close();
            LinkedHashMap<String, Object> headstrMap = new LinkedHashMap<>();
            headstrMap.put("headstr", headStr);
            rsDataList.add(headstrMap);
            System.out.println(fileName + "数据总数：" + rsDataList.size() + "条!");

        } catch (Exception e) {
            System.out.println("详细信息表:" + fileName + "详细信息表读取失败！");
            e.printStackTrace();
        }
        System.out.println(chlList.get(0).size());

        // 返回通道数据
        return chlList;
        // 返回所有列数据
        // return rsDataList;

    }
}

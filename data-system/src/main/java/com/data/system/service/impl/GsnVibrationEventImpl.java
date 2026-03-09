package com.data.system.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.data.common.utils.StringUtils;
import com.data.system.domain.GsnVibrationEvent;
import com.data.system.mapper.GsnVibrationEventMapper;
import com.data.system.service.IGsnVibrationEvent;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.TrustSelfSignedStrategy;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.ssl.SSLContexts;
import org.apache.http.ssl.TrustStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.net.ssl.SSLContext;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.*;

@Service
@EnableScheduling// 开启定时任务
public class GsnVibrationEventImpl implements IGsnVibrationEvent {
    private static final Logger log = LoggerFactory.getLogger(GsnVibrationEventImpl.class);

    @Autowired
    GsnVibrationEventMapper gsnVibrationEventMapper;

    @Autowired
    private Environment env;

    @Override
    public List<GsnVibrationEvent> selectGsnVibrationEvent(GsnVibrationEvent gsnVibrationEvent) {
        return gsnVibrationEventMapper.selectGsnVibrationEvent(gsnVibrationEvent);
    }

    @Override
    public List<LinkedHashMap<String, Object>> selectQiangzhenItemStatisticsList() {
        return gsnVibrationEventMapper.selectQiangzhenItemStatisticsList();
    }

    @Override
    public List<LinkedHashMap<String, String>> getQiangzhentable() {
        return gsnVibrationEventMapper.getQiangzhentable();
    }

    @Override
    public boolean insertGsnVibrationEvent(GsnVibrationEvent gsnVibrationEvent) {
        List<GsnVibrationEvent> gsnVibrationEventList = gsnVibrationEventMapper.selectGsnVibrationEventById(gsnVibrationEvent);
        if (gsnVibrationEventList.size() == 0) {
            return gsnVibrationEventMapper.insertGsnVibrationEvent(gsnVibrationEvent) == 1;
        }
        return true;
    }

    @Override
    public int updateHistoryFlg(List<Long> idList) {
        return gsnVibrationEventMapper.updateHistoryFlg(idList);
    }

    @Scheduled(fixedDelay = 60000)
    private void getGsnEventMsg() throws Exception {
        // 不是地震场景下，不需要执行定时任务
        if (!env.getProperty("data.monitortype").equals(0)) {
            return;
        }
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy年MM月dd日 HH时mm分ss秒");
        Date date = new Date();
        log.info("\r\n" + simpleDateFormat.format(date) + "开始抓取数据：******=======*******=======******=======*******=======******=======*******=======");

        String url = "https://news.ceic.ac.cn/ajax/google?rand=" + date.getTime();
        // url = "http://www.ceic.ac.cn/ajax/search?page=1&&start=&&end=&&jingdu1=&&jingdu2=&&weidu1=&&weidu2=&&height1=&&height2=&&zhenji1=&&zhenji2=&&callback=?";
        RestTemplate restTemplate = getRestTemplate();
        // 执行请求
        ResponseEntity<String> responseEntity = restTemplate.getForEntity(url, String.class);
        // System.out.println("#############################");
        // System.out.println(responseEntity.getBody());
        JSONArray gsnEventMsgArray = JSONArray.parseArray(responseEntity.getBody());
        insertExtracted(gsnEventMsgArray);

    }

    /**
     * 执行插入数据库操作
     *
     * @param body
     * @exception ParseException
     */
    private void insertExtracted(JSONArray body) throws ParseException {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<Long> idList = new ArrayList<>();
        for (int i = 0; i < body.size(); i++) {
            JSONObject gsnEventMsg = body.getJSONObject(i);
            GsnVibrationEvent gsnVibrationEvent = new GsnVibrationEvent();
            gsnVibrationEvent.setEventId(Long.parseLong(gsnEventMsg.getString("id")));
            gsnVibrationEvent.setEventLevel(Double.parseDouble(gsnEventMsg.getString("M")));
            gsnVibrationEvent.setEventTime(simpleDateFormat.parse(gsnEventMsg.getString("O_TIME")));
            gsnVibrationEvent.setEventLatitude(gsnEventMsg.getString("EPI_LAT"));
            gsnVibrationEvent.setEventLongitude(gsnEventMsg.getString("EPI_LON"));
            gsnVibrationEvent.setEventLocation(gsnEventMsg.getString("LOCATION_C"));
            gsnVibrationEvent.setEventDepth(gsnEventMsg.getString("EPI_DEPTH"));
            insertGsnVibrationEvent(gsnVibrationEvent);
            // 记录最新的id；
            idList.add(gsnVibrationEvent.getEventId());
            // System.out.println(gsnVibrationEvent);
            // System.out.println("当前插入数据" + gsnVibrationEvent.getEventId() + gsnVibrationEvent.getEventTime());
        }
        if (idList.size() > 0) {
            int num = updateHistoryFlg(idList);
            log.info("update table [gsn_vibration_event]  the history_flg is 1! updates total: " + num);
        }
    }

    // public static void main(String[] args) {
    //     try {
    //         new GsnVibrationEventImpl().getGsnEventHistory();
    //     } catch (Exception e) {
    //         e.printStackTrace();
    //     }
    // }

    // @Scheduled(fixedDelay = 86400000)
    private Map<String, Object> getGsnEventHistory() throws Exception {
        // 访拼接问地址 传送数据
        String url = "http://www.ceic.ac.cn/ajax/search?page=1&&start=2020-01-01&&end=&&jingdu1=&&jingdu2=&&weidu1=&&weidu2=&&height1=&&height2=&&zhenji1=&&zhenji2=&&callback=&_=";
        // 抓取第一次
        JSONObject result = getGSNResponseEntity(url);
        insertExtracted(result.getJSONArray("shuju"));
        // 多页的情况下抓取多次，从第二页开始；
        String pageNum = result.get("num") == null ? "0" : result.get("num").toString();
        for (int i = 2; i <= Integer.valueOf(pageNum); i++) {
            url = url.replace("page=" + (i - 1), "page=" + i);
            JSONObject nextResult = getGSNResponseEntity(url);
            JSONArray jsarr = nextResult.getJSONArray("shuju");
            System.out.println("==========当前第" + i + "页数据条数" + jsarr.size());
            insertExtracted(jsarr);

        }
        // result.forEach((key, value) -> {
        //     System.out.println(key + "::::::::::" + value);
        // });
        return new HashMap<>();
    }

    private JSONObject getGSNResponseEntity(String url) {
        // 跨域访问表头
        HttpHeaders headers = new HttpHeaders();
        MediaType contentType = MediaType.parseMediaType("text/plain;charset=utf-8");
        headers.setContentType(contentType);

        log.info("请求路径URL=" + url);
        HttpEntity<JSONObject> httpEntity = new HttpEntity<>(headers);
        // HttpEntity<JSONObject> httpEntity=new HttpEntity<>(req,headers);
        RestTemplate restTemplate = new RestTemplate();
        // ResponseEntity<JSONObject> responseEntity = restTemplate.postForEntity(url, httpEntity, JSONObject.class);

        MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter = new MappingJackson2HttpMessageConverter();
        mappingJackson2HttpMessageConverter.setSupportedMediaTypes(Arrays.asList(MediaType.valueOf("text/plain;charset=utf-8"), MediaType.valueOf("text/json;charset=utf-8"), MediaType.APPLICATION_JSON_UTF8, MediaType.APPLICATION_OCTET_STREAM));
        restTemplate.getMessageConverters().add(mappingJackson2HttpMessageConverter);
        // 获取响应体
        ResponseEntity<String> responseEntity = restTemplate.getForEntity(url, String.class);
        // 去掉两边的大小括号"()"
        String ts = responseEntity.getBody().replaceFirst("\\(", "");
        ts = StringUtils.substring(ts, 0, ts.length() - 1);
        // 转成json
        JSONObject result = JSONObject.parseObject(ts);
        return result;
    }

    // private boolean dopost(String postUrl, String json) {
    //
    //     //获得Http客户端（可以理解为：你的先有一个浏览器，实际上HTTPClient与浏览器是不一的）
    //     CloseableHttpClient httpClient = HttpClientBuilder.create().build();
    //     //创建post请求
    //     //测试
    //     HttpPost httpPost = new HttpPost("http://www.ceic.ac.cn/ajax/search?page=1&&start=&&end=&&jingdu1=&&jingdu2=&&weidu1=&&weidu2=&&height1=&&height2=&&zhenji1=&&zhenji2=&&callback=&_=");
    //     // HttpPost httpPost = new HttpPost(postUrl);
    //
    //     StringEntity entity = new StringEntity(json, "UTF-8");
    //     //post请求是将参数放在请求体里面传过去的；这里将entity放入post请求中
    //     httpPost.setEntity(entity);
    //     httpPost.setHeader("Content-Type", "application/json;charset=utf8");
    //
    //     //响应模型
    //     CloseableHttpResponse response = null;
    //     try {
    //         //由客户端执行发送请求
    //         response = httpClient.execute(httpPost);
    //         //从响应模型中获取响应实体
    //         HttpEntity responseEntity = response.getEntity();
    //         System.out.println(responseEntity);
    //         //获取响应状态
    //         StatusLine statusLine = response.getStatusLine();
    //
    //         System.out.println("响应状态：" + response.getStatusLine());
    //         System.out.println("响应内容为:" + EntityUtils.toString(responseEntity));
    //
    //         int i = statusLine.getStatusCode();
    //         if (i == HttpStatus.SC_OK) {
    //             return true;
    //         }
    //
    //         return false;
    //
    //     } catch (IOException e) {
    //         e.printStackTrace();
    //     } finally {
    //         //释放资源
    //         if (httpClient != null) {
    //             try {
    //                 httpClient.close();
    //             } catch (IOException e) {
    //                 e.printStackTrace();
    //             }
    //         }
    //         if (response != null) {
    //             try {
    //                 response.close();
    //             } catch (IOException e) {
    //                 e.printStackTrace();
    //             }
    //         }
    //     }
    //     return false;
    //
    // }

    private RestTemplate getRestTemplate() throws NoSuchAlgorithmException, KeyStoreException, KeyManagementException {
        SSLContextBuilder builder = new SSLContextBuilder();
        builder.loadTrustMaterial(null, new TrustSelfSignedStrategy());
        // SSLConnectionSocketFactory sslConnectionSocketFactory = new SSLConnectionSocketFactory(builder.build(), NoopHostnameVerifier.INSTANCE);
        // CloseableHttpClient httpClient
        //         = HttpClients.custom()
        //         .setSSLHostnameVerifier(new NoopHostnameVerifier())
        //         .setSSLSocketFactory(sslConnectionSocketFactory)
        //         .build();
        // 添加忽略ssl证书start
        TrustStrategy acceptingTrustStrategy = (x509Certificates, authType) -> true;
        SSLContext sslContext = SSLContexts.custom().loadTrustMaterial(null, acceptingTrustStrategy).build();
        SSLConnectionSocketFactory sslConnectionSocketFactory = new SSLConnectionSocketFactory(sslContext, new NoopHostnameVerifier());

        HttpClientBuilder httpClientBuilder = HttpClients.custom();
        httpClientBuilder.setSSLSocketFactory(sslConnectionSocketFactory);
        CloseableHttpClient httpClient = httpClientBuilder.build();
        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
        factory.setHttpClient(httpClient);
        // 添加忽略证书end
        HttpComponentsClientHttpRequestFactory requestFactory
                = new HttpComponentsClientHttpRequestFactory();
        requestFactory.setHttpClient(httpClient);
        requestFactory.setConnectTimeout((int) Duration.ofSeconds(5).toMillis());
        requestFactory.setReadTimeout((int) Duration.ofSeconds(10).toMillis());

        return new RestTemplate(requestFactory);
    }
}

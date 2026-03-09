package com.zcdz.connector.vertx.utils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Util {
    public static String readJsonFile(String fileName) {
        try {
            File jsonFile = new File(fileName);
            if (!jsonFile.exists()) {
                return "{}";
            }
            FileReader fileReader = new FileReader(jsonFile);
            Reader reader = new InputStreamReader(new FileInputStream(jsonFile), StandardCharsets.UTF_8);
            int ch = 0;
            StringBuffer sb = new StringBuffer();
            while ((ch = reader.read()) != -1) {
                sb.append((char) ch);
            }
            fileReader.close();
            reader.close();
            String jsonStr = sb.toString();
            return jsonStr;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }


    public static String getMqttPwd(String encoded) {
        String o = null;
        o = new String(Base64.getDecoder().decode(encoded.getBytes()), StandardCharsets.UTF_8);
        String suffix = "bzdmm";
        return o + suffix;
    }

    public static Map<String, List<String>> parseDeviceMap(String deviceMapString) {
        Map<String, List<String>> configMap = new HashMap<>();
        if (deviceMapString.contains("|")) {
            String[] devices = deviceMapString.split("\\|");
            for (String device : devices) {
                int start_index = device.indexOf("[");
                int end_index = device.indexOf("]");
                String base_device = device.substring(0, start_index);
                String mobile_devices = device.substring(start_index + 1, end_index);
                List<String> mobile_device_list = Arrays.asList(mobile_devices.split(","));
                configMap.put(base_device, mobile_device_list);
            }
        } else {
            int start_index = deviceMapString.indexOf("[");
            int end_index = deviceMapString.indexOf("]");
            String base_device = deviceMapString.substring(0, start_index);
            String mobile_devices = deviceMapString.substring(start_index + 1, end_index);
            List<String> mobile_device_list = Arrays.asList(mobile_devices.split(","));
            configMap.put(base_device, mobile_device_list);
        }
        return configMap;
    }

}

package com.sky.utils; /**
 * 默认：
 */


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sky.exception.BaseException;
import lombok.val;
import org.springframework.web.util.UriUtils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.util.LinkedHashMap;
import java.util.Map;

public class SearchHttpAK {

    public static String URL = "https://api.map.baidu.com/directionlite/v1/driving?";
    public static String URL2 = "https://api.map.baidu.com/geocoding/v3/?";

    public static String AK = "jhA9xnwlewpU9m1GDYsBHNiO8agA5Z8K";
    // 商家地址
    public static final String LOC = "31.844269319610344,115.18733366759346";

    /**
     * 获取目的地与商家的距离是否大于5km
     * @param destination
     * @return
     * @throws Exception
     */
    public static Boolean getDistance(String destination) throws Exception {

        SearchHttpAK snCal = new SearchHttpAK();

        Map params = new LinkedHashMap<String, String>();
        params.put("origin", LOC);
        params.put("destination", destination);
        params.put("ak", AK);


        //获取距离
        val stringBuffer = snCal.requestGetAK(URL, params);
        String json= stringBuffer.toString();   //将buffer解析成字符串
        JSONObject obj = JSON.parseObject(json); //在转成json
         Integer distance = obj.getJSONObject("result")
                .getJSONArray("routes")
                .getJSONObject(0)
                .getInteger("distance");
        return distance > 5000 ;
    }

    public static String getLocation(String destination) throws Exception {

        SearchHttpAK snCal = new SearchHttpAK();

        Map params = new LinkedHashMap<String, String>();
        params.put("address", destination);
        params.put("output", "json");
        params.put("ak", AK);


        val stringBuffer = snCal.requestGetAK(URL2, params);
        val string = stringBuffer.toString();
        val jsonObject = JSONObject.parseObject(string);
        // location 是对象不是数组,用 getJSONObject,再分别取 lng / lat
        val location = jsonObject.getJSONObject("result").getJSONObject("location");
        val lng = location.getDouble("lng");
        val lat = location.getDouble("lat");
        // 拼成 "纬度,经度" 返回,方便直接作为 getDistance 的 origin/destination 参数
        return lat + "," + lng;
    }

    /**
     * 默认ak
     * 选择了ak，使用IP白名单校验：
     * 根据您选择的AK已为您生成调用代码
     * 检测到您当前的ak设置了IP白名单校验
     * 您的IP白名单中的IP非公网IP，请设置为公网IP，否则将请求失败
     * 请在IP地址为xxxxxxx的计算发起请求，否则将请求失败
     */
    public static StringBuffer requestGetAK(String strUrl, Map<String, String> param) throws Exception {
        if (strUrl == null || strUrl.length() <= 0 || param == null || param.size() <= 0) {
            throw new RuntimeException("Invalid parameters");
        }

        StringBuffer queryString = new StringBuffer();
        queryString.append(strUrl);
        for (Map.Entry<?, ?> pair : param.entrySet()) {
            queryString.append(pair.getKey() + "=");
            //    第一种方式使用的 jdk 自带的转码方式  第二种方式使用的 spring 的转码方法 两种均可
            //    queryString.append(URLEncoder.encode((String) pair.getValue(), "UTF-8").replace("+", "%20") + "&");
            queryString.append(UriUtils.encode((String) pair.getValue(), "UTF-8") + "&");
        }

        if (queryString.length() > 0) {
            queryString.deleteCharAt(queryString.length() - 1);
        }

        java.net.URL url = new URL(queryString.toString());
        System.out.println(queryString.toString());
        URLConnection httpConnection = (HttpURLConnection) url.openConnection();
        httpConnection.connect();

        InputStreamReader isr = new InputStreamReader(httpConnection.getInputStream());
        BufferedReader reader = new BufferedReader(isr);
        StringBuffer buffer = new StringBuffer();
        String line;
        while ((line = reader.readLine()) != null) {
            buffer.append(line);
        }
        reader.close();
        isr.close();
        return buffer;
    }

}
package com.tms.user.service;

import com.baidu.aip.ocr.AipOcr;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;

@Service
public class OcrService {

    private static final Logger log = LoggerFactory.getLogger(OcrService.class);

    @Autowired
    private AipOcr aipOcr;

    /**
     * 身份证识别
     * @param url 图片URL (公网可访问) 或 本地路径，或者直接传二进制
     *            这里简化：假设 MinIO URL 是公网可访问的，或者我们先下载再识别。
     *            AipOcr 支持本地路径或二进制数组。
     *            如果传 URL，需要 AipOcr.idcard(url, ...) 方法 (SDK 可能不支持直接传 URL，通常支持 path 或 byte[])
     *            
     *            为了简化 MVP，我们假设接收的是 byte[] 数据（在 Controller 层处理文件流）
     */
    public String ocrIdCard(byte[] fileBytes, boolean isFront) {
        try {
            HashMap<String, String> options = new HashMap<>();
            options.put("detect_direction", "true");
            options.put("detect_risk", "false");

            String idCardSide = isFront ? "front" : "back";
            JSONObject res = aipOcr.idcard(fileBytes, idCardSide, options);
            
            log.info("OCR Result: {}", res.toString(2));
            
            // 解析结果，这里简单返回 JSON 字符串，实际业务需解析为对象
            return res.toString();
        } catch (Exception e) {
            log.error("OCR 识别失败", e);
            throw new RuntimeException("OCR 识别失败: " + e.getMessage());
        }
    }
}

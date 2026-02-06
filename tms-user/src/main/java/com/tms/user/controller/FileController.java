package com.tms.user.controller;

import com.tms.common.core.Result;
import com.tms.user.service.FileService;
import com.tms.user.service.OcrService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/file")
public class FileController {

    @Autowired
    private FileService fileService;

    @Autowired
    private OcrService ocrService;

    /**
     * 上传文件
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        try {
            String url = fileService.upload(file);
            return Result.ok(url);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 身份证 OCR 识别
     */
    @PostMapping("/ocr/idcard")
    public Result<String> ocrIdCard(@RequestParam("file") MultipartFile file, 
                                    @RequestParam(value = "isFront", defaultValue = "true") boolean isFront) {
        try {
            // 1. 上传文件到 MinIO (可选，为了留档)
            String url = fileService.upload(file);
            
            // 2. 调用百度 OCR
            String result = ocrService.ocrIdCard(file.getBytes(), isFront);
            
            // 3. 返回识别结果 (包含 URL 和 OCR 数据)
            // 实际应封装为 VO
            return Result.ok(result, "文件URL: " + url);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
}

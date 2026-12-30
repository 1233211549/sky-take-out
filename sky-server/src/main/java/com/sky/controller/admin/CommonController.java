package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.utils.AliOssUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/admin/common")
@Api(tags = "通用接口")
@Slf4j
public class CommonController {

    @Autowired
    private AliOssUtil aliOssUtil;

    /**
     * 文件上传、
     * @param file
     * @return
     */
    @PostMapping("/upload")
    @ApiOperation("文件上传接口")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {

        try {
            //拿到原文件名称
            val originalFilename = file.getOriginalFilename();
            //获取文件后缀
            val substring = originalFilename.substring(originalFilename.lastIndexOf("."));
            //得到新文件名称
            String fileName =  UUID.randomUUID().toString() + substring;
            String upload = aliOssUtil.upload(file.getBytes(), fileName);
            log.info("filename:{}",upload);
            return Result.success(upload);
        } catch (IOException e) {
            log.error("文件上传失败：｛｝",e);
            return Result.error(e.getMessage());
        }
    }
}

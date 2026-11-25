package com.shizhuji.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传服务类
 */
@Service
public class FileService {

    @Value("${upload.path}")
    private String uploadPath;

    /**
     * 上传图片
     * @param file 上传的文件
     * @return 文件访问路径（如 /uploads/xxx.jpg）
     */
    public String uploadImage(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }
        // 获取文件扩展名
        String originalFilename = file.getOriginalFilename();
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        // 生成UUID文件名
        String filename = UUID.randomUUID().toString().replace("-", "") + ext;

        // 确保上传目录存在
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 保存文件
        File dest = new File(uploadPath + filename);
        file.transferTo(dest);

        // 返回访问路径
        return "/uploads/" + filename;
    }
}
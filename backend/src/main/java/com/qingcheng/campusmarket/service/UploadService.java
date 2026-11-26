package com.qingcheng.campusmarket.service;

import com.qingcheng.campusmarket.common.BizException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
public class UploadService {

    private static final Set<String> ALLOWED = new HashSet<>(Arrays.asList("jpg", "jpeg", "png", "webp"));
    private static final long MAX_SIZE = 5 * 1024 * 1024L;

    @Value("${app.upload-dir:./uploads/}")
    private String uploadDir;

    public String saveImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException("请选择要上传的图片");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BizException("图片大小不能超过 5MB");
        }
        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        int dot = original.lastIndexOf('.');
        String ext = dot < 0 ? "" : original.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!ALLOWED.contains(ext)) {
            throw new BizException("仅支持 JPG、PNG、WebP 格式的图片");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw new BizException("文件内容不是有效图片");
        }
        if (!"webp".equals(ext)) {
            try (InputStream in = file.getInputStream()) {
                BufferedImage image = ImageIO.read(in);
                if (image == null || image.getWidth() < 20 || image.getHeight() < 20) {
                    throw new BizException("图片无法识别或尺寸过小");
                }
            } catch (BizException e) {
                throw e;
            } catch (Exception e) {
                throw new BizException("图片读取失败，请更换图片");
            }
        }
        try {
            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
            Path dir = Paths.get(uploadDir, datePath).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
            Path target = dir.resolve(fileName).normalize();
            if (!target.startsWith(dir)) {
                throw new BizException("文件名不合法");
            }
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + datePath + "/" + fileName;
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("图片保存失败", e);
            throw new BizException("图片保存失败，请检查上传目录权限");
        }
    }
}

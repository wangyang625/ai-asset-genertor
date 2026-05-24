package com.wang.asset.common.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 文件操作工具类
 * 处理图片的保存、路径生成等
 */
public class FileUtil {

    /** 图片存储根目录 */
    private static final String IMAGE_BASE_PATH = "images/";

    /** 日期目录格式 */
    private static final String DATE_FORMAT = "yyyy/MM/dd";

    /**
     * 生成唯一文件名
     * 格式: UUID.png
     */
    public static String generateFileName() {
        return UUID.randomUUID().toString().replace("-", "") + ".png";
    }

    /**
     * 生成按日期归档的文件路径
     * 格式: images/2026/05/24/uuid.png
     *
     * @param fileName 文件名
     * @return 相对路径
     */
    public static String generateFilePath(String fileName) {
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern(DATE_FORMAT));
        return IMAGE_BASE_PATH + dateDir + "/" + fileName;
    }

    /**
     * 确保目录存在
     */
    public static void ensureDirectoryExists(String filePath) throws IOException {
        Path path = Paths.get(filePath).getParent();
        if (path != null && !Files.exists(path)) {
            Files.createDirectories(path);
        }
    }

    /**
     * 获取文件扩展名
     */
    public static String getFileExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(lastDot + 1).toLowerCase() : "";
    }

    /**
     * 校验是否为合法图片格式
     */
    public static boolean isValidImageFormat(String fileName) {
        String ext = getFileExtension(fileName);
        return "png".equals(ext);
    }
}
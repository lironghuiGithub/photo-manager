package com.lrh.photo;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.util.Date;
import java.util.regex.Pattern;
import java.util.zip.CRC32;

import com.lrh.photo.util.MD5Util;
import com.lrh.photo.util.PhotoTimeReader;
import com.lrh.photo.util.VideoTimeReader;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;

public class PhotoRenameV2 {
    // 支持的图片文件扩展名
    private static final String[] IMAGE_EXTENSIONS = { ".jpg", ".jpeg", ".png", ".gif", ".bmp", ".tiff", ".webp" };

    // 支持的视频文件扩展名
    private static final String[] VIDEO_EXTENSIONS = { ".mp4", ".mov", ".avi", ".mkv", ".flv", ".wmv", ".m4v" };
    // 文件名格式正则表达式 (yyyyMMddHHmmss)
    private static final Pattern FILENAME_PATTERN = Pattern.compile("\\d{14}");
    // CRC缓冲区大小
    private static final int BUFFER_SIZE = 8192;

    public static void main(String[] args) {
        // 源文件夹路径
        String sourceFolder = "D:\\李璟安\\src";
        // 目标文件夹路径
        String targetFolder = "D:\\李璟安\\dest";

        processFiles(sourceFolder, targetFolder);
    }

    /**
     * 处理文件夹中的所有文件
     * 
     * @param sourceFolder 源文件夹路径
     * @param targetFolder 目标文件夹路径
     */
    public static void processFiles(String sourceFolder, String targetFolder) {
        File sourceDir = new File(sourceFolder);
        File targetDir = new File(targetFolder);

        // 检查源文件夹是否存在
        if (!sourceDir.exists() || !sourceDir.isDirectory()) {
            System.out.println("源文件夹不存在或不是文件夹: " + sourceFolder);
            return;
        }

        // 创建目标文件夹（如果不存在）
        if (!targetDir.exists()) {
            targetDir.mkdirs();
        }

        // 遍历源文件夹中的所有文件
        File[] files = sourceDir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    processFile(file, targetDir);
                } else if (file.isDirectory()) {
                    // 递归处理子文件夹
                    processFiles(file.getAbsolutePath(), targetFolder);
                }
            }
        }
    }

    /**
     * 处理单个文件
     * 
     * @param sourceFile 源文件
     * @param targetDir  目标文件夹
     */
    private static void processFile(File sourceFile, File targetDir) {
        String fileName = sourceFile.getName();
        String extension = getFileExtension(fileName).toLowerCase();
        String fileNameWithoutExtension = getFileNameWithoutExtension(fileName);
        Date shootingTime = null;

        try {
            // 如果原文件名已经是 yyyyMMddHHmmss 格式，直接使用该时间
            if (isFormattedFileName(fileNameWithoutExtension)) {
                try {
                    shootingTime = DateUtil.parse(fileNameWithoutExtension, "yyyyMMddHHmmss");
                    System.out.println("使用原文件名时间: " + fileName);
                } catch (Exception e) {
                    // 解析失败则继续使用正常流程
                    System.out.println("原文件名时间解析失败，使用正常流程: " + fileName);
                }
            }

            // 如果没有从文件名获取到时间，则通过元数据获取
            if (shootingTime == null) {
                // 判断文件类型并获取拍摄时间
                if (isImageFile(extension)) {
                    shootingTime = PhotoTimeReader.getPhotoShootingTime(sourceFile);
                } else if (isVideoFile(extension)) {
                    shootingTime = VideoTimeReader.getShootingTime(sourceFile);
                }
            }
            // 如果获取不到拍摄时间，使用文件最后修改时间
            if (shootingTime == null) {
                shootingTime = new Date(sourceFile.lastModified());
            }

            // 生成新的文件名并处理冲突
            String newFileName = generateUniqueFileName(shootingTime, extension, sourceFile, targetDir);
            if (newFileName != null) {
                // 根据年份创建子文件夹
                String year = DateUtil.format(shootingTime, "yyyy");
                File yearDir = new File(targetDir, year);
                if (!yearDir.exists()) {
                    yearDir.mkdirs();
                }
                File targetFile = new File(yearDir, newFileName);
                // 复制文件到目标文件夹
                FileUtil.copy(sourceFile, targetFile, true);
                System.out.println("已处理文件: " + fileName + " -> " + year + "/" + newFileName);
            } else {
                System.out.println("跳过文件（MD5相同）: " + fileName);
            }

        } catch (Exception e) {
            System.err.println("处理文件失败: " + fileName + ", 错误: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 生成唯一的文件名，处理文件名冲突
     * 
     * @param date       拍摄时间
     * @param extension  文件扩展名
     * @param sourceFile 源文件
     * @param targetDir  目标文件夹
     * @return 唯一的文件名，如果文件已存在且MD5相同则返回null
     */
    private static String generateUniqueFileName(Date date, String extension, File sourceFile, File targetDir) {
        Date currentDate = date;

        // 循环查找唯一文件名
        while (true) {
            // 格式化为年月日时分秒
            String baseFileName = DateUtil.format(currentDate, "yyyyMMddHHmmss");
            String newFileName = baseFileName + extension;

            // 构造目标文件路径（包含年份子文件夹）
            String year = DateUtil.format(currentDate, "yyyy");
            File yearDir = new File(targetDir, year);
            File targetFile = new File(yearDir, newFileName);

            // 如果目标文件不存在，直接返回文件名
            if (!targetFile.exists()) {
                return newFileName;
            }

            // 如果目标文件存在，检查是否为同一文件（MD5比较）
            if (isSameFile(sourceFile, targetFile)) {
                return null; // 文件相同，返回null表示跳过
            }

            // 文件不同，将时间增加1秒后继续尝试
            currentDate = DateUtil.offsetSecond(currentDate, 1);

            // 防止无限循环，设置一个合理的上限
            if (Math.abs(currentDate.getTime() - date.getTime()) > 3600000L) { // 超过1小时则退出
                System.out.println("警告：无法找到唯一的文件名，使用原始时间戳");
                String fallbackName = DateUtil.format(date, "yyyyMMddHHmmss") + System.currentTimeMillis() % 10000
                        + extension;
                return fallbackName;
            }
        }
    }

    /**
     * 比较两个文件是否相同（通过MD5）
     * 
     * @param file1 文件1
     * @param file2 文件2
     * @return 是否为相同文件
     */
    private static boolean isSameFile(File file1, File file2) {
        try {
            // 如果两个文件都存在，比较MD5
            if (file1.exists() && file2.exists()) {
                long crc1 = getFileCRC32(file1);
                long crc2 = getFileCRC32(file2);
                return crc1 == crc2;
            }
        } catch (Exception e) {
            System.err.println("MD5比较失败: " + e.getMessage());
        }
        return false;
    }

    /**
     * 计算文件的CRC32值
     * 
     * @param file 文件
     * @return CRC32值
     * @throws Exception 计算异常
     */
    private static long getFileCRC32(File file) throws Exception {
        CRC32 crc32 = new CRC32();
        try (FileInputStream fis = new FileInputStream(file);
                BufferedInputStream bis = new BufferedInputStream(fis)) {

            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;

            while ((bytesRead = bis.read(buffer)) != -1) {
                crc32.update(buffer, 0, bytesRead);
            }

            return crc32.getValue();
        }
    }

    /**
     * 判断是否为图片文件
     * 
     * @param extension 文件扩展名
     * @return 是否为图片文件
     */
    private static boolean isImageFile(String extension) {
        for (String imgExt : IMAGE_EXTENSIONS) {
            if (imgExt.equals(extension)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否为视频文件
     * 
     * @param extension 文件扩展名
     * @return 是否为视频文件
     */
    private static boolean isVideoFile(String extension) {
        for (String videoExt : VIDEO_EXTENSIONS) {
            if (videoExt.equals(extension)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取文件扩展名
     * 
     * @param fileName 文件名
     * @return 文件扩展名（包含点号）
     */
    private static String getFileExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0) {
            return fileName.substring(lastDotIndex);
        }
        return "";
    }

    /**
     * 获取不包含扩展名的文件名
     * 
     * @param fileName 完整文件名
     * @return 不包含扩展名的文件名
     */
    private static String getFileNameWithoutExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0) {
            return fileName.substring(0, lastDotIndex);
        }
        return fileName;
    }

    /**
     * 判断文件名是否已经是目标格式 (yyyyMMddHHmmss)
     * 
     * @param fileNameWithoutExtension 不包含扩展名的文件名
     * @return 是否为格式化文件名
     */
    private static boolean isFormattedFileName(String fileNameWithoutExtension) {
        return fileNameWithoutExtension.length() == 14 &&
                FILENAME_PATTERN.matcher(fileNameWithoutExtension).matches();
    }

}

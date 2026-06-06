package com.lrh.photo;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.zip.CRC32;

import com.lrh.photo.util.MD5Util;

import cn.hutool.core.io.FileUtil;

/**
 * @version 1.0.0
 * @auther lironghui
 * @date 2022/10/29
 */
public class PhotoFindDuplicate {
    private static final long MIN_LENGTH = 500 * 1024; // 500kb
    private static final String SRC = "D:\\李璟安";
        // CRC缓冲区大小
    private static final int BUFFER_SIZE = 8192;

    public static void main(String[] args) throws Exception {
        File srcDir = new File(SRC);
        File[] files = srcDir.listFiles();
        Map<Long, List<File>> lengthPathMap = Arrays.stream(files).collect(Collectors.groupingBy(File::length));
        Map<String, List<String>> md5PathMap = new HashMap<>();
        List<File> fileList = lengthPathMap.values().stream().filter(e -> e.size() > 1).flatMap(e -> e.stream())
                .collect(Collectors.toList());
        for (File file : fileList) {
            String md5 = MD5Util.getMD5(FileUtil.readString(file, Charset.defaultCharset()));
            List<String> list = md5PathMap.computeIfAbsent(md5, e -> new ArrayList<>());
            list.add(file.getName());
        }
        for (List<String> list : md5PathMap.values()) {
            if (list.size() > 1) {
                System.out.println("duplicate file :" + Arrays.toString(list.toArray()));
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

}

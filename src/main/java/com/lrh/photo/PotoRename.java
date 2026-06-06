package com.lrh.photo;

import com.lrh.photo.util.DateUtil;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.FileNameUtil;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Hello world!
 */
public class PotoRename {
    public static final String TIME_FORMAT = "yyyyMMddHHmmss";
    private static final String SRC = "D:\\李璟安\\src";
    private static final String DEST = "D:\\李璟安\\dest";


    public static void main(String[] args) {
        File srcDir = new File(SRC);
        File[] files = srcDir.listFiles();
        List<String> logList = new ArrayList<>(files.length);
        System.out.println("**********************start**********************");
        for (int i = 0; i < files.length; i++) {
            File srcFile = files[i];
            String fileName = FileNameUtil.getName(srcFile.getAbsolutePath());
            try {
                String targetName = dealName(fileName);
                File targetFile = new File(DEST, targetName);
                FileUtil.copyFile(srcFile, targetFile);
                logList.add("srcName=" + fileName + "---- targetName=" + targetName);
            } catch (Exception e) {
                System.err.println("dealName error:" + fileName);
                e.printStackTrace();
            }
        }
        File logFile = new File(DEST, "1.txt");
        try {
            FileUtil.writeLines( logList, logFile, Charset.defaultCharset());
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("**********************end**********************");
    }

    /**
     * 解析不同格式的文件名
     *
     * @param fileName
     * @return
     */
    private static String dealName(String fileName) {
        if (fileName.startsWith("VID")) {
            fileName = fileName.replace("VID", "").replace("_", "");
        } else if (fileName.startsWith("IMG")) {
            fileName = fileName.replace("IMG", "").replace("_", "");
        } else if (fileName.startsWith("Screenshot")) {
            fileName = fileName.replace("Screenshot", "").replace("_", "");
        } else if (fileName.startsWith("wx_camera_")) {
            fileName = fileName.replace("wx_camera_", "").replace("_", "");
            fileName = parseTimeStampName(fileName);
        } else if (fileName.startsWith("mmexport")) {
            fileName = fileName.replace("mmexport", "").replace("_", "");
            fileName = parseTimeStampName(fileName);
        } else if (fileName.startsWith("wxcamera")) {
            fileName = fileName.replace("wxcamera", "").replace("_", "");
            fileName = parseTimeStampName(fileName);
        } else if (fileName.startsWith("wx_camera_")) {
            fileName = fileName.replace("wx_camera_", "").replace("_", "");
            fileName = parseTimeStampName(fileName);
        } else if (fileName.startsWith(".trashed-")) {
            fileName = fileName.replace(".trashed-", "").replace("_", "");
            fileName=fileName.substring(14);
        } else {
            System.out.println("未识别文件名：" + fileName);
            return fileName;
        }
        fileName = remmoveUnknownSuffix(fileName);
        fileName = checkFileExistsAndRename(fileName);
        return fileName;
    }

    /**
     * 文件名是时间戳解析成 图片格式
     *
     * @param fileName 1665064539585.jpg
     * @return 20221006215539.jpg
     */
    private static String parseTimeStampName(String fileName) {
        String baseName = FilenameUtils.getBaseName(fileName);
        String extension = FilenameUtils.getExtension(fileName);
        return DateUtil.format(new Date(Long.parseLong(baseName)), TIME_FORMAT) + "." + extension;
    }

    /**
     * 移除未知的文件后缀名
     *
     * @param fileName 20220718115942com.ss.android.ugc.aweme.jpg
     * @return 20220718115942.jpg
     */
    private static String remmoveUnknownSuffix(String fileName) {
        String baseName = FilenameUtils.getBaseName(fileName);
        String extension = FilenameUtils.getExtension(fileName);
        if (baseName.length() > "20220718115942".length()) {
            baseName = StringUtils.left(baseName, "20220718115942".length());
        }
        return baseName + "." + extension;
    }

    /**
     * 如果存在重名文件则 文件名时间戳+1
     *
     * @param fileName
     * @return
     */
    private static String checkFileExistsAndRename(String fileName) {
        String extension = FilenameUtils.getExtension(fileName);
        while (new File(DEST, fileName).exists()) {
            String baseName = FilenameUtils.getBaseName(fileName);
            long fileNameLong = Long.parseLong(baseName) + 1;
            fileName = fileNameLong + "." + extension;
        }
        return fileName;
    }
}

package com.lrh.photo.util;

import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Metadata;
import com.drew.metadata.MetadataException;
import com.drew.metadata.exif.ExifSubIFDDirectory;

import cn.hutool.core.date.DateUtil;

import java.io.File;
import java.util.Date;

public class PhotoTimeReader {
      // 设置最小有效日期为2022年1月1日
    private static final Date MIN_DATE = DateUtil.parse("2020-01-01");
    public static Date getPhotoShootingTime(File photoFile) throws Exception {
        // 解析文件元数据
        Metadata metadata = ImageMetadataReader.readMetadata(photoFile);

        // 获取EXIF子目录（存储拍摄时间等信息）
        ExifSubIFDDirectory exifDir = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory.class);
        if (exifDir != null) {
            // 优先获取拍摄时间标签（标签ID：36867）
            Date shootingTime = exifDir.getDate(ExifSubIFDDirectory.TAG_DATETIME_ORIGINAL);
            if (shootingTime != null && isValidDate(shootingTime)) {
                return DateUtil.offsetHour(shootingTime, -8);
            }

            // 如果原始拍摄时间不存在，尝试获取其他时间信息
            Date dateTime = exifDir.getDate(ExifSubIFDDirectory.TAG_DATETIME);
            if (dateTime != null && isValidDate(dateTime)) {
                return DateUtil.offsetHour(dateTime, -8);
            }

            Date digitizedTime = exifDir.getDate(ExifSubIFDDirectory.TAG_DATETIME_DIGITIZED);
            if (digitizedTime != null && isValidDate(digitizedTime)) {
                return DateUtil.offsetHour(digitizedTime, -8);
            }
        }

        // 如果EXIF中没有时间信息，返回文件最后修改时间
        long lastModified = photoFile.lastModified();
        if (lastModified > 0) {
            Date fileModifiedTime = new Date(lastModified);
            // 检查文件修改时间是否有效
            if (isValidDate(fileModifiedTime)) {
                return fileModifiedTime;
            }
        }
        // 如果都无法获取时间，返回null
        return null;
    }
    
    /**
     * 检查日期是否有效
     * @param date 待检查的日期
     * @return 如果日期有效返回true，否则返回false
     */
    private static boolean isValidDate(Date date) {
        // 检查日期是否为null
        if (date == null) {
            return false;
        }
        
        // 检查日期是否在合理范围内
        // 不能早于设定的最小日期，也不能晚于当前时间1天
        Date nowPlusOneDay = DateUtil.offsetDay(new Date(), 1);
        return !date.before(MIN_DATE) && !date.after(nowPlusOneDay);
    }

    public static void main(String[] args) {
        File photo = new File("D:\\测试\\src\\20221006213815.jpg");

        try {
            Date shootingTime = getPhotoShootingTime(photo);
            System.out.println("拍摄时间：" + DateUtil.formatDateTime(shootingTime));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
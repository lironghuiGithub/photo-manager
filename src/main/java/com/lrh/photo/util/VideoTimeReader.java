package com.lrh.photo.util;

import com.coremedia.iso.IsoFile;
import com.coremedia.iso.boxes.Container;
import com.coremedia.iso.boxes.MovieHeaderBox;

import cn.hutool.core.date.DateUtil;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;

public class VideoTimeReader {
    private static final Date MIN_DATE=DateUtil.parse("2020-01-01");
    /**
     * 读取 MP4/MOV 视频的拍摄时间（基于文件元数据）
     * 
     * @param videoFile 视频文件
     * @return 拍摄时间（Date类型），若无法获取则返回 null
     */
    public static Date getShootingTime(File videoFile) {
        if (videoFile == null || !videoFile.exists() || !videoFile.isFile()) {
            System.out.println("视频文件不存在或不是有效文件");
            return null;
        }

        IsoFile isoFile = null;
        try {
            isoFile = new IsoFile(videoFile.getAbsolutePath());

            // 直接获取 MovieBox，然后获取 MovieHeaderBox
            if (isoFile.getMovieBox() != null && isoFile.getMovieBox().getMovieHeaderBox() != null) {
                MovieHeaderBox movieHeaderBox = isoFile.getMovieBox().getMovieHeaderBox();

                // 获取创建时间
                Date creationTime = movieHeaderBox.getCreationTime();

                // 检查是否为无效时间（接近1904年）
                if (creationTime != null && !isValidDate(creationTime)) { // 1970年1月2日之前
                    // 如果时间接近1904年，可能是无效的时间戳，使用文件修改时间
                    System.out.println("检测到无效的视频时间戳: " + creationTime);
                    return new Date(videoFile.lastModified());
                }

                return creationTime;
            } else {
                System.out.println("未找到视频元数据头信息");
                return null;
            }

        } catch (Exception e) {
            System.out.println("读取视频文件失败：" + e.getMessage());
            e.printStackTrace();
        } finally {
            if (isoFile != null) {
                try {
                    isoFile.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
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

    // 测试方法
    public static void main(String[] args) {
        File videoFile = new File("D:\\测试\\src\\20221006213841.mp4");
        Date shootingTime = getShootingTime(videoFile);
        if (shootingTime != null) {
            System.out.println("拍摄时间" + DateUtil.formatDateTime(shootingTime));
        } else {
            System.out.println("无法获取时间");
        }
    }
}

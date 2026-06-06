package com.lrh.photo;

import java.io.File;
import java.util.Arrays;
import java.util.function.Consumer;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.FileNameUtil;

/**
 * @version 1.0.0
 * @auther lironghui
 * @date 2022/10/29
 */
public class FindMinImage {
    private static final long MIN_LENGTH = 1024 * 1024; // 500kb
    private static final String SRC = "D:\\李璟安\\2022";
    private static final String DEST = "D:\\李璟安\\min";

    public static void main(String[] args) throws Exception {
        File srcDir = new File(SRC);
        Arrays.stream(srcDir.listFiles()).filter(e -> e.length() < MIN_LENGTH)
                .forEach(new Consumer<File>() {
                    @Override
                    public void accept(File file) {
                        try {

                            FileUtil.copyFile(file, new File(DEST, FileNameUtil.getName(file.getAbsolutePath())));
                        } catch (Exception e) {
                            System.out.println("error:" + file.getAbsolutePath());
                            e.printStackTrace();
                        }
                    }
                });
    }
}

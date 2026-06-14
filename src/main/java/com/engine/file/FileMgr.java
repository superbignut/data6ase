package com.engine.file;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.HashMap;
import java.util.Map;

import com.engine.buffer.Page;

/*
 * 文件管理器，底层最关键的对象(没有之一)
 * 
 * 1. 日志需要写到文件中
 * 2. 缓存需要写到文件中
 */
public class FileMgr {

    private final String dbDirectory; // 数据库保存目录
    private final Map<String, RandomAccessFile> openFiles = new HashMap<>(); // 打开的文件
    private final int blockSize; // blockSize 定义在这里

    public FileMgr(String dbDir, int blockSize) {
        this.blockSize = blockSize;
        this.dbDirectory = dbDir;
    }

    /*
     * 将数据写到文件中
     */
    public void write(BlockId blockId, Page content) {

    }

    /*
     * 把数据读到content中返回
     */
    public void read(BlockId blockId, Page content) {

    }

    /*
     * 返回当前文件的长度 / blockSize
     */
    public int length(String fileName) {
        try {
            RandomAccessFile f = getFile(fileName);
            return (int) f.length() / this.blockSize;
        } catch (IOException e) {
            throw new RuntimeException("FileMgr length Exception");
        }
    }

    /*
     * 在现有的文件上追加一个block的大小，用于日志追加
     * 这里相当于把文件扩充，从write中剥离了出来
     * 扩容就是扩容，写入就是写入
     */
    public BlockId append(String fileName){

        return null;
    }   

    private RandomAccessFile getFile(String fileName) throws IOException {
        RandomAccessFile f = this.openFiles.get(fileName);
        if (f == null) {
            File file = new File(dbDirectory, fileName);
            f = new RandomAccessFile(file, "rws"); // 同步写入到磁盘， 这个特性可以保证数据不会被操作系统缓存
            openFiles.put(fileName, f);
        }
        return f;
    }

}

package com.engine.buffer;

import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/*
 * page 只将功能为：缓存数据 int 类型、 string类型的写入和读取
 * 
 * int类型只有辅助作用，主要是string类型（byte[]类型），用来作为关键内容的写入 * 
 * 其中日志模块，用到的就都是 byte[] 的写入
 */
public class Page {

    private final ByteBuffer bb; // bb 是一个固定大小的（blockSize）字节缓冲区
    public final static Charset CharacterSet = StandardCharsets.US_ASCII;

    public Page(int blockSize) {
        // 在JVM堆外分配内存，不会受到JVN的GC管理, 并且如果是读到JVM堆的话，需要多copy一步：os file -> os mem -> jvm heap
        this.bb = ByteBuffer.allocateDirect(blockSize);
    }

    public Page(byte[] bytes) {
        this.bb = ByteBuffer.wrap(bytes);
    }

    /*
     * 在指定的位置写入int
     */
    public void setInt(int offset, int value) {
        bb.putInt(offset, value);
    }

    /*
     * 在指定的位置写入String和长度
     */
    public void setString(int offset, String value) {
        byte[] bytes = value.getBytes();
        this.setBytes(offset, bytes);
    }

    /*
     * 将字节数组写入缓存中，实际为先写入数组长度，再写入字节数组
     */
    public void setBytes(int offset, byte[] bytes) {
        bb.position(offset);
        bb.putInt(bytes.length);
        bb.put(bytes);
    }

    /*
     * 获取指定位置的int类型
     */
    public int getInt(int offset) {
        return bb.getInt(offset);
    }

    /*
     * 获取指定位置缓存的字符串
     */
    public String getString(int offset) {
        byte[] bytes = this.getBytes(offset);
        return new String(bytes, CharacterSet);
    }

    /*
     * 获取指定位置缓存的字节数组
     */
    public byte[] getBytes(int offset) {
        // 定位
        bb.position(offset);
        // 获取长度并，自增
        int len = bb.getInt();
        // 生成字符串
        byte[] bytes = new byte[len];
        // 获取字符串
        bb.get(bytes);
        // 返回
        return bytes;
    }

    /*
     * 返回全部缓冲数组
     */
    public ByteBuffer contents(){
        bb.position(0);
        return bb;
    }


}

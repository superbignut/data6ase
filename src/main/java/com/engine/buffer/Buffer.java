package com.engine.buffer;

import com.engine.file.BlockId;
import com.engine.file.FileMgr;
import com.engine.log.LogMgr;

/**
 * buffer的主要功能为缓存一个block的数据，对于一个 blockId 所确定的唯一的一个块 buffer将其读取到内存中
 *
 * 缓存，所有的事务的写入，最后都对应了写到缓存，以及flash到文件
 *
 * 但是这个buffer具体怎么被事务所修改，由外部的锁来决定，buffer自身不去管理（功能划分）
 *
 */
public class Buffer {

    public Page content;
    private int pins;
    public LogMgr lm;
    public FileMgr fm;
    private int lsn;
    private BlockId blockId;
    private int txNum = -1; // 这个buffer 当前正在被哪一个事务修改

    public Buffer(Page content) {
        this.content = content;
    }

    public Page connect() {
        return this.content;
    }

    public void assignToBlock(BlockId blockId) {
        this.blockId = blockId;
    }

    /*
     * 标记这个缓存正在被使用
     */
    public void pin() {
        this.pins++;
    }

    public void unpin() {
        this.pins--;
    }


    /*
     * 判断这个buffer是否被使用中
     */
    public boolean hasPinned() {
        return this.pins > 0;
    }


    /*
     * 将缓存的数据写入文件
     * 1. 先将 log 落盘
     * 2. 再将 缓存 落盘
     */
    public void flash() {
        lm.flush(lsn);
        fm.write(blockId, content);
    }

    public int add(int a, int b) {
        return a + b;
    }
}

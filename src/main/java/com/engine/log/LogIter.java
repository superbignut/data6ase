package com.engine.log;

import java.util.Iterator;

import com.engine.buffer.Page;
import com.engine.file.BlockId;
import com.engine.file.FileMgr;

public class LogIter implements Iterator<byte[]> {

    private final FileMgr fm;
    private int currentPos;
    private final Page logPage;
    private BlockId currentBlkId;

    public LogIter(FileMgr fm, BlockId blkId) {
        this.fm = fm;
        this.currentBlkId = blkId;

        byte[] bytes = new byte[fm.blockSize()];
        logPage = new Page(bytes);
        // 从这个块开始遍历
        moveToBlock(blkId);
    }

    @Override
    public boolean hasNext() {
        // 当前块没到边界 或者 总体的块没到0
        return currentPos < fm.blockSize() || currentBlkId.blockNum() > 0;
    }

    @Override
    public byte[] next() {
        /*
         * 如果到了这一块的起点，则移动到之前的一块
         */
        if(currentPos == fm.blockSize()) {
            BlockId nextBlkId = new BlockId(currentBlkId.fileName(), currentBlkId.blockNum() - 1);
            moveToBlock(nextBlkId);
        }
        /*
         * 读取、更新pos
         */
        byte[] ret = logPage.getBytes(currentPos);
        currentPos  = currentPos + Integer.BYTES + ret.length;

        return ret;
    }

    /*
     * 从这个块开始遍历，更新currentBlock, 更新page缓存
     */
    private void moveToBlock(BlockId blkId){
        fm.read(blkId, logPage);
        currentPos = logPage.getInt(0);
        currentBlkId = blkId;
    }

    
}
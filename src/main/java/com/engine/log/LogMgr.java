package com.engine.log;

import java.util.Iterator;

import com.engine.buffer.Page;
import com.engine.file.BlockId;
import com.engine.file.FileMgr;


/*
 * 日志管理器，平常log数据都存在缓存中，在flash 的时候写到文件中
 * 
 * logMgr是全局共用的
 * 
 */
public class LogMgr {

    private final Page logPage;
    private final FileMgr fm;
    private int lsnSaved;
    private final String logFile;
    private BlockId currentBlock;
    private int lsn = 0;

    /*
     * 初始化日志管理器，初始化日志缓存
     * 如果日志文件不存在，也要初始化日志文件
     */
    public LogMgr(FileMgr fm, String logFile) {
        this.fm = fm;
        this.logFile = logFile;

        byte[] bytes = new byte[fm.blockSize()];
        logPage = new Page(bytes);

        /*
         * 通过读取日志文件的长度，来判断是不是第一次生成
         */
        int logSize = fm.length(logFile);
        if (logSize == 0) {
            // 如果日志文件为空，则新建块
            currentBlock = appendNewBlock();
        } else {
            currentBlock = new BlockId(logFile, logSize - 1);
            // 把最近的一个日志读出来
            fm.read(currentBlock, logPage);
        }

    }

    /*
     * LogIter是从文件开始读，所以遍历前先flush一下，可以保证
     * 此时的数据都被写入到文件
     */
    public Iterator<byte[]> Iterator(){
        flush();
        return new LogIter(fm, currentBlock);
    }


    /*
     * 在日志文件中追加字符串，如果缓存要满了就flush，并给文件分配新的block
     */
    public synchronized int append(byte[] bytes) {
        int boundary = logPage.getInt(0);

        // 0. 多计算4个缓存的字节数，因为要写入字节长度
        int bytesNeed = bytes.length + Integer.BYTES;
        /*
         * 如果缓存中所剩的字节数少于所需
         */
        if (boundary - bytesNeed < Integer.BYTES) {
            // 1. 现有的缓存落盘（后面的缓存无用了）
            flush();
            // 2. 新增块
            currentBlock = appendNewBlock();
            // 3. 获得缓存 boundary
            boundary = logPage.getInt(0);
        }

        // 更新写入位置
        boundary = boundary - bytesNeed;

        // 字节写入
        logPage.setBytes(boundary, bytes);

        // 更新boundary
        logPage.setInt(0, boundary);

        lsn += 1;

        // 返回lsn
        return lsn;
    }


    /*
     * 申请一个新的块，并清空块的边界、清空缓存的边界
     */
    private BlockId appendNewBlock() {
        // 申请新文件块
        BlockId blkId = this.fm.append(logFile);
        // 清空缓存
        logPage.setInt(0, fm.blockSize());
        /*
         * 更新边界,这里给把边界更新到文件里，防止读配置文件时发现一个空的块
         */
        fm.write(blkId, logPage);

        return blkId;
    }


    /*
     * 写入
     */
    public void flush() {
        fm.write(currentBlock, logPage);
        lsnSaved = lsn;
    }

    /*
     * 如果lsn已经被写入了，这里就不用写入了
     */
    public void flush(int lsn) {
        if (lsn > lsnSaved) {
            this.flush();
        }
    }
}

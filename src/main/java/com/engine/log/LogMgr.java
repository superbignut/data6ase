package com.engine.log;

import com.engine.buffer.Page;
import com.engine.file.FileMgr;


/*
 * 日志管理器，平常log数据都存在缓存中，在flash 的时候写到文件中
 * 
 */

public class LogMgr {
    private Page content;
    private FileMgr logFile;
    private int lsnSaved;

    public LogMgr() {

    }


    /*
     * 写入
     */
    public void flush() {
        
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

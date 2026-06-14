package com.engine.file;

/**
 * 这个blockId 的功能为： 一个文件可以包含很多个 block，这个blockId 就用于定位到底是
 * 一个文件fileName的 哪一个block
 */

public class BlockId {

    private final String fileName;
    private final int blockNum;

    public BlockId(String fileName, int blockNum) {
        this.blockNum = blockNum;
        this.fileName = fileName;
    }

    public String fileName (){
        return this.fileName;
    }

    public int blockNum (){
        return this.blockNum;
    }
    
    @Override
    public String toString(){
        return String.format("BlockId fileName: %s, blockId: %d", this.fileName, this.blockNum);
    }

}


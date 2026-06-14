package com.engine.app;

import com.engine.buffer.Buffer;
import com.engine.file.BlockId;

/**
 * Hello world!
 */
public class App {
    public static void main(String[] args) {
        System.out.println("Hello World!");
        System.out.println("yes");

        Buffer buff = new Buffer(null);
        int c = buff.add(1, 2);
        System.out.println(c);


        BlockId  test = new BlockId("111", 111);

        System.out.println(test);
    }
}

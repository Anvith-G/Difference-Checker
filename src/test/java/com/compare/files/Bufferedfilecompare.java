package com.compare.files;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Path;

public class Bufferedfilecompare {
	public static long filesCompareByByte(Path path1, Path path2) throws IOException {
	    try (BufferedInputStream fis1 = new BufferedInputStream(new FileInputStream(path1.toFile()));
	         BufferedInputStream fis2 = new BufferedInputStream(new FileInputStream(path2.toFile()))) {
	        
	        int ch = 0;
	        long pos = 1;
	        while ((ch = fis1.read()) != -1) {
	            if (ch != fis2.read()) {
	                return pos;
	            }
	            pos++;
	        }
	        if (fis2.read() == -1) {
	            return -1;
	        }
	        else {
	            return pos;
	        }
	    }
	}
	public static void main(String[] args) throws Exception {
		Path path1=Path.of("D:\\Compare\\leftfile.txt");
		Path path2=Path.of("D:\\Compare\\rightfile.txt");
		System.out.println( filesCompareByByte(path1,path2));
	}

}

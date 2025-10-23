package com.fonepaisa.fpportal.branch;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.apache.log4j.Logger;
public class ZipFileProcessing {
	static Logger logger = Logger.getLogger(ZipFileProcessing.class);
	/* csv to zip */
	public static void CsvToZip(String fileLocation,String fileName){
		{
	    	byte[] buffer = new byte[1024];
	    	try{
	    		FileOutputStream fos = new FileOutputStream(fileLocation+"\\"+fileName+".zip");
	    		ZipOutputStream zos = new ZipOutputStream(fos);
	    		ZipEntry ze= new ZipEntry(fileName+".csv");
	    		zos.putNextEntry(ze);
	    		FileInputStream in = new FileInputStream(fileLocation+"\\"+fileName+".csv");
	    		int len;
	    		while ((len = in.read(buffer)) > 0) {
	    			zos.write(buffer, 0, len);
	    		}
	    		in.close();
	    		zos.closeEntry();
	    		//remember close it
	    		zos.close();
	    	}catch(IOException ex){
	    	   ex.printStackTrace();
	    	}
	    }
	}
	/*zip to byte array-->> to store in db in the blob type */
	public static byte[] zipToByteArray(String fileName){
        File file = new File(fileName);

        byte[] b = new byte[(int) file.length()];
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            fileInputStream.read(b);
            fileInputStream.close();
        }catch (FileNotFoundException e) {
            logger.info("File Not Found.");
            e.printStackTrace();
        }catch (IOException e1) {
            logger.info("Error Reading The File.");
            e1.printStackTrace();
        }
        return b;
    }	
	/* this method can be used to convert byte array to zip 
	 * when we need to get stored file(byte array in blob type) in the db 
	 * to zip again*/
/*	public static void byteArrayToZip(byte[] fileContent){
        try {
            FileOutputStream fos = new FileOutputStream("C:\\Users\\sunil_000\\Desktop\\test123.zip");

            fos.write(fileContent);
            fos.close();
        }catch(FileNotFoundException ex){
            System.out.println("FileNotFoundException : " + ex);
        }catch(IOException ioe)  {
            System.out.println("IOException : " + ioe);
        }
    }*/
	
}

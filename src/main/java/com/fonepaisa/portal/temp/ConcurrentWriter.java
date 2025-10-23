package com.fonepaisa.portal.temp;

import java.io.IOException;
import java.util.Random;

import com.fonepaisa.portal.common.FileManager;

public class ConcurrentWriter extends Thread {
 
 FileManager fileManager;
 
 public ConcurrentWriter(String description, FileManager fileManager) throws IOException { 
     super(description); 
     this.fileManager = fileManager;
 }

 public void run() {  
  Random r = new Random();
  int wait = r.nextInt(10000);
  
  try {
   Thread.sleep(wait);
  } catch (InterruptedException e) {
   e.printStackTrace();
  }
  
  try {
   fileManager.push(getName());
  } catch (IOException e) {
   e.printStackTrace();
  }
  System.out.println("Finished Thread:" + getName());
 }

}

package org.scraper;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.concurrent.locks.ReentrantLock;

import org.scraper.CLIArgumentHandler.AppConfig.OutputFormat;

public class DataWriter implements AutoCloseable {
  private final OutputFormat format;
  private final ReentrantLock lock;
  private FileWriter fileWriter;
  private boolean isFirstEntry = true;

  public DataWriter(OutputFormat format) throws IllegalArgumentException, IOException {
    if (format == null) {
      throw new IllegalArgumentException("format is null");
    }
    this.format = format;
    initializeFile();
    this.lock = new ReentrantLock();
  }

  private void initializeFile() throws IOException {
    String fileName = "api_data." + format.toString().toLowerCase();
    fileWriter = new FileWriter(fileName, false);
    switch (format) {
      case CSV -> {
        fileWriter.write("timestamp;service;data\n");
      }
      case JSON -> {
        fileWriter.write("[\n");
      }
      // default:
      // throw
    }
    // if (format.equals("csv")) {
    // fileWriter.write("timestamp;service;data\n");
    // } else if (format.equals("json")) {
    // fileWriter.write("[\n");
    // }
  }

  public void writeData(String serviceName, String data) {
    lock.lock();
    try {
      String timestamp = LocalDateTime.now().toString();
      String formattedData = null;

      switch (format) {
        case CSV -> {
          formattedData = timestamp + ";" + serviceName + ";" + data + "\n";
        }
        case JSON -> {
          String jsonEntry = "{\"timestamp\":\"" + timestamp + "\",\"service\":\""
              + serviceName + "\",\"data\":" + data + "}";

          if (isFirstEntry) {
            formattedData = jsonEntry + "\n";
            isFirstEntry = false;
          } else {
            formattedData = ",\n" + jsonEntry;
          }
        }
      }
      // if (format.equals("csv")) {
      // formattedData = timestamp + ";" + serviceName + ";" + data + "\n";
      // } else {
      // String jsonEntry = "{\"timestamp\":\"" + timestamp + "\",\"service\":\""
      // + serviceName + "\",\"data\":" + data + "}";
      //
      // if (isFirstEntry) {
      // formattedData = jsonEntry + "\n";
      // isFirstEntry = false;
      // } else {
      // formattedData = ",\n" + jsonEntry;
      // }
      // }

      fileWriter.write(formattedData);
      fileWriter.flush();
    } catch (IOException e) {
      System.err.println("Error writing data: " + e.getMessage());
    } finally {
      lock.unlock();
    }
  }

  public void close() {
    lock.lock();
    try {
      if (format.equals(OutputFormat.JSON)) {
        fileWriter.write("\n]\n");
      }
      fileWriter.close();
    } catch (IOException e) {
      System.err.println("Error closing file writer: " + e.getMessage());
    } finally {
      lock.unlock();
    }
  }
}

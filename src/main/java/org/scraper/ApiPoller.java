package org.scraper;

import java.io.IOException;
import java.util.concurrent.Semaphore;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;

public class ApiPoller implements Runnable {
  private final ApiServiceModel service;
  private final DataWriter dataWriter;
  private final Semaphore semaphore;

  public ApiPoller(ApiServiceModel service, DataWriter dataWriter, Semaphore sem) throws NullPointerException {
    if (service == null || dataWriter == null || sem == null) {
      throw new NullPointerException("null api service or null data writer or semaphore null");
    }
    this.service = service;
    this.dataWriter = dataWriter;
    this.semaphore = sem;
  }

  @Override
  public void run() {
    try {
      semaphore.acquire();
      ResponseInfoModel info = pollService();
      if (info.getResponseCode() != 200) {
        throw new IOException(
            "Error polling "
                + service.getUrl()
                + ": HTTP "
                + info.getResponseCode());
      }
      writeData(info);
    } catch (IOException | InterruptedException e) {
      System.err.println("Poll error: " + e.getMessage());
    } finally {
      semaphore.release();
    }
  }

  private ResponseInfoModel pollService() throws IOException {
    String responseData = "error";
    int responseCode = 0;

    try (CloseableHttpClient client = HttpClientBuilder.create().build();
        CloseableHttpResponse response = client.execute(new HttpGet(service.getUrl()))) {
      responseCode = response.getStatusLine().getStatusCode();
      responseData = EntityUtils.toString(response.getEntity());
    }

    return new ResponseInfoModel(responseData, responseCode);
  }

  private void writeData(ResponseInfoModel info) {
    dataWriter.writeData(service.getUrl(), info.getResponseEntity());
  }
}

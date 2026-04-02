package org.scraper;

import java.io.IOException;
import org.apache.commons.cli.ParseException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import org.scraper.CLIArgumentHandler.AppConfig;

public class Main {
  public static void main(String[] args) {
    try {
      final AppConfig config;
      {
        CLIArgumentHandler cliHandler = new CLIArgumentHandler();
        config = cliHandler.handle(args);
      }

      String format = args[args.length - 1].toLowerCase();
      String[] urls = config.getUrls();

      try (DataWriter dataWriter = new DataWriter(format);
          ScheduledExecutorService pollers = new ScheduledThreadPoolExecutor(urls.length)) {
        Semaphore semaphore = new Semaphore(config.getThreshold());
        for (String api : urls) {
          pollers.scheduleAtFixedRate(
              new ApiPoller(new ApiServiceModel(api), dataWriter, semaphore),
              config.getInitialDelay(),
              config.getTimeout(),
              TimeUnit.SECONDS);
        }

        pollers.awaitTermination(config.getLifeTime(), TimeUnit.SECONDS);
        pollers.shutdown();
      }
    } catch (IllegalArgumentException
        | InterruptedException
        | IOException
        | NullPointerException | ParseException e) {
      System.err.println("Error: " + e.getMessage());
      e.printStackTrace();
    }
  }
}

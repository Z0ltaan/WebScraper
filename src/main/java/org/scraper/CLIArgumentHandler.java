package org.scraper;

import org.apache.commons.cli.ParseException;
import org.scraper.CLIArgumentHandler.AppConfig.OutputFormatFactory;

import jdk.jfr.Threshold;

import java.util.HashMap;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.Options;

class CLIArgumentHandler {
  private final CommandLineParser parser = new DefaultParser();
  private final Options options = new Options();

  CLIArgumentHandler() {
    boolean hasArg = true;
    this.options.addOption("t", "threshold", hasArg, "Set threshold for how many threads can work simultaneously");
    this.options.addOption("p", "pause", hasArg, "Set pause time (in seconds) between queries");
    this.options.addOption("f", "format", hasArg, "Set output file format (csv/json). Default is csv");
    this.options.addOption("s", "services", hasArg, "Set comma separated list of urls that are gonna be queried");
    this.options.addOption("l", "life-time", hasArg, "Set program life time (in seconds). Default is 5");
  }

  AppConfig handle(String[] args) throws ParseException {
    AppConfig config = new AppConfig();

    CommandLine usedOptions = parser.parse(options, args);
    if (usedOptions.hasOption("t")) {
      config.threshold = Integer.parseInt(usedOptions.getOptionValue("t"));
    }
    if (usedOptions.hasOption("p")) {
      config.timeout = Integer.parseInt(usedOptions.getOptionValue("p"));
    }
    if (usedOptions.hasOption("f")) {
      config.format = OutputFormatFactory.newOutputFormat(usedOptions.getOptionValue("f"));
    }
    if (usedOptions.hasOption("s")) {
      config.urls = usedOptions.getOptionValue("s").split(",");
    }
    if (usedOptions.hasOption("l")) {
      config.lifeTime = Integer.parseInt(usedOptions.getOptionValue("l"));
    }

    if (!configIsCorrect(config)) {
      throw new IllegalArgumentException("Bad option data");
    }

    return config;
  }

  private boolean configIsCorrect(AppConfig config) {
    return config.getThreshold() >= 0 &&
        config.getTimeout() >= 0 &&
        config.getLifeTime() >= 0 &&
        config.getInitialDelay() >= 0 &&
        config.getUrls() != null;
  }

  class AppConfig {
    private int threshold = -1;
    private int timeout = -1;
    private int initialDelay = 0;
    private int lifeTime = 5;
    private OutputFormat format = OutputFormat.CSV;
    private String[] urls = null;

    protected enum OutputFormat {
      CSV,
      JSON
    }

    protected class OutputFormatFactory {
      private static final HashMap<String, OutputFormat> formatAssociationTable = new HashMap<>();

      protected static OutputFormat newOutputFormat(String format) {
        if (formatAssociationTable.isEmpty()) {
          formatAssociationTable.put("csv", OutputFormat.CSV);
          formatAssociationTable.put("json", OutputFormat.JSON);
        }

        OutputFormat value = formatAssociationTable.get(format);
        if (value == null) {
          throw new IllegalArgumentException("No such format allowed");
        }
        return value;
      }
    }

    public int getThreshold() {
      return threshold;
    }

    public int getTimeout() {
      return timeout;
    }

    public int getInitialDelay() {
      return initialDelay;
    }

    public int getLifeTime() {
      return lifeTime;
    }

    public OutputFormat getFormat() {
      return format;
    }

    public String[] getUrls() {
      return urls;
    }
  }

}

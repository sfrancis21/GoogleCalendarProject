package calendar.controller;

import calendar.Exporter;
import calendar.model.CalendarModelReadOnly;
import java.io.IOException;

/**
 * Represents a mock class for Exporter that fails to export/create a file, needed for testing.
 */
public class MockExporter implements Exporter {

  @Override
  public String export(CalendarModelReadOnly model) throws IOException {
    throw new IOException("Failed to export.");
  }
}

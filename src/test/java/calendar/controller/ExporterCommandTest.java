package calendar.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import calendar.model.Calendar;
import calendar.view.TextView;
import java.util.Scanner;
import org.junit.Test;

/**
 * Represents a testing class needed for package protected testing of export command to test
 * an error related to file creation/IOException, achieved via Mock Exporter.
 */
public class ExporterCommandTest {

  @Test
  public void testCsvExport() {
    StringBuilder out = new StringBuilder();
    Command exportCommand = new ExportCommand(new Calendar(), new TextView(out),
        new MockExporter());
    boolean gotException = false;
    try {
      exportCommand.execute(new Scanner("cal file.csv"));
    } catch (IllegalStateException e) {
      gotException = true;
      assertEquals("Cannot create a file", e.getMessage());
    }
    assertTrue(gotException);
  }

  @Test
  public void testIcalExport() {
    StringBuilder out = new StringBuilder();
    Command exportCommand = new ExportCommand(new Calendar(), new TextView(out),
        new MockExporter());
    boolean gotException = false;
    try {
      exportCommand.execute(new Scanner("cal file.ical"));
    } catch (IllegalStateException e) {
      gotException = true;
      assertEquals("Cannot create a file", e.getMessage());
    }
    assertTrue(gotException);
  }
}

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import calendar.CsvExporter;
import calendar.Exporter;
import calendar.IcalExporter;
import calendar.model.Calendar;
import calendar.model.CalendarDatabase;
import calendar.model.CalendarDatabaseModel;
import calendar.model.CalendarModel;
import calendar.model.CalendarModelReadOnly;
import calendar.model.EventProperty;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import org.junit.Test;

/**
 * Represents a testing class for Exporters and its methods.
 */
public class ExporterTest {

  @Test(expected = NullPointerException.class)
  public void testCsvConstructorNullFilename() {
    new CsvExporter(null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCsvConstructorInvalidEmptyFilename() {
    new CsvExporter("");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCsvConstructorInvalidExtensionFilename() {
    new CsvExporter("test.pdf");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCsvConstructorInvalidCsvFilename() {
    new CsvExporter(".csv");
  }

  @Test
  public void testCsvExporterEmptyModel() {
    Exporter exporter = new CsvExporter("test.csv");
    CalendarModelReadOnly model = new Calendar();
    boolean noFail = true;
    try {
      assertTrue(exporter.export(model).endsWith("test.csv"));
    } catch (IOException e) {
      noFail = false;
    }
    assertTrue(noFail);
  }

  @Test
  public void testCsvExporterModel() {
    Exporter exporter = new CsvExporter("test.csv");
    CalendarModel model = new Calendar();
    model.createAllDayEvent("hello", "2025-10-20");
    boolean noFail = true;
    try {
      assertTrue(exporter.export(model).endsWith("test.csv"));
    } catch (IOException e) {
      noFail = false;
    }
    assertTrue(noFail);
  }

  @Test
  public void testCsvExporterValidOneLetterFilename() {
    Exporter exporter = new CsvExporter("a.csv");
    CalendarModelReadOnly model = new Calendar();
    boolean noFail = true;
    try {
      assertTrue(exporter.export(model).endsWith("a.csv"));
    } catch (IOException e) {
      noFail = false;
    }
    assertTrue(noFail);
  }

  @Test
  public void testCsvExporterValidFile() {
    CalendarModel model = new Calendar();
    model.createAllDayEvent("hello", "2025-10-20");
    model.editEvent(EventProperty.DESCRIPTION, "hello", "2025-10-20T08:00",
        "2025-10-20T17:00", "world");
    boolean noFail = true;
    Exporter exporter = new CsvExporter("src/test/java/testCsv.csv");
    try {
      String path = exporter.export(model);
      File file = new File(path);
      assertTrue(file.exists());
      List<String> lines = Files.readAllLines(file.toPath());
      File fileExpected = new File("src/test/java/csvExporterTest.csv");
      List<String> expected = Files.readAllLines(fileExpected.toPath());
      assertTrue(lines.containsAll(expected));
    } catch (IOException e) {
      noFail = false;
    }
    assertTrue(noFail);
  }

  @Test
  public void testIcalExporterValidFile() {
    CalendarDatabaseModel database = new CalendarDatabase();
    database.createCalendar("cal1", "Asia/Seoul");
    database.useCalendar("cal1");
    CalendarModel model = database.getCurrCalendarModel();
    model.createAllDayEvent("wish", "2025-11-11");
    model.editEvent(EventProperty.DESCRIPTION, "wish", "2025-11-11T08:00",
        "2025-11-11T17:00", "make a wish");
    model.editEvent(EventProperty.LOCATION, "wish", "2025-11-11T08:00",
        "2025-11-11T17:00", "physical");
    model.editEvent(EventProperty.STATUS, "wish", "2025-11-11T08:00",
        "2025-11-11T17:00", "private");
    boolean noFail = true;
    Exporter exporter = new IcalExporter("src/test/java/testIcal.ical");
    try {
      String path = exporter.export(model);
      File file = new File(path);
      assertTrue(file.exists());
      List<String> lines = Files.readAllLines(file.toPath());
      File fileExpected = new File("src/test/java/icalExporterTest.ics");
      List<String> expected = Files.readAllLines(fileExpected.toPath());
      for (int i = 0; i < expected.size(); i++) {
        if (!(i == 8 || i == 9)) { // uid and datetime now stamp
          assertEquals(expected.get(i), lines.get(i));
        }
      }
    } catch (IOException e) {
      noFail = false;
    }
    assertTrue(noFail);
  }

  @Test(expected = NullPointerException.class)
  public void testIcalConstructorNullFilename() {
    new IcalExporter(null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testIcalConstructorInvalidEmptyFilename() {
    new IcalExporter("");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testIcalConstructorInvalidExtensionFilename() {
    new IcalExporter("test.pdf");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testIcalConstructorInvalidIcalFilename() {
    new IcalExporter(".ical");
  }

  // renderer ical for exporter tests
  @Test
  public void testIcalExporterValidFileNoOptionalFields() {
    CalendarDatabaseModel database = new CalendarDatabase();
    database.createCalendar("cal1", "Europe/Paris");
    database.useCalendar("cal1");
    CalendarModel model = database.getCurrCalendarModel();
    model.createAllDayEvent("wish", "2025-11-11");
    boolean noFail = true;
    Exporter exporter = new IcalExporter("src/test/java/testIcalNoOptField.ical");
    try {
      String path = exporter.export(model);
      File file = new File(path);
      assertTrue(file.exists());
      List<String> lines = Files.readAllLines(file.toPath());
      List<String> expected = List.of("BEGIN:VCALENDAR",
          "PRODID:-//Google Inc//Google Calendar 70.9054//EN", "VERSION:2.0",
          "CALSCALE:GREGORIAN",
          "METHOD:PUBLISH",
          "BEGIN:VEVENT",
          "DTSTART:20251111T080000",
          "DTEND:20251111T170000",
          "DTSTAMP:",
          "UID:",
          "CLASS:",
          "LOCATION:",
          "STATUS:CONFIRMED",
          "SUMMARY:wish",
          "DESCRIPTION:",
          "END:VEVENT",
          "END:VCALENDAR"
      );
      for (int i = 0; i < expected.size(); i++) {
        if (!(i == 8 || i == 9)) { // uid and datetime now stamp
          assertEquals(lines.get(i), expected.get(i));
        }
      }
    } catch (IOException e) {
      noFail = false;
    }
    assertTrue(noFail);
  }

  @Test
  public void testIcalExporterValidFilePublicOnline() {
    CalendarDatabaseModel database = new CalendarDatabase();
    database.createCalendar("cal1", "Europe/Paris");
    database.useCalendar("cal1");
    CalendarModel model = database.getCurrCalendarModel();
    model.createAllDayEvent("wish", "2025-11-11");
    model.editEvent(EventProperty.LOCATION, "wish", "2025-11-11T08:00",
        "2025-11-11T17:00", "online");
    model.editEvent(EventProperty.STATUS, "wish", "2025-11-11T08:00",
        "2025-11-11T17:00", "public");
    boolean noFail = true;
    Exporter exporter = new IcalExporter("src/test/java/testIcalOnline.ical");
    try {
      String path = exporter.export(model);
      File file = new File(path);
      assertTrue(file.exists());
      List<String> lines = Files.readAllLines(file.toPath());
      List<String> expected = List.of("BEGIN:VCALENDAR",
            "PRODID:-//Google Inc//Google Calendar 70.9054//EN", "VERSION:2.0",
            "CALSCALE:GREGORIAN",
            "METHOD:PUBLISH",
            "BEGIN:VEVENT",
            "DTSTART:20251111T080000",
            "DTEND:20251111T170000",
            "DTSTAMP:",
            "UID:",
            "CLASS:PUBLIC",
            "LOCATION:online",
            "STATUS:CONFIRMED",
            "SUMMARY:wish",
            "DESCRIPTION:",
            "END:VEVENT",
            "END:VCALENDAR"
      );
      for (int i = 0; i < expected.size(); i++) {
        if (!(i == 8 || i == 9)) { // uid and datetime now stamp skipped as unique
          assertEquals(lines.get(i), expected.get(i));
        }
      }
    } catch (IOException e) {
      noFail = false;
    }
    assertTrue(noFail);
  }

  @Test
  public void testIcalExporterValidOneLetterFilename() {
    Exporter exporter = new IcalExporter("t.ical");
    CalendarModelReadOnly model = new Calendar();
    boolean noFail = true;
    try {
      assertTrue(exporter.export(model).endsWith("t.ics"));
    } catch (IOException e) {
      noFail = false;
    }
    assertTrue(noFail);
  }

}

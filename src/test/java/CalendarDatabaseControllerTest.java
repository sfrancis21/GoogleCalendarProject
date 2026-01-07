import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import calendar.controller.CalendarController;
import calendar.controller.Controller;
import calendar.controller.DatabaseController;
import calendar.model.Calendar;
import calendar.model.CalendarDatabase;
import calendar.model.CalendarDatabaseModel;
import calendar.model.CalendarModel;
import calendar.view.CalendarView;
import calendar.view.TextView;
import java.io.Reader;
import java.io.StringReader;
import org.junit.Test;

/**
 * Represents a new Calendar Database Controller testing class which tests Database Controller
 * commands and class methods.
 */
public class CalendarDatabaseControllerTest {

  @Test(expected = NullPointerException.class)
  public void testConstructorControllerNullModel() {
    new Controller(null, new TextView(new StringBuilder()),
        new StringReader("exit" + System.lineSeparator()));
  }

  @Test(expected = NullPointerException.class)
  public void testConstructorControllerNullView() {
    new Controller(new Calendar(), null, new StringReader("exit" + System.lineSeparator()));
  }

  @Test(expected = NullPointerException.class)
  public void testConstructorControllerNullReadable() {
    new Controller(new Calendar(), new TextView(new StringBuilder()), null);
  }

  @Test
  public void testExitCommand() {
    StringBuilder out = new StringBuilder();
    CalendarView view = new TextView(out);
    CalendarController controller = new Controller(new Calendar(), view,
        new StringReader("exit" + System.lineSeparator()));
    controller.run();
    assertEquals("Exiting..." + System.lineSeparator(), out.toString());
  }

  @Test
  public void testCreateEventCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create event hello from 2025-10-20T12:15 to "
        + "2025-10-20T22:00" + System.lineSeparator());
    String expected = "createEvent: hello, 2025-10-20T12:15, 2025-10-20T22:00"
        + System.lineSeparator();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateEventSeriesCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create event \"hello test\" from 2025-10-20T12:15 to "
        + "2025-10-20T22:00 repeats MT for 5 times" + System.lineSeparator());
    String expected = "createEventSeries: hello test, 2025-10-20T12:15, 2025-10-20T22:00, MT, 5"
        + System.lineSeparator();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateEventSeriesUntilCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create event hello from 2025-10-20T12:15 to "
        + "2025-10-20T22:00 repeats MT until 2025-10-28" + System.lineSeparator());
    String expected = "createEventSeriesUntil: hello, 2025-10-20T12:15, 2025-10-20T22:00, "
        + "MT, 2025-10-28" + System.lineSeparator();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateAllDayEventCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create event hello on 2025-10-20" + System.lineSeparator());
    String expected = "createAllDayEvent: hello, 2025-10-20" + System.lineSeparator();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateAllDayEventSeriesCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create event hello on 2025-10-20 repeats MT for 5 times"
        + System.lineSeparator());
    String expected = "createAllDayEventSeries: hello, 2025-10-20, MT, 5" + System.lineSeparator();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateAllDayEventSeriesUntilCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create event hello on 2025-10-20 repeats MT until "
        + "2025-10-28" + System.lineSeparator());
    String expected = "createAllDayEventSeriesUntil: hello, 2025-10-20, MT, 2025-10-28"
        + System.lineSeparator();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertEquals(expected, log.toString());

  }

  @Test
  public void testCreateInvalidCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create event on 2025-10-20 repeats MT until "
        + "2025-10-28" + System.lineSeparator());

    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertEquals("Invalid command. Should be one of create event commands on line 1"
        + System.lineSeparator(), out.toString());
  }

  @Test
  public void testEditInvalidCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("edit event on 2025-10-20 repeats MT until "
        + "2025-10-28");

    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertEquals("Invalid command. Should be one of the edit commands on line 1"
        + System.lineSeparator(), out.toString());
  }

  @Test
  public void testEditEventCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("edit event subject hello from 2025-10-20T08:00 to "
        + "2025-10-20T11:00 with goodbye");
    String expected = "editEvent: SUBJECT, hello, 2025-10-20T08:00, 2025-10-20T11:00, goodbye"
        + System.lineSeparator();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertEquals(expected, log.toString());
  }

  @Test
  public void testEditEventsCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("edit events subject \"hello test\" from 2025-10-20T08:00 "
        + "with goodbye");
    String expected = "editEvents: SUBJECT, hello test, 2025-10-20T08:00, goodbye"
        + System.lineSeparator();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();
    assertEquals(expected, log.toString());
  }

  @Test
  public void testEditSeriesCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("edit series subject \"hello test\" from 2025-10-20T08:00 "
        + "with goodbye");
    String expected = "editSeries: SUBJECT, hello test, 2025-10-20T08:00, goodbye"
        + System.lineSeparator();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertEquals(expected, log.toString());

  }

  @Test
  public void testEditSeriesInvalidPropertyCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("edit series fake \"hello test\" from 2025-10-20T08:00 "
        + "with goodbye");
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertEquals("Invalid event property on line 1" + System.lineSeparator(),
        out.toString());
  }

  @Test
  public void testInvalidCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("remake");
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertEquals("Command remake not found on line 1" + System.lineSeparator(),
        out.toString());
  }

  @Test
  public void testInvalidTwoLinesCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("remake" + System.lineSeparator()
          + "edit series subject hello from "
          + "2025-10-20T08:00 with goodbye" + System.lineSeparator() + "exit");
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();
    assertEquals("Command remake not found on line 1" + System.lineSeparator()
          + "Exiting..." + System.lineSeparator(), out.toString());
  }

  @Test
  public void testNoExitCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("edit series subject hello from "
        + "2025-10-20T08:00 with goodbye");
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();
    assertEquals("No exit command at end of file. Exiting..." + System.lineSeparator(),
        out.toString());
  }

  @Test
  public void testCreateCalendarCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create calendar --name calendar1 --timezone "
        + "America/New_York" + System.lineSeparator());
    String expected = "createCalendar: calendar1, America/New_York" + System.lineSeparator();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateCalendarWithLongNameCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create calendar --name \"calendar test\" --timezone "
        + "America/New_York" + System.lineSeparator());
    String expected = "createCalendar: calendar test, America/New_York" + System.lineSeparator();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateCalendarDuplicatedCommand() {
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create calendar --name \"calendar test\" --timezone "
        + "America/New_York" + System.lineSeparator()
        + "create calendar --name \"calendar test\" --timezone " + "Europe/Paris"
        + System.lineSeparator());
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new CalendarDatabase();
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();
    String[] actual = out.toString().split(System.lineSeparator());
    assertEquals("Calendar name: calendar test already exists on line 2",
        actual[0].trim());
  }

  @Test
  public void testCreateCalendarInvalidCommand() {
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create calendar --timezone America/New_York"
        + System.lineSeparator());
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new CalendarDatabase();
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertEquals("Invalid command. Should be: create calendar --name <calName> "
        + "--timezone area/location on line 1", out.toString().trim());
  }

  @Test
  public void testCreateCalendarInvalidTimezoneCommand() {
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create calendar --name test --timezone value"
        + System.lineSeparator());
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new CalendarDatabase();
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertEquals("Invalid command. Should be: create calendar --name <calName> "
        + "--timezone area/location on line 1", out.toString().trim());
  }

  @Test
  public void testUseCalendarCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create calendar --name calendar1 --timezone "
        + "America/New_York" + System.lineSeparator() + "use calendar --name calendar1"
        + System.lineSeparator());

    String expected = "createCalendar: calendar1, America/New_York" + System.lineSeparator()
        + "useCalendar: calendar1" + System.lineSeparator();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertEquals(expected, log.toString());
  }

  @Test
  public void testUseCalendarLongNameCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create calendar --name \"my calendar\" --timezone "
        + "America/New_York" + System.lineSeparator() + "use calendar --name \"my calendar\""
        + System.lineSeparator());
    String expected = "createCalendar: my calendar, America/New_York" + System.lineSeparator()
        + "useCalendar: my calendar" + System.lineSeparator();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertEquals(expected, log.toString());
    assertEquals("Set active calendar to \"my calendar\"",
        out.toString().split(System.lineSeparator())[0].trim());
  }

  @Test
  public void testUseCalendarInvalidCommand() {
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create calendar --name calendar1 --timezone "
        + "America/New_York" + System.lineSeparator() + "use calendar calendar1"
        + System.lineSeparator());

    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new CalendarDatabase();
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertEquals("Invalid command. Should be: use calendar --name <name-of-calendar> "
        + "on line 2", out.toString().trim());
  }

  @Test
  public void testUseNonExistentCalendarCommand() {
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("use calendar --name calendar1" + System.lineSeparator());
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new CalendarDatabase();
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    String[] actual = out.toString().split(System.lineSeparator());
    assertEquals("Calendar name: calendar1 does not exist", actual[0].trim());
  }

  @Test
  public void testCorrectOrderOfCommands() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create calendar --name calendar1 --timezone "
        + "America/New_York" + System.lineSeparator() + "use calendar --name calendar1"
        + System.lineSeparator() + "create event \"test event\" from 2025-11-11T11:00 "
        + "to 2025-11-11T12:00" + System.lineSeparator() + "exit" + System.lineSeparator());

    String expected = "createCalendar: calendar1, America/New_York" + System.lineSeparator()
        + "useCalendar: calendar1" + System.lineSeparator() + "createEvent: test event, "
        + "2025-11-11T11:00, 2025-11-11T12:00" + System.lineSeparator();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    String expectedViewUse = "Set active calendar to calendar1" + System.lineSeparator()
        + "Exiting..." + System.lineSeparator();
    assertEquals(expected, log.toString());
    assertEquals(expectedViewUse, out.toString());
  }

  @Test
  public void testCopyEventCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create calendar --name calendar1 --timezone "
        + "America/New_York" + System.lineSeparator() + "use calendar --name calendar1"
        + System.lineSeparator() + "create event \"test event\" from 2025-11-11T11:00 "
        + "to 2025-11-11T12:00" + System.lineSeparator()
        + "create calendar --name calendar2 --timezone Asia/Seoul" + System.lineSeparator()
        + "copy event \"test event\" on 2025-11-11T11:00 --target calendar2 to 2025-12-11T11:00"
        + System.lineSeparator() + "exit" + System.lineSeparator());

    String expected = "createCalendar: calendar1, America/New_York" + System.lineSeparator()
        + "useCalendar: calendar1" + System.lineSeparator() + "createEvent: test event, "
        + "2025-11-11T11:00, 2025-11-11T12:00" + System.lineSeparator()
        + "createCalendar: calendar2, Asia/Seoul" + System.lineSeparator()
        + "copyEvent: test event, 2025-11-11T11:00, calendar2, 2025-12-11T11:00"
        + System.lineSeparator();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    String expectedViewUse = "Set active calendar to calendar1" + System.lineSeparator()
        + "Exiting..." + System.lineSeparator();
    assertEquals(expected, log.toString());
    assertEquals(expectedViewUse, out.toString());
  }

  @Test
  public void testCopyEventsCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create calendar --name calendar1 --timezone "
        + "America/New_York" + System.lineSeparator() + "use calendar --name calendar1"
        + System.lineSeparator() + "create event \"test event\" from 2025-11-11T11:00 "
        + "to 2025-11-11T12:00" + System.lineSeparator()
        + "create event allDay on 2025-11-11" + System.lineSeparator()
        + "create calendar --name calendar2 --timezone Asia/Seoul" + System.lineSeparator()
        + "copy events on 2025-11-11 --target calendar2 to 2025-12-11"
        + System.lineSeparator() + "exit" + System.lineSeparator());

    String expected = "createCalendar: calendar1, America/New_York" + System.lineSeparator()
        + "useCalendar: calendar1" + System.lineSeparator() + "createEvent: test event, "
        + "2025-11-11T11:00, 2025-11-11T12:00" + System.lineSeparator()
        + "createAllDayEvent: allDay, 2025-11-11" + System.lineSeparator()
        + "createCalendar: calendar2, Asia/Seoul" + System.lineSeparator()
        + "copyEvents: 2025-11-11, calendar2, 2025-12-11" + System.lineSeparator();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    String expectedViewUse = "Set active calendar to calendar1" + System.lineSeparator()
        + "Exiting..." + System.lineSeparator();
    assertEquals(expected, log.toString());
    assertEquals(expectedViewUse, out.toString());
  }

  @Test
  public void testCopyEventsBetweenCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create calendar --name calendar1 --timezone "
        + "America/New_York" + System.lineSeparator() + "use calendar --name calendar1"
        + System.lineSeparator() + "create event \"test event\" from 2025-11-11T11:00 "
        + "to 2025-11-11T12:00" + System.lineSeparator()
        + "create event allDay on 2025-11-15" + System.lineSeparator()
        + "create calendar --name calendar2 --timezone Asia/Seoul" + System.lineSeparator()
        + "copy events between 2025-11-11 and 2025-11-17 --target calendar2 to 2025-12-11"
        + System.lineSeparator() + "exit" + System.lineSeparator());

    String expected = "createCalendar: calendar1, America/New_York" + System.lineSeparator()
        + "useCalendar: calendar1" + System.lineSeparator() + "createEvent: test event, "
        + "2025-11-11T11:00, 2025-11-11T12:00" + System.lineSeparator()
        + "createAllDayEvent: allDay, 2025-11-15" + System.lineSeparator()
        + "createCalendar: calendar2, Asia/Seoul" + System.lineSeparator()
        + "copyEventsInterval: 2025-11-11, 2025-11-17, calendar2, 2025-12-11"
        + System.lineSeparator();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    String expectedViewUse = "Set active calendar to calendar1" + System.lineSeparator()
        + "Exiting..." + System.lineSeparator();
    assertEquals(expected, log.toString());
    assertEquals(expectedViewUse, out.toString());
  }

  @Test
  public void testExportCalendarIcalCommand() {
    CalendarDatabaseModel db = new CalendarDatabase();
    db.createCalendar("calendar1", "Asia/Seoul");
    db.useCalendar("calendar1");
    CalendarModel model = db.getCurrCalendarModel();
    model.createAllDayEvent("all day event", "2025-11-11");
    Reader input = new StringReader("export cal calExportIcal.ical" + System.lineSeparator()
        + "exit" + System.lineSeparator());
    StringBuilder out = new StringBuilder();
    CalendarView view = new TextView(out);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertTrue(out.toString().split(System.lineSeparator())[0]
        .startsWith("Successfully exported to"));
    assertTrue(out.toString().split(System.lineSeparator())[0].endsWith("calExportIcal.ics"));
    assertEquals("Exiting...", out.toString().split(System.lineSeparator())[1]);
  }

  @Test
  public void testExportCalendarCsvCommand() {
    CalendarDatabaseModel db = new CalendarDatabase();
    db.createCalendar("calendar1", "Asia/Seoul");
    db.useCalendar("calendar1");
    CalendarModel model = db.getCurrCalendarModel();
    model.createAllDayEvent("all day event", "2025-11-11");
    Reader input = new StringReader("export cal calExportCsv.csv" + System.lineSeparator()
        + "exit" + System.lineSeparator());
    StringBuilder out = new StringBuilder();
    CalendarView view = new TextView(out);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    assertTrue(out.toString().split(System.lineSeparator())[0]
        .startsWith("Successfully exported to"));
    assertTrue(out.toString().split(System.lineSeparator())[0].endsWith("calExportCsv.csv"));
    assertEquals("Exiting...", out.toString().split(System.lineSeparator())[1]);
  }

  @Test
  public void testShowCommand() {
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create calendar --name \"cal 1\" "
        + "--timezone America/New_York" + System.lineSeparator()
        + "use calendar --name \"cal 1\"" + System.lineSeparator()
        + "create event hello on 2025-10-20 repeats MT for 5 times" + System.lineSeparator()
        + "show status on 2025-10-20T11:00" + System.lineSeparator());
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new CalendarDatabase();
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();
    String[] expected = out.toString().split(System.lineSeparator());
    assertEquals("The user status: Busy on 10/20/2025 at 11:00 AM", expected[1]);
  }

  @Test
  public void testPrintOnCommand() {
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create calendar --name \"cal 1\" "
        + "--timezone America/New_York" + System.lineSeparator()
        + "use calendar --name \"cal 1\"" + System.lineSeparator()
        + "create event hello on 2025-10-20 repeats MT for 5 times" + System.lineSeparator()
        + "print events on 2025-10-20" + System.lineSeparator());
    CalendarDatabaseModel db = new CalendarDatabase();
    CalendarView view = new TextView(out);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();
    assertTrue(out.toString().contains("hello starting on 10/20/2025 at 08:00 AM, ending on "
        + "10/20/2025 at 05:00 PM"));
  }

  @Test
  public void testEditCalendarNameValidCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create calendar --name test --timezone America/New_York"
        + System.lineSeparator()
        + "edit calendar --name test --property name \"changed test\"" + System.lineSeparator()
        + "exit" + System.lineSeparator());
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    String[] actual = log.toString().split(System.lineSeparator());
    assertEquals("createCalendar: test, America/New_York", actual[0].trim());
    assertEquals("editCalendar: test, NAME, changed test", actual[1].trim());
  }

  @Test
  public void testEditCalendarTimezoneValidCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create calendar --name test --timezone America/New_York"
        + System.lineSeparator()
        + "edit calendar --name test --property timezone Asia/Seoul" + System.lineSeparator()
        + "exit" + System.lineSeparator());
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    String[] actual = log.toString().split(System.lineSeparator());
    assertEquals("createCalendar: test, America/New_York", actual[0].trim());
    assertEquals("editCalendar: test, TIMEZONE, Asia/Seoul", actual[1].trim());
  }

  @Test
  public void testEditCalendarInvalidPropertyCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create calendar --name test --timezone America/New_York"
        + System.lineSeparator()
        + "edit calendar --name test --property wrong value" + System.lineSeparator()
        + "exit" + System.lineSeparator());
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new MockCalendarDatabaseModel(log);
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    String[] actual = out.toString().split(System.lineSeparator());
    assertEquals("Invalid calendar property on line 2", actual[0].trim());
  }

  @Test
  public void testEditNonExistentCalendarCommand() {
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("edit calendar --name test --property name newName"
        + System.lineSeparator());
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new CalendarDatabase();
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    String[] actual = out.toString().split(System.lineSeparator());
    assertEquals("Calendar name: test does not exist on line 1", actual[0].trim());
  }

  @Test
  public void testEditCalendarInvalidCommand() {
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create calendar --name test --timezone America/New_York"
        + System.lineSeparator() + "use calendar --name test" + System.lineSeparator()
        + "edit calendar test --property name newName" + System.lineSeparator());
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new CalendarDatabase();
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    String[] actual = out.toString().split(System.lineSeparator());
    assertEquals("Invalid command. Should be one of the edit commands on line 3",
        actual[1].trim());
  }

  @Test
  public void testEditCalendarInvalidSecondKeywordCommand() {
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create calendar --name test --timezone America/New_York"
        + System.lineSeparator() + "use calendar --name test" + System.lineSeparator()
        + "edit wrong test --property name newName" + System.lineSeparator());
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new CalendarDatabase();
    CalendarController controller = new DatabaseController(view, input, db);
    controller.run();

    String[] actual = out.toString().split(System.lineSeparator());
    assertEquals("Invalid command. Should be one of the edit commands on line 3",
        actual[1].trim());
  }
}

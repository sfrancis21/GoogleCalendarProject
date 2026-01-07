import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import calendar.controller.CalendarController;
import calendar.controller.Controller;
import calendar.model.Calendar;
import calendar.model.CalendarModel;
import calendar.view.CalendarView;
import calendar.view.TextView;
import java.io.Reader;
import java.io.StringReader;
import org.junit.Test;

/**
 * Represents a Calendar Controller testing class which tests first Controller commands and
 * class methods.
 */
public class CalendarControllerTest {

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
        + "2025-10-20T22:00");
    String expected = "createEvent: hello, 2025-10-20T12:15, 2025-10-20T22:00";
    CalendarModel model = new MockModel(log);
    CalendarView view = new TextView(out);
    CalendarController controller = new Controller(model, view, input);
    controller.run();

    assertEquals(expected, log.toString().trim());
  }

  @Test
  public void testCreateEventSeriesCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create event \"hello test\" from 2025-10-20T12:15 to "
        + "2025-10-20T22:00 repeats MT for 5 times");
    String expected = "createEventSeries: hello test, 2025-10-20T12:15, 2025-10-20T22:00, MT, 5"
        + System.lineSeparator();
    CalendarModel model = new MockModel(log);
    CalendarView view = new TextView(out);
    CalendarController controller = new Controller(model, view, input);
    controller.run();

    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateEventSeriesUntilCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create event hello from 2025-10-20T12:15 to "
        + "2025-10-20T22:00 repeats MT until 2025-10-28");
    String expected = "createEventSeriesUntil: hello, 2025-10-20T12:15, 2025-10-20T22:00, "
        + "MT, 2025-10-28" + System.lineSeparator();
    CalendarModel model = new MockModel(log);
    CalendarView view = new TextView(out);
    CalendarController controller = new Controller(model, view, input);
    controller.run();

    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateAllDayEventCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create event hello on 2025-10-20");
    String expected = "createAllDayEvent: hello, 2025-10-20" + System.lineSeparator();
    CalendarModel model = new MockModel(log);
    CalendarView view = new TextView(out);
    CalendarController controller = new Controller(model, view, input);
    controller.run();

    assertEquals(expected, log.toString());
  }

  @Test
  public void testCreateAllDayEventSeriesCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create event hello on 2025-10-20 repeats MT for 5 times");
    String expected = "createAllDayEventSeries: hello, 2025-10-20, MT, 5" + System.lineSeparator();
    CalendarModel model = new MockModel(log);
    CalendarView view = new TextView(out);
    CalendarController controller = new Controller(model, view, input);
    controller.run();

    assertEquals(expected, log.toString());

  }

  @Test
  public void testCreateAllDayEventSeriesUntilCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create event hello on 2025-10-20 repeats MT until "
        + "2025-10-28");
    String expected = "createAllDayEventSeriesUntil: hello, 2025-10-20, MT, 2025-10-28"
        + System.lineSeparator();
    CalendarModel model = new MockModel(log);
    CalendarView view = new TextView(out);
    CalendarController controller = new Controller(model, view, input);
    controller.run();

    assertEquals(expected, log.toString());

  }

  @Test
  public void testCreateInvalidCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create event on 2025-10-20 repeats MT until "
        + "2025-10-28");

    CalendarModel model = new MockModel(log);
    CalendarView view = new TextView(out);
    CalendarController controller = new Controller(model, view, input);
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

    CalendarModel model = new MockModel(log);
    CalendarView view = new TextView(out);
    CalendarController controller = new Controller(model, view, input);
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
    CalendarModel model = new MockModel(log);
    CalendarView view = new TextView(out);
    CalendarController controller = new Controller(model, view, input);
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
    CalendarModel model = new MockModel(log);
    CalendarView view = new TextView(out);
    CalendarController controller = new Controller(model, view, input);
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
    CalendarModel model = new MockModel(log);
    CalendarView view = new TextView(out);
    CalendarController controller = new Controller(model, view, input);
    controller.run();

    assertEquals(expected, log.toString());
  }

  @Test
  public void testEditSeriesInvalidPropertyCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("edit series fake \"hello test\" from 2025-10-20T08:00 "
        + "with goodbye");
    CalendarModel model = new MockModel(log);
    CalendarView view = new TextView(out);
    CalendarController controller = new Controller(model, view, input);
    controller.run();

    assertEquals("Invalid event property on line 1" + System.lineSeparator(),
        out.toString());
  }

  @Test
  public void testInvalidCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("remake");
    CalendarModel model = new MockModel(log);
    CalendarView view = new TextView(out);
    CalendarController controller = new Controller(model, view, input);
    controller.run();

    assertEquals("Command remake not found on line 1" + System.lineSeparator(),
        out.toString());
  }

  @Test
  public void testInvalidTwoLinesCommand() {
    StringBuilder log = new StringBuilder();
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("remake" + System.lineSeparator()
        + "edit series subject hello from " + "2025-10-20T08:00 with goodbye"
        + System.lineSeparator() + "exit");
    CalendarModel model = new MockModel(log);
    CalendarView view = new TextView(out);
    CalendarController controller = new Controller(model, view, input);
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
    CalendarModel model = new MockModel(log);
    CalendarView view = new TextView(out);
    CalendarController controller = new Controller(model, view, input);
    controller.run();
    assertEquals("No exit command at end of file. Exiting..." + System.lineSeparator(),
        out.toString());
  }

  @Test
  public void testShowCommand() {
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create event hello on 2025-10-20 repeats MT for 5 times"
        + System.lineSeparator() + "show status on 2025-10-20T11:00" + System.lineSeparator());
    CalendarModel model = new Calendar();
    CalendarView view = new TextView(out);
    CalendarController controller = new Controller(model, view, input);
    controller.run();
    assertTrue(out.toString().contains("The user status: Busy on 10/20/2025 at 11:00 AM"));
  }

  @Test
  public void testPrintCommand() {
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create event hello on 2025-10-20 repeats MT for 5 times"
        + System.lineSeparator() + "print events on 2025-10-20" + System.lineSeparator());
    CalendarModel model = new Calendar();
    CalendarView view = new TextView(out);
    CalendarController controller = new Controller(model, view, input);
    controller.run();
    assertTrue(out.toString().contains("hello starting on 10/20/2025 at 08:00 AM, ending on "
        + "10/20/2025 at 05:00 PM"));
  }

  @Test
  public void testExportCsvCommand() {
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create event hello on 2025-10-20 repeats MT for 5 times"
        + System.lineSeparator() + "export cal controller.csv" + System.lineSeparator());
    CalendarModel model = new Calendar();
    CalendarView view = new TextView(out);
    CalendarController controller = new Controller(model, view, input);
    controller.run();

    assertTrue(out.toString().startsWith("Successfully exported to"));
    assertTrue(out.toString().contains("controller.csv"));
  }

  @Test
  public void testExportIcalCommand() {
    StringBuilder out = new StringBuilder();
    Reader input = new StringReader("create event hello on 2025-10-20 repeats MT for 5 times"
        + System.lineSeparator() + "export cal controller.ical" + System.lineSeparator());
    CalendarModel model = new Calendar();
    CalendarView view = new TextView(out);
    CalendarController controller = new Controller(model, view, input);
    controller.run();

    assertTrue(out.toString().startsWith("Successfully exported to"));
    assertTrue(out.toString().contains("controller.ics"));
  }
}

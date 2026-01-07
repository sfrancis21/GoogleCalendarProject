import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import calendar.controller.Command;
import calendar.controller.CopyCommand;
import calendar.controller.CreateCommand;
import calendar.controller.CreateWithDatabaseCommand;
import calendar.controller.EditWithDatabaseCommand;
import calendar.controller.ExportCommand;
import calendar.controller.PrintEventsCommand;
import calendar.controller.ShowUserStatus;
import calendar.controller.UseCommand;
import calendar.model.Calendar;
import calendar.model.CalendarDatabase;
import calendar.model.CalendarDatabaseModel;
import calendar.model.CalendarModel;
import calendar.model.EventProperty;
import calendar.view.CalendarView;
import calendar.view.TextView;
import java.time.ZoneId;
import java.util.Scanner;
import org.junit.Test;

/**
 * Represents the command test class for the command interface and its classes.
 */
public class CommandTest {

  // show user status command tests
  @Test(expected = IllegalStateException.class)
  public void testNullConstructorShowUserStatusCommand() {
    new ShowUserStatus(null, null);
  }

  @Test(expected = NullPointerException.class)
  public void testNullViewConstructorShowUserStatusCommand() {
    new ShowUserStatus(new Calendar(), null);
  }

  @Test(expected = IllegalStateException.class)
  public void testNullModelConstructorShowUserStatusCommand() {
    new ShowUserStatus(null, new TextView(new StringBuilder()));
  }

  @Test
  public void testFailingViewShowUserStatusCommand() {
    CalendarView failingView = new TextView(new MockFailingAppendable());
    Command showStatus = new ShowUserStatus(new Calendar(), failingView);
    boolean fail = false;
    try {
      showStatus.execute(new Scanner("status on 2025-10-29T16:00"));
    } catch (IllegalStateException e) {
      fail = true;
      assertEquals("Cannot write to output." + System.lineSeparator(), e.getMessage());
    }
    assertTrue(fail);
  }

  @Test
  public void testShowUserStatusInvalidCommand() {
    CalendarView view = new TextView(new StringBuilder());
    Command showStatus = new ShowUserStatus(new Calendar(), view);
    boolean fail = false;
    try {
      showStatus.execute(new Scanner("status on 2025-10-29"));
    } catch (IllegalStateException e) {
      fail = true;
      assertEquals("Invalid command. Should be: show status on <dateStringTtimeString>",
          e.getMessage());
    }
    assertTrue(fail);
  }

  @Test
  public void testShowUserStatusCommandAvailable() {
    StringBuilder out = new StringBuilder();
    CalendarView view = new TextView(out);
    Command showStatus = new ShowUserStatus(new Calendar(), view);
    showStatus.execute(new Scanner("status on 2025-10-29T16:00"));
    assertEquals("The user status: Available on 10/29/2025 at 04:00 PM"
        + System.lineSeparator(), out.toString());
  }

  @Test
  public void testShowUserStatusCommandBusy() {
    StringBuilder out = new StringBuilder();
    CalendarView view = new TextView(out);
    CalendarModel model = new Calendar();
    Command showStatus = new ShowUserStatus(model, view);
    model.createAllDayEvent("Test", "2025-10-29");
    showStatus.execute(new Scanner("status on 2025-10-29T16:00"));
    assertEquals("The user status: Busy on 10/29/2025 at 04:00 PM"
        + System.lineSeparator(), out.toString());
  }

  // print events command tests
  @Test(expected = IllegalStateException.class)
  public void testNullConstructorPrintCommand() {
    new PrintEventsCommand(null, null);
  }

  @Test(expected = NullPointerException.class)
  public void testNullViewConstructorPrintCommand() {
    new PrintEventsCommand(new Calendar(), null);
  }

  @Test(expected = IllegalStateException.class)
  public void testNullModelConstructorPrintCommand() {
    new PrintEventsCommand(null, new TextView(new StringBuilder()));
  }

  @Test
  public void testFailingViewPrintCommand() {
    CalendarView failingView = new TextView(new MockFailingAppendable());
    Command print = new PrintEventsCommand(new Calendar(), failingView);
    boolean fail = false;
    try {
      print.execute(new Scanner("events from 2025-10-29T16:00 to 2025-10-30T09:00"));
    } catch (IllegalStateException e) {
      fail = true;
      assertEquals("Cannot write to output." + System.lineSeparator(),
          e.getMessage());
    }
    assertTrue(fail);
  }

  @Test
  public void testPrintEventsOnStartDate() {
    CalendarModel model = new Calendar();
    model.createEventSeries("Event for test", "2025-10-20T02:15",
        "2025-10-20T11:00", "M", 2);
    model.createEvent("Single event", "2025-10-20T12:15",
        "2025-10-20T22:00");
    model.editEvent(EventProperty.valueOf("location".toUpperCase()), "Single event",
        "2025-10-20T12:15", "2025-10-20T22:00", "online");
    StringBuilder out = new StringBuilder();
    CalendarView view = new TextView(out);
    Command printEvents = new PrintEventsCommand(model, view);
    printEvents.execute(new Scanner("events on 2025-10-20"));
    // should print out 2 events
    String[] lines = out.toString().split("\\R");
    assertEquals("- \"Event for test\" starting on 10/20/2025 at 02:15 AM, "
        + "ending on 10/20/2025 at 11:00 AM", lines[0]);
    assertTrue(lines[1].contains("\"Single event\" starting on 10/20/2025 at 12:15 PM, "
        + "ending on 10/20/2025 at 10:00 PM online"));
  }

  @Test
  public void testPrintEventsOnInterval() {
    CalendarModel model = new Calendar();
    model.createEventSeries("Event for test", "2025-10-20T02:15",
        "2025-10-20T11:00", "M", 2);
    model.createEvent("Single event", "2025-10-20T12:15",
        "2025-10-20T22:00");
    model.editEvent(EventProperty.valueOf("location".toUpperCase()), "Single event",
        "2025-10-20T12:15", "2025-10-20T22:00", "online");
    StringBuilder out = new StringBuilder();
    CalendarView view = new TextView(out);
    Command printEvents = new PrintEventsCommand(model, view);
    printEvents.execute(new Scanner("events from 2025-10-20T18:15 to 2025-10-20T23:00"));
    String actual = out.toString().replace("\r\n", "\n");
    String expected = ("- \"Single event\" starting on 10/20/2025 at 12:15 PM, "
        + "ending on 10/20/2025 at 10:00 PM online");
    // should print out 1 event
    assertEquals(expected, actual.trim());
  }

  @Test
  public void testPrintEventsInvalidCommand() {
    CalendarView view = new TextView(new StringBuilder());
    Command print = new PrintEventsCommand(new Calendar(), view);
    boolean fail = false;
    try {
      print.execute(new Scanner("events from 2025-10-20T18:15 2025-10-20T23:00"));
    } catch (IllegalStateException e) {
      fail = true;
      assertEquals("Invalid command. Should be a print command", e.getMessage());
    }
    assertTrue(fail);
  }

  // export cal command tests
  @Test(expected = IllegalStateException.class)
  public void testNullConstructorExportCommand() {
    new ExportCommand(null, null);
  }

  @Test(expected = NullPointerException.class)
  public void testNullViewConstructorExportCommand() {
    new ExportCommand(new Calendar(), null);
  }

  @Test(expected = IllegalStateException.class)
  public void testNullModelConstructorExportCommand() {
    new ExportCommand(null, new TextView(new StringBuilder()));
  }

  @Test
  public void testFailingViewExportCommand() {
    CalendarView failingView = new TextView(new MockFailingAppendable());
    Command export = new ExportCommand(new Calendar(), failingView);
    boolean fail = false;
    try {
      export.execute(new Scanner("cal test_fail.csv"));
    } catch (IllegalStateException e) {
      fail = true;
      assertEquals("Cannot write to output." + System.lineSeparator(), e.getMessage());
    }
    assertTrue(fail);
  }

  @Test
  public void testExportInvalidCommand() {
    CalendarView view = new TextView(new StringBuilder());
    Command export = new ExportCommand(new Calendar(), view);
    boolean fail = false;
    try {
      export.execute(new Scanner("calendar file.csv"));
    } catch (IllegalStateException e) {
      fail = true;
      assertEquals("Invalid command. Should be: export cal filename.csv/filename.ical",
          e.getMessage());
    }
    assertTrue(fail);
  }

  @Test
  public void testExportCommand() {
    StringBuilder out = new StringBuilder();
    CalendarView view = new TextView(out);
    CalendarModel model = new Calendar();
    Command export = new ExportCommand(model, view);
    export.execute(new Scanner("cal testCommand.csv"));
    assertTrue(out.toString().startsWith("Successfully exported to "));
    assertTrue(out.toString().endsWith("testCommand.csv" + System.lineSeparator()));
  }

  // ical files
  @Test
  public void testFailingViewIcalExportCommand() {
    CalendarView failingView = new TextView(new MockFailingAppendable());
    Command export = new ExportCommand(new Calendar(), failingView);
    boolean fail = false;
    try {
      export.execute(new Scanner("cal test_fail.ical"));
    } catch (IllegalStateException e) {
      fail = true;
      assertEquals("Cannot write to output." + System.lineSeparator(), e.getMessage());
    }
    assertTrue(fail);
  }

  @Test
  public void testExportIcalInvalidCommand() {
    CalendarView view = new TextView(new StringBuilder());
    Command export = new ExportCommand(new Calendar(), view);
    boolean fail = false;
    try {
      export.execute(new Scanner("calendar file.ical"));
    } catch (IllegalStateException e) {
      fail = true;
      assertEquals("Invalid command. Should be: export cal filename.csv/filename.ical",
          e.getMessage());
    }
    assertTrue(fail);
  }

  @Test
  public void testExportIcalCommand() {
    StringBuilder out = new StringBuilder();
    CalendarView view = new TextView(out);
    CalendarModel model = new Calendar();
    Command export = new ExportCommand(model, view);
    export.execute(new Scanner("cal testCommand.ical"));
    assertTrue(out.toString().startsWith("Successfully exported to "));
    assertTrue(out.toString().endsWith("testCommand.ics" + System.lineSeparator()));
  }

  // use command tests
  @Test(expected = NullPointerException.class)
  public void testNullConstructorUseCommand() {
    new UseCommand(null, null);
  }

  @Test(expected = NullPointerException.class)
  public void testNullDatabaseConstructorUseCommand() {
    new UseCommand(new TextView(new StringBuilder()), null);
  }

  @Test(expected = NullPointerException.class)
  public void testNullViewConstructorUseCommand() {
    new UseCommand(null, new CalendarDatabase());
  }

  @Test
  public void testUseCommandValidCalOneWord() {
    StringBuilder out = new StringBuilder();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new CalendarDatabase();
    db.createCalendar("cal", "Asia/Seoul");
    Command use = new UseCommand(view, db);
    use.execute(new Scanner("calendar --name cal"));
    assertEquals(("Set active calendar to cal" + System.lineSeparator()), out.toString());
    assertEquals("cal", db.getCurrCalendarName());
    assertEquals(ZoneId.of("Asia/Seoul"), db.getCurrTimezone());
  }

  @Test
  public void testUseCommandValidCalLongName() {
    StringBuilder out = new StringBuilder();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new CalendarDatabase();
    db.createCalendar("calendar for test", "Asia/Seoul");
    Command use = new UseCommand(view, db);
    use.execute(new Scanner("calendar --name \"calendar for test\""));
    assertEquals(("Set active calendar to \"calendar for test\"" + System.lineSeparator()),
        out.toString());
    assertEquals("calendar for test", db.getCurrCalendarName());
    assertEquals(ZoneId.of("Asia/Seoul"), db.getCurrTimezone());
  }

  @Test
  public void testInvalidUseCommand() {
    StringBuilder out = new StringBuilder();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new CalendarDatabase();
    db.createCalendar("cal", "Asia/Seoul");
    Command use = new UseCommand(view, db);
    boolean fail = false;
    try {
      use.execute(new Scanner("cal --name wrong"));
    } catch (IllegalStateException e) {
      assertEquals("Invalid command. Should be: use calendar --name <name-of-calendar>",
          e.getMessage());
      fail = true;
    }
    assertTrue(fail);
  }

  @Test
  public void testUseCommandNonExistentCal() {
    StringBuilder out = new StringBuilder();
    CalendarView view = new TextView(out);
    CalendarDatabaseModel db = new CalendarDatabase();
    db.createCalendar("cal", "Asia/Seoul");
    Command use = new UseCommand(view, db);
    use.execute(new Scanner("calendar --name wrong"));
    assertEquals("Calendar name: wrong does not exist" + System.lineSeparator(),
        out.toString());
  }

  // create command tests
  @Test
  public void testCreateCommandInvalidCommand() {
    CalendarDatabaseModel db = new CalendarDatabase();
    db.createCalendar("cal", "Asia/Seoul");
    db.useCalendar("cal");
    Command create = new CreateWithDatabaseCommand(db);
    boolean fail = false;
    try {
      create.execute(new Scanner("--name wrong"));
    } catch (IllegalStateException e) {
      assertEquals("Invalid command. Should be: create calendar or create event",
          e.getMessage());
      fail = true;
    }
    assertTrue(fail);
  }

  @Test
  public void testCreateCalendarCommandInvalidCommand() {
    CalendarDatabaseModel db = new CalendarDatabase();
    Command create = new CreateWithDatabaseCommand(db);
    boolean fail = false;
    try {
      create.execute(new Scanner("calendar --subject wrong"));
    } catch (IllegalStateException e) {
      assertEquals("Invalid command. Should be: create calendar --name <calName> "
          + "--timezone area/location", e.getMessage());
      fail = true;
    }
    assertTrue(fail);
  }

  @Test
  public void testCreateEventNonExistentCalendar() {
    CalendarDatabaseModel db = new CalendarDatabase();
    Command create = new CreateWithDatabaseCommand(db);
    boolean fail = false;
    try {
      create.execute(new Scanner("event \"test event\" on 2025-11-08"));
    } catch (IllegalStateException e) {
      assertEquals("Invalid command. No active calendar found.", e.getMessage());
      fail = true;
    }
    assertTrue(fail);
  }

  @Test
  public void testCreateEventInvalidCommand() {
    CalendarDatabaseModel db = new CalendarDatabase();
    db.createCalendar("calendar1", "Europe/Paris");
    db.useCalendar("calendar1");
    Command create = new CreateCommand(db.getCurrCalendarModel());
    boolean fail = false;
    try {
      create.execute(new Scanner("event \"test event\" on 2025-11-08 repeats weekly"));
    } catch (IllegalStateException e) {
      assertEquals("Invalid command. Should be one of create event commands",
          e.getMessage());
      fail = true;
    }
    assertTrue(fail);
  }

  @Test
  public void testCreateMultipleCalendarCommand() {
    CalendarDatabaseModel db = new CalendarDatabase();
    Command create = new CreateWithDatabaseCommand(db);
    create.execute(new Scanner("calendar --name \"test cal 1\" --timezone Europe/Paris"));
    create.execute(new Scanner("calendar --name \"test cal 2\" --timezone Asia/Seoul"));
    db.useCalendar("test cal 2");
    assertEquals("test cal 2",  db.getCurrCalendarName());
    assertEquals(ZoneId.of("Asia/Seoul"), db.getCurrTimezone());
    db.useCalendar("test cal 1");
    assertEquals("test cal 1",  db.getCurrCalendarName());
    assertEquals(ZoneId.of("Europe/Paris"), db.getCurrTimezone());
  }

  // edit command tests
  @Test
  public void testEditCalendarCommand() {
    CalendarDatabaseModel db = new CalendarDatabase();
    db.createCalendar("cal", "Asia/Seoul");
    db.useCalendar("cal");
    Command edit = new EditWithDatabaseCommand(db);
    edit.execute(new Scanner("calendar --name cal --property name \"testing cal\""));
    assertEquals("testing cal", db.getCurrCalendarName());
    assertEquals(ZoneId.of("Asia/Seoul"), db.getCurrTimezone());
    edit.execute(new Scanner("calendar --name \"testing cal\" --property timezone "
        + "America/New_York"));
    assertEquals(ZoneId.of("America/New_York"), db.getCurrTimezone());
  }

  @Test
  public void testEditCalendarInvalidProperty() {
    CalendarDatabaseModel db = new CalendarDatabase();
    db.createCalendar("cal", "Asia/Seoul");
    db.useCalendar("cal");
    Command edit = new EditWithDatabaseCommand(db);
    boolean fail = false;
    try {
      edit.execute(new Scanner("calendar --name cal --property time 2025-10-11"));
    } catch (IllegalStateException e) {
      assertEquals("Invalid calendar property", e.getMessage());
      fail = true;
    }
    assertTrue(fail);
  }

  @Test
  public void testEditNonExistentCalendar() {
    CalendarDatabaseModel db = new CalendarDatabase();
    Command edit = new EditWithDatabaseCommand(db);
    boolean fail = false;
    try {
      edit.execute(new Scanner("event Event1 from 2025-10-11T11:00 to 2025-10-11T12:00"
          + " with Edit2"));
    } catch (IllegalStateException e) {
      assertEquals("No Calendar in use to execute edit", e.getMessage());
      fail = true;
    }
    assertTrue(fail);
  }

  // copy command tests
  @Test(expected = NullPointerException.class)
  public void testNullCopyConstructor() {
    new CopyCommand(null);
  }

  @Test
  public void testInvalidCopyCommand() {
    CalendarDatabaseModel db = new CalendarDatabase();
    db.createCalendar("calendar1", "Europe/Paris");
    db.useCalendar("calendar1");
    Command copy = new CopyCommand(db);
    boolean fail = false;
    try {
      copy.execute(new Scanner("calendar on 2025-11-11"));
    } catch (IllegalStateException e) {
      assertEquals("Invalid command. Should be one of copy commands.", e.getMessage());
      fail = true;
    }
    assertTrue(fail);
  }

}

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import calendar.view.CalendarView;
import calendar.view.TextView;
import org.junit.Test;

/**
 * Represents a Calendar View testing class to test all its methods.
 */
public class CalendarViewTest {

  @Test(expected = IllegalArgumentException.class)
  public void testConstructorTextViewNullAppendable() {
    new TextView(null);
  }

  @Test
  public void testRenderMessage() {
    StringBuilder builder = new StringBuilder();
    CalendarView view = new TextView(builder);
    view.renderMessage("Event"); // no events that day
    assertEquals("Event" + System.lineSeparator(), builder.toString());
  }

  @Test
  public void testPrintEvents() {
    StringBuilder builder = new StringBuilder();
    CalendarView view = new TextView(builder);
    String eventNoLocation = "\"Event for test\" starting on 10/27/2025 at 10:00 AM, ending on "
        + "10/27/2025 at 5:00 PM" + System.lineSeparator();
    String eventOnline = "\"Event online\" starting on 10/28/2025 at 10:00 AM, ending on "
        + "10/28/2025 at 4:00 PM online" + System.lineSeparator();
    String eventLocation = "Event starting on 10/29/2025 at 10:00 AM, ending on "
        + "10/29/2025 at 4:00 PM at Khoury in person" + System.lineSeparator();
    view.printEvents(eventNoLocation + eventOnline + eventLocation);
    assertEquals("- \"Event for test\" starting on 10/27/2025 at 10:00 AM, "
        + "ending on 10/27/2025 at 5:00 PM" + System.lineSeparator()
        + "- \"Event online\" starting on 10/28/2025 at "
        + "10:00 AM, ending on 10/28/2025 at 4:00 PM online" + System.lineSeparator()
        + "- Event starting on 10/29/2025 "
        + "at 10:00 AM, ending on 10/29/2025 at 4:00 PM at Khoury in person"
        + System.lineSeparator(), builder.toString());
  }

  @Test
  public void testPrintEventsNoEvents() {
    StringBuilder builder = new StringBuilder();
    CalendarView view = new TextView(builder);
    view.printEvents("");
    assertEquals("No events to print." + System.lineSeparator(), builder.toString());
  }

  @Test
  public void testShowUserStatus() {
    StringBuilder builder = new StringBuilder();
    CalendarView view = new TextView(builder);
    view.showUserStatus("Available");
    view.showUserStatus("Busy");
    assertEquals("The user status: Available" + System.lineSeparator()
            + "The user status: Busy" + System.lineSeparator(),
        builder.toString());
  }

  @Test
  public void testExceptionRenderMessage() {
    Appendable mock = new MockFailingAppendable();
    CalendarView view = new TextView(mock);
    boolean exception = false;
    try {
      view.renderMessage("Event");
    } catch (IllegalStateException e) {
      exception = true;
      assertEquals("Cannot write to output." + System.lineSeparator(), e.getMessage());
    }
    assertTrue(exception);
  }

  @Test
  public void testExceptionPrintEvents() {
    Appendable mock = new MockFailingAppendable();
    CalendarView view = new TextView(mock);
    boolean exception = false;
    try {
      view.printEvents("Event");
    } catch (IllegalStateException e) {
      exception = true;
      assertEquals("Cannot write to output." + System.lineSeparator(), e.getMessage());
    }
    assertTrue(exception);
  }

  @Test
  public void testExceptionShowStatus() {
    Appendable mock = new MockFailingAppendable();
    CalendarView view = new TextView(mock);
    boolean exception = false;
    try {
      view.showUserStatus("Busy");
    } catch (IllegalStateException e) {
      exception = true;
      assertEquals("Cannot write to output." + System.lineSeparator(), e.getMessage());
    }
    assertTrue(exception);
  }
}

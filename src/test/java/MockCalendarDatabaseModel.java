import calendar.model.CalendarDatabaseModel;
import calendar.model.CalendarModel;
import calendar.model.CalendarProperty;
import java.time.ZoneId;

/**
 * Testing mock class for CalendarDatabaseModel. Logs the calls and arguments to methods.
 */
public class MockCalendarDatabaseModel implements CalendarDatabaseModel {
  private StringBuilder log;

  /**
   * Constructs a mock calendar database model that accepts an appendable log.
   *
   * @param log to append arguments to keep track of calls.
   */
  public MockCalendarDatabaseModel(StringBuilder log) {
    this.log = log;
  }

  @Override
  public void createCalendar(String name, String timezoneName) {
    log.append("createCalendar: ").append(name).append(", ").append(timezoneName)
        .append(System.lineSeparator());
  }

  @Override
  public void editCalendar(String name, CalendarProperty property, String value) {
    log.append("editCalendar: ").append(name).append(", ").append(property).append(", ")
        .append(value).append(System.lineSeparator());
  }

  @Override
  public void useCalendar(String name) {
    log.append("useCalendar: ").append(name).append(System.lineSeparator());
  }

  @Override
  public void copyEvent(String subject, String targetCal, String startDateTime, String toDateTime) {
    log.append("copyEvent: ").append(subject).append(", ").append(startDateTime).append(", ")
        .append(targetCal).append(", ").append(toDateTime).append(System.lineSeparator());
  }

  @Override
  public void copyEvents(String startDate, String targetCal, String toDate) {
    log.append("copyEvents: ").append(startDate).append(", ").append(targetCal).append(", ")
        .append(toDate).append(System.lineSeparator());
  }

  @Override
  public void copyEventsInterval(String startDate, String endDate, String targetCal,
                                 String toDate) {
    log.append("copyEventsInterval: ").append(startDate).append(", ").append(endDate).append(", ")
        .append(targetCal).append(", ").append(toDate).append(System.lineSeparator());
  }

  @Override
  public String getCurrCalendarName() {
    return "";
  }

  @Override
  public ZoneId getCurrTimezone() {
    return ZoneId.of("America/New_York");
  }

  @Override
  public CalendarModel getCurrCalendarModel() {
    return new MockModel(log);
  }
}

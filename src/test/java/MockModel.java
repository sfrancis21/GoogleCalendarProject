import calendar.model.CalendarModel;
import calendar.model.EventObject;
import calendar.model.EventProperty;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.function.Predicate;

/**
 * Represents a mock class of CalendarModel interface needed for testing the controller and logging.
 */
public class MockModel implements CalendarModel {
  private StringBuilder log;

  /**
   * Constructs a mock model of Calendar that accepts an appendable log.
   *
   * @param log to append arguments to keep track of calls.
   */
  public MockModel(StringBuilder log) {
    this.log = log;
  }

  @Override
  public void createEvent(String subject, String startDateTime, String endDateTime)
      throws IllegalArgumentException {
    log.append("createEvent: ").append(subject).append(", ").append(startDateTime)
        .append(", ").append(endDateTime).append(System.lineSeparator());
  }

  @Override
  public void createEventSeries(String subject, String startDateTime, String endDateTime,
                         String weekdays, int occurrences) throws IllegalArgumentException {
    log.append("createEventSeries: ").append(subject).append(", ").append(startDateTime)
        .append(", ").append(endDateTime).append(", ").append(weekdays).append(", ")
        .append(occurrences).append(System.lineSeparator());
  }

  @Override
  public void createEventSeriesUntil(String subject, String startDateTime,
                              String endDateTime, String weekdays, String dateUntil)
      throws IllegalArgumentException {
    log.append("createEventSeriesUntil: ").append(subject).append(", ").append(startDateTime)
      .append(", ").append(endDateTime).append(", ").append(weekdays).append(", ")
      .append(dateUntil).append(System.lineSeparator());

  }

  @Override
  public void createAllDayEvent(String subject, String startDate) throws IllegalArgumentException {
    log.append("createAllDayEvent: ").append(subject).append(", ").append(startDate)
        .append(System.lineSeparator());
  }

  @Override
  public void createAllDayEventSeries(String subject, String startDate, String weekdays,
                                      int occurrences)
      throws IllegalArgumentException {
    log.append("createAllDayEventSeries: ").append(subject).append(", ").append(startDate)
        .append(", ").append(weekdays).append(", ").append(occurrences)
        .append(System.lineSeparator());
  }

  @Override
  public void createAllDayEventSeriesUntil(String subject, String startDate, String weekdays,
                                    String dateUntil) throws IllegalArgumentException {
    log.append("createAllDayEventSeriesUntil: ").append(subject).append(", ").append(startDate)
        .append(", ").append(weekdays).append(", ").append(dateUntil)
        .append(System.lineSeparator());
  }

  @Override
  public void editEvent(EventProperty property, String subject, String startDateTime,
                        String endDateTime, String val) {
    log.append("editEvent: ").append(property).append(", ").append(subject).append(", ")
        .append(startDateTime).append(", ").append(endDateTime).append(", ").append(val)
        .append(System.lineSeparator());
  }

  @Override
  public void editEvents(EventProperty property, String subject, String startDateTime, String val) {
    log.append("editEvents: ").append(property).append(", ").append(subject).append(", ")
      .append(startDateTime).append(", ").append(val).append(System.lineSeparator());
  }

  @Override
  public void editSeries(EventProperty property, String subject, String startDateTime, String val) {
    log.append("editSeries: ").append(property).append(", ").append(subject).append(", ")
        .append(startDateTime).append(", ").append(val).append(System.lineSeparator());
  }

  @Override
  public void setEventSeriesId(int id) {

  }

  @Override
  public void timezoneChangeAllEvents(ZoneId timezone, ZoneId newZone) {

  }

  @Override
  public List<EventObject> filter(Predicate<EventObject> predicate) {
    return null;
  }


  @Override
  public List<EventObject> getEventsBetween(String startDateTime, String endDateTime) {
    return null;
  }

  @Override
  public String eventsForList(List<EventObject> events) {
    return null;
  }

  @Override
  public String getUserStatus(String datetimeString) {
    return null;
  }

  @Override
  public List<EventObject> getEvent(String subject, String startDateTime) {
    return null;
  }

  @Override
  public List<EventObject> getDayEvents(LocalDate startDate) {
    return List.of();
  }

  @Override
  public List<EventObject> getDayEventsInterval(LocalDate startDate, LocalDate endDate) {
    return List.of();
  }

  @Override
  public void addEvents(List<EventObject> event) {

  }

  @Override
  public int getEventSeriesId() {
    return 0;
  }

  @Override
  public EventObject getEventByHash(int hash) {
    log.append("getEventByHash: ").append(hash).append(System.lineSeparator());
    return null;
  }

  @Override
  public List<EventObject> getAllEvents() {
    return null;
  }
}

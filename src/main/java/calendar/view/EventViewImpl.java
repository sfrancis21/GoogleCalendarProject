package calendar.view;

/**
 * Represents an EventView implementation retrieving all the info needed to show in EventWidget.
 */
public class EventViewImpl implements EventView {
  private final String subject;
  private final String startDateTime;
  private final String description;
  private final String endDateTime;
  private final String location;
  private final String status;
  private final String eventSeriesId;
  private final String hash;

  /**
   * Constructs the event view with given params.
   *
   * @param subject the event subject.
   * @param startDateTime the event start date time.
   * @param description the description.
   * @param endDateTime the end date time.
   * @param location the location of the event.
   * @param status the status of the event.
   * @param eventSeriesId the event series id (if part of series).
   */
  public EventViewImpl(String subject, String startDateTime, String description, String endDateTime,
                          String location, String status, String eventSeriesId, String hash) {
    this.subject = subject;
    this.startDateTime = startDateTime;
    this.description = description;
    this.endDateTime = endDateTime;
    this.location = location;
    this.status = status;
    this.eventSeriesId = eventSeriesId;
    this.hash = hash;
  }

  @Override
  public String getSubject() {
    return this.subject;
  }

  @Override
  public String getDescription() {
    return this.description;
  }

  @Override
  public String getStartDate() {
    return this.startDateTime;
  }

  @Override
  public String getEndDate() {
    return this.endDateTime;
  }

  @Override
  public String getSeriesId() {
    return this.eventSeriesId;
  }

  @Override
  public String getLocation() {
    return this.location;
  }

  @Override
  public String getStatus() {
    return this.status;
  }

  @Override
  public String getHash() {
    return this.hash;
  }
}

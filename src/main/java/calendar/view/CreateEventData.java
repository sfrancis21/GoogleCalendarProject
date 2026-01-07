package calendar.view;

import java.util.Map;

/**
 * Represents a Create Event Dialog data object for passing all relevant information from the dialog
 * to the controller.
 */
public class CreateEventData implements InCreateEventData {
  private final boolean allDay;
  private final boolean series;
  private final boolean until;
  private final String days;
  private final String untilDate;
  private final String repeat;
  private final Map<String, String> optional;

  /**
   * Constructor for CreateEventData used to set all fields.
   *
   * @param allDay is the event all day.
   * @param series is the event a series.
   * @param until is the event an until series.
   * @param days the weekdays for the series to occur.
   * @param untilDate the until date for a series.
   * @param repeat the number of times to repeat the series.
   * @param optional any optional field to set.
   */
  public CreateEventData(boolean allDay, boolean series, boolean until, String days,
                         String untilDate, String repeat, Map<String, String> optional) {
    this.allDay = allDay;
    this.series = series;
    this.until = until;
    this.days = days;
    this.untilDate = untilDate;
    this.repeat = repeat;
    this.optional = optional;
  }

  @Override
  public boolean isAllDay() {
    return allDay;
  }

  @Override
  public boolean isSeries() {
    return series;
  }

  @Override
  public boolean isUntil() {
    return until;
  }

  @Override
  public String getDays() {
    return days;
  }

  @Override
  public String getUntilDate() {
    return untilDate;
  }

  @Override
  public String getRepeat() {
    return repeat;
  }

  @Override
  public Map<String, String> getOptional() {
    return optional;
  }
}

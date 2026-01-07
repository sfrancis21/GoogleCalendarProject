package calendar.view;

import java.util.Map;

/**
 * Interface for the CreateEventData class.
 */
public interface InCreateEventData {
  /**
   * Returns true for an all day event and false for a set time event.
   *
   * @return boolean allDay value.
   */
  boolean isAllDay();

  /**
   * Returns true for a series event and false for a single event.
   *
   * @return boolean series value.
   */
  boolean isSeries();

  /**
   * Returns true for an until series event otherwise false.
   *
   * @return boolean until value.
   */
  boolean isUntil();

  /**
   * Returns string of weekdays to repeat a series event on.
   *
   * @return String days value.
   */
  String getDays();

  /**
   * Returns string of until date time.
   *
   * @return String untilDate value.
   */
  String getUntilDate();

  /**
   * Returns number of times to repeat a series event.
   *
   * @return String repeat value.
   */
  String getRepeat();

  /**
   * Returns map of optional property name and its corresponding value.
   *
   * @return Map optional value.
   */
  Map<String, String> getOptional();
}

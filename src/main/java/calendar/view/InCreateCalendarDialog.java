package calendar.view;

/**
 * Interface for the Create Calendar Dialog class.
 */
public interface InCreateCalendarDialog {
  /**
   * Checks if the change is confirmed.
   *
   * @return True if changes are confirmed, false otherwise.
   */
  boolean isConfirmed();

  /**
   * Returns the name of the current calendar.
   *
   * @return the name of the current calendar.
   */
  String getName();

  /**
   * Gets the timezone of the current calendar.
   *
   * @return timezone of selected calendar.
   */
  String getTimezone();

  /**
   * Sets the name of the calendar.
   *
   * @param name new name of the calendar.
   */
  void setName(String name);

  /**
   * Sets the timezone of the calendar.
   *
   * @param timezone new timezone of the calendar.
   */
  void setTimezone(String timezone);
}

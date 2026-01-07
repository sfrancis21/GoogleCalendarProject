package calendar.view;

/**
 * Interface for the CreateEventData class.
 */
public interface InSearchEventData {
  /**
   * Returns true for searching by date otherwise false.
   *
   * @return boolean day value
   */
  boolean isDay();

  /**
   * Returns true for searching by name otherwise false.
   *
   * @return boolean subject value
   */
  boolean isSubject();

  /**
   * Returns the property name to edit.
   *
   * @return String property value
   */
  String getProperty();

  /**
   * Returns the value of the property to edit to.
   *
   * @return String value value
   */
  String getValue();

  /**
   * Returns date to search by.
   *
   * @return String dayField value
   */
  String getDayField();

  /**
   * Returns name to search by.
   *
   * @return String subjectField value
   */
  String getSubjectField();
}

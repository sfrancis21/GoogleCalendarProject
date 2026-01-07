package calendar.view;

/**
 * Represents an EventView object that retrieves event properties in string format.
 */
public interface EventView {
  /**
   * Gets the event subject.
   *
   * @return the event subject.
   */
  String getSubject();

  /**
   * Gets the hashcode.
   *
   * @return the hashcode.
   */
  String getHash();

  /**
   * Gets the event description.
   *
   * @return the event description.
   */
  String getDescription();

  /**
   * Gets the event startdate.
   *
   * @return the event startdate.
   */
  String getStartDate();

  /**
   * Gets the event end date.
   *
   * @return the event end date.
   */
  String getEndDate();

  /**
   * Gets the series id of the event if it is a part of the series..
   *
   * @return the series id.
   */
  String getSeriesId();

  /**
   * Gets the location of the event.
   *
   * @return the location.
   */
  String getLocation();

  /**
   * Gets the status of the event.
   *
   * @return the status.
   */
  String getStatus();
}

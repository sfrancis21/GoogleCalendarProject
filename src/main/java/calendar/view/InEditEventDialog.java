package calendar.view;

import java.util.Map;

/**
 * Interface for the Edit Event Dialog class.
 */
public interface InEditEventDialog {
  /**
   * Gets the properties of the event to edit in a map form.
   *
   * @return the map of properties and its values in string form.
   */
  Map<String, String> getProps();

  /**
   * Retrieves the edit type (event, events, or series).
   *
   * @return the edit type of the event.
   */
  String getEditType();

  /**
   * Checks if the change is confirmed.
   *
   * @return True if changes are confirmed, false otherwise.
   */
  boolean isConfirmed();
}

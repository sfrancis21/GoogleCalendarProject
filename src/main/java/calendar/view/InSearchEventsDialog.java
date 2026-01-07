package calendar.view;

/**
 * Interface for the Search Events Dialog class.
 */
public interface InSearchEventsDialog {
  /**
   * Creates a Search Event Data Class object to pass user input from the dialog.
   *
   * @return SearchEventData object
   */
  SearchEventData getData();

  /**
   * Checks if the change is confirmed.
   *
   * @return True if changes are confirmed, false otherwise.
   */
  boolean isConfirmed();
}

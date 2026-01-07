package calendar.view;

/**
 * Interface for the Create Event Dialog class.
 */
public interface InCreateEventDialog {
  /**
   * Creates a CreateEventData object to return based on user input in dialog.
   *
   * @return CreateEventData object
   */
  CreateEventData getData();

  /**
   * Checks if the change is confirmed.
   *
   * @return True if changes are confirmed, false otherwise.
   */
  boolean isConfirmed();

  /**
   * Gets the event view.
   *
   * @return the new event view with new values.
   */
  EventView getEventView();
}

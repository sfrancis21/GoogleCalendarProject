package calendar.controller;

import calendar.view.CreateEventData;
import calendar.view.EventView;
import calendar.view.SearchEventData;
import java.util.List;
import java.util.Map;

/**
 * Represents a ViewListener that is implemented by graphic controller. Handles all the commands
 * related to the calendar and events.
 */
public interface ViewListener {
  /**
   * Handles the loading events based on the date and calendar name.
   *
   * @param date loads events on that date.
   * @param calName the given name of calendar to load events for.
   */
  List<EventView> handleLoadEvents(String date, String calName);

  /**
   * Handles the loading events for the entire month based on the year and month and calendar name.
   *
   * @param yearMonth loads events on that date.
   * @param calName the given name of calendar to load events for.
   */
  void handleLoadEventsForMonth(String yearMonth, String calName);

  /**
   * Handles the calendar creation given the name and timezone.
   *
   * @param name the calendar name.
   * @param timezone the timezone.
   */
  void handleCreateCalendar(String name, String timezone);

  /**
   * Handles the event creation based on the supplied parameters.
   *
   * @param event the event view with all required fields needed for event creation.
   * @param calName the calendar name to create event for.
   * @param data the create event dialog data needed
   */
  void handleCreateEvent(EventView event, String calName, CreateEventData data);

  /**
   * Returns event with hashcode.
   *
   * @param code the hashcode of the event.
   * @param name of the calendar.
   *
   * @return EventView version of the model event.
   */
  EventView getEventView(int code, String name);

  /**
   * Edits the props of the event with hashcode hash using the editType to specify the edit command.
   *
   * @param code the hashcode of the event.
   * @param editType the type of edit command to call.
   * @param prop the properties to edit.
   * @param name the name of the calendar.
   */
  void handleEditEvent(int code, String editType, Map<String, String> prop, String name);

  /**
   * Search events based on names, day, or both and edit the selected property of all events found.
   *
   * @param data the search event object containing needed data for controller
   * @param cal the cal name.
   */
  void handleSearchEvents(SearchEventData data, String cal);
}

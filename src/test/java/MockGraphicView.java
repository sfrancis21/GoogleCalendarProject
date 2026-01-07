import calendar.controller.GraphicController;
import calendar.view.CreateEventData;
import calendar.view.EventView;
import calendar.view.SearchEventData;
import java.util.Map;

/**
 * Represents a Mock Graphic View needed for testing purposes.
 */
public class MockGraphicView {
  private GraphicController controller;

  /**
   * Constructs a mock of GUI view.
   *
   * @param controller the GUI controller.
   */
  public MockGraphicView(GraphicController controller) {
    this.controller = controller;
  }

  /**
   * Calls handle search events from controller.
   *
   * @param day the day to search.
   * @param field the field value.
   * @param prop the properties to edit.
   * @param name the name to search.
   * @param cal the cal name.
   * @param dayField day search field.
   * @param subjField subj to search.
   */
  public void mockSearch(boolean day, boolean name, String prop, String field, String cal,
                         String dayField, String subjField) {
    SearchEventData data = new SearchEventData(day, name, prop, field, dayField, subjField);
    controller.handleSearchEvents(data, cal);
  }

  /**
   * Calls handle create event from the controller with args.
   *
   * @param event the event view with all required fields needed for event creation.
   * @param allDay the all day event flag. True if all day event, false otherwise.
   * @param series flag if the event is a part of the series.
   * @param calName the calendar name to create event for.
   * @param until the until date flag if event series need it.
   * @param days the weekdays for event series.
   * @param untilDate the until date for the event series.
   * @param repeat the number of repeats in string format for event series.
   */
  public void mockCreateEvent(EventView event, boolean allDay, boolean series, String calName,
                              boolean until, String days, String untilDate, String repeat,
                              Map<String, String> optional) {
    CreateEventData data = new CreateEventData(allDay, series, until, days, untilDate, repeat,
        optional);
    controller.handleCreateEvent(event, calName, data);

  }

  /**
   * Calls the handle edit event from the controller with args.
   *
   * @param code the hashcode of the event.
   * @param editType the type of edit command to call.
   * @param prop the properties to edit.
   * @param name the name of the calendar.
   */
  public void mockEditEvent(int code, String editType, Map<String, String> prop, String name) {
    controller.handleEditEvent(code, editType, prop, name);
  }

  /**
   * Calls handle create calendar from controller with given args.
   *
   * @param name the name of the calendar.
   * @param timezone the timezone of the calendar.
   */
  public void mockCreateCal(String name, String timezone) {
    controller.handleCreateCalendar(name, timezone);
  }

  /**
   * Calls the get event view from controller.
   *
   * @param code the hashcode of the event.
   * @param name the name of the calendar.
   * @return the event view of the supplied event in the calendar.
   */
  public EventView mockGetEventView(int code, String name) {
    return controller.getEventView(code, name);
  }

  //
  //  public void MockLoadMonth(String yearMonth, String calName) {
  //    controller.handleLoadEventsForMonth(yearMonth, calName);
  //  }


}

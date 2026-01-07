package calendar.view;

import calendar.controller.ViewListener;
import java.util.List;

/**
 * Represents the GUI view and contains associated with graphic view methods.
 */
public interface CalendarGraphicView {

  /**
   * Displays the view.
   */
  void display();

  /**
   * Adds listeners to the view.
   *
   * @param listener the view listener.
   */
  void addViewListener(ViewListener listener);

  /**
   * Renders a new event to the dayPanel.
   *
   * @param events list of event view objects.
   */
  void renderEvent(List<EventView> events);

  /**
   * Renders a month view to the main panel of Calendar.
   *
   * @param yearMonth year and month in string format.
   */
  void renderMonthView(String yearMonth);
}

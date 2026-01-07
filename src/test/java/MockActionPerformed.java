import calendar.controller.ViewListener;
import calendar.view.CalendarGraphicView;
import calendar.view.DayPanel;
import calendar.view.EventView;
import calendar.view.EventWidget;
import calendar.view.MonthPanel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;

/**
 * Represents a mock action listener that logs the action performed.
 */
public class MockActionPerformed implements ActionListener, CalendarGraphicView {
  private StringBuilder log;

  /**
   * Constructs an action performed listener and logs the actions.
   *
   * @param log string builder to store actions in.
   */
  public MockActionPerformed(StringBuilder log) {
    this.log = log;
  }

  @Override
  public void actionPerformed(ActionEvent e) {
    String command = e.getActionCommand();
    switch (command) {
      case "Load Current Calendar":
        log.append("Load Current Calendar in actionPerformed").append(System.lineSeparator());
        break;
      case "Create Calendar":
        log.append("Create Calendar in actionPerformed").append(System.lineSeparator());
        break;
      case "Search Events":
        log.append("Search Events in actionPerformed").append(System.lineSeparator());
        break;
      case "Create Event":
        log.append("Create Event in actionPerformed").append(System.lineSeparator());
        break;
      default:
        if (command.startsWith("Edit:")) {
          log.append("Edit Event in actionPerformed").append(System.lineSeparator());
        }
        break;
    }
  }

  @Override
  public void display() {
    log.append("Display").append(System.lineSeparator());
  }

  @Override
  public void addViewListener(ViewListener listener) {
    log.append("Add ViewListener").append(System.lineSeparator());
  }

  @Override
  public void renderEvent(List<EventView> events) {
    for (EventView event : events) {
      log.append("Render event: ").append(event.getSubject()).append(System.lineSeparator());
    }
  }

  @Override
  public void renderMonthView(String yearMonth) {
    log.append("Render Month View: ").append(yearMonth).append(System.lineSeparator());
  }
}

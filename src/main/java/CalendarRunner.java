import calendar.InputFactory;
import calendar.controller.CalendarController;
import calendar.controller.DatabaseController;
import calendar.controller.GraphicController;
import calendar.model.CalendarDatabase;
import calendar.model.CalendarDatabaseModel;
import calendar.view.CalendarGraphicView;
import calendar.view.CalendarView;
import calendar.view.GraphicView;
import calendar.view.TextView;

/**
 * Represents a CalendarRunner class that runs the main Calendar application and accepts inputs
 * from a user.
 */
public class CalendarRunner {
  /**
   * The main method of the Calendar that runs the controller and starts the calendar application.
   */
  public static void main(String[] args) {
    CalendarDatabaseModel db = new CalendarDatabase();
    CalendarView view = new TextView(System.out);
    CalendarController controller;
    if (args.length == 1 || args.length > 3) {
      view.renderMessage("Invalid mode. Valid modes are --mode interactive and --mode headless "
          + "commands.txt. For Graphic view, no mode specification is required");
    } else if (args.length == 0) {
      CalendarGraphicView gui = new GraphicView();
      controller = new GraphicController(db, gui);
      controller.run();
    } else {
      Readable input;
      try {
        input = InputFactory.makeInput(args);
        controller = new DatabaseController(view, input, db);
        controller.run();
      } catch (IllegalStateException e) {
        view.renderMessage(e.getMessage());
      }
    }
  }
}

package calendar.view;

import java.awt.GridLayout;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 * Represents a month view panel with 5 rows and 7 columns grid of day panels.
 */
public class MonthPanel extends JPanel {
  private List<DayPanel> dayPanels = new ArrayList<>();
  private final String yearMonth;

  /**
   * Constructs a month panel view of the given year and month in the string form.
   *
   * @param yearMonth the year and month in the string form.
   */
  public MonthPanel(String yearMonth) {
    super(new GridLayout(5, 7));
    this.yearMonth = Objects.requireNonNull(yearMonth);
    for (String date : this.prefillDates(YearMonth.parse(yearMonth))) {
      DayPanel dayPanel = new DayPanel(date);
      JScrollPane scrollPane = new JScrollPane(dayPanel, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
          JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
      dayPanels.add(dayPanel);
      add(scrollPane);
    }
    int totalCells = 5 * 7;
    for (int i = dayPanels.size(); i < totalCells; i++) {
      add(new JPanel());
    }
  }

  private List<String> prefillDates(YearMonth yearMonth) {
    List<String> dates = new ArrayList<>();
    for (int i = 1; i <= yearMonth.lengthOfMonth(); i++) {
      dates.add(yearMonth.atDay(i).toString());
    }
    return dates;
  }

  /**
   * Gets all the day panels of the month view.
   *
   * @return day panels associated with this month.
   */
  public List<DayPanel> getDayPanels() {
    return dayPanels;
  }

  /**
   * Gets the year and month of the month panel.
   *
   * @return year and month in yyyy-MM format.
   */
  public String getYearMonth() {
    return this.yearMonth;
  }
}

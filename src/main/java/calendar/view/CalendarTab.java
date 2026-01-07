package calendar.view;

import java.awt.BorderLayout;
import javax.swing.JPanel;

/**
 * Represents a calendar tab panel containing a month panel.
 */
public class CalendarTab extends JPanel {
  private MonthPanel monthPanel;

  /**
   * Constructs a calendar tab given the month panel and the name of calendar.
   *
   * @param monthPanel the month view panel.
   */
  public CalendarTab(MonthPanel monthPanel) {
    this.monthPanel = monthPanel;
    setLayout(new BorderLayout());
    add(monthPanel, BorderLayout.CENTER);
  }

  /**
   * Gets the month panel of the calendar tab.
   *
   * @return the month panel of the calendar tab
   */
  public MonthPanel getMonthPanel() {
    return monthPanel;
  }

  /**
   * Sets/resets the month panel of the calendar.
   *
   * @param monthPanel the month panel to reset.
   */
  public void setMonthPanel(MonthPanel monthPanel) {
    this.removeAll();
    this.monthPanel = monthPanel;
    this.add(this.monthPanel, BorderLayout.CENTER);
    this.revalidate();
    this.repaint();
  }
}

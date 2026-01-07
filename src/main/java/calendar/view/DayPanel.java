package calendar.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Represents a single day panel which is a part of the main calendar (week and month views).
 */
public class DayPanel extends JPanel {
  private final List<EventWidget> events;
  private final String currDate;
  private JLabel title;

  /**
   * Constructs a day panel for the current date.
   *
   * @param currDate the current date provided.
   */
  public DayPanel(String currDate) {
    super();
    this.currDate = currDate;
    this.events = new ArrayList<>();

    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    setBackground(Color.WHITE);
    setBorder(BorderFactory.createLineBorder(Color.gray, 1));

    title = new JLabel(currDate + ", " + getDayOfWeek(currDate));
    title.setAlignmentX(Component.CENTER_ALIGNMENT);
    this.add(title, BorderLayout.NORTH);
  }

  private String getDayOfWeek(String date) {
    LocalDate localDate = LocalDate.parse(date.trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    return localDate.getDayOfWeek().toString();
  }

  /**
   * Gets the current date.
   *
   * @return  the current date.
   */
  public String getDate() {
    return this.currDate;
  }

  /**
   * Clears the event widgets from the day panel.
   */
  public void clear() {
    this.events.clear();
  }

  /**
   * Adds the event widget to the day panel.
   *
   * @param event the event widget to add.
   */
  public void addEvent(EventWidget event) {
    this.events.add(event);
    events.sort(Comparator.comparing(e -> LocalTime.parse(e.getStartTime())));
    refresh();
  }

  /**
   * Refreshes the day panel.
   */
  public void refresh() {
    removeAll();

    title = new JLabel(currDate + ", " + getDayOfWeek(currDate));
    title.setAlignmentX(Component.CENTER_ALIGNMENT);
    add(title);

    for (EventWidget e : events) {
      add(Box.createVerticalStrut(2));
      e.setAlignmentX(Component.CENTER_ALIGNMENT);
      add(e);
    }

    revalidate();
    repaint();
  }
}

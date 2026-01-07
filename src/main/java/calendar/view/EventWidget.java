package calendar.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.SwingConstants;

/**
 * Represents an Event Widget panel that is displayed once the event is created and located on
 * day panel.
 */
public class EventWidget extends JButton {
  private final String subject;
  private final String startDateTime;
  private final String seriesId;
  private final String endDateTime;

  /**
   * Constructs the event widget as a button with supplied params.
   *
   * @param subject the event subject.
   * @param startDateTime the event start date time.
   */
  public EventWidget(String subject, String startDateTime, String seriesId, String endDateTime) {
    super();
    this.setText(wrapSubject(subject));
    this.subject = subject;
    this.startDateTime = startDateTime;
    this.seriesId = seriesId;
    this.endDateTime = endDateTime;

    setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
    this.setAlignmentX(Component.CENTER_ALIGNMENT);
    this.setFont(new Font("Arial", Font.BOLD, 12));
    this.setForeground(Color.black);
    this.assignColor();
    this.setOpaque(true);
    this.setContentAreaFilled(true);
    this.setBorderPainted(false);
    setFocusPainted(false);
    setHorizontalAlignment(SwingConstants.CENTER);
  }

  @Override
  public void paintComponent(Graphics g) {
    super.paintComponent(g);
  }

  private String wrapSubject(String subject) {
    if (subject == null) {
      return "";
    }

    if (subject.length() > 15) {
      return subject.substring(0, 15) + "...";
    }
    return subject;
  }

  /**
   * Gets the start time of the event retrieved from the date.
   *
   * @return the start time.
   */
  public String getStartTime() {
    int i = startDateTime.indexOf("T");
    return startDateTime.substring(i + 1);
  }

  private void assignColor() {
    if (Integer.parseInt(seriesId) != -1) {
      this.setBackground(new Color(107, 202, 226, 255));
    } else {
      LocalDate startDate = LocalDate.parse(startDateTime.substring(0, 10));
      LocalDate endDate = LocalDate.parse(endDateTime.substring(0, 10));
      if (startDate.isBefore(endDate)) {
        this.setBackground(new Color(108, 180, 238, 255));
      } else {
        this.setBackground(new Color(198, 230, 251, 255));
      }
    }
  }
}

package calendar.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;

/**
 * Represents a Create Event Dialog window that shows when the creation of an event is
 * triggered after pressing a button on the main panel.
 */
public class CreateEventDialog extends JDialog implements InCreateEventDialog {
  private JPanel panel;
  private JButton buttonOk;
  private JButton buttonCancel;
  private JTextField subjectField;
  private JSpinner startDate;
  private JLabel startLabel;
  private JSpinner startTime;
  private JSpinner endDate;
  private JLabel endLabel;
  private JSpinner endTime;
  private JCheckBox allDayCheck;
  private JCheckBox seriesCheck;
  private JRadioButton repeatOption;
  private JRadioButton untilOption;
  private boolean confirmed = false;
  private JSpinner repeats;
  private JLabel repeatLabel;
  private JSpinner untilDate;
  private JLabel untilLabel;
  private JPanel weekdaysCheck;
  private JLabel weekdaysLabel;
  private List<JCheckBox> checkBoxList;
  private JCheckBox description;
  private JTextField descriptionField;
  private JCheckBox location;
  private JComboBox<String> locationBox;
  private JCheckBox status;
  private JComboBox<String> statusBox;
  private Map<String, String> optional = new HashMap<>();

  /**
   * Constructs a create event dialog given the necessary fields, buttons, checkboxes for event
   * creation.
   *
   * @param parent the parent frame of the dialog.
   */
  public CreateEventDialog(JFrame parent) {

    super(parent, "Create Event", true);
    setLayout(new BorderLayout(5, 5));
    setup();
    panel = this.buildMainPanel();
    add(panel, BorderLayout.CENTER);

    JPanel buttonPanel = this.buildButtonPanel();
    add(buttonPanel, BorderLayout.SOUTH);

    addListeners();
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);

    setPreferredSize(new Dimension(550, 900));
    setMaximumSize(new Dimension(550, 900));
    pack();
    setLocationRelativeTo(null);
  }

  private void setup() {
    subjectField = new JTextField();
    allDayCheck = new JCheckBox("All Day Event?");
    seriesCheck = new JCheckBox("Creating a series?");

    weekdaysLabel = new JLabel("Select weekdays for series to occur: ");
    buildWeekdaysCheckbox();

    repeatOption = new JRadioButton("Repeat event for N times?");
    untilOption = new JRadioButton("Repeat event until specific date?");

    SpinnerNumberModel repeatModel = new SpinnerNumberModel(1, 1, 100, 1);
    repeats = new JSpinner(repeatModel);
    repeatLabel = new JLabel("Select number of times to repeat event: ");

    untilLabel = new JLabel("Until Date: ");
    untilDate = this.dateTimeJspinnerHelper(Calendar.DAY_OF_MONTH, "yyyy-MM-dd");

    startDate = this.dateTimeJspinnerHelper(Calendar.DAY_OF_MONTH, "yyyy-MM-dd");
    startLabel = new JLabel("Start Time: ");
    startTime = this.dateTimeJspinnerHelper(Calendar.MINUTE, "HH:mm");

    endDate = this.dateTimeJspinnerHelper(Calendar.DAY_OF_MONTH, "yyyy-MM-dd");
    endLabel = new JLabel("End Time: ");
    endTime = this.dateTimeJspinnerHelper(Calendar.MINUTE, "HH:mm");

    description = new JCheckBox("Add a Description?");
    descriptionField = new JTextField();

    location = new JCheckBox("Add a location?");
    locationBox = new JComboBox<>(new String[] {"ONLINE", "PHYSICAL"});

    status = new JCheckBox("Add a Status?");
    statusBox = new JComboBox<>(new String[] {"PUBLIC", "PRIVATE"});
  }

  private void buildWeekdaysCheckbox() {
    weekdaysCheck = new JPanel(new GridLayout(2, 4, 5, 5));
    String[] days = {"M", "T", "W", "R", "F", "S", "U"};
    checkBoxList = new ArrayList<>();
    for (String day : days) {
      JCheckBox checkBox = new JCheckBox(day);
      checkBoxList.add(checkBox);
      weekdaysCheck.add(checkBox);
    }
  }

  private JPanel buildMainPanel() {
    JPanel panel = new JPanel(new GridLayout(16, 2, 5, 5));
    panel.add(new JLabel("Event Subject: "));
    panel.add(subjectField);
    panel.add(allDayCheck);
    panel.add(seriesCheck);

    panel.add(weekdaysLabel);
    weekdaysLabel.setVisible(false);

    weekdaysCheck.setVisible(false);
    panel.add(weekdaysCheck);

    ButtonGroup seriesGroup = new ButtonGroup();
    seriesGroup.add(repeatOption);
    seriesGroup.add(untilOption);
    panel.add(repeatOption);
    panel.add(untilOption);
    repeatOption.setVisible(false);
    untilOption.setVisible(false);

    panel.add(repeatLabel);
    repeatLabel.setVisible(false);
    panel.add(repeats);
    repeats.setVisible(false);

    panel.add(untilLabel);
    untilLabel.setVisible(false);
    panel.add(untilDate);
    untilDate.setVisible(false);

    panel.add(new JLabel("Start Date: "));
    panel.add(startDate);

    panel.add(startLabel);
    panel.add(startTime);

    panel.add(new JLabel("End Date: "));
    panel.add(endDate);

    panel.add(endLabel);
    panel.add(endTime);

    panel.add(description);
    panel.add(descriptionField);

    locationBox.setSelectedItem("PHYSICAL");
    panel.add(location);
    panel.add(locationBox);

    statusBox.setSelectedItem("PUBLIC");
    panel.add(status);
    panel.add(statusBox);

    return panel;
  }

  private JPanel buildButtonPanel() {
    buttonOk = new JButton("OK");
    buttonCancel = new JButton("Cancel");
    JPanel buttonPanel = new JPanel(new GridLayout(1, 0));
    buttonPanel.add(buttonCancel);
    buttonPanel.add(buttonOk);
    return buttonPanel;
  }

  private void addListeners() {
    buttonOk.addActionListener(e -> {
      if (isSubjectFieldEmpty()) {
        return;
      }
      if (!isWeekdayPicked()) {
        return;
      }
      this.confirmed = true;
      setVisible(false);
    });

    buttonCancel.addActionListener(e -> {
      this.confirmed = false;
      setVisible(false);
    });

    allDayCheck.addItemListener(e -> {
      endTime.setVisible(!allDayCheck.isSelected());
      startTime.setVisible(!allDayCheck.isSelected());
      startLabel.setVisible(!allDayCheck.isSelected());
      endLabel.setVisible(!allDayCheck.isSelected());
      panel.revalidate();
    });

    seriesCheck.addItemListener(e -> {
      weekdaysLabel.setVisible(seriesCheck.isSelected());
      weekdaysCheck.setVisible(seriesCheck.isSelected());
      repeatOption.setVisible(seriesCheck.isSelected());
      untilOption.setVisible(seriesCheck.isSelected());
      panel.revalidate();
    });

    repeatOption.addChangeListener(e -> {
      repeats.setVisible(repeatOption.isSelected());
      repeatLabel.setVisible(repeatOption.isSelected());
      panel.revalidate();
    });

    untilOption.addChangeListener(e -> {
      untilDate.setVisible(untilOption.isSelected());
      untilLabel.setVisible(untilOption.isSelected());
      panel.revalidate();
    });
  }

  private JSpinner dateTimeJspinnerHelper(int calendarField, String dateFormat) {
    JSpinner spinner = new JSpinner(new SpinnerDateModel(new Date(), null, null,
        calendarField));
    spinner.setEditor(new JSpinner.DateEditor(spinner, dateFormat));
    return spinner;
  }

  private boolean isWeekdayPicked() {
    if (!seriesCheck.isSelected()) {
      return true;
    }

    boolean pickedWeekday = checkBoxList.stream().anyMatch(JCheckBox::isSelected);
    if (!pickedWeekday) {
      JOptionPane.showMessageDialog(this,
          "Please select at least one weekday for a series.", "Error",
          JOptionPane.ERROR_MESSAGE);
      return false;
    }
    return true;
  }

  private boolean isSubjectFieldEmpty() {
    if (subjectField.getText().trim().isEmpty()) {
      JOptionPane.showMessageDialog(this,
          "Subject of event cannot be empty", "Error",
          JOptionPane.ERROR_MESSAGE);
      return true;
    }
    return false;
  }

  @Override
  public boolean isConfirmed() {
    return confirmed;
  }

  @Override
  public EventView getEventView() {
    String subject =  subjectField.getText();
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    String startDateTime = sdf.format(startDate.getValue());
    String endDateTime = sdf.format(endDate.getValue());
    if (!allDayCheck.isSelected()) {
      SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
      String newStartTime = timeFormat.format(startTime.getValue());
      String newEndTime = timeFormat.format(endTime.getValue());
      startDateTime += "T" + newStartTime;
      endDateTime += "T" + newEndTime;
    }
    String description = "";
    String location = "";
    String status = "PUBLIC";
    String eventSeriesId = "";
    String eventId = "";
    return new EventViewImpl(subject, startDateTime, description, endDateTime, location, status,
        eventSeriesId, eventId);
  }

  private Map<String, String> getOptional() {
    if (description.isSelected()) {
      optional.put("DESCRIPTION", descriptionField.getText());
    }
    if (location.isSelected()) {
      optional.put("LOCATION", locationBox.getSelectedItem().toString());
    }
    if (status.isSelected()) {
      optional.put("STATUS", statusBox.getSelectedItem().toString());
    }
    return optional;
  }

  @Override
  public CreateEventData getData() {
    return new CreateEventData(
      allDayCheck.isSelected(),
      seriesCheck.isSelected(),
      untilOption.isSelected(),
      getDays(),
      getUntilDate(),
      repeats.getValue().toString(),
      getOptional()
    );
  }

  private String getDays() {
    StringBuilder result = new StringBuilder();
    for (JCheckBox day : checkBoxList) {
      if (day.isSelected()) {
        result.append(day.getText());
      }
    }
    return result.toString();
  }

  private String getUntilDate() {
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    return sdf.format(untilDate.getValue());
  }

}

package calendar.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;

/**
 * Represents an Edit event dialog that opens when clicking on editing event widget.
 */
public class EditEventDialog extends JDialog implements InEditEventDialog {
  private JButton buttonOk;
  private JButton buttonCancel;
  private boolean confirmed = false;
  private JCheckBox subject;
  private JTextField subjectField;
  private JCheckBox description;
  private JTextField descriptionField;
  private JCheckBox location;
  private JComboBox<String> locationBox;
  private JCheckBox status;
  private JComboBox<String> statusBox;
  private Map<String, String> optional = new HashMap<>();
  private JCheckBox start;
  private JCheckBox end;
  private JPanel editPanel;
  private JSpinner dateTimeSpinner;
  private JSpinner endDateTimeSpinner;


  /**
   * Constructs an Edit event dialog with required and optional fields.
   *
   * @param parent the frame parent.
   * @param event the event view.
   */
  public EditEventDialog(JFrame parent, EventView event) {
    super(parent, "Edit Event", true);
    setLayout(new BorderLayout(5, 5));
    setPreferredSize(new Dimension(700, 700));

    setup();
    setEditPanelLayout(event);

    setupEditEventSeries(event);

    addListeners();

    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    add(editPanel, BorderLayout.CENTER);

    JPanel buttonPanel = buildButtonPanel();
    add(buttonPanel, BorderLayout.SOUTH);
    pack();
    setLocationRelativeTo(parent);
  }

  private void setup() {
    editPanel = new JPanel();
    subject = new JCheckBox("Edit Subject?");
    subjectField = new JTextField();
    start = new JCheckBox("Edit Start Date/Time?");
    end = new JCheckBox("Edit End Date/Time?");
    description = new JCheckBox("Edit Description?");
    descriptionField = new JTextField();
    location = new JCheckBox("Edit location?");
    locationBox = new JComboBox<>(new String[] {
      "ONLINE", "PHYSICAL"
    });
    status = new JCheckBox("Edit Status?");
    statusBox = new JComboBox<>(new String[] {
      "PUBLIC", "PRIVATE"
    });
    buttonOk = new JButton("OK");
    buttonCancel = new JButton("Cancel");
  }

  private void setEditPanelLayout(EventView event) {
    editPanel.setLayout(new GridLayout(0, 2, 5, 5));
    editPanel.setVisible(true);
    subjectField.setText(event.getSubject());
    editPanel.add(subject);
    editPanel.add(subjectField);

    dateTimeSpinner = parseJspinnerTime(event.getStartDate());
    editPanel.add(start);
    editPanel.add(dateTimeSpinner);

    endDateTimeSpinner = parseJspinnerTime(event.getEndDate());
    editPanel.add(end);
    editPanel.add(endDateTimeSpinner);

    descriptionField.setText(event.getDescription());
    editPanel.add(description);
    editPanel.add(descriptionField);

    locationBox.setSelectedItem(event.getLocation());
    editPanel.add(location);
    editPanel.add(locationBox);

    statusBox.setSelectedItem(event.getStatus());
    editPanel.add(status);
    editPanel.add(statusBox);
  }

  private JPanel buildButtonPanel() {
    JPanel buttonPanel = new JPanel();
    buttonPanel.setLayout(new GridLayout(1, 0, 5, 5));
    buttonPanel.add(buttonOk);
    buttonPanel.add(buttonCancel);
    return buttonPanel;
  }

  private void setupEditEventSeries(EventView event) {
    if (!event.getSeriesId().equals("-1")) {
      JLabel editTypeLabel = new JLabel("Event is part of a series:");
      statusBox = new JComboBox<>(new String[] {
        "EVENT", "EVENTS", "SERIES"
      });
      statusBox.setSelectedItem("EVENT");
      editPanel.add(editTypeLabel);
      JLabel edit2 = new JLabel("Select EVENT to only edit this event");
      editPanel.add(edit2);
      JLabel edit3 = new JLabel("Select EVENTS to edit this event on in the series");
      editPanel.add(edit3);
      JLabel edit4 = new JLabel("Select SERIES to edit all events in the series.");
      editPanel.add(edit4);
      editPanel.add(statusBox);
      editPanel.add(new JLabel(""));
    }
  }

  private void addListeners() {
    buttonOk.addActionListener(e -> {
      this.confirmed = true;
      setVisible(false);
    });

    buttonCancel.addActionListener(e -> {
      this.confirmed = false;
      setVisible(false);
    });
  }

  private JSpinner parseJspinnerTime(String date) {
    LocalDateTime dateTime = LocalDateTime.parse(date);
    ZoneId zone = ZoneId.systemDefault();
    Date newDate = Date.from(dateTime.atZone(zone).toInstant());
    SpinnerDateModel model = new SpinnerDateModel(newDate, null, null,
        Calendar.MINUTE);
    JSpinner spinner = new JSpinner(model);
    JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner,
        "yyyy-MM-dd HH:mm");
    spinner.setEditor(editor);
    return spinner;
  }

  @Override
  public Map<String, String> getProps() {
    if (description.isSelected()) {
      optional.put("DESCRIPTION", descriptionField.getText());
    }
    if (location.isSelected()) {
      optional.put("LOCATION", locationBox.getSelectedItem().toString());
    }
    if (status.isSelected()) {
      optional.put("STATUS", statusBox.getSelectedItem().toString());
    }
    if (subject.isSelected()) {
      optional.put("SUBJECT", subjectField.getText());
    }
    if (end.isSelected()) {
      SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
      String endDateTime = sdf.format(endDateTimeSpinner.getValue());
      SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
      String newEndTime = timeFormat.format(endDateTimeSpinner.getValue());
      endDateTime += "T" + newEndTime;
      optional.put("END", endDateTime);
    }
    if (start.isSelected()) {
      SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
      String startDateTime = sdf.format(dateTimeSpinner.getValue());
      SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
      String newStartTime = timeFormat.format(dateTimeSpinner.getValue());
      startDateTime += "T" + newStartTime;
      optional.put("START", startDateTime);
    }
    return optional;
  }

  @Override
  public String getEditType() {
    if (statusBox.getSelectedItem().equals("EVENTS")) {
      return "EVENTS";
    } else if (statusBox.getSelectedItem().equals("SERIES")) {
      return "SERIES";
    } else {
      return "EVENT";
    }
  }

  private String yesNoSeries(EventView event) {
    if (event.getSeriesId().equals("-1")) {
      return "No";
    } else {
      return "Yes";
    }
  }

  @Override
  public boolean isConfirmed() {
    return confirmed;
  }
}


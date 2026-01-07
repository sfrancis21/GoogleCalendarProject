package calendar.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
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
 * Represents a Search events dialog with fields to modify events with the same subject or/and
 * events with the same start date time.
 */
public class SearchEventsDialog extends JDialog implements InSearchEventsDialog {
  private JButton buttonOk;
  private JButton buttonCancel;
  private boolean confirmed = false;
  private JCheckBox subject;
  private JCheckBox startDay;
  private JTextField subjectField;
  private JSpinner date;
  private JSpinner newDate;
  private JComboBox<String> property;
  private JTextField newText;
  private JComboBox<String> location;
  private JComboBox<String> status;

  /**
   * Constructs a search events dialog given the parent jframe. Contains title, necessary fields to
   * edit the events with the same subject or start datetime.
   *
   * @param parent jframe to build search events dialog.
   */
  public  SearchEventsDialog(JFrame parent) {
    super(parent, "Search Events", true);
    setLayout(new BorderLayout(150, 150));
    setup();
    JPanel container = buildLayout();
    addListeners();
    add(container, BorderLayout.CENTER);
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    pack();
    setPreferredSize(new Dimension(300, 300));
    setLocationRelativeTo(null);
  }

  private void setup() {
    subject = new JCheckBox("Search by Name?");
    subjectField = new JTextField();
    startDay = new JCheckBox("Search by Day?");
    date = getDateSpinner(Calendar.DAY_OF_MONTH, "yyyy-MM-dd");
    newDate = getDateSpinner(Calendar.MINUTE, "yyyy-MM-dd HH:mm");
    property = new JComboBox<>(new String[] {
      "START", "END", "LOCATION", "SUBJECT", "STATUS", "DESCRIPTION"
    });
    newText = new JTextField();
    location = new JComboBox<>(new String[] {
      "ONLINE", "PHYSICAL"
    });
    status = new JComboBox<>(new String[] {
      "PUBLIC", "PRIVATE"
    });
    buttonOk = new JButton("OK");
    buttonCancel = new JButton("Cancel");
  }

  private JPanel buildLayout() {
    JPanel container = new JPanel(new GridLayout(0, 2, 5, 5));
    container.add(subject);
    container.add(subjectField);
    subjectField.setText("");
    container.add(startDay);
    container.add(date);
    container.add(new JLabel("Choose a property to edit: "));
    container.add(property);
    container.add(newDate);
    newDate.setVisible(true);
    container.add(newText);
    newText.setVisible(false);
    container.add(location);
    location.setVisible(false);
    container.add(status);
    status.setVisible(false);
    container.add(buttonOk);
    container.add(buttonCancel);
    return container;
  }

  private JSpinner getDateSpinner(int calMode, String pattern) {
    SpinnerDateModel model = new SpinnerDateModel(new Date(), null, null, calMode);
    JSpinner date = new JSpinner(model);
    JSpinner.DateEditor timeEditor = new JSpinner.DateEditor(date, pattern);
    date.setEditor(timeEditor);
    return date;
  }

  private void addListeners() {
    property.addActionListener(e -> {
      switch (property.getSelectedItem().toString()) {
        case "START":
        case "END":
          status.setVisible(false);
          location.setVisible(false);
          newText.setVisible(false);
          newDate.setVisible(true);
          break;
        case "SUBJECT":
        case "DESCRIPTION":
          status.setVisible(false);
          location.setVisible(false);
          newText.setVisible(true);
          newDate.setVisible(false);
          break;
        case "LOCATION":
          status.setVisible(false);
          location.setVisible(true);
          newText.setVisible(false);
          newDate.setVisible(false);
          break;
        case "STATUS":
          status.setVisible(true);
          location.setVisible(false);
          newText.setVisible(false);
          newDate.setVisible(false);
          break;
        default:
          break;

      }
    });

    buttonOk.addActionListener(e -> {
      this.confirmed = true;
      setVisible(false);
    });

    buttonCancel.addActionListener(e -> {
      this.confirmed = false;
      setVisible(false);
    });
  }

  @Override
  public SearchEventData getData() {
    return new SearchEventData(
      startDay.isSelected(),
      subject.isSelected(),
      property.getSelectedItem().toString(),
      this.getField(),
      this.getDayField(),
      subjectField.getText()
    );
  }

  private String getProp() {
    return property.getSelectedItem().toString();
  }

  @Override
  public boolean isConfirmed() {
    return confirmed;
  }

  private String getDayField() {
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    return sdf.format(newDate.getValue());
  }

  private String getField() {
    if (getProp().equals("START") ||  getProp().equals("END")) {
      SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
      String endDateTime = sdf.format(newDate.getValue());
      SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
      String newEndTime = timeFormat.format(newDate.getValue());
      endDateTime += "T" + newEndTime;
      return endDateTime;
    } else if  (getProp().equals("SUBJECT") || getProp().equals("DESCRIPTION")) {
      return newText.getText();
    } else if (getProp().equals("LOCATION")) {
      return location.getSelectedItem().toString();
    } else {
      return status.getSelectedItem().toString();
    }
  }
}

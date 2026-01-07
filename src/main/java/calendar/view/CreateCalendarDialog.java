package calendar.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.ZoneId;
import java.util.TimeZone;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Represents a Create Calendar Dialog window that shows when the creation of a calendar is
 * triggered after pressing a button on the main panel.
 */
public class CreateCalendarDialog extends JDialog implements InCreateCalendarDialog {
  private JButton buttonOk;
  private JButton buttonCancel;
  private JTextField nameField;
  private JComboBox<String> timezoneField;
  private boolean confirmed =  false;

  /**
   * Constructs a create calendar dialog with the title and fields to create/edit the calendar name
   * and timezone with buttons OK to confirm the changes and Cancel to cancel the edit action.
   *
   * @param parent the frame parent.
   */
  public CreateCalendarDialog(JFrame parent) {
    super(parent, "Add/Edit Calendar", true);
    setLayout(new BorderLayout(150, 150));

    setup();
    JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
    panel.add(new JLabel("Calendar Name: "));
    panel.add(nameField);
    panel.add(new JLabel("Timezone: "));
    panel.add(timezoneField);

    add(panel, BorderLayout.CENTER);
    addButtonListeners();

    setDefaultCloseOperation(DISPOSE_ON_CLOSE);

    JPanel buttonPanel = new JPanel(new GridLayout(1, 0));
    buttonPanel.add(buttonCancel);
    buttonPanel.add(buttonOk);
    add(buttonPanel, BorderLayout.SOUTH);

    pack();
    setPreferredSize(new Dimension(300, 300));
    setLocationRelativeTo(parent);
  }

  private void setup() {
    nameField = new JTextField();

    timezoneField = new JComboBox<>();
    for (String timezone : TimeZone.getAvailableIDs()) {
      timezoneField.addItem(timezone);
    }
    timezoneField.setSelectedItem(ZoneId.systemDefault().toString());

    buttonOk = new JButton("OK");
    buttonCancel = new JButton("Cancel");
  }

  private void addButtonListeners() {
    buttonOk.addActionListener(e -> {
      if (isCalNameFieldEmpty()) {
        return;
      }
      this.confirmed = true;
      setVisible(false);
    });

    buttonCancel.addActionListener(e -> {
      this.confirmed = false;
      setVisible(false);
    });
  }

  private boolean isCalNameFieldEmpty() {
    if (nameField.getText().trim().isEmpty()) {
      JOptionPane.showMessageDialog(this,
          "Name of calendar cannot be empty", "Error",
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
  public String getName() {
    return nameField.getText().trim();
  }

  @Override
  public String getTimezone() {
    return timezoneField.getSelectedItem().toString();
  }

  @Override
  public void setName(String name) {
    nameField.setText(name);
  }

  @Override
  public void setTimezone(String timezone) {
    timezoneField.setSelectedItem(timezone);
  }
}

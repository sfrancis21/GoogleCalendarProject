package calendar.view;

import calendar.controller.ViewListener;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/**
 * Represents the Graphic view of the Calendar. Listens to actions.
 */
public class GraphicView extends JFrame implements ActionListener,
      CalendarGraphicView {
  private MonthPanel monthPanel;
  private CalendarTab calendarTab;
  private JPanel westPanel;
  private JButton createCalendarButton;
  private JButton createEventButton;
  private JButton loadCurrentCalendarButton;
  private JButton editCalendarButton;
  private JButton searchEventsButton;
  private DefaultListModel<String> listModel;
  private DefaultComboBoxModel<String> calendarList;
  private final List<ViewListener> listeners;
  private CreateCalendarDialog createCal;
  private CreateEventDialog createEvent;
  private EditEventDialog editEvent;
  private JComboBox<String> calendarDropdown;
  private Map<String, String> timezones;
  private JComboBox<String> yearDropdown;
  private JComboBox<String> monthDropdown;
  private JTabbedPane tabbedPane;
  private JLabel currTimezone;
  private SearchEventsDialog searchEventsDialog;
  private final GridBagConstraints constraint;

  /**
   * Constructs the Graphic view with all main buttons, dropdowns, and panels.
   */
  public GraphicView() {
    setTitle("Calendar");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(1400, 1400);
    setLayout(new BorderLayout());

    this.tabbedPane = new JTabbedPane();
    this.createCal = new CreateCalendarDialog(this);
    this.createEvent = new CreateEventDialog(this);
    this.searchEventsDialog = new SearchEventsDialog(this);

    westPanel = new JPanel();
    this.westPanel.setLayout(new GridBagLayout());
    constraint = new GridBagConstraints();
    constraint.insets = new Insets(5, 5, 5, 5);
    constraint.fill = GridBagConstraints.HORIZONTAL;
    constraint.anchor = GridBagConstraints.NORTHWEST;

    this.listeners = new ArrayList<>();
    buttonMaker();
    calendarSelection();
    dateSelection();

    addTab();
    this.tabbedPane.setSelectedIndex(0);
    add(this.tabbedPane, BorderLayout.CENTER);

    setWestPanelView();
    add(this.westPanel, BorderLayout.WEST);
    setLocationRelativeTo(null);

    this.tabbedPane.addChangeListener(e -> {
      this.newTabSelected();
      this.updateTimezone();
    });
  }

  private void setWestPanelView() {
    int row = 0;
    constraint.gridx = 0;
    constraint.gridy = row++;
    this.westPanel.add(this.createEventButton, constraint);
    constraint.gridx = 0;
    constraint.gridy = row++;
    this.westPanel.add(this.createCalendarButton, constraint);
    constraint.gridx = 0;
    constraint.gridy = row++;
    this.westPanel.add(this.searchEventsButton, constraint);
    constraint.gridx = 0;
    constraint.gridy = row++;
    this.westPanel.add(new JLabel("Current Calendar:"), constraint);
    constraint.gridx = 0;
    constraint.gridy = row++;
    this.westPanel.add(calendarDropdown, constraint);
    constraint.gridx = 0;
    constraint.gridy = row++;
    this.westPanel.add(loadCurrentCalendarButton, constraint);
    constraint.gridx = 0;
    constraint.gridy = row++;
    this.westPanel.add(new JLabel("Current Timezone:"), constraint);
    constraint.gridx = 0;
    constraint.gridy = row++;
    this.westPanel.add(this.currTimezone, constraint);
    constraint.gridx = 0;
    constraint.gridy = row++;
    this.westPanel.add((new JLabel("Current Month:")), constraint);
    constraint.gridx = 0;
    constraint.gridy = row++;
    this.westPanel.add(monthDropdown, constraint);
    constraint.gridx = 0;
    constraint.gridy = row++;
    this.westPanel.add(new JLabel("Current Year:"), constraint);
    constraint.gridx = 0;
    constraint.gridy = row++;
    this.westPanel.add(yearDropdown, constraint);
    constraint.weighty = 1;
    constraint.gridy = row++;
    westPanel.add(Box.createVerticalGlue(), constraint);
  }

  private void buttonMaker() {
    this.createEventButton = new JButton("Create Event");
    this.createEventButton.addActionListener(this);
    this.createEventButton.setActionCommand("Create Event");

    this.searchEventsButton = new JButton("Search Events to Edit");
    this.searchEventsButton.addActionListener(this);
    this.searchEventsButton.setActionCommand("Search Events to Edit");

    this.createCalendarButton = new JButton("Create Calendar");
    this.createCalendarButton.addActionListener(this);
    this.createCalendarButton.setActionCommand("Create Calendar");

    this.loadCurrentCalendarButton = new JButton("Load Current Calendar");
    this.loadCurrentCalendarButton.addActionListener(this);
    this.loadCurrentCalendarButton.setActionCommand("Load Current Calendar");

    this.editCalendarButton = new JButton("Edit Calendar");
    this.editCalendarButton.addActionListener(this);
    this.editCalendarButton.setActionCommand("Edit Calendar");
  }

  private void calendarSelection() {
    this.calendarList = new DefaultComboBoxModel<>();
    calendarList.addElement("Default Calendar");
    this.timezones = new HashMap<>();
    this.timezones.put("Default Calendar", ZoneId.systemDefault().toString());
    this.calendarDropdown = new JComboBox<>(calendarList);
    calendarDropdown.setSelectedItem("Default Calendar");
    currTimezone = new JLabel(this.timezones.get("Default Calendar"));
  }

  private void dateSelection() {
    this.monthDropdown = new JComboBox<>();
    for (int i = 1; i <= 12; i++) {
      this.monthDropdown.addItem(String.format("%02d", i));
    }
    this.monthDropdown.setSelectedItem(String.format("%02d", LocalDate.now().getMonthValue()));
    this.monthDropdown.addActionListener(e -> notifyYearMonthChange());

    this.yearDropdown = new JComboBox<>();
    for (int i = 2000; i <= 2050; i++) {
      this.yearDropdown.addItem(String.valueOf(i));
    }
    this.yearDropdown.setSelectedItem(String.valueOf(LocalDate.now().getYear()));
    this.yearDropdown.addActionListener(e -> notifyYearMonthChange());
  }


  @Override
  public void addViewListener(ViewListener listener) {
    this.listeners.add(listener);
  }

  @Override
  public void renderEvent(List<EventView> events) {
    for (DayPanel dayPanel : monthPanel.getDayPanels()) {
      dayPanel.clear();
    }
    for (EventView event : events) {
      for (DayPanel dayPanel : monthPanel.getDayPanels()) {
        LocalDate start = LocalDate.parse(event.getStartDate().substring(0, 10));
        LocalDate end = LocalDate.parse(event.getEndDate().substring(0, 10));
        LocalDate day = LocalDate.parse(dayPanel.getDate());
        if (!day.isBefore(start) && !day.isAfter(end)) {
          EventWidget eventWidget = new EventWidget(event.getSubject(), event.getStartDate(),
                event.getSeriesId(), event.getEndDate());
          eventWidget.addActionListener(this);
          eventWidget.setActionCommand("Edit:" + event.getHash());
          dayPanel.addEvent(eventWidget);
        }
      }
    }
    for (DayPanel dayPanel : monthPanel.getDayPanels()) {
      dayPanel.refresh();
    }

    monthPanel.revalidate();
    monthPanel.repaint();
  }

  @Override
  public void renderMonthView(String yearMonth) {
    MonthPanel monthPanel = new MonthPanel(yearMonth);
    this.calendarTab.setMonthPanel(monthPanel);
    this.monthPanel = monthPanel;
    this.calendarTab.revalidate();
    this.calendarTab.repaint();
    this.tabbedPane.revalidate();
    this.tabbedPane.repaint();
    revalidate();
    repaint();
  }

  @Override
  public void display() {
    setVisible(true);
  }

  @Override
  public void actionPerformed(ActionEvent e) {
    String command = e.getActionCommand();
    switch (command) {
      case "Load Current Calendar":
        notifyYearMonthChange();
        break;
      case "Create Calendar":
        this.createCalHelper();
        break;
      case "Search Events to Edit":
        this.searchEventsHelper();
        break;
      case "Create Event":
        this.createEventHelper();
        break;
      default:
        if (command.startsWith("Edit:")) {
          this.editEventHelper(command.substring(5));
        }
        break;
    }
  }

  private void searchEventsHelper() {
    this.searchEventsDialog = new SearchEventsDialog(this);
    this.searchEventsDialog.setVisible(true);

    if (!searchEventsDialog.isConfirmed()) {
      return;
    }

    String subject = this.searchEventsDialog.getData().getSubjectField();
    if (subject.isEmpty() && searchEventsDialog.getData().isSubject()) {
      JOptionPane.showMessageDialog(this,
          "Event Subject can't be empty", "Error",
          JOptionPane.ERROR_MESSAGE);
    } else {
      try {
        for (ViewListener listener : this.listeners) {
          listener.handleSearchEvents(searchEventsDialog.getData(), getCurrCal());
          listener.handleLoadEventsForMonth(monthPanel.getYearMonth(), getCurrCal());
        }
      } catch (IllegalStateException | IllegalArgumentException e) {
        JOptionPane.showMessageDialog(this,
            "Error searching or editing events: " + e.getMessage(), "Error",
            JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  private void notifyYearMonthChange() {
    if (!tabbedPane.getTitleAt(tabbedPane.getSelectedIndex()).equals(getCurrCal())
        && this.notTab()) {
      this.addTab();
      this.tabbedPane.setSelectedComponent(this.calendarTab);
    }
    String year =  this.yearDropdown.getSelectedItem().toString();
    String month = this.monthDropdown.getSelectedItem().toString();
    String yearMonth = year + "-" + month;
    for (ViewListener listener : this.listeners) {
      listener.handleLoadEventsForMonth(yearMonth, getCurrCal());
    }
  }

  private void updateTimezone() {
    int index = this.tabbedPane.getSelectedIndex();
    String calendar = this.tabbedPane.getTitleAt(index);
    this.currTimezone.setText(timezones.get(calendar));
  }

  private String getCurrCal() {
    return calendarDropdown.getItemAt(calendarDropdown.getSelectedIndex());
  }

  private void createCalHelper() {
    this.createCal = new CreateCalendarDialog(this);
    this.createCal.setVisible(true);

    if (!this.createCal.isConfirmed()) {
      return;
    }
    try {
      for (ViewListener listener : this.listeners) {
        listener.handleCreateCalendar(this.createCal.getName(), this.createCal.getTimezone());
      }
      this.calendarList.addElement(this.createCal.getName());
      this.timezones.put(this.createCal.getName(), this.createCal.getTimezone());
    } catch (IllegalArgumentException e) {
      JOptionPane.showMessageDialog(this,
          "Calendar of that name already exists", "Error",
          JOptionPane.ERROR_MESSAGE);
    }
  }

  private void createEventHelper() {
    this.createEvent = new CreateEventDialog(this);
    this.createEvent.setVisible(true);

    if (!createEvent.isConfirmed()) {
      return;
    }

    String subject = createEvent.getEventView().getSubject();
    if (!subject.isEmpty()) {
      try {
        for (ViewListener listener : this.listeners) {
          listener.handleCreateEvent(createEvent.getEventView(), getCurrCal(),
              createEvent.getData());
          listener.handleLoadEventsForMonth(monthPanel.getYearMonth(), getCurrCal());
        }
      } catch (IllegalArgumentException e) {
        JOptionPane.showMessageDialog(this,
            "Error creating event: " + e.getMessage(), "Error",
            JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  private void editEventHelper(String hash) {
    int code = Integer.parseInt(hash);

    try {
      for (ViewListener listener : this.listeners) {
        EventView event = listener.getEventView(code, getCurrCal());
        this.editEvent = new EditEventDialog(this, event);
        this.editEvent.setVisible(true);
        if (!editEvent.isConfirmed()) {
          return;
        } else {
          listener.handleEditEvent(code, editEvent.getEditType(), editEvent.getProps(),
              getCurrCal());
          listener.handleLoadEventsForMonth(monthPanel.getYearMonth(), getCurrCal());
        }
      }
    } catch (IllegalArgumentException e) {
      JOptionPane.showMessageDialog(this,
          "Invalid Edit for Event: " + e.getMessage(), "Error",
          JOptionPane.ERROR_MESSAGE);
    }
  }

  private void addTab() {
    String year =  this.yearDropdown.getSelectedItem().toString();
    String month = this.monthDropdown.getSelectedItem().toString();
    String yearMonth = year + "-" + month;
    MonthPanel newMonth = new MonthPanel(yearMonth);
    CalendarTab newTab = new CalendarTab(newMonth);
    this.tabbedPane.addTab(getCurrCal(), newTab);

    this.addCloseBtn(newTab, getCurrCal());

    this.calendarTab = newTab;
    this.monthPanel = newMonth;
    this.tabbedPane.revalidate();
    this.tabbedPane.repaint();
  }

  private void addCloseBtn(CalendarTab tab, String calName) {
    JPanel closePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
    closePanel.setOpaque(false);
    JLabel closeLabel = new JLabel(calName);
    closePanel.add(closeLabel);

    JButton closeBtn = new JButton("X");
    closeBtn.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));
    closeBtn.setMargin(new Insets(0, 4, 0, 4));
    closeBtn.addActionListener(e -> {
      if (this.tabbedPane.getTabCount() == 1) {
        this.dispose();
      } else {
        tabbedPane.remove(tab);
      }
    });
    closePanel.add(closeBtn);
    int idx = tabbedPane.indexOfComponent(tab);
    tabbedPane.setTabComponentAt(idx, closePanel);
  }

  private void newTabSelected() {
    String currTabTitle = this.tabbedPane.getTitleAt(this.tabbedPane.getSelectedIndex());
    calendarDropdown.setSelectedItem(currTabTitle);
    this.calendarTab = (CalendarTab) this.tabbedPane.getSelectedComponent();
    this.monthPanel = calendarTab.getMonthPanel();
    String year =  this.yearDropdown.getSelectedItem().toString();
    String month = this.monthDropdown.getSelectedItem().toString();
    String yearMonth = year + "-" + month;
    for (ViewListener listener : this.listeners) {
      listener.handleLoadEventsForMonth(yearMonth, getCurrCal());
    }
  }

  private boolean notTab() {
    for (int i = 0; i < tabbedPane.getTabCount(); i++) {
      if (tabbedPane.getTitleAt(i).equals(getCurrCal())) {
        return false;
      }
    }
    return true;
  }
}

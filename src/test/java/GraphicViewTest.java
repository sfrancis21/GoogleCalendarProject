import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import calendar.controller.GraphicController;
import calendar.model.CalendarDatabase;
import calendar.model.CalendarDatabaseModel;
import calendar.model.CalendarModel;
import calendar.model.EventObject;
import calendar.model.EventSubjectFilter;
import calendar.view.CalendarGraphicView;
import calendar.view.CreateEventData;
import calendar.view.EventView;
import calendar.view.EventViewImpl;
import calendar.view.SearchEventData;
import java.awt.event.ActionEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;

/**
 * Represents a testing class for GUI view and controller. Tests the interaction between controller
 * and model via mocks.
 */
public class GraphicViewTest {
  private MockGraphicView view;
  private GraphicController controller;
  private CalendarDatabaseModel db;
  private CalendarGraphicView gui;
  private StringBuilder log;

  /**
   * Sets up the calendar db model, GUI view and mock, and the controller.
   */
  @Before
  public void setUp() {
    db = new CalendarDatabase();
    log = new StringBuilder();
    gui = new MockActionPerformed(log);
    controller = new GraphicController(db, gui);
    view = new MockGraphicView(controller);
  }

  @Test
  public void testCalCreate() {
    view.mockCreateCal("TestCal", "America/New_York");
    db.useCalendar("TestCal");
    assertEquals("TestCal", db.getCurrCalendarName());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testCreateEvent() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    EventView event = new EventViewImpl("Test Event", "2025-11-22T09:00",
        "", "2025-11-22T16:00", "", "PUBLIC", "",
        "");
    view.mockCreateEvent(event, false, false, "TestCal", false, "",
        "", "", optionals);
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Event"));
    assertEquals(1, filteredBySubject.size());
    assertEquals("2025-11-22T09:00",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2025-11-22T16:00", filteredBySubject.get(0).getEndDateTime().toString());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testCreateEventInvalid() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    boolean test = false;
    EventView event = new EventViewImpl("Test Event", "2025-11-22",
        "", "2025-11-22", "", "PUBLIC", "",
        "");
    view.mockCreateEvent(event, true, false, "TestCal", false, "",
        "", "", optionals);
    try {
      view.mockSearch(true, false, "SUBJECT", "New Event", "TestCal",
          "2025-20-22", "");
    } catch (IllegalArgumentException e) {
      test = true;
    }
    assertTrue(test);
    assertEquals("Add ViewListener", log.toString().trim());

  }

  @Test
  public void testSearchEventName() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    EventView event = new EventViewImpl("Test Event", "2025-11-22T09:00",
        "", "2025-11-22T16:00", "", "PUBLIC", "",
        "");
    view.mockCreateEvent(event, false, false, "TestCal", false, "",
        "", "", optionals);
    view.mockSearch(false, true, "SUBJECT", "New Event", "TestCal",
        "", "Test Event");
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("New Event"));
    assertEquals(1, filteredBySubject.size());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testSearchEventNameMany() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    EventView event = new EventViewImpl("Test Event", "2025-11-22T09:00",
        "", "2025-11-22T16:00", "", "PUBLIC", "",
        "");
    EventView event2 = new EventViewImpl("Test Event", "2025-11-25T09:00",
        "", "2025-11-25T16:00", "", "PUBLIC", "",
        "");
    view.mockCreateEvent(event, false, false, "TestCal", false, "",
        "", "", optionals);
    view.mockCreateEvent(event2, false, false, "TestCal", false, "",
        "", "", optionals);
    view.mockSearch(false, true, "SUBJECT", "New Event", "TestCal",
        "", "Test Event");
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("New Event"));
    assertEquals(2, filteredBySubject.size());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testSearchEventDay() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    EventView event = new EventViewImpl("Test Event", "2025-11-22T09:00",
        "", "2025-11-22T16:00", "", "PUBLIC", "",
        "");
    view.mockCreateEvent(event, false, false, "TestCal", false, "",
        "", "", optionals);
    view.mockSearch(true, false, "SUBJECT", "New Event", "TestCal",
        "2025-11-22", "");
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("New Event"));
    assertEquals(1, filteredBySubject.size());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testSearchEventBoth() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    EventView event = new EventViewImpl("Test Event", "2025-11-22T09:00",
        "", "2025-11-22T16:00", "", "PUBLIC", "",
        "");
    view.mockCreateEvent(event, false, false, "TestCal", false, "",
        "", "", optionals);
    view.mockSearch(true, true, "SUBJECT", "New Event", "TestCal",
        "2025-11-22", "Test Event");
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("New Event"));
    assertEquals(1, filteredBySubject.size());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testEditEvent() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> prop = new HashMap<>();
    prop.put("START", "2025-11-22T10:00");
    prop.put("END", "2025-11-22T17:00");
    prop.put("SUBJECT", "Test Event New");
    EventView event = new EventViewImpl("Test Event", "2025-11-22T09:00",
        "", "2025-11-22T16:00", "", "PUBLIC", "",
        "");
    Map<String, String> optionals = new HashMap<>();
    view.mockCreateEvent(event, false, false, "TestCal", false, "",
        "", "", optionals);
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Event"));
    EventObject e = filteredBySubject.get(0);
    int hash = e.hashCode();
    view.mockEditEvent(hash, "EVENT", prop, "TestCal");
    List<EventObject> filteredBySubject2 = model.filter(new EventSubjectFilter("Test Event New"));
    assertEquals(1, filteredBySubject2.size());
    assertEquals("2025-11-22T10:00",
        filteredBySubject2.get(0).getStartDateTime().toString());
    assertEquals("2025-11-22T17:00", filteredBySubject2.get(0).getEndDateTime().toString());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testGetEvent() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    EventView event = new EventViewImpl("Test Event", "2025-11-22T09:00",
        "", "2025-11-22T16:00", "", "PUBLIC", "",
        "");
    view.mockCreateEvent(event, false, false, "TestCal", false, "",
        "", "", optionals);
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Event"));
    EventObject e = filteredBySubject.get(0);
    int hash = e.hashCode();

    EventView newEvent = view.mockGetEventView(hash, "TestCal");
    assertEquals(e.getEndDateTime().toString(), newEvent.getEndDate());
    assertEquals(e.getStartDateTime().toString(), newEvent.getStartDate());
    assertEquals(e.getSubject(), newEvent.getSubject());
    assertEquals(String.valueOf(e.getEventSeriesId()), newEvent.getSeriesId());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testGetEventOptional() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    optionals.put("LOCATION", "ONLINE");
    optionals.put("STATUS", "PRIVATE");
    EventView event = new EventViewImpl("Test Event", "2025-11-22T09:00",
        "", "2025-11-22T16:00", "ONLINE", "PUBLIC", "",
        "");
    view.mockCreateEvent(event, false, false, "TestCal", false, "",
        "", "", optionals);
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Event"));
    EventObject e = filteredBySubject.get(0);
    int hash = e.hashCode();

    EventView newEvent = view.mockGetEventView(hash, "TestCal");
    assertEquals(e.getEndDateTime().toString(), newEvent.getEndDate());
    assertEquals(e.getStartDateTime().toString(), newEvent.getStartDate());
    assertEquals(e.getSubject(), newEvent.getSubject());
    assertEquals(String.valueOf(e.getEventSeriesId()), newEvent.getSeriesId());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testCreateEventDescription() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    optionals.put("DESCRIPTION", "This is a description");
    EventView event = new EventViewImpl("Test Event", "2025-11-22",
        "", "2025-11-22", "", "PUBLIC",
        "", "");
    view.mockCreateEvent(event, true, false, "TestCal", false, "",
        "", "", optionals);
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Event"));
    assertEquals(1, filteredBySubject.size());
    assertEquals("2025-11-22T08:00",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2025-11-22T17:00", filteredBySubject.get(0).getEndDateTime().toString());
    assertEquals("This is a description", filteredBySubject.get(0).getDescription());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testCreateEventLocation() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    optionals.put("LOCATION", "ONLINE");
    EventView event = new EventViewImpl("Test Event", "2025-11-22T09:00",
        "", "2025-11-22T16:00", "", "PUBLIC",
        "", "");
    view.mockCreateEvent(event, false, true, "TestCal", false, "M",
        "", "2", optionals);
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Event"));
    assertEquals(2, filteredBySubject.size());
    assertEquals("2025-11-22T09:00",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2025-11-22T16:00", filteredBySubject.get(0).getEndDateTime().toString());
    assertEquals("ONLINE", filteredBySubject.get(0).getLocation().toString());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testCreateEventLocationBoth() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    optionals.put("LOCATION", "ONLINE");
    EventView event = new EventViewImpl("Test Event", "2025-11-22",
        "", "2025-11-22", "", "PUBLIC",
        "", "");
    view.mockCreateEvent(event, true, true, "TestCal", false, "M",
        "", "2", optionals);
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Event"));
    assertEquals(2, filteredBySubject.size());
    assertEquals("2025-11-22T08:00",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2025-11-22T17:00", filteredBySubject.get(0).getEndDateTime().toString());
    assertEquals("ONLINE", filteredBySubject.get(0).getLocation().toString());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testCreateEventStatus() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    optionals.put("STATUS", "PRIVATE");
    EventView event = new EventViewImpl("Test Event", "2025-11-22T09:00",
        "", "2025-11-22T16:00", "", "PUBLIC",
        "", "");
    view.mockCreateEvent(event, false, false, "TestCal", false, "",
        "", "", optionals);
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Event"));
    assertEquals(1, filteredBySubject.size());
    assertEquals("2025-11-22T09:00",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2025-11-22T16:00", filteredBySubject.get(0).getEndDateTime().toString());
    assertEquals("PRIVATE", filteredBySubject.get(0).getStatus().toString());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testCreateEventAllOptionals() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    optionals.put("STATUS", "PRIVATE");
    optionals.put("DESCRIPTION", "This is a description");
    optionals.put("LOCATION", "ONLINE");
    EventView event = new EventViewImpl("Test Event", "2025-11-22T09:00",
        "", "2025-11-22T16:00", "", "PUBLIC",
        "", "");
    view.mockCreateEvent(event, false, false, "TestCal", false, "",
        "", "", optionals);
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Event"));
    assertEquals(1, filteredBySubject.size());
    assertEquals("2025-11-22T09:00",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2025-11-22T16:00", filteredBySubject.get(0).getEndDateTime().toString());
    assertEquals("PRIVATE", filteredBySubject.get(0).getStatus().toString());
    assertEquals("ONLINE", filteredBySubject.get(0).getLocation().toString());
    assertEquals("This is a description", filteredBySubject.get(0).getDescription());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testCreateEventAllDay() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    EventView event = new EventViewImpl("Test Event", "2025-11-22",
        "", "2025-11-22", "", "PUBLIC", "",
        "");
    view.mockCreateEvent(event, true, false, "TestCal", false, "",
        "", "", optionals);
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Event"));
    assertEquals(1, filteredBySubject.size());
    assertEquals("2025-11-22T08:00",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2025-11-22T17:00", filteredBySubject.get(0).getEndDateTime().toString());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testCreateEventSeriesRepeat() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    EventView event = new EventViewImpl("Test Event", "2025-11-22T09:00",
        "", "2025-11-22T16:00", "", "PUBLIC", "",
        "");
    view.mockCreateEvent(event, false, true, "TestCal", false, "UM",
        "", "3", optionals);
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Event"));
    assertEquals(3, filteredBySubject.size());
    assertEquals("2025-11-22T09:00",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2025-11-22T16:00", filteredBySubject.get(0).getEndDateTime().toString());
    assertEquals(0, filteredBySubject.get(0).getEventSeriesId());
    assertEquals("2025-11-23T09:00",
        filteredBySubject.get(1).getStartDateTime().toString());
    assertEquals("2025-11-23T16:00", filteredBySubject.get(1).getEndDateTime().toString());
    assertEquals("2025-11-24T09:00",
        filteredBySubject.get(2).getStartDateTime().toString());
    assertEquals("2025-11-24T16:00", filteredBySubject.get(2).getEndDateTime().toString());
    assertEquals("Add ViewListener", log.toString().trim());

  }

  @Test
  public void testEditEvents() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    Map<String, String> prop = new HashMap<>();
    prop.put("SUBJECT", "New Event");
    prop.put("DESCRIPTION", "This is a description");
    EventView event = new EventViewImpl("Test Event", "2025-11-22T09:00",
        "", "2025-11-22T16:00", "", "PUBLIC", "",
        "");
    view.mockCreateEvent(event, false, true, "TestCal", false, "UM",
        "", "3", optionals);
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Event"));
    EventObject e = filteredBySubject.get(1);
    int hash = e.hashCode();
    view.mockEditEvent(hash, "EVENTS", prop, "TestCal");
    List<EventObject> filteredBySubject2 = model.filter(new EventSubjectFilter("New Event"));
    assertEquals(2, filteredBySubject2.size());
    assertEquals("This is a description", filteredBySubject2.get(0).getDescription());
    assertEquals("This is a description", filteredBySubject2.get(1).getDescription());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testEditEventsSeriesSplit() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    Map<String, String> prop = new HashMap<>();
    prop.put("SUBJECT", "New Event");
    prop.put("START", "2025-11-24T10:00");
    EventView event = new EventViewImpl("Test Event", "2025-11-22T09:00",
        "", "2025-11-22T16:00", "", "PUBLIC", "",
        "");
    view.mockCreateEvent(event, false, true, "TestCal", false, "UM",
        "", "3", optionals);
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Event"));
    EventObject e = filteredBySubject.get(2);
    int hash = e.hashCode();
    view.mockEditEvent(hash, "EVENTS", prop, "TestCal");
    List<EventObject> filteredBySubject2 = model.filter(new EventSubjectFilter("New Event"));
    assertEquals(1, filteredBySubject2.size());
    assertEquals("2025-11-24T10:00",
        filteredBySubject2.get(0).getStartDateTime().toString());
    assertEquals(-1, filteredBySubject2.get(0).getEventSeriesId());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testEditEventsSeriesSplitFirstEvent() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    Map<String, String> prop = new HashMap<>();
    prop.put("SUBJECT", "New Event");
    prop.put("START", "2025-11-23T10:00");
    EventView event = new EventViewImpl("Test Event", "2025-11-22T09:00",
        "", "2025-11-22T16:00", "", "PUBLIC", "",
        "");
    view.mockCreateEvent(event, false, true, "TestCal", false, "UM",
        "", "3", optionals);
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Event"));
    EventObject e = filteredBySubject.get(1);
    int hash = e.hashCode();
    view.mockEditEvent(hash, "EVENTS", prop, "TestCal");
    List<EventObject> filteredBySubject2 = model.filter(new EventSubjectFilter("Test Event"));
    assertEquals(1, filteredBySubject2.size());
    assertEquals(-1, filteredBySubject2.get(0).getEventSeriesId());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testEditSeries() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    Map<String, String> prop = new HashMap<>();
    prop.put("SUBJECT", "New Event");
    prop.put("DESCRIPTION", "This is a description");
    EventView event = new EventViewImpl("Test Event", "2025-11-22T09:00",
        "", "2025-11-22T16:00", "", "PUBLIC", "",
        "");
    view.mockCreateEvent(event, false, true, "TestCal", false, "UM",
        "", "3", optionals);
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Event"));
    EventObject e = filteredBySubject.get(1);
    int hash = e.hashCode();
    view.mockEditEvent(hash, "SERIES", prop, "TestCal");
    List<EventObject> filteredBySubject2 = model.filter(new EventSubjectFilter("New Event"));
    assertEquals(3, filteredBySubject2.size());
    assertEquals("This is a description", filteredBySubject2.get(0).getDescription());
    assertEquals("This is a description", filteredBySubject2.get(1).getDescription());
    assertEquals("This is a description", filteredBySubject2.get(2).getDescription());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testCreateEventSeriesUntil() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    EventView event = new EventViewImpl("Test Event", "2025-11-22T09:00",
        "", "2025-11-22T16:00", "", "PUBLIC", "",
        "");
    view.mockCreateEvent(event, false, true, "TestCal", true, "UM",
        "2025-11-25", "", optionals);
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Event"));
    assertEquals(3, filteredBySubject.size());
    assertEquals("2025-11-22T09:00",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2025-11-22T16:00", filteredBySubject.get(0).getEndDateTime().toString());
    assertEquals(0, filteredBySubject.get(0).getEventSeriesId());
    assertEquals("2025-11-23T09:00",
        filteredBySubject.get(1).getStartDateTime().toString());
    assertEquals("2025-11-23T16:00", filteredBySubject.get(1).getEndDateTime().toString());
    assertEquals("2025-11-24T09:00",
        filteredBySubject.get(2).getStartDateTime().toString());
    assertEquals("2025-11-24T16:00", filteredBySubject.get(2).getEndDateTime().toString());
    assertEquals("Add ViewListener", log.toString().trim());

  }

  @Test
  public void testCreateEventSeriesUntilAllDay() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    EventView event = new EventViewImpl("Test Event", "2025-11-22",
        "", "2025-11-22", "", "PUBLIC", "",
        "");
    view.mockCreateEvent(event, true, true, "TestCal", true, "UM",
        "2025-11-25", "", optionals);
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Event"));
    assertEquals(3, filteredBySubject.size());
    assertEquals("2025-11-22T08:00",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2025-11-22T17:00", filteredBySubject.get(0).getEndDateTime().toString());
    assertEquals(0, filteredBySubject.get(0).getEventSeriesId());
    assertEquals("2025-11-23T08:00",
        filteredBySubject.get(1).getStartDateTime().toString());
    assertEquals("2025-11-23T17:00", filteredBySubject.get(1).getEndDateTime().toString());
    assertEquals("2025-11-24T08:00",
        filteredBySubject.get(2).getStartDateTime().toString());
    assertEquals("2025-11-24T17:00", filteredBySubject.get(2).getEndDateTime().toString());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testCreateEventSeriesRepeatAllDay() {
    view.mockCreateCal("TestCal", "America/New_York");
    Map<String, String> optionals = new HashMap<>();
    EventView event = new EventViewImpl("Test Event", "2025-11-22",
        "", "2025-11-22", "", "PUBLIC", "",
        "");
    view.mockCreateEvent(event, true, true, "TestCal", false, "UM",
        "", "3", optionals);
    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Event"));
    assertEquals(3, filteredBySubject.size());
    assertEquals("2025-11-22T08:00",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2025-11-22T17:00", filteredBySubject.get(0).getEndDateTime().toString());
    assertEquals(0, filteredBySubject.get(0).getEventSeriesId());
    assertEquals("2025-11-23T08:00",
        filteredBySubject.get(1).getStartDateTime().toString());
    assertEquals("2025-11-23T17:00", filteredBySubject.get(1).getEndDateTime().toString());
    assertEquals("2025-11-24T08:00",
        filteredBySubject.get(2).getStartDateTime().toString());
    assertEquals("2025-11-24T17:00", filteredBySubject.get(2).getEndDateTime().toString());
    assertEquals("Add ViewListener", log.toString().trim());
  }

  @Test
  public void testActionPerformedLogCreateCal() {
    StringBuilder log = new StringBuilder();
    MockActionPerformed logView = new MockActionPerformed(log);
    logView.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED,
        "Create Calendar"));
    assertEquals("Create Calendar in actionPerformed", log.toString().trim());
  }

  @Test
  public void testActionPerformedLogCreateEvent() {
    StringBuilder log = new StringBuilder();
    MockActionPerformed logView = new MockActionPerformed(log);
    logView.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED,
        "Create Event"));
    assertEquals("Create Event in actionPerformed", log.toString().trim());
  }

  @Test
  public void testActionPerformedLogSearchEvents() {
    StringBuilder log = new StringBuilder();
    MockActionPerformed logView = new MockActionPerformed(log);
    logView.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED,
        "Search Events"));
    assertEquals("Search Events in actionPerformed", log.toString().trim());
  }

  @Test
  public void testActionPerformedLogEdit() {
    StringBuilder log = new StringBuilder();
    MockActionPerformed logView = new MockActionPerformed(log);
    logView.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED,
        "Edit: 1"));
    assertEquals("Edit Event in actionPerformed", log.toString().trim());
  }

  @Test
  public void testRun() {
    StringBuilder log = new StringBuilder();
    MockActionPerformed viewNew = new MockActionPerformed(log);
    controller = new GraphicController(new CalendarDatabase(), viewNew);
    controller.run();
    assertEquals("Add ViewListener" + System.lineSeparator() + "Display",
        log.toString().trim());
  }

  @Test
  public void testLoadEventsForMonthWithLogs() {
    EventView event = new EventViewImpl("Test Event", "2025-11-22",
        "", "2025-11-22", "", "PUBLIC", "",
        "");
    CreateEventData data = new CreateEventData(true, true,
        false, "UM", "", "3", new HashMap<>());
    controller.handleCreateEvent(event, "Default Calendar", data);
    assertEquals("Add ViewListener", log.toString().trim());

    controller.handleLoadEvents("2025-11-22", "Default Calendar");
    assertEquals("Add ViewListener", log.toString().trim());

    controller.handleLoadEventsForMonth("2025-11", "Default Calendar");
    assertEquals("Add ViewListener" + System.lineSeparator()
        + "Render Month View: 2025-11" + System.lineSeparator()
        + "Render event: Test Event" + System.lineSeparator()
        + "Render event: Test Event" + System.lineSeparator()
        + "Render event: Test Event", log.toString().trim());
  }

  @Test
  public void testCreateCalendarWithLogs() {
    controller.handleCreateCalendar("New Calendar", "America/New_York");
    assertEquals("Add ViewListener", log.toString().trim());
    controller.handleLoadEventsForMonth("2025-11", "New Calendar");
    assertEquals("Add ViewListener" + System.lineSeparator()
        + "Render Month View: 2025-11", log.toString().trim()); // no events so empty
    EventView event = new EventViewImpl("Test Event", "2025-11-22",
        "", "2025-11-22", "", "PUBLIC", "1",
        "");
    CreateEventData data = new CreateEventData(true, true,
        false, "UM", "", "3", new HashMap<>());
    // testing creating series in a new calendar
    controller.handleCreateEvent(event, "New Calendar", data);
    assertEquals("Add ViewListener" + System.lineSeparator()
        + "Render Month View: 2025-11", log.toString().trim());

    controller.handleLoadEventsForMonth("2025-11", "New Calendar");
    assertEquals("Add ViewListener" + System.lineSeparator()
        + "Render Month View: 2025-11" + System.lineSeparator() + "Render Month View: 2025-11"
        + System.lineSeparator() + "Render event: Test Event" + System.lineSeparator()
        + "Render event: Test Event" + System.lineSeparator()
        + "Render event: Test Event", log.toString().trim());
  }

  @Test
  public void testCreateSingleEventWithLogs() {
    EventView event = new EventViewImpl("Single Event", "2025-12-22T12:00",
        "", "2025-12-22T13:00", "ONLINE", "PRIVATE", "-1",
        "");
    CreateEventData data = new CreateEventData(false, false,
        false, "", "", "", new HashMap<>());
    controller.handleCreateEvent(event, "Default Calendar", data);
    assertEquals("Add ViewListener", log.toString().trim());

    controller.handleLoadEventsForMonth("2025-12", "Default Calendar");
    assertEquals("Add ViewListener" + System.lineSeparator() + "Render Month View: 2025-12"
        + System.lineSeparator() + "Render event: Single Event", log.toString().trim());
  }

  @Test
  public void testEditEventWithLogs() {
    EventView event = new EventViewImpl("Test Event", "2025-11-22",
        "", "2025-11-22", "ONLINE", "PRIVATE", "-1",
        "");
    CreateEventData data = new CreateEventData(true, false,
        false, "", "", "", new HashMap<>());
    controller.handleCreateEvent(event, "Default Calendar", data);
    assertEquals("Add ViewListener", log.toString().trim());
    CalendarModel model = db.getCurrCalendarModel();
    Map<String, String> prop = new HashMap<>();
    prop.put("START", "2025-11-22T10:00");
    prop.put("END", "2025-11-22T18:00");
    prop.put("SUBJECT", "Test Event New");
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Event"));
    int hash = filteredBySubject.get(0).hashCode();
    controller.handleEditEvent(hash, "EVENT", prop, "Default Calendar");
    assertEquals("Add ViewListener", log.toString().trim());

    controller.handleLoadEventsForMonth("2025-11", "Default Calendar");
    assertEquals("Add ViewListener" + System.lineSeparator() + "Render Month View: 2025-11"
        + System.lineSeparator() + "Render event: Test Event New", log.toString().trim());
  }

  @Test
  public void testEditMultipleEventWithLogs() {
    EventView event = new EventViewImpl("Test Series", "2025-11-22",
        "", "2025-11-22", "", "", "", "");
    CreateEventData data = new CreateEventData(true, true,
        false, "M", "", "2", new HashMap<>());
    controller.handleCreateEvent(event, "Default Calendar", data);

    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Series"));
    int hash = filteredBySubject.get(0).hashCode();
    Map<String, String> prop = new HashMap<>();
    prop.put("SUBJECT", "New Name");
    controller.handleEditEvent(hash, "EVENTS", prop, "Default Calendar");
    assertEquals("Add ViewListener", log.toString().trim());

    controller.handleLoadEventsForMonth("2025-11", "Default Calendar");
    assertEquals("Add ViewListener" + System.lineSeparator() + "Render Month View: 2025-11"
        + System.lineSeparator() + "Render event: New Name"
        + System.lineSeparator() + "Render event: New Name", log.toString().trim());
  }

  @Test
  public void testEditSeriesOfEventsWithLogs() {
    EventView event = new EventViewImpl("Test Series", "2025-11-22",
        "", "2025-11-22", "", "", "", "");
    CreateEventData data = new CreateEventData(true, true,
        false, "M", "", "2", new HashMap<>());
    controller.handleCreateEvent(event, "Default Calendar", data);

    CalendarModel model = db.getCurrCalendarModel();
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Test Series"));
    int hash = filteredBySubject.get(0).hashCode();
    Map<String, String> prop = new HashMap<>();
    prop.put("SUBJECT", "New Series");
    controller.handleEditEvent(hash, "SERIES", prop, "Default Calendar");
    assertEquals("Add ViewListener", log.toString().trim());

    controller.handleLoadEventsForMonth("2025-11", "Default Calendar");
    assertEquals("Add ViewListener" + System.lineSeparator() + "Render Month View: 2025-11"
        + System.lineSeparator() + "Render event: New Series"
        + System.lineSeparator() + "Render event: New Series", log.toString().trim());
  }

  @Test
  public void testSearchSingleEventWithLogs() {
    EventView event = new EventViewImpl("Single Event", "2025-12-22T12:00",
        "", "2025-12-22T13:00", "ONLINE", "PRIVATE", "-1",
        "");
    CreateEventData data = new CreateEventData(false, false,
        false, "", "", "", new HashMap<>());
    controller.handleCreateEvent(event, "Default Calendar", data);
    assertEquals("Add ViewListener", log.toString().trim());

    SearchEventData dataSearch = new SearchEventData(false, true, "SUBJECT",
        "Updated", "", "Single Event");
    controller.handleSearchEvents(dataSearch, "Default Calendar");

    controller.handleLoadEventsForMonth("2025-12", "Default Calendar");
    assertEquals("Add ViewListener" + System.lineSeparator() + "Render Month View: 2025-12"
        + System.lineSeparator() + "Render event: Updated", log.toString().trim());
  }


}

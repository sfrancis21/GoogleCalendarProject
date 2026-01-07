import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import calendar.model.CalendarDatabase;
import calendar.model.CalendarDatabaseModel;
import calendar.model.CalendarModel;
import calendar.model.CalendarProperty;
import calendar.model.EventObject;
import calendar.model.EventSubjectFilter;
import java.time.ZoneId;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/**
 * Represents a Test class for CalendarDatabase interface and its methods.
 */
public class CalendarDatabaseTest {
  private CalendarDatabase calendarDatabase;
  private CalendarModel cal1;
  private CalendarModel cal2;

  /**
   * Sets up the calendar database model for further testing. Creates calendars to use.
   */
  @Before
  public void setUp() {
    calendarDatabase = new CalendarDatabase();
    calendarDatabase.createCalendar("CalendarOne", "America/New_York");
    calendarDatabase.createCalendar("CalendarTwo", "America/New_York");
    calendarDatabase.useCalendar("CalendarTwo");
    cal2 = calendarDatabase.getCurrCalendarModel();
    calendarDatabase.useCalendar("CalendarOne");
    cal1 = calendarDatabase.getCurrCalendarModel();
  }

  @Test
  public void useCalendarTest() {
    calendarDatabase.createCalendar("CalendarThree", "America/New_York");
    calendarDatabase.useCalendar("CalendarThree");
    assertEquals("CalendarThree", calendarDatabase.getCurrCalendarName());
  }

  @Test
  public void getCalendarModelTest() {
    calendarDatabase.createCalendar("CalendarThree", "America/New_York");
    calendarDatabase.useCalendar("CalendarThree");
    CalendarModel model = calendarDatabase.getCurrCalendarModel();
    assertEquals(0, model.getAllEvents().size());
  }

  @Test
  public void getCalendarTimezoneTest() {
    calendarDatabase.createCalendar("CalendarThree", "Europe/London");
    calendarDatabase.useCalendar("CalendarThree");
    ZoneId zone =  ZoneId.of("Europe/London");
    assertEquals(zone, calendarDatabase.getCurrTimezone());
  }

  @Test
  public void editCurrCalendarNameTest() {
    calendarDatabase.createCalendar("CalendarThree", "Europe/London");
    calendarDatabase.useCalendar("CalendarThree");
    calendarDatabase.editCalendar("CalendarThree", CalendarProperty.NAME, "NewCalName");
    assertEquals("NewCalName", calendarDatabase.getCurrCalendarName());
  }

  @Test
  public void editCalendarNameTest() {
    calendarDatabase.createCalendar("CalendarThree", "Europe/London");
    calendarDatabase.editCalendar("CalendarThree", CalendarProperty.NAME, "NewCalName");
    calendarDatabase.useCalendar("NewCalName");
    assertEquals("NewCalName", calendarDatabase.getCurrCalendarName());
  }

  @Test
  public void editCalendarNameTestNameDupe() {
    boolean fail = false;
    try {
      calendarDatabase.editCalendar("CalendarOne", CalendarProperty.NAME, "CalendarTwo");
    } catch (IllegalArgumentException e) {
      fail = true;
      assertEquals("Calendar name: CalendarTwo already exists", e.getMessage());
    }
    assertTrue(fail);
  }

  @Test
  public void editCalendarTimezoneTest() {
    calendarDatabase.createCalendar("CalendarThree", "Europe/London");
    calendarDatabase.editCalendar("CalendarThree", CalendarProperty.TIMEZONE,
          "America/New_York");
    calendarDatabase.useCalendar("CalendarThree");
    ZoneId zone =  ZoneId.of("America/New_York");
    assertEquals(zone, calendarDatabase.getCurrTimezone());
  }

  @Test
  public void editCurrCalendarTimezoneTest() {
    calendarDatabase.createCalendar("CalendarThree", "Europe/London");
    calendarDatabase.useCalendar("CalendarThree");
    calendarDatabase.editCalendar("CalendarThree", CalendarProperty.TIMEZONE,
          "America/New_York");
    ZoneId zone =  ZoneId.of("America/New_York");
    assertEquals(zone, calendarDatabase.getCurrTimezone());
  }

  @Test
  public void editCalendarTimezoneChangeTest() {
    cal1.createEvent("Event for test", "2025-10-22T02:15",
        "2025-10-24T10:00");
    cal1.createEventSeries("Event for test2", "2025-10-21T02:00",
        "2025-10-21T10:00", "MS", 4);
    calendarDatabase.editCalendar("CalendarOne", CalendarProperty.TIMEZONE,
        "Europe/London");
    assertEquals(5, cal1.getAllEvents().size());
    List<EventObject> filteredBySubject = cal1.filter(new EventSubjectFilter("Event for test"));
    assertEquals(1, filteredBySubject.size());
    assertEquals("2025-10-22T07:15",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2025-10-24T15:00",
        filteredBySubject.get(0).getEndDateTime().toString());
    List<EventObject> filteredBySubject2 = cal1.filter(new EventSubjectFilter("Event for test2"));
    assertEquals(4, filteredBySubject2.size());
    assertEquals("2025-10-25T07:00",
        filteredBySubject2.get(0).getStartDateTime().toString());
    assertEquals("2025-10-25T15:00",
        filteredBySubject2.get(0).getEndDateTime().toString());
  }

  @Test
  public void badTimezoneChangeTest() {
    boolean test = false;
    cal1.createEventSeries("Event for test2", "2025-10-21T02:00",
        "2025-10-21T23:00", "MS", 4);
    try {
      calendarDatabase.editCalendar("CalendarOne", CalendarProperty.TIMEZONE,
            "Europe/London");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Changing timezones led to events in a series extending beyond a "
          + "single day, command terminated", e.getMessage());
    }
    assertTrue(test);
  }


  @Test
  public void copyEventErrorTest() {
    boolean test = false;
    cal1.createEvent("Event for test", "2025-10-22T02:15",
        "2025-10-29T21:00");
    cal2.createEvent("Event for test", "2026-01-11T08:00",
        "2026-01-19T02:45");
    try {
      calendarDatabase.copyEvent("Event for test", "CalendarTwo",
          "2025-10-22T02:15", "2026-01-11T08:00");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Event already exists in target calendar", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void copyEventErrorSameCalTest() {
    boolean test = false;
    cal1.createEvent("Event for test", "2025-10-22T02:15",
        "2025-10-29T21:00");
    cal1.createEvent("Event for test", "2026-01-11T08:00",
        "2026-01-19T02:45");
    try {
      calendarDatabase.copyEvent("Event for test", "CalendarOne",
          "2025-10-22T02:15", "2026-01-11T08:00");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Event already exists in target calendar", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void errorBadLocalDateTimeTest() {
    boolean test = false;
    try {
      calendarDatabase.copyEvent("Event for test", "CalendarTwo",
          "2025-10-22T10:15", "2026-20-11T08:00");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Invalid date/time format: 2026-20-11T08:00", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void errorNoCalExistsTest() {
    boolean test = false;
    try {
      calendarDatabase.useCalendar("CalendarFive");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Calendar name: CalendarFive does not exist", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void errorNoCalExists2Test() {
    boolean test = false;
    try {
      calendarDatabase.editCalendar("CalendarFive", CalendarProperty.TIMEZONE,
          "Europe/London");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Calendar name: CalendarFive does not exist", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void errorCalAlreadyExistsTest() {
    boolean test = false;
    try {
      calendarDatabase.createCalendar("CalendarOne", "Europe/London");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Calendar name: CalendarOne already exists", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void errorBadLocalDateTest() {
    boolean test = false;
    cal1.createEvent("Event for test", "2025-10-22T02:15",
        "2025-10-24T10:00");
    try {
      calendarDatabase.copyEvents("2025-20-22", "CalendarTwo",
          "2026-01-11");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Invalid date format: 2025-20-22", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void checkDupNameError() {
    boolean test = false;
    try {
      calendarDatabase.createCalendar("CalendarOne", "Europe/London");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Calendar name: CalendarOne already exists", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void errorNoCurrCalTest() {
    boolean test = false;
    CalendarDatabaseModel newCal = new CalendarDatabase();
    newCal.createCalendar("CalendarOne", "America/New_York");
    try {
      newCal.copyEvents("2025-20-22", "CalendarOne",
          "2026-01-11");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Target or current calendar has not been created", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void errorNoCurrCal2Test() {
    boolean test = false;
    CalendarDatabaseModel newCal = new CalendarDatabase();
    newCal.createCalendar("CalendarOne", "America/New_York");
    try {
      newCal.copyEvent("event", "2025-20-22T08:00", "CalendarOne",
          "2026-01-11T11:00");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Target or current calendar has not been created", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void errorNoCurrCal3Test() {
    boolean test = false;
    CalendarDatabaseModel newCal = new CalendarDatabase();
    newCal.createCalendar("CalendarOne", "America/New_York");
    try {
      newCal.copyEventsInterval("2025-10-22", "2025-10-29",
          "CalendarTwo", "2026-01-11");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Target or current calendar has not been created", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void errorNoTargetCalTest() {
    boolean test = false;
    CalendarDatabaseModel newCal = new CalendarDatabase();
    newCal.createCalendar("CalendarOne", "America/New_York");
    newCal.useCalendar("CalendarOne");
    try {
      newCal.copyEvents("2025-20-22", "CalendarTwo",
          "2026-01-11");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Target or current calendar has not been created", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void errorNoTargetCal2Test() {
    boolean test = false;
    CalendarDatabaseModel newCal = new CalendarDatabase();
    newCal.createCalendar("CalendarOne", "America/New_York");
    newCal.useCalendar("CalendarOne");
    try {
      newCal.copyEventsInterval("2025-10-22", "2025-10-29",
          "CalendarTwo", "2026-01-11");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Target or current calendar has not been created", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void errorNoTargetCal3Test() {
    boolean test = false;
    CalendarDatabaseModel newCal = new CalendarDatabase();
    newCal.createCalendar("CalendarOne", "America/New_York");
    newCal.useCalendar("CalendarOne");
    try {
      newCal.copyEvent("event", "2025-20-22T08:00", "CalendarOne",
          "2026-01-11T11:00");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Target or current calendar has not been created", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void errorBadIntervalTest() {
    boolean test = false;
    try {
      calendarDatabase.copyEventsInterval("2025-10-22", "2025-10-20",
          "CalendarTwo", "2026-01-11");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Invalid interval to copy from", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void errorCopyEventNoEventTest() {
    boolean test = false;
    try {
      calendarDatabase.copyEvent("Event for test", "CalendarTwo",
          "2025-10-22T02:15", "2026-01-11T08:00");
    } catch (IllegalArgumentException e) {
      test = true;
    }
    assertTrue(test);
  }

  @Test
  public void errorCopyEventsNoEventTest() {
    boolean test = false;
    try {
      calendarDatabase.copyEvents("2025-10-22", "CalendarTwo",
          "2026-01-11");
    } catch (IllegalArgumentException e) {
      test = true;
    }
    assertTrue(test);
  }

  @Test
  public void errorCopyEventsIntervalNoEventTest() {
    boolean test = false;
    try {
      calendarDatabase.copyEventsInterval("2025-10-22", "2025-10-29",
          "CalendarTwo", "2026-01-11");
    } catch (IllegalArgumentException e) {
      test = true;
    }
    assertTrue(test);
  }

  @Test
  public void errorBadTimezoneTest() {
    boolean test = false;
    try {
      calendarDatabase.createCalendar("CalendarThree", "Eurlolol/London");
    } catch (IllegalArgumentException e) {
      test = true;
    }
    assertTrue(test);
  }

  @Test
  public void copyEventTest() {
    cal1.createEvent("Event for test", "2025-10-22T02:15",
        "2025-10-29T21:00");
    calendarDatabase.copyEvent("Event for test", "CalendarTwo",
        "2025-10-22T02:15", "2026-01-11T08:00");
    assertEquals(1, cal2.getAllEvents().size());
    List<EventObject> filteredBySubject = cal2.filter(new EventSubjectFilter("Event for test"));
    assertEquals(1, filteredBySubject.size());
    assertEquals("2026-01-11T08:00",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2026-01-19T02:45",
        filteredBySubject.get(0).getEndDateTime().toString());
  }

  @Test
  public void copyEventSameCalTest() {
    cal1.createEvent("Event for test", "2025-10-22T02:15",
        "2025-10-29T21:00");
    calendarDatabase.copyEvent("Event for test", "CalendarOne",
        "2025-10-22T02:15", "2026-01-11T08:00");
    assertEquals(2, cal1.getAllEvents().size());
    List<EventObject> filteredBySubject = cal1.filter(new EventSubjectFilter("Event for test"));
    assertEquals(2, filteredBySubject.size());
    assertEquals("2026-01-11T08:00",
        filteredBySubject.get(1).getStartDateTime().toString());
    assertEquals("2026-01-19T02:45",
        filteredBySubject.get(1).getEndDateTime().toString());
  }

  @Test
  public void copyEventTestManyEvents() {
    cal1.createEvent("Event for test", "2025-10-22T02:15",
        "2025-10-29T21:00");
    cal1.createEvent("Event for test", "2025-10-22T02:15",
        "2025-10-22T12:00");
    calendarDatabase.copyEvent("Event for test", "CalendarTwo",
        "2025-10-22T02:15", "2026-01-11T08:00");
    assertEquals(2, cal2.getAllEvents().size());
    List<EventObject> filteredBySubject = cal2.filter(new EventSubjectFilter("Event for test"));
    assertEquals(2, filteredBySubject.size());
    assertEquals("2026-01-11T08:00",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2026-01-19T02:45",
        filteredBySubject.get(0).getEndDateTime().toString());
    assertEquals("2026-01-11T08:00",
        filteredBySubject.get(1).getStartDateTime().toString());
    assertEquals("2026-01-11T17:45",
        filteredBySubject.get(1).getEndDateTime().toString());
  }

  @Test
  public void copyEventFromSeries() {
    cal1.createEventSeries("Event for test", "2025-10-21T02:00",
        "2025-10-21T21:00", "MS", 4);
    calendarDatabase.copyEvent("Event for test", "CalendarTwo",
        "2025-10-21T02:00", "2026-01-11T02:00");
    List<EventObject> filteredBySubject = cal2.filter(new EventSubjectFilter("Event for test"));
    assertEquals(1, filteredBySubject.size());
    assertEquals("2026-01-11T02:00",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2026-01-11T21:00",
        filteredBySubject.get(0).getEndDateTime().toString());
    assertEquals(-1,
        filteredBySubject.get(0).getEventSeriesId());

  }

  @Test
  public void copyEventsTest() {
    cal1.createEvent("Event for test1", "2025-10-22T08:00",
        "2025-10-29T12:00");
    cal1.createEvent("Event for test2", "2025-10-22T10:00",
        "2025-10-22T15:00");
    cal1.createEvent("Event for test3", "2025-10-22T05:30",
        "2025-10-23T06:00");
    cal1.createEvent("Event for test4", "2025-10-22T19:15",
        "2025-10-24T22:45");
    calendarDatabase.copyEvents("2025-10-22", "CalendarTwo",
        "2026-01-11");
    assertEquals(4, cal2.getAllEvents().size());
    List<EventObject> filteredBySubject = cal2.filter(new EventSubjectFilter("Event for test1"));
    List<EventObject> filteredBySubject2 = cal2.filter(new EventSubjectFilter("Event for test2"));
    assertEquals(1, filteredBySubject.size());
    assertEquals("2026-01-11T08:00",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2026-01-11T10:00",
        filteredBySubject2.get(0).getStartDateTime().toString());
    List<EventObject> filteredBySubject3 = cal2.filter(new EventSubjectFilter("Event for test3"));
    List<EventObject> filteredBySubject4 = cal2.filter(new EventSubjectFilter("Event for test4"));
    assertEquals("2026-01-11T05:30",
        filteredBySubject3.get(0).getStartDateTime().toString());
    assertEquals("2026-01-11T19:15",
        filteredBySubject4.get(0).getStartDateTime().toString());
    assertEquals("2026-01-18T12:00",
        filteredBySubject.get(0).getEndDateTime().toString());
    assertEquals("2026-01-11T15:00",
        filteredBySubject2.get(0).getEndDateTime().toString());
    assertEquals("2026-01-12T06:00",
        filteredBySubject3.get(0).getEndDateTime().toString());
    assertEquals("2026-01-13T22:45",
        filteredBySubject4.get(0).getEndDateTime().toString());
  }

  @Test
  public void copyEventsSameCalTest() {
    cal1.createEvent("Event for test1", "2025-10-22T08:00",
        "2025-10-29T12:00");
    cal1.createEvent("Event for test2", "2025-10-22T10:00",
        "2025-10-22T15:00");
    cal1.createEvent("Event for test3", "2025-10-22T05:30",
        "2025-10-23T06:00");
    cal1.createEvent("Event for test4", "2025-10-22T19:15",
        "2025-10-24T22:45");
    calendarDatabase.copyEvents("2025-10-22", "CalendarOne",
        "2026-01-11");
    assertEquals(8, cal1.getAllEvents().size());
    List<EventObject> filteredBySubject = cal1.filter(new EventSubjectFilter("Event for test1"));
    List<EventObject> filteredBySubject2 = cal1.filter(new EventSubjectFilter("Event for test2"));
    assertEquals(2, filteredBySubject.size());
    assertEquals("2026-01-11T08:00",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2026-01-11T10:00",
        filteredBySubject2.get(1).getStartDateTime().toString());
    List<EventObject> filteredBySubject3 = cal1.filter(new EventSubjectFilter("Event for test3"));
    List<EventObject> filteredBySubject4 = cal1.filter(new EventSubjectFilter("Event for test4"));
    assertEquals("2026-01-11T05:30",
        filteredBySubject3.get(1).getStartDateTime().toString());
    assertEquals("2026-01-11T19:15",
        filteredBySubject4.get(0).getStartDateTime().toString());
    assertEquals("2026-01-18T12:00",
        filteredBySubject.get(0).getEndDateTime().toString());
    assertEquals("2026-01-11T15:00",
        filteredBySubject2.get(1).getEndDateTime().toString());
    assertEquals("2026-01-12T06:00",
        filteredBySubject3.get(1).getEndDateTime().toString());
    assertEquals("2026-01-13T22:45",
        filteredBySubject4.get(0).getEndDateTime().toString());
  }

  @Test
  public void copyEventsIntervalTest() {
    cal1.createEventSeries("Event for test1", "2025-10-21T02:00",
        "2025-10-21T21:00", "MS", 4);
    cal1.createEventSeries("Event for test2", "2025-10-25T08:00",
        "2025-10-25T12:00", "TW", 4);
    cal1.createEvent("Event for test3", "2025-10-22T10:00",
        "2025-10-29T15:00");
    calendarDatabase.copyEventsInterval("2025-10-22", "2025-10-29",
        "CalendarTwo", "2026-01-11");
    assertEquals(6, cal2.getAllEvents().size());
    List<EventObject> filteredBySubject = cal2.filter(new EventSubjectFilter("Event for test1"));
    assertEquals(2, filteredBySubject.size());
    List<EventObject> filteredBySubject2 = cal2.filter(new EventSubjectFilter("Event for test2"));
    assertEquals(3, filteredBySubject2.size());
    List<EventObject> filteredBySubject3 = cal2.filter(new EventSubjectFilter("Event for test3"));
    assertEquals(1, filteredBySubject3.size());
    assertEquals("2026-01-16T02:00",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2026-01-14T02:00",
        filteredBySubject.get(1).getStartDateTime().toString());
    assertEquals("2026-01-16T21:00",
        filteredBySubject.get(0).getEndDateTime().toString());
    assertEquals("2026-01-14T21:00",
        filteredBySubject.get(1).getEndDateTime().toString());
    assertEquals("2026-01-11T10:00",
        filteredBySubject3.get(0).getStartDateTime().toString());

  }

  @Test
  public void copyEventsIntervalSameCalTest() {
    cal1.createEventSeries("Event for test1", "2025-10-21T02:00",
        "2025-10-21T21:00", "MS", 4);
    cal1.createEventSeries("Event for test2", "2025-10-25T08:00",
        "2025-10-25T12:00", "TW", 4);
    cal1.createEvent("Event for test3", "2025-10-22T10:00",
        "2025-10-29T15:00");
    calendarDatabase.copyEventsInterval("2025-10-22", "2025-10-29",
        "CalendarOne", "2026-01-11");
    assertEquals(15, cal1.getAllEvents().size());
    List<EventObject> filteredBySubject = cal1.filter(new EventSubjectFilter("Event for test1"));
    assertEquals(6, filteredBySubject.size());
    List<EventObject> filteredBySubject2 = cal1.filter(new EventSubjectFilter("Event for test2"));
    assertEquals(7, filteredBySubject2.size());
    List<EventObject> filteredBySubject3 = cal1.filter(new EventSubjectFilter("Event for test3"));
    assertEquals(2, filteredBySubject3.size());
    assertEquals("2026-01-16T02:00",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2026-01-16T21:00",
        filteredBySubject.get(0).getEndDateTime().toString());
    assertEquals("2026-01-14T02:00",
        filteredBySubject.get(5).getStartDateTime().toString());
    assertEquals("2026-01-14T21:00",
        filteredBySubject.get(5).getEndDateTime().toString());
    assertEquals("2026-01-11T10:00",
        filteredBySubject3.get(1).getStartDateTime().toString());
  }

  @Test
  public void copyEventsIntervalSeriesIdTest() {
    cal1.createEventSeries("Event for before call", "2025-10-01T02:00",
        "2025-10-01T21:00", "MS", 2);
    cal1.createEventSeries("Event for test1", "2025-10-21T02:00",
        "2025-10-21T21:00", "MS", 4);
    cal1.createEventSeries("Event for test2", "2025-10-25T08:00",
        "2025-10-25T12:00", "TW", 4);
    cal1.createEvent("Event for test3", "2025-10-22T10:00",
        "2025-10-29T15:00");
    calendarDatabase.copyEventsInterval("2025-10-22", "2025-10-29",
        "CalendarTwo", "2026-01-11");
    assertEquals(6, cal2.getAllEvents().size());
    List<EventObject> filteredBySubject = cal2.filter(new EventSubjectFilter("Event for test1"));
    assertEquals(2, filteredBySubject.size());
    List<EventObject> filteredBySubject2 = cal2.filter(new EventSubjectFilter("Event for test2"));
    assertEquals(3, filteredBySubject2.size());
    List<EventObject> filteredBySubject3 = cal1.filter(new EventSubjectFilter("Event for test2"));
    List<EventObject> filteredBySubject4 = cal1.filter(new EventSubjectFilter("Event for test1"));
    assertEquals(3, filteredBySubject2.size());
    assertEquals(1,
        filteredBySubject4.get(0).getEventSeriesId());
    assertEquals(2,
        filteredBySubject3.get(0).getEventSeriesId());
    assertEquals(0,
        filteredBySubject.get(0).getEventSeriesId());
    assertEquals(1,
        filteredBySubject2.get(0).getEventSeriesId());


  }

  @Test
  public void copyEventsIntervalSeriesIdOneTest() {
    cal1.createEventSeries("Event for test1", "2025-10-21T02:00",
        "2025-10-21T21:00", "MS", 2);
    cal1.createEventSeries("Event for test2", "2025-10-25T08:00",
        "2025-10-25T12:00", "TW", 4);
    calendarDatabase.copyEventsInterval("2025-10-22", "2025-10-29",
        "CalendarTwo", "2026-01-11");
    List<EventObject> filteredBySubject = cal2.filter(new EventSubjectFilter("Event for test1"));
    assertEquals(1, filteredBySubject.size());
    List<EventObject> filteredBySubject2 = cal2.filter(new EventSubjectFilter("Event for test2"));
    assertEquals(3, filteredBySubject2.size());
    assertEquals(-1,
        filteredBySubject.get(0).getEventSeriesId());
    assertEquals(0,
        filteredBySubject2.get(0).getEventSeriesId());
  }
}

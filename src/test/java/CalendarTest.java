import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import calendar.model.Calendar;
import calendar.model.Event;
import calendar.model.EventObject;
import calendar.model.EventProperty;
import calendar.model.EventStatus;
import calendar.model.EventSubjectFilter;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.Before;
import org.junit.Test;


/**
 * Represents a Test class for CalendarModel interface and its methods.
 */
public class CalendarTest {
  private Calendar model;

  /**
   * Set up for the model calendar.
   */
  @Before
  public void setup() {
    model = new Calendar();
  }

  @Test
  public void testCalendarFilterBySubject() {
    // adding the first event
    model.createEvent("Event for test", "2025-10-22T02:15",
        "2025-10-29T21:00");
    assertEquals(1, model.getAllEvents().size());
    // adding the second event
    model.createEvent("Event for test 2", "2025-10-10T10:15",
        "2025-10-12T21:00");
    assertEquals(2, model.getAllEvents().size());
    // filter
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Event for test"));
    assertEquals(1, filteredBySubject.size());
    assertEquals("2025-10-22T02:15",
        filteredBySubject.get(0).getStartDateTime().toString());
  }

  @Test
  public void testSeriesEndTime() {
    model.createEventSeries("Event for test", "2025-10-21T02:15",
        "2025-10-29T21:00", "MS", 4);
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Event for test"));
    assertEquals("2025-10-21T21:00", filteredBySubject.get(0).getEndDateTime().toString());
  }

  @Test
  public void testCalendarCreateAllDayEvent() {
    // adding the first event
    model.createAllDayEvent("Event for test", "2025-10-22");
    assertEquals(1, model.getAllEvents().size());
    // filter
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Event for test"));
    assertEquals(1, filteredBySubject.size());
    assertEquals("2025-10-22T08:00",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2025-10-22T17:00", filteredBySubject.get(0).getEndDateTime().toString());
  }

  @Test
  public void testCalendarEventSeries() {
    // adding the first event series
    model.createEventSeries("Event for test", "2025-10-21T02:15",
        "2025-10-29T21:00", "MS", 4);
    assertEquals(4, model.getAllEvents().size());
    // filter
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Event for test"));
    assertEquals(4, filteredBySubject.size());
    assertEquals("2025-10-21T02:15",
        filteredBySubject.get(0).getStartDateTime().toString());
  }

  @Test
  public void testCalendarEventOtherWeekdaysSeries() {
    // adding the first event series
    model.createEventSeries("Event for test", "2025-10-21T02:15",
        "2025-10-29T21:00", "TRU", 20);
    assertEquals(20, model.getAllEvents().size());
    // filter
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Event for test"));
    assertEquals(20, filteredBySubject.size());
  }

  @Test
  public void testCalendarEventSeries2() {
    // adding the first event series
    model.createEventSeriesUntil("Event for test", "2025-10-21T02:15",
        "2025-10-29T21:00", "MS", "2025-10-31");
    assertEquals(3, model.getAllEvents().size());
    // filter
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Event for test"));
    assertEquals(3, filteredBySubject.size());
    assertEquals("2025-10-21T02:15",
        filteredBySubject.get(0).getStartDateTime().toString());
    assertEquals("2025-10-25T02:15",
        filteredBySubject.get(1).getStartDateTime().toString());
    assertEquals("2025-10-27T02:15",
        filteredBySubject.get(2).getStartDateTime().toString());
  }

  @Test
  public void testEditEvent() {
    // adding the first event
    model.createAllDayEvent("Event for test", "2025-10-22");
    model.editEvent(EventProperty.valueOf("end".toUpperCase()), "Event for test",
        "2025-10-22T08:00", "2025-10-22T17:00", "2025-10-23T17:00");
    // filter
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Event for test"));
    assertEquals(1, filteredBySubject.size());
    assertEquals("2025-10-23T17:00", filteredBySubject.get(0).getEndDateTime().toString());
  }

  @Test
  public void testEditEvents() {
    // adding the first event series
    model.createEventSeries("Event for test", "2025-10-21T02:15",
        "2025-10-29T21:00", "MS", 4);
    model.editEvents(EventProperty.valueOf("subject".toUpperCase()), "Event for test",
        "2025-10-25T02:15", "Edited Event");
    assertEquals(4, model.getAllEvents().size());
    // filter
    List<EventObject> filteredBySubjectNoEdit =
        model.filter(new EventSubjectFilter("Event for test"));
    assertEquals(1, filteredBySubjectNoEdit.size());
    assertEquals("Event for test", filteredBySubjectNoEdit.get(0).getSubject());
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Edited Event"));
    assertEquals(3, filteredBySubject.size());
    assertEquals("Edited Event", filteredBySubject.get(0).getSubject());
    assertEquals("Edited Event", filteredBySubject.get(1).getSubject());
    assertEquals("Edited Event", filteredBySubject.get(2).getSubject());
  }

  @Test
  public void testEditSeries() {
    // adding the first event series
    model.createEventSeries("Event for test", "2025-10-21T02:15",
        "2025-10-29T21:00", "MS", 4);
    model.editSeries(EventProperty.valueOf("subject".toUpperCase()), "Event for test",
        "2025-10-25T02:15", "Edited Event");
    assertEquals(4, model.getAllEvents().size());
    // filter
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Edited Event"));
    assertEquals(4, filteredBySubject.size());
    assertEquals("Edited Event", filteredBySubject.get(0).getSubject());
    assertEquals("Edited Event", filteredBySubject.get(1).getSubject());
    assertEquals("Edited Event", filteredBySubject.get(2).getSubject());
    assertEquals("Edited Event", filteredBySubject.get(3).getSubject());
  }

  @Test
  public void testBadEditStart() {
    boolean test = false;
    // adding the first event
    model.createAllDayEvent("Event for test", "2025-10-22");
    try {
      model.editEvent(EventProperty.valueOf("start".toUpperCase()), "Event for test",
          "2025-10-22T08:00", "2025-10-22T17:00", "2025-10-23T17:00");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Event can't start after the end time or vice versa", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void testBadEditEnd() {
    boolean test = false;
    // adding the first event
    model.createAllDayEvent("Event for test", "2025-10-22");
    try {
      model.editEvent(EventProperty.valueOf("end".toUpperCase()), "Event for test",
          "2025-10-22T08:00", "2025-10-22T17:00", "2025-10-21T17:00");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("The end datetime cannot be same or before the start date", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void testBadEditExists() {
    boolean test = false;
    // adding the first event
    model.createAllDayEvent("Event for test", "2025-10-22");
    model.createAllDayEvent("Event for test2", "2025-10-22");
    try {
      model.editEvent(EventProperty.valueOf("subject".toUpperCase()), "Event for test",
          "2025-10-22T08:00", "2025-10-22T17:00", "Event for test2");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Event already exists", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void testShowUserStatusOnDateTime() {
    model.createEventSeries("Event for test", "2025-10-20T02:15",
          "2025-10-20T11:00", "M", 2);
    assertEquals("Busy on 10/20/2025 at 10:15 AM",
        model.getUserStatus("2025-10-20T10:15"));
    assertEquals("Busy on 10/20/2025 at 02:15 AM",
        model.getUserStatus("2025-10-20T02:15"));
    assertEquals("Busy on 10/20/2025 at 11:00 AM",
        model.getUserStatus("2025-10-20T11:00"));
    assertEquals("Available on 10/21/2025 at 10:00 PM",
        model.getUserStatus("2025-10-21T22:00"));
  }

  @Test
  public void testEditSplitSeries() {
    // adding the first event series
    model.createEventSeries("Event for test", "2025-10-21T02:15",
        "2025-10-29T21:00", "MS", 4);
    model.editEvent(EventProperty.valueOf("subject".toUpperCase()), "Event for test",
        "2025-10-27T02:15", "2025-10-27T21:00", "Event change 1");
    model.editEvent(EventProperty.valueOf("subject".toUpperCase()), "Event for test",
        "2025-11-01T02:15", "2025-11-01T21:00", "Event change 2");
    model.editEvents(EventProperty.valueOf("start".toUpperCase()), "Event change 1",
        "2025-10-27T02:15", "2025-10-27T02:30");
    assertEquals(4, model.getAllEvents().size());
    List<EventObject> allEvents = model.getAllEvents();
    for (EventObject event : allEvents) {
      if (event.getSubject().equals("Event for test")) {
        assertEquals(0, event.getEventSeriesId());
      } else {
        assertEquals(1, event.getEventSeriesId());
      }
    }
  }

  @Test
  public void testEditSplitSeriesMoveAllToNew() {
    // adding the first event series
    model.createEventSeries("Event for test", "2025-10-21T02:15",
        "2025-10-21T21:00", "T", 1);
    model.editEvents(EventProperty.valueOf("start".toUpperCase()), "Event for test",
         "2025-10-21T02:15", "2025-10-21T04:30");
    assertEquals(1, model.getAllEvents().size());
    EventObject event = model.getAllEvents().get(0);
    assertEquals(-1, event.getEventSeriesId());
  }

  @Test
  public void testBadCreateSameTime() {
    boolean test = false;
    try {
      model.createEvent("Event for test", "2025-10-22T02:15",
          "2025-10-22T02:15");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("The end datetime cannot be same or before the start date",
          e.getMessage());
    }
    assertTrue(test);

  }

  @Test
  public void testEditEventNotFound() {
    boolean test = false;
    model.createEvent("Event for test", "2025-10-22T02:15",
        "2025-10-22T06:00");
    try {
      model.editEvent(EventProperty.valueOf("end".toUpperCase()), "Event for test2",
          "2025-10-22T08:00", "2025-10-22T17:00", "2025-10-21T17:00");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Event to edit not found", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void testEditEventsOneEvent() {
    // adding the first event
    model.createAllDayEvent("Event for test", "2025-10-22");
    model.editEvents(EventProperty.valueOf("subject".toUpperCase()), "Event for test",
        "2025-10-22T08:00", "Edited Event");
    // filter
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Edited Event"));
    assertEquals(1, filteredBySubject.size());

  }

  @Test
  public void testEditSeriesOneEvent() {
    // adding the first event
    model.createAllDayEvent("Event for test", "2025-10-22");
    model.editSeries(EventProperty.valueOf("subject".toUpperCase()), "Event for test",
        "2025-10-22T08:00", "Edited Event");
    // filter
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Edited Event"));
    assertEquals(1, filteredBySubject.size());

  }

  @Test
  public void testEditSeriesStartTimeAll() {
    model.createEventSeries("Event for test", "2025-10-21T02:15",
        "2025-10-21T21:00", "TRU", 5);
    model.editSeries(EventProperty.valueOf("start".toUpperCase()), "Event for test",
        "2025-10-21T02:15", "2025-10-21T02:30");
    assertEquals(5, model.getAllEvents().size());
  }

  @Test
  public void testCreateAllDayEventDuplicate() {
    boolean test = false;
    model.createAllDayEvent("Event for test", "2025-10-22");
    try {
      model.createAllDayEvent("Event for test", "2025-10-22");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Event already exists", e.getMessage());
    }
    assertTrue(test);

  }

  @Test
  public void testCreateEventDuplicate() {
    boolean test = false;
    model.createEvent("Event for test", "2025-10-22T08:00",
        "2025-10-22T09:00");
    try {
      model.createEvent("Event for test", "2025-10-22T08:00",
          "2025-10-22T09:00");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Event already exists", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void testAllDayEventSeriesUntil() {
    model.createAllDayEventSeriesUntil("Event for test", "2025-10-28",
        "WF", "2025-11-05");
    assertEquals(4, model.getAllEvents().size());
  }

  @Test
  public void testAllDayEventSeriesRepeat() {
    model.createAllDayEventSeries("Event for test", "2025-10-28",
        "WF", 4);
    assertEquals(4, model.getAllEvents().size());
  }

  @Test
  public void testCreateSeriesStartEventDuplicate() {
    model.createAllDayEvent("Event for test", "2025-10-28");
    boolean test = false;
    try {
      model.createAllDayEventSeriesUntil("Event for test", "2025-10-28",
          "WF", "2025-11-05");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Event already exists", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void testCreateSeriesMiddleEventDuplicate() {
    model.createAllDayEvent("Event for test", "2025-11-05");
    boolean test = false;
    try {
      model.createAllDayEventSeriesUntil("Event for test", "2025-10-28",
          "WF", "2025-11-05");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Event already exists", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void testCreateSeriesDuplicate() {
    model.createAllDayEventSeriesUntil("Event for test", "2025-10-28",
        "WF", "2025-11-05");
    boolean test = false;
    try {
      model.createAllDayEventSeriesUntil("Event for test", "2025-10-28",
          "WF", "2025-11-05");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Event already exists", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void testEditStartTimeOneEvent() {
    // adding the first event
    model.createAllDayEvent("Event for test", "2025-10-22");
    model.editEvent(EventProperty.valueOf("start".toUpperCase()), "Event for test",
        "2025-10-22T08:00", "2025-10-22T17:00", "2025-10-22T10:00");
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Event for test"));
    assertEquals(1, filteredBySubject.size());
    assertEquals("2025-10-22T10:00", filteredBySubject.get(0).getStartDateTime().toString());
  }

  @Test
  public void testEditEventsTwoDiffSeries() {
    // create two series
    // edit two events one from each series
    model.createAllDayEventSeries("Event for test", "2025-10-28", "WF", 4);
    model.createEventSeries("Event for test", "2025-11-05T08:00", "2025-11-05T09:00", "WF", 4);
    assertEquals(8, model.getAllEvents().size());
    model.editEvents(EventProperty.valueOf("subject".toUpperCase()), "Event for test",
        "2025-11-05T08:00", "Event for test2");
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Event for test"));
    assertEquals(3, filteredBySubject.size());
    List<EventObject> filteredBySubject2 = model.filter(new EventSubjectFilter("Event for test2"));
    assertEquals(5, filteredBySubject2.size());
  }

  @Test
  public void testInvalidWeekday() {
    model.createAllDayEvent("Event for test", "2025-11-05");
    boolean test = false;
    try {
      model.createAllDayEventSeriesUntil("Event for test", "2025-10-28",
          "WQ", "2025-11-05");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Unknown day of week: Q", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void testInvalidLocalDate() {
    boolean test = false;
    try {
      model.createAllDayEvent("Event for test", "2025-31-05");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Invalid date/time format: 2025-31-05", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void testInvalidLocalDateTime() {
    boolean test = false;
    try {
      model.createEvent("Event for test", "2025-11-05T35:00", "2025-11-06T35:00");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Invalid date/time format: 2025-11-05T35:00", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void testInvalidLocalDateTimeProp() {
    boolean test = false;
    try {
      model.createEvent("Event for test", "2025-11-05T08:00", "2025-11-06T11:00");
      model.editEvent(EventProperty.valueOf("start".toUpperCase()), "Event for test",
          "2025-11-05T08:00", "2025-11-06T11:00", "2025-20-22T10:00");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Invalid start date: 2025-20-22T10:00", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void testInvalidEndLocalDateTimeProp() {
    boolean test = false;
    try {
      model.createEvent("Event for test", "2025-11-05T08:00", "2025-11-06T11:00");
      model.editEvent(EventProperty.valueOf("end".toUpperCase()), "Event for test",
          "2025-11-05T08:00", "2025-11-06T11:00", "2025-20-22T10:00");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Invalid end date: 2025-20-22T10:00", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void testInvalidLocationProp() {
    boolean test = false;
    try {
      model.createEvent("Event for test", "2025-11-05T08:00", "2025-11-06T11:00");
      model.editEvent(EventProperty.valueOf("location".toUpperCase()), "Event for test",
          "2025-11-05T08:00", "2025-11-06T11:00", "random");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Invalid event location: random", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void testInvalidStatusProp() {
    boolean test = false;
    try {
      model.createEvent("Event for test", "2025-11-05T08:00", "2025-11-06T11:00");
      model.editEvent(EventProperty.valueOf("status".toUpperCase()), "Event for test",
          "2025-11-05T08:00", "2025-11-06T11:00", "random");
    } catch (IllegalArgumentException e) {
      test = true;
      assertEquals("Invalid event status: random", e.getMessage());
    }
    assertTrue(test);
  }

  @Test
  public void testDescriptionProp() {
    model.createEvent("Event for test", "2025-11-05T08:00", "2025-11-06T11:00");
    model.editEvent(EventProperty.valueOf("description".toUpperCase()), "Event for test",
        "2025-11-05T08:00", "2025-11-06T11:00", "description of event");
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Event for test"));
    assertEquals(1, filteredBySubject.size());
    assertEquals("description of event", filteredBySubject.get(0).getDescription());
  }

  @Test
  public void testStatusProp() {
    model.createEvent("Event for test", "2025-11-05T08:00", "2025-11-06T11:00");
    model.editEvent(EventProperty.valueOf("status".toUpperCase()), "Event for test",
        "2025-11-05T08:00", "2025-11-06T11:00", "private");
    List<EventObject> filteredBySubject = model.filter(new EventSubjectFilter("Event for test"));
    assertEquals(1, filteredBySubject.size());
    assertEquals(EventStatus.valueOf("private".toUpperCase()),
        filteredBySubject.get(0).getStatus());
  }

  @Test
  public void testGetEventByHash() {
    EventObject event = Event.getBuilder().subject("Hello")
        .startDateTime(LocalDateTime.parse("2025-11-11T08:15"))
        .endDateTime(LocalDateTime.parse("2025-11-11T09:15")).build();
    model.createEvent("Hello", "2025-11-11T08:15",
        "2025-11-11T09:15");
    assertEquals(model.getEventByHash(event.hashCode()), event);
  }

  @Test
  public void testGetEventByHashInvalid() {
    boolean fail = false;
    try {
      model.getEventByHash(12345);
    } catch (IllegalArgumentException e) {
      assertEquals("No event found", e.getMessage());
      fail = true;
    }
    assertTrue(fail);
  }
}

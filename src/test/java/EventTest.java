import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import calendar.model.Event;
import calendar.model.EventLocation;
import calendar.model.EventObject;
import calendar.model.EventStatus;
import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;

/**
 * Represents a test class for EventObject objects and its methods.
 */
public class EventTest {
  private Event.EventBuilder builder;

  /**
   * Setup for builder for testing with subject and start date time.
   */
  @Before
  public void setUp() {
    builder = Event.getBuilder()
        .subject("Event for test")
        .startDateTime(LocalDateTime.of(2025, 10, 22, 2, 15));
  }

  @Test
  public void testEventBuilderRequiredFields() {
    EventObject event = builder.build();
    assertEquals("Event for test", event.getSubject());
  }

  @Test
  public void testEventBuilderEmptySubject() {
    boolean fail = false;
    try {
      EventObject eventEmptySubject = Event.getBuilder()
          .subject("")
          .startDateTime(LocalDateTime.of(2025, 10, 22, 2, 15))
          .location(EventLocation.ONLINE)
          .build();
    } catch (NullPointerException e) {
      fail = true;
      assertEquals("An event is required to have a subject, start date and time",
          e.getMessage());
    }
    assertTrue(fail);
  }

  @Test
  public void testEventBuilderNullSubject() {
    boolean thrown = false;
    try {
      EventObject event = Event.getBuilder()
          .startDateTime(LocalDateTime.of(2025, 10, 22, 2, 15))
          .build();
    } catch (NullPointerException e) {
      thrown = true;
      assertEquals("An event is required to have a subject, start date and time",
          e.getMessage());
    }
    assertTrue(thrown);
  }

  @Test
  public void testEventBuilderNullStartDateTime() {
    boolean thrown = false;
    try {
      EventObject event = Event.getBuilder().subject("Event for test").build();
    } catch (NullPointerException e) {
      thrown = true;
      assertEquals("An event is required to have a subject, start date and time",
          e.getMessage());
    }
    assertTrue(thrown);
  }

  @Test
  public void testEventBuilderFields() {
    EventObject event = builder
        .endDateTime(LocalDateTime.of(2025, 10, 29, 21, 0))
        .description("Testing description")
        .location(EventLocation.ONLINE)
        .status(EventStatus.PUBLIC)
        .build();
    assertEquals("Event for test", event.getSubject());
    assertEquals("Testing description", event.getDescription());
    assertEquals("2025-10-22T02:15", event.getStartDateTime().toString());
    assertEquals("2025-10-29T21:00", event.getEndDateTime().toString());
    assertEquals(EventLocation.ONLINE, event.getLocation());
    assertEquals(EventStatus.PUBLIC, event.getStatus());
    assertEquals(-1, event.getEventSeriesId());
  }

  @Test
  public void testEventPartOfSeriesBuilderField() {
    EventObject event = builder
        .endDateTime(LocalDateTime.of(2025, 10, 29, 21, 0))
        .eventSeriesId(10)
        .build();
    assertEquals(10, event.getEventSeriesId());
  }

  // tests for toString event
  @Test
  public void testEventToStringOnline() {
    EventObject eventAllFields = builder
        .endDateTime(LocalDateTime.of(2025, 10, 29, 21, 0))
        .description("Testing description")
        .location(EventLocation.ONLINE)
        .status(EventStatus.PUBLIC)
        .build();
    assertEquals("\"Event for test\",10/22/2025,02:15 AM,10/29/2025,09:00 PM,False,"
        + "Testing description,online,False", eventAllFields.toString());
  }

  @Test
  public void testEventToStringPhysicalLocation() {
    EventObject eventPartial = Event.getBuilder()
        .subject("Hello")
        .startDateTime(LocalDateTime.of(2025, 11, 25, 5, 45))
        .location(EventLocation.PHYSICAL)
        .status(EventStatus.PRIVATE)
        .build();
    assertEquals("Hello,11/25/2025,08:00 AM,11/25/2025,05:00 PM,True,,in person,True",
        eventPartial.toString());
  }

  @Test
  public void testEventToStringAllDay() {
    EventObject event = Event.getBuilder()
        .subject("Hello")
        .startDateTime(LocalDateTime.of(2025, 11, 25, 8, 0))
        .endDateTime(LocalDateTime.of(2025, 11, 25, 17, 0))
        .build();
    assertEquals("Hello,11/25/2025,08:00 AM,11/25/2025,05:00 PM,True,,,False",
        event.toString());
  }

  @Test
  public void testEventToStringStartTimeNotSameAsAllDayStartTime() {
    EventObject event = Event.getBuilder()
        .subject("Hello")
        .startDateTime(LocalDateTime.of(2025, 11, 25, 6, 0))
        .endDateTime(LocalDateTime.of(2025, 11, 25, 17, 0))
        .build();
    assertEquals("Hello,11/25/2025,06:00 AM,11/25/2025,05:00 PM,False,,,False",
        event.toString());
  }

  @Test
  public void testEventToStringEndTimeNotSameAsAllDayEndTime() {
    EventObject event = Event.getBuilder()
        .subject("Hello")
        .startDateTime(LocalDateTime.of(2025, 11, 25, 8, 0))
        .endDateTime(LocalDateTime.of(2025, 11, 25, 19, 0))
        .build();
    assertEquals("Hello,11/25/2025,08:00 AM,11/25/2025,07:00 PM,False,,,False",
        event.toString());
  }

  // tests printing event for bullet point
  @Test
  public void testEventToBulletPointSubjectInQuotesOnlineLocation() {
    EventObject event = builder
        .endDateTime(LocalDateTime.of(2025, 10, 29, 21, 0))
        .location(EventLocation.ONLINE)
        .build();
    assertEquals("\"Event for test\" starting on 10/22/2025 at 02:15 AM, ending on "
        + "10/29/2025 at 09:00 PM online", event.eventForBulletPoint());
  }

  @Test
  public void testEventToBulletPointSubjectOneWordPhysicalLocation() {
    EventObject eventPartial = Event.getBuilder()
        .subject("Test")
        .startDateTime(LocalDateTime.of(2025, 10, 22, 2, 15))
        .location(EventLocation.PHYSICAL)
        .build();
    assertEquals("Test starting on 10/22/2025 at 08:00 AM, ending on "
        + "10/22/2025 at 05:00 PM in person",  eventPartial.eventForBulletPoint());
  }

  // tests for equals and hashcode methods
  @Test
  public void testEqualsAndHashcode() {
    EventObject event = builder.build();
    assertEquals(event, event); // same object
    assertEquals(event.hashCode(), event.hashCode());

    EventObject eventSame = Event.getBuilder()
        .subject("Event for test")
        .startDateTime(LocalDateTime.of(2025, 10, 22, 8, 0))
        .endDateTime(LocalDateTime.of(2025, 10, 22, 17, 0))
        .build();
    assertEquals(event, eventSame); // same all day event
    assertEquals(event.hashCode(), eventSame.hashCode());
    assertNotEquals(event, "Event");

    EventObject eventDifferentDateTime = Event.getBuilder()
        .subject("Event for test")
        .startDateTime(LocalDateTime.of(2025, 10, 21, 9, 0))
        .endDateTime(LocalDateTime.of(2025, 10, 21, 15, 0))
        .build();
    assertNotEquals(event, eventDifferentDateTime); // different date times
    assertNotEquals(event.hashCode(), eventDifferentDateTime.hashCode());

    EventObject eventDiffSubject = Event.getBuilder()
        .subject("Different subject")
        .startDateTime(LocalDateTime.of(2025, 10, 22, 8, 0))
        .endDateTime(LocalDateTime.of(2025, 10, 22, 17, 0))
        .build();
    assertNotEquals(event, eventDiffSubject); // different subjects
    assertNotEquals(event.hashCode(), eventDiffSubject.hashCode());
  }

  @Test
  public void testEqualsAndHashcodeDifferentEndTimes() {
    EventObject event = builder
        .endDateTime(LocalDateTime.of(2025, 10, 22, 17, 0))
        .build();

    EventObject eventDiffEndDateTime = Event.getBuilder()
        .subject("Event for test") // different end times
        .startDateTime(LocalDateTime.of(2025, 10, 22, 2, 15))
        .endDateTime(LocalDateTime.of(2025, 10, 22, 19, 0))
        .build();
    assertNotEquals(event, eventDiffEndDateTime);
    assertNotEquals(event.hashCode(), eventDiffEndDateTime.hashCode());
  }

  // tests get builder method
  @Test
  public void testGetBuilder() {
    assertTrue(Event.getBuilder() instanceof Event.EventBuilder);
  }
}

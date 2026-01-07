package calendar.controller;

import calendar.model.CalendarDatabaseModel;
import calendar.model.CalendarModel;
import calendar.model.EventObject;
import calendar.model.EventProperty;
import calendar.model.EventStartDateFilter;
import calendar.model.EventSubjectFilter;
import calendar.view.CalendarGraphicView;
import calendar.view.CreateEventData;
import calendar.view.EventView;
import calendar.view.EventViewImpl;
import calendar.view.SearchEventData;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Represents a controller needed for GUI version of the calendar. Contains the method that displays
 * GUI once the controller is run.
 */
public class GraphicController implements CalendarController, ViewListener {
  private CalendarDatabaseModel database;
  private CalendarGraphicView view;

  /**
   * Constructs the graphic controller given the database calendar model and graphic view.
   *
   * @param database the database calendar model.
   * @param view     the graphic view of calendar.
   */
  public GraphicController(CalendarDatabaseModel database, CalendarGraphicView view) {
    this.database = Objects.requireNonNull(database);
    this.database.createCalendar("Default Calendar", ZoneId.systemDefault().toString());
    this.view = Objects.requireNonNull(view);
    this.view.addViewListener(this);
    this.database.useCalendar("Default Calendar");
  }

  @Override
  public void run() {
    view.display();
  }

  @Override
  public List<EventView> handleLoadEvents(String date, String calName) {
    database.useCalendar(calName);
    List<EventObject> events = database.getCurrCalendarModel().getDayEvents(LocalDate.parse(date));
    List<EventView> eventViews = new ArrayList<>();
    for (EventObject event : events) {
      EventView viewEvent = createEventView(event);
      eventViews.add(viewEvent); // adapter class from model to view event obj
    }
    return eventViews;
  }

  @Override
  public void handleLoadEventsForMonth(String yearMonth, String calName) {
    List<EventView> events = new ArrayList<>();
    YearMonth yearMonthObject = YearMonth.parse(yearMonth);
    for (int i = 1; i <= yearMonthObject.lengthOfMonth(); i++) {
      LocalDate localDate = yearMonthObject.atDay(i);
      events.addAll(this.handleLoadEvents(localDate.toString(), calName));
    }
    view.renderMonthView(yearMonth);
    view.renderEvent(events);
  }

  @Override
  public void handleCreateCalendar(String name, String timezone) {
    database.createCalendar(name, timezone);
  }

  @Override
  public void handleCreateEvent(EventView event, String calName, CreateEventData data) {
    boolean allDay = data.isAllDay();
    boolean series = data.isSeries();
    boolean until = data.isUntil();
    CalendarModel model = this.getModel(calName);
    String allDayStart = event.getStartDate();
    if (allDay && series && until) {
      allDayStart = event.getStartDate() + "T08:00";
      model.createAllDayEventSeriesUntil(event.getSubject(), event.getStartDate(), data.getDays(),
          data.getUntilDate());
    } else if (allDay && series) {
      allDayStart = event.getStartDate() + "T08:00";
      model.createAllDayEventSeries(event.getSubject(), event.getStartDate(), data.getDays(),
          Integer.parseInt(data.getRepeat()));
    } else if (series && until) {
      model.createEventSeriesUntil(event.getSubject(), event.getStartDate(), event.getEndDate(),
          data.getDays(), data.getUntilDate());
    } else if (allDay) {
      allDayStart = event.getStartDate() + "T08:00";
      model.createAllDayEvent(event.getSubject(), event.getStartDate());
    } else if (series) {
      model.createEventSeries(event.getSubject(), event.getStartDate(), event.getEndDate(),
          data.getDays(), Integer.parseInt(data.getRepeat()));
    } else {
      model.createEvent(event.getSubject(), event.getStartDate(), event.getEndDate());
    }
    for (String name : data.getOptional().keySet()) {
      model.editEvents(EventProperty.valueOf(name), event.getSubject(), allDayStart,
          data.getOptional().get(name));
    }
  }

  @Override
  public void handleEditEvent(int code, String editType, Map<String, String> prop, String name) {
    CalendarModel model = this.getModel(name);
    EventObject event = model.getEventByHash(code);
    String subject = event.getSubject();
    String start = event.getStartDateTime().toString();
    String end = event.getEndDateTime().toString();
    for (String property : prop.keySet()) {
      switch (editType) {
        case "EVENT":
          model.editEvent(EventProperty.valueOf(property), subject, start, end, prop.get(property));
          break;
        case "EVENTS":
          model.editEvents(EventProperty.valueOf(property), subject, start, prop.get(property));
          break;
        default:
          model.editSeries(EventProperty.valueOf(property), subject, start, prop.get(property));
          break;
      }
      switch (property) {
        case "SUBJECT":
          subject = prop.get(property);
          break;
        case "END":
          end = prop.get(property);
          break;
        case "START":
          start = prop.get(property);
          break;
        default:
          break;
      }
    }
  }

  @Override
  public EventView getEventView(int code, String name) {
    CalendarModel model = this.getModel(name);
    return createEventView(model.getEventByHash(code));
  }

  private EventView createEventView(EventObject event) {
    EventView viewEvent = new EventViewImpl(event.getSubject(),
        event.getStartDateTime().toString(),
        event.getDescription(),
        event.getEndDateTime().toString(),
        event.getLocation() != null ? event.getLocation().toString() : "",
        event.getStatus() != null ? event.getStatus().toString() : "PUBLIC",
        String.valueOf(event.getEventSeriesId()),
        String.valueOf(event.hashCode()));
    return viewEvent;
  }

  @Override
  public void handleSearchEvents(SearchEventData data, String cal) {
    CalendarModel model = this.getModel(cal);
    List<EventObject> events;
    if (data.isDay() && data.isSubject()) {
      events = model.filter(new EventSubjectFilter(data.getSubjectField())
          .and(new EventStartDateFilter(parseLocalDate(data.getDayField()))));
    } else if (data.isDay()) {
      events = model.getDayEvents(parseLocalDate(data.getDayField()));
    } else {
      events = model.filter(new EventSubjectFilter(data.getSubjectField()));
    }

    if (events.isEmpty()) {
      throw new IllegalStateException("No events found");
    }
    for (EventObject event : events) {
      model.editEvent(EventProperty.valueOf(data.getProperty()), event.getSubject(),
          event.getStartDateTime().toString(),
          event.getEndDateTime().toString(), data.getValue());
    }
  }

  private LocalDate parseLocalDate(String val) {
    try {
      return LocalDate.parse(val);
    } catch (DateTimeParseException e) {
      throw new IllegalArgumentException("Invalid date format: " + val);
    }
  }

  private CalendarModel getModel(String name) {
    this.database.useCalendar(name);
    return this.database.getCurrCalendarModel();
  }

}



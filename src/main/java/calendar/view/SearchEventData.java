package calendar.view;

/**
 * Represents a Search Event Dialog data object for passing all relevant information from the dialog
 * to the controller.
 */
public class SearchEventData implements InSearchEventData {
  private final boolean day;
  private final boolean subject;
  private final String property;
  private final String value;
  private final String dayField;
  private final String subjectField;

  /**
   * Constructor for SearchEventData used to set all fields.
   *
   * @param day whether searching by date or not
   * @param subject whether searching by name or not
   * @param property the property to edit
   * @param value the value of the property to edit it to
   * @param dayField the date to search by
   * @param subjectField the name to search by
   */
  public SearchEventData(boolean day, boolean subject, String property, String value,
                         String dayField, String subjectField) {
    this.day = day;
    this.subject = subject;
    this.property = property;
    this.value = value;
    this.dayField = dayField;
    this.subjectField = subjectField;
  }

  @Override
  public boolean isDay() {
    return day;
  }

  @Override
  public boolean isSubject() {
    return subject;
  }

  @Override
  public String getProperty() {
    return property;
  }

  @Override
  public String getValue() {
    return value;
  }

  @Override
  public String getDayField() {
    return dayField;
  }

  @Override
  public String getSubjectField() {
    return subjectField;
  }
}

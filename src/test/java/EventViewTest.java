import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import calendar.view.EventView;
import calendar.view.EventViewImpl;
import org.junit.Before;
import org.junit.Test;

/**
 * Represents a testing class for Event view that serves as a storing point for event data.
 */
public class EventViewTest {
  private EventView viewData;

  /**
   * Sets up the event view with event data in string format.
   */
  @Before
  public void setUp() {
    viewData = new EventViewImpl("Test", "2025-11-11T11:00",
        "description", "2025-11-11T14:00", "PHYSICAL",
        "PRIVATE", "-1", "1");
  }

  @Test
  public void testGetSubject() {
    assertEquals("Test", viewData.getSubject());
  }

  @Test
  public void testGetStartTime() {
    assertEquals("2025-11-11T11:00", viewData.getStartDate());
  }

  @Test
  public void testGetEndTime() {
    assertEquals("2025-11-11T14:00", viewData.getEndDate());
  }

  @Test
  public void testGetDescription() {
    assertEquals("description", viewData.getDescription());
  }

  @Test
  public void testGetLocation() {
    assertEquals("PHYSICAL", viewData.getLocation());
  }

  @Test
  public void testGetStatus() {
    assertEquals("PRIVATE", viewData.getStatus());
  }

  @Test
  public void testGetEventHash() {
    assertEquals("1", viewData.getHash());
  }

  @Test
  public void testGetSeriesId() {
    assertEquals("-1", viewData.getSeriesId());
  }

}

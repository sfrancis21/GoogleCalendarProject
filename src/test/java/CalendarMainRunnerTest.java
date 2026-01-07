import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import calendar.InputFactory;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import org.junit.Rule;
import org.junit.Test;


/**
 * Represents a testing class for Main method of Calendar Runner class.
 */
public class CalendarMainRunnerTest {

  @Test
  public void testMakeInputInvalidFile() {
    boolean fail = false;
    try {
      InputFactory.makeInput(new String[] {"--mode", "headless", "invalid"});
    } catch (IllegalStateException e) {
      fail = true;
      assertEquals("File invalid does not exist.",
          e.getMessage());
    }
    assertTrue(fail);
  }

  @Test
  public void testFile() {
    String commandFile = "src/test/java/testFile.txt";
    File file = new File(commandFile);
    assertTrue(file.exists());
    String[] args = {"--mode", "headless", commandFile};
    CalendarRunner.main(args);
  }

  @Test
  public void testInvalidLengthMoreThan3Words() {
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    System.setOut(new PrintStream(output));
    String[] args = {"--mode", "headless", "nonexistent", "mode"};
    CalendarRunner.main(args);
    String out = output.toString();
    assertEquals("Invalid mode. Valid modes are --mode interactive and --mode headless "
        + "commands.txt. For Graphic view, no mode specification is required"
        + System.lineSeparator(), out);
  }

  @Test
  public void testInvalidLength1Word() {
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    System.setOut(new PrintStream(output));
    String[] args = {"--mode"};
    CalendarRunner.main(args);
    String out = output.toString();
    assertEquals("Invalid mode. Valid modes are --mode interactive and --mode headless "
        + "commands.txt. For Graphic view, no mode specification is required"
        + System.lineSeparator(), out);
  }

  @Test
  public void testInvalidFileFromMain() {
    CalendarRunner runner = new CalendarRunner();
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    System.setOut(new PrintStream(output));
    String[] args = {"--mode", "headless", "invalid"};
    CalendarRunner.main(args);
    String out = output.toString();
    assertEquals("File invalid does not exist." + System.lineSeparator(), out);
  }

  @Test
  public void testMakeInput() {
    String[] args = {"--mode", "interactive"};
    assertTrue(InputFactory.makeInput(args) instanceof InputStreamReader);
  }

  @Test
  public void testMakeInputFile() {
    String commandFile = "src/test/java/testFile.txt";
    String[] args = {"--mode", "headless", commandFile};
    assertTrue(InputFactory.makeInput(args) instanceof FileReader);
  }

  @Test
  public void testMakeInputNonExistentTxtFile() {
    InputFactory inputFactory = new InputFactory();
    boolean fail = false;
    try {
      InputFactory.makeInput(new String[] {"--mode", "headless", "nonExistent.txt"});
    } catch (IllegalStateException e) {
      fail = true;
      assertEquals("File nonExistent.txt does not exist.",
          e.getMessage());
    }
    assertTrue(fail);
  }
}

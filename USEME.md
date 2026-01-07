Instructions to run the JAR file:
-
- java -jar build/libs/calendar-1.0.jar
  - Argument options
    - java -jar build/libs/calendar-1.0.jar --mode headless commands.txt
        - Where commands.txt is a file of commands to run
    - java -jar build/libs/calendar-1.0.jar --mode interactive
      - This enables entering commands directly into the console one line at a time
    - java -jar build/libs/calendar-1.0.jar
      - This opens Graphical User Interface of the app

You can find justification about design changes in the Misc.md file within the Res folder.

GUI Instructions:
-
Navigation Instructions
-
- Opening a New Calendars
  - Select a different calendar name from the "Current Calendar" dropdown on the left panel
  - Click the "Load Current Calendar" button on the left panel
- Viewing Calendar Timezone:
  - The timezone for each calendar is displayed under "Current Timezone" on the left panel
- Changing Calendar Tabs:
  - Select the tab with the correct calendar name from the top of the screen to swap views
  - Close the tab by clicking on X next to the tab name
    - If the tab to be closed is the only tab open, the app will close
- Changing Month View:
  - Select a new month and year from the dropdowns on the left panel

Modification Instructions
-
- Create Calendar:
  - Click the "Create Calendar" button on the left panel.
    - Input the name and timezone then select the "OK" button to add or "Cancel" to close.
- Create Event:
  - Click the "Create Event" button on the left panel.
    - Input the desired event information for at least subject and  start/end date, including time for non all day
    events.
    - If you desire an all day event select the "All Day" checkbox
    - If you desire a series select the series checkbox
      - Subsequently select weekdays to reoccur and either a number of times to repeat or a date to repeat until
    - All other fields are optional
    - Select "OK" to confirm or "Cancel" to close
- Edit Event:
  - Click the event you wish to edit from the day of the month it occurs
  - Edit any fields you wish to change, clicking the checkbox for each one
  - If the event is part of a series you can select to either edit the one event, all events in the series, or all
    in the series from this event date on using the appropriate checkbox
  - Select "OK" to confirm or "Cancel" to close
- Search Event to Edit:
  - Click the Search Event to Edit button on the left panel.
  - Select either search by name, search by date, or both
    - Fill in the selected fields with the information you wish to search with
  - Select the property of the events to edit and fill in the field with the new event information
  - Select "OK" to confirm or "Cancel" to close

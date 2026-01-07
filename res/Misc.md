List of changes to the original design:
-
- CalendarDatabase Class
  - correctSeriesEvents Method
    - This was edited based on test results from assignment 5 that were incorrect. We realized for copy interval
                   that for multiple single events only the first was copied.
  - changeTimezone method
    - This was edited based on an error spotted and reported in our assignment 5 self eval. We had forgotten to
                     refactor the source calendars timezone from EST to the user provided timezone.
  - editCalendar method
    - We realized during GUI testing we were missing the error thrown when editing a calendar name to an existing
          calendar name so we added this exception check.
- Calendar Class
  - Added getter method to CalendarModelReadOnly interface: getEventSeriesID
    - This was added to give the graphic controller access to the Series ID of an event. This was done in order to
          populate that field in our new EventView class which holds event information to pass to the view.
  - Added getter method to CalendarModelReadOnly interface: getEventByHash
    - This was added so the controller could find a model event from the hashcode provided by the view. This was
        used to populate default event fields within the view when users wanted to edit an event.
  - seriesSplitter method:
    - Edited this method to properly change events, previously within a series, but whose start time had changed.
        Specifically the case when only one event was removed from the series either because it alone was edited or all
        other events were. We corrected this method to change their ID to -1, representing they were no longer a part of
        a series so our GUI would update properly.



Which features work and which do not:
-
- To the best of our knowledge all features are implemented and work according to the spec.

Other comments for graders:
-
- We realize some windows in our GUI may appear to be oddly sized in terms of spacing. However this is due to hiding fields that are not
  necessary for the user at the time. For example, when creating an event the fields for this such as weekday selection
  and repeat numbers, used only for series, are not needed for making a single event. Thus, they are hidden unless the
  user selects series creation.

# Integration notes

## Event and registration rules

- The Java package layout matches the source folders under `src/campusevents`.
- `EventState` handles seat availability through `canPromote()` and reacts to capacity updates through `capacityChanged()`.
- A new `Registration` starts in `PENDING`. A confirmed participant can check in and move to `ATTENDED`. Undoing attendance restores `CONFIRMED`.
- `RegistrationException` extends `RuntimeException`. The controller handles registration failures alongside the `IllegalArgumentException` raised for invalid event data.

## Connecting the services

- The facade and controller accept an optional set of participant types when creating events. The demo uses this option for the staff-only Faculty Meeting.
- The facade supplies the publisher and both eligibility policies to `RegistrationService`. Increasing capacity triggers a check for waiting participants. Closing registration clears the queue and releases those participants’ registration allowances.
- The facade publishes event creation, updates and closure. The registration service publishes individual registration changes, including promotions. This keeps each change visible to observers once.
- `ParticipantNotifier` prints a readable notice. `AuditLog` prints numbered entries and keeps them available through `getEntries()`.

See the [demo walkthrough](README.md#demo-walkthrough) and [automated checks](test/ProjectChecks.java) for examples.

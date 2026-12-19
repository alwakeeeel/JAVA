# Car Rental Management System — Programming 2 Project 2

A Java Swing desktop application assembled from the team's six assigned work areas and completed with the shared classes and integration layer needed to run them together.

## Requirements

- JDK 17 or newer
- Windows: run `run.bat` (or compile/run using the commands below)
- No third-party libraries are required.

## Run

From this folder:

```powershell
javac -encoding UTF-8 -d out src\*.java
java -cp out Main
```

On Windows, double-click `run.bat`.

The application creates its `data` directory and text files on first launch.

## Demo accounts

| Role | User ID | Password |
|---|---|---|
| Administrator | `A001` | `admin123` |
| Employee | `E001` | `emp123` |
| Customer | `C001` | `cust123` |

Change the demo passwords after logging in. Passwords are stored as SHA-256 hashes, not plain text. These are demonstration credentials and should not be reused for real services.

## Integrated modules

1. **Administrative — User Management:** administrators can add, edit, list, search and delete employee/customer accounts. A user who has rental records cannot be deleted.
2. **Administrative — Vehicle and Vehicle Type Management:** administrators can add, update, search and delete vehicles and manage vehicle categories.
3. **Vehicle Management:** users can search vehicles by brand, type and daily price; administrators/employees can update vehicle status.
4. **Rental Management — Creation and Cost:** employees/admins can create rentals; rental cost is daily price multiplied by rental duration.
5. **Rental Management — Modification, Return and Validation:** employees/admins can modify/cancel active rentals and record returns. Overlapping rental periods for the same vehicle are rejected. A vehicle's current status is synchronized with active rentals.
6. **Reporting and User:** administrators can view rental, fleet and revenue reports. All roles can log in/out and edit their own profile; role checks protect administrative and rental actions.

## Data files

- `data/users.txt` — accounts and password hashes
- `data/vehicles.txt` — vehicle records
- `data/vehicle_types.txt` — vehicle categories
- `data/rentals.txt` — rental records, including actual return date

Records are saved automatically after changes. Back up the `data` folder before replacing or moving the application.

## Notes for the project discussion

- All Java classes use the default package and are compiled together.
- The GUI uses Java Swing.
- OOP: `User` is an abstract class with `Admin`, `Employee` and `Customer` subclasses that each override the permission methods (polymorphism); `User.create(...)` is the factory. Plus `Vehicle`, `Rental`, `RentalStatus`, manager/repository classes and encapsulated fields.
- Rental periods are half-open: a car returned on a date can be picked up again the same day. Rentals past their expected return date become OVERDUE when Rental Management is opened.
- Authorization: the dashboard hides modules the role may not use, and the user, vehicle, vehicle-type, vehicle-status and report classes re-check the session role. The rental window is restricted to employees and administrators.
- File handling uses UTF-8 text files and atomic replacement where practical.
- The included demo data is generated only when a corresponding data file does not already exist.


## Team contribution map (from the team's six-part task split)

- Part 1 — Administrative / User Management: `User`, `Customer`, `UserManager`, `UserManagementGUI`.
- Part 2 — Administrative / Vehicle and Vehicle Type: `VehicleAdminFrame`, `VehicleAdminManager`, `VehicleType*`.
- Part 3 — Vehicle Management: `VehicleManagementFrame`, `VehicleSearch`, `VehicleStatusManager`.
- Part 4 — Rental Creation and Cost: `Rental`, `RentalManager`, `RentalValidator`.
- Part 5 — Rental Modification, Return and Validation: `RentalManagementFrame`, `ReturnManager`, `RentalRepository`.
- Part 6 — Reporting and User: `ReportingFrame`, `AuthService`, `AppSession`, `LoginFrame`, `DashboardFrame`.

The older `reference/User_Reporting_README.txt` is retained as a historical teammate handoff note; its statements that integration is still pending describe the earlier source state, not this completed merged source tree.

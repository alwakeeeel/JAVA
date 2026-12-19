CAR RENTAL SYSTEM - USER AND REPORTING MODULES
Basic version (3 Java files)

AuthService.java: login, logout and personal profile dialog.
AppSession.java: keeps the signed-in user and checks the role.
ReportingFrame.java: rental, vehicle and revenue reports.

Replace the previous three module files with these files in the team's src folder.
Use the existing Simplified_Shared_Updates.zip changes for UserManager, User,
Admin, Customer, FileHandler, Main, DashboardFrame and the permission-related
GUI updates. No new shared changes are needed. Merge rather than overwrite any
newer teammate code. These files are not a separate runnable project.

Reports use VehicleData.getVehicles() and the agreed data/rentals.txt file.
The rental teammate still needs to save records in this tab-separated format:
id, customerId, vehicleId, startDate, expectedReturnDate, dailyPrice, totalCost, status
(Use actual tab characters rather than commas. Dates: YYYY-MM-DD. IDs use User.enc.)
Rental filters use inclusive start dates; revenue requires both dates and sums
COMPLETED rental costs. Unavailable includes rented and under-maintenance cars.
Missing rental files show an error. The file writer must validate the records.
This basic reader checks column count, start date and matching rental costs;
full duplicate-ID, return-date, daily-price and status validation is left to
rental storage, rather than repeated in the report.

The report displays plain text instead of a sortable table. The user profile
keeps ID and role fixed; password changes use the shared credential handling.
The classroom default admin and legacy customer password setup are unchanged.

Verified: Java 8 target compilation with existing shared updates and 36 automated
checks, including Swing window construction. Modal dialogs were not manually
clicked through; live rental storage is still pending.

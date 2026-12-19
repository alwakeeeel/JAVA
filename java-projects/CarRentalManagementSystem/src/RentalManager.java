import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RentalManager {

    private final List<Rental> rentals;


    // Constructor

    public RentalManager() {

        this.rentals = new ArrayList<>();
    }


    public RentalManager(List<Rental> rentals) {

        this.rentals = Objects.requireNonNull(
                rentals,
                "Rental list cannot be null."
        );
    }


    // Create New Rental

    public Rental createRental(

            int rentalId,

            Customer customer,

            Vehicle vehicle,

            LocalDate startDate,

            LocalDate expectedReturnDate

    ) {

        // Validate Rental ID

        if (rentalId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid Rental ID."
            );
        }


        // Check Duplicate Rental ID

        for (Rental rental : rentals) {

            if (rental != null
                    && rental.getRentalId() == rentalId) {

                throw new IllegalArgumentException(
                        "Rental ID already exists!"
                );
            }
        }


        // Validate Customer and Vehicle

        Objects.requireNonNull(
                customer,
                "Customer cannot be null."
        );

        Objects.requireNonNull(
                vehicle,
                "Vehicle cannot be null."
        );


        // Validate Dates

        RentalValidator.validateRentalDates(
                startDate,
                expectedReturnDate
        );


        // Check Vehicle Status

        if ("Under Maintenance".equalsIgnoreCase(
                vehicle.getStatus()
        )) {

            throw new IllegalStateException(
                    "Vehicle is under maintenance!"
            );
        }


        // Check Date Overlap

        boolean overlap = RentalValidator.hasDateOverlap(

                vehicle.getId(),

                startDate,

                expectedReturnDate,

                rentals,

                -1
        );


        if (overlap) {

            throw new IllegalStateException(
                    "Vehicle is already booked during this period!"
            );
        }


        // Create Rental Object

        Rental newRental = new Rental(

                rentalId,

                customer,

                vehicle,

                startDate,

                expectedReturnDate
        );


        // Add Rental to List

        rentals.add(newRental);


        return newRental;
    }


    // Search Rental

    public Rental searchRental(int rentalId) {

        for (Rental rental : rentals) {

            if (rental != null
                    && rental.getRentalId() == rentalId) {

                return rental;
            }
        }


        throw new IllegalArgumentException(
                "Rental with ID "
                + rentalId
                + " not found!"
        );
    }


    // Update Rental

    public void updateRental(

            int rentalId,

            LocalDate newStartDate,

            LocalDate newExpectedReturnDate

    ) {

        Rental rental = searchRental(rentalId);


        // Check Rental Status

        if (rental.getStatus() != RentalStatus.ACTIVE) {

            throw new IllegalStateException(
                    "Only active rentals can be updated!"
            );
        }


        // Validate New Dates

        RentalValidator.validateRentalDates(
                newStartDate,
                newExpectedReturnDate
        );


        // Check Overlap

        boolean overlap = RentalValidator.hasDateOverlap(

                rental.getVehicleId(),

                newStartDate,

                newExpectedReturnDate,

                rentals,

                rentalId
        );


        if (overlap) {

            throw new IllegalStateException(
                    "Vehicle is already booked!"
            );
        }


        // Update Rental

        rental.updateRentalDates(
                newStartDate,
                newExpectedReturnDate
        );
    }


    // Cancel Rental

    public void cancelRental(int rentalId) {

        Rental rental = searchRental(rentalId);

        rental.cancelRental();
    }


    // Mark rentals whose expected return date has passed as OVERDUE
    public boolean markOverdue(LocalDate today) {
        boolean changed = false;
        for (Rental r : rentals) {
            if (r != null && r.getStatus() == RentalStatus.ACTIVE && r.getExpectedReturnDate().isBefore(today)) {
                r.setStatus(RentalStatus.OVERDUE);
                changed = true;
            }
        }
        return changed;
    }


    // Get All Rentals

    public List<Rental> getAllRentals() {
        return new ArrayList<>(rentals);
    }

    public void removeRental(int rentalId) {
        Rental rental = searchRental(rentalId);
        rentals.remove(rental);
    }

}
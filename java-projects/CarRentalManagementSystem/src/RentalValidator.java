import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class RentalValidator {


    // Validate Rental Dates

    public static void validateRentalDates(
            LocalDate startDate,
            LocalDate expectedReturnDate
    ) {

        Objects.requireNonNull(
                startDate,
                "Start date cannot be null."
        );

        Objects.requireNonNull(
                expectedReturnDate,
                "Expected return date cannot be null."
        );

        if (!expectedReturnDate.isAfter(startDate)) {

            throw new IllegalArgumentException(
                    "Expected return date must be after start date!"
            );
        }
    }


    // Validate Actual Return Date

    public static void validateReturnDate(
            LocalDate startDate,
            LocalDate actualReturnDate
    ) {

        Objects.requireNonNull(
                startDate,
                "Start date cannot be null."
        );

        Objects.requireNonNull(
                actualReturnDate,
                "Actual return date cannot be null."
        );

        if (actualReturnDate.isBefore(startDate)) {

            throw new IllegalArgumentException(
                    "Actual return date cannot be before start date!"
            );
        }
    }


    // Check Date Overlap

    public static boolean hasDateOverlap(

            String vehicleId,

            LocalDate newStartDate,

            LocalDate newEndDate,

            List<Rental> rentals,

            int excludedRentalId

    ) {

        validateRentalDates(
                newStartDate,
                newEndDate
        );

        Objects.requireNonNull(
                rentals,
                "Rental list cannot be null."
        );

        Objects.requireNonNull(
                vehicleId,
                "Vehicle ID cannot be null."
        );


        for (Rental rental : rentals) {

            if (rental == null) {

                throw new IllegalStateException(
                        "Rental list contains an invalid record."
                );
            }


            // Ignore current rental during modification

            if (rental.getRentalId() == excludedRentalId) {
                continue;
            }


            // Ignore cancelled and completed rentals

            if (!rental.isBlockingAvailability()) {
                continue;
            }


            // Check same vehicle

            if (!rental.getVehicleId().equalsIgnoreCase(vehicleId)) {
                continue;
            }


            LocalDate oldStartDate = rental.getStartDate();

            LocalDate oldEndDate = rental.getExpectedReturnDate();


            if (oldStartDate == null || oldEndDate == null) {

                throw new IllegalStateException(
                        "Invalid dates in rental ID: "
                        + rental.getRentalId()
                );
            }


            // Check overlapping dates

            boolean overlap =

                    newStartDate.isBefore(oldEndDate)

                    &&

                    newEndDate.isAfter(oldStartDate);


            if (overlap) {
                return true;
            }

        }

        return false;
    }

}
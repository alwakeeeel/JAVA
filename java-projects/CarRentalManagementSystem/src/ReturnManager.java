import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class ReturnManager {


    private final List<Rental> rentals;

    private final VehicleReturnHandler vehicleReturnHandler;


    // Interface for Vehicle Management

    @FunctionalInterface
    public interface VehicleReturnHandler {

        void handleVehicleReturn(String vehicleId);

    }


    // Constructor

    public ReturnManager(

            List<Rental> rentals,

            VehicleReturnHandler vehicleReturnHandler

    ) {

        this.rentals = Objects.requireNonNull(
                rentals,
                "Rental list cannot be null."
        );

        this.vehicleReturnHandler = Objects.requireNonNull(
                vehicleReturnHandler,
                "Vehicle return handler cannot be null."
        );
    }


    // Search Rental

    private Rental searchRental(int rentalId) {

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


    // Record Vehicle Return

    public void returnVehicle(

            int rentalId,

            LocalDate actualReturnDate

    ) {

        // Find Rental

        Rental rental = searchRental(rentalId);


        // Check Rental Status

        if (!rental.isBlockingAvailability()) {

            throw new IllegalStateException(
                    "This rental is not active!"
            );
        }


        // Validate Actual Return Date

        RentalValidator.validateReturnDate(

                rental.getStartDate(),

                actualReturnDate
        );


        // Notify Vehicle Management

        vehicleReturnHandler.handleVehicleReturn(
                rental.getVehicleId()
        );


        // Update Rental

        rental.setActualReturnDate(actualReturnDate);

        rental.completeRental();
    }

}
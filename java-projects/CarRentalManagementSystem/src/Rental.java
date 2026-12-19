import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class Rental {

    // Attributes

    private int rentalId;

    private Customer customer;
    private Vehicle vehicle;

    private LocalDate startDate;
    private LocalDate expectedReturnDate;
    private LocalDate actualReturnDate;

    private double dailyPrice;
    private double totalCost;

    private RentalStatus status;


    // Constructor

    public Rental(
            int rentalId,
            Customer customer,
            Vehicle vehicle,
            LocalDate startDate,
            LocalDate expectedReturnDate
    ) {

        if (rentalId <= 0) {
            throw new IllegalArgumentException(
                    "Rental ID must be positive."
            );
        }

        this.rentalId = rentalId;

        this.customer = Objects.requireNonNull(
                customer,
                "Customer cannot be null."
        );

        this.vehicle = Objects.requireNonNull(
                vehicle,
                "Vehicle cannot be null."
        );

        RentalValidator.validateRentalDates(
                startDate,
                expectedReturnDate
        );

        this.startDate = startDate;
        this.expectedReturnDate = expectedReturnDate;

        this.dailyPrice = vehicle.getDailyPrice();

        this.totalCost = 0;

        this.status = RentalStatus.ACTIVE;

        calculateCost();
    }


    // Getters

    public int getRentalId() {
        return rentalId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public String getVehicleId() {
        return vehicle.getId();
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getExpectedReturnDate() {
        return expectedReturnDate;
    }

    public LocalDate getActualReturnDate() {
        return actualReturnDate;
    }

    public double getDailyPrice() {
        return dailyPrice;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public RentalStatus getStatus() {
        return status;
    }


    // Setters

    public void setStartDate(LocalDate startDate) {

        RentalValidator.validateRentalDates(
                startDate,
                expectedReturnDate
        );

        this.startDate = startDate;

        calculateCost();
    }


    public void setExpectedReturnDate(
            LocalDate expectedReturnDate
    ) {

        RentalValidator.validateRentalDates(
                startDate,
                expectedReturnDate
        );

        this.expectedReturnDate = expectedReturnDate;

        calculateCost();
    }


    public void setActualReturnDate(
            LocalDate actualReturnDate
    ) {

        RentalValidator.validateReturnDate(
                startDate,
                actualReturnDate
        );

        this.actualReturnDate = actualReturnDate;
        calculateCost();
    }


    public void setDailyPrice(double dailyPrice) {

        if (!Double.isFinite(dailyPrice) || dailyPrice < 0) {

            throw new IllegalArgumentException(
                    "Daily price must be a valid non-negative number."
            );
        }

        this.dailyPrice = dailyPrice;

        calculateCost();
    }


    public void setStatus(RentalStatus status) {

        this.status = Objects.requireNonNull(status);
    }


    // Calculate Rental Duration

    public long calculateDuration() {

        LocalDate endDate = actualReturnDate == null ? expectedReturnDate : actualReturnDate;
        return ChronoUnit.DAYS.between(startDate, endDate);
    }


    // Calculate Rental Cost

    public double calculateCost() {

        totalCost = dailyPrice * calculateDuration();

        return totalCost;
    }


    // Check Rental Status

    public boolean isRentalActive() {

        return status == RentalStatus.ACTIVE;
    }


    // Check whether rental still occupies the vehicle

    public boolean isBlockingAvailability() {

        return status == RentalStatus.ACTIVE
                || status == RentalStatus.OVERDUE;
    }


    // Cancel Rental

    public void cancelRental() {

        if (status != RentalStatus.ACTIVE) {

            throw new IllegalStateException(
                    "Only active rentals can be cancelled."
            );
        }

        status = RentalStatus.CANCELLED;
    }


    // Complete Rental

    public void completeRental() {

        if (status != RentalStatus.ACTIVE
                && status != RentalStatus.OVERDUE) {

            throw new IllegalStateException(
                    "This rental cannot be completed."
            );
        }

        status = RentalStatus.COMPLETED;
    }


    // Update Rental Dates

    public void updateRentalDates(
            LocalDate newStartDate,
            LocalDate newReturnDate
    ) {

        RentalValidator.validateRentalDates(
                newStartDate,
                newReturnDate
        );

        this.startDate = newStartDate;
        this.expectedReturnDate = newReturnDate;

        calculateCost();
    }

}

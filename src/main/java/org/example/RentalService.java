package org.example;

import org.example.DAOs.*;
import org.example.DTOs.CarRequestResponse;
import org.example.DTOs.CustomerRegistRequest;
import org.example.DTOs.CustomerResponse;
import org.example.DTOs.RentalResponse;
import org.example.Entities.Car;
import org.example.Entities.Customer;
import org.example.Entities.Feature;
import org.example.Entities.Rental;
import org.example.Exceptions.*;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

@Service
public class RentalService {

    private final CarDAO carDAO;
    private final CustomerDAO customerDAO;
    private final RentalDAO rentalDAO;

    public RentalService(CarDAO carDAO, CustomerDAO customerDAO, RentalDAO rentalDAO) {
        this.carDAO = carDAO;
        this.customerDAO = customerDAO;
        this.rentalDAO = rentalDAO;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("RentalService has been initialized successfully");
    }



    public int registerCar(Car car, List<Integer> carFeaturesId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Car tryCar = carDAO.findCar(session, car.getPlate());
            if (tryCar != null) {
                throw new CarAlreadyRegisteredException("Car already registered.");
            }
            List<Feature> carFeatures = new ArrayList<>();
            for (Integer featureId : carFeaturesId) {
                Feature tryFeature = carDAO.findFeature(session, featureId);
                if (tryFeature != null) {
                    carFeatures.add(tryFeature);
                } else {
                    throw new FeatureNotFoundException("Feature: " + featureId.toString() + " not found.");
                }
            }
            Transaction transaction = session.beginTransaction();
            try {
                car.setFeatureList(carFeatures);
                carDAO.persistCar(session, car);
                transaction.commit();
                return 1; // SUCCESS
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    public List<CarRequestResponse> searchCarByRegistDate(LocalDate date) {
        LocalDateTime startDate = date.atStartOfDay();
        LocalDateTime endDate = date.plusDays(1).atStartOfDay();
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Car> carList = carDAO.findByRegistrationDate(session, startDate, endDate);

            List<CarRequestResponse> carRequestResponseList = new ArrayList<>();
            for (Car car : carList) {
                Integer rentalId = (car.getActiveRental() != null ? car.getActiveRental().getRentalId() : null);
                carRequestResponseList.add(new CarRequestResponse(
                        car.getPlate(), car.getBrand(), car.getModel(), car.getDailyRate(), rentalId));
            }
            return carRequestResponseList;
        }
    }

    public int registerCustomer(CustomerRegistRequest request) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Customer customer = new Customer(
                    request.getCpf(), request.getName(), request.getEmail(), request.getPhone());
            Transaction transaction = session.beginTransaction();
            try {
                customerDAO.persistCustomer(session, customer);
                transaction.commit();
                return 1;
            } catch (org.hibernate.exception.ConstraintViolationException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                if ("customers_pkey".equalsIgnoreCase(exception.getConstraintName())) {
                    throw new CustomerAlreadyRegisteredException("Customer already registered.");
                }
                if ("unique_email".equalsIgnoreCase(exception.getConstraintName())) {
                    throw new EmailAlreadyRegisteredException("Email already registered.");
                }
                if ("unique_phone".equalsIgnoreCase(exception.getConstraintName())) {
                    throw new PhoneAlreadyRegisteredException("Phone already registered.");
                }
                throw exception;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    public List<Customer> searchCustomerByRegistDate(LocalDate date) {
        LocalDateTime startDate = date.atStartOfDay();
        LocalDateTime endDate = date.plusDays(1).atStartOfDay();
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return customerDAO.findByRegistrationDate(session, startDate, endDate);
        }
    }

    public CustomerResponse searchCustomer(String cpf) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Customer customer = customerDAO.findCustomer(session, cpf);
            if (customer == null) {
                throw new CustomerNotFoundException("Customer not found.");
            }
            Integer rentalId = customer.getActiveRental() != null ? customer.getActiveRental().getRentalId() : null;
            return new CustomerResponse(
                    customer.getCpf(), customer.getName(), customer.getEmail(), customer.getPhone(), rentalId);
        }
    }

    public int updateCustomerEmail(String cpf, String newEmail) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Customer customer = session.find(Customer.class, cpf);
            if (customer == null) {
                throw new CustomerNotFoundException("Customer not found.");
            }
            if (newEmail == null) {
                throw new NullEmailException("Error. Please type a valid email address.");
            }
            if (customer.getEmail().equals(newEmail)) {
                throw new SameEmailUpdateException("Error. Same email address inserted, please type a different one.");
            }
            Transaction transaction = session.beginTransaction();
            try {
                customer.setEmail(newEmail);
                transaction.commit();
                return 1; // SUCCESS
            } catch (org.hibernate.exception.ConstraintViolationException exception) {
                if ("unique_email".equalsIgnoreCase(exception.getConstraintName())) {
                    if (transaction.isActive()) {
                        transaction.rollback();
                    }
                    throw exception;
                }
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    public int updateCustomerPhone(String cpf, String newPhone) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Customer customer = session.find(Customer.class, cpf);
            if (customer == null) {
                throw new CustomerNotFoundException("Customer not found");
            }
            if (customer.getPhone().equalsIgnoreCase(newPhone)) {
                throw new SamePhoneUpdateException("Error. Please type a different phone number, not the current one.");
            }
            Transaction transaction = session.beginTransaction();
            try {
                customer.setPhone(newPhone);
                transaction.commit();
                return 1; // SUCCESS
            } catch (org.hibernate.exception.ConstraintViolationException exception) {
                if ("unique_phone".equalsIgnoreCase(exception.getConstraintName())) {
                    if (transaction.isActive()) {
                        transaction.rollback();
                    }
                    throw exception;
                }
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    public int persistFeature(Feature feature) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Feature tryFeature = carDAO.findFeatureByName(session, feature.getFeature());
            if (tryFeature != null) {
                throw new FeatureAlreadyRegisteredException("Feature already registered.");
            }
            Transaction transaction = session.beginTransaction();
            try {
                int featureId = carDAO.persistFeature(session, feature);
                transaction.commit();
                return featureId;
            } catch (org.hibernate.exception.ConstraintViolationException exception) {
                if ("unique_feature".equalsIgnoreCase(exception.getConstraintName())) {
                    throw new FeatureAlreadyRegisteredException("Feature already registered");
                }
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    public int registerRental(String cpf, List<String> carPlates, LocalDate initialDate, LocalDate returnDate) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Customer customer = customerDAO.findCustomer(session, cpf);
            if (customer == null) {
                throw new CustomerNotFoundException("Customer not found.");
            }
            if (customer.getActiveRental() != null) {
                throw new CustomerAlreadyHasRentalException("Customer already has an active rental.");
            }
            List<Car> carList = new ArrayList<>();
            BigDecimal sumPrice = BigDecimal.ZERO;
            for (String carPlate : carPlates) {
                Car car = carDAO.findCar(session, carPlate);
                if (car == null) {
                    throw new CarNotFoundException("Car: " + carPlate.toString() + " not found.");
                }
                if (car.getActiveRental() != null) {
                    throw new CarAlreadyRentedException("Car already rented for this date.");
                }
                carList.add(car);
                sumPrice = sumPrice.add(car.getDailyRate());
            }
            long billableDays = ChronoUnit.DAYS.between(initialDate, returnDate);
            billableDays++;
            BigDecimal totalPrice = sumPrice.multiply(BigDecimal.valueOf(billableDays));
            LocalDate currentDate = LocalDate.now();
            if (initialDate.isBefore(currentDate)) {
                throw new InvalidRentalDateException("Error. Invalid rental date.");
            }
            String status;
            if (initialDate.isEqual(LocalDate.now())) {
                status = "ACTIVE";
            } else {
                status = "RESERVED";
            }
            Rental rental = new Rental(customer, carList, initialDate, returnDate, totalPrice, status);
            Transaction transaction = session.beginTransaction();
            try {
                int rentalId = rentalDAO.persistRental(session, rental);
                session.flush();
                customer.setActiveRental(rental);
                for (Car car : carList) {
                    car.setActiveRental(rental);
                }
                session.flush();
                transaction.commit();
                return rentalId;
            } catch (org.hibernate.exception.ConstraintViolationException exception) {
                if ("valid_rental_period".equalsIgnoreCase(exception.getConstraintName())) {
                    if (transaction.isActive()) {
                        transaction.rollback();
                    }
                    throw new InvalidRentalDateException("Error. Invalid rental date.");
                }
                if ("valid_status".equalsIgnoreCase(exception.getConstraintName())) {
                    if (transaction.isActive()) {
                        transaction.rollback();
                    }
                    throw new InvalidRentalStatusException("Error. Invalid rental status.");
                }
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    public int cancelRental(int rentalId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Rental rental = rentalDAO.findRental(session, rentalId);
            if (rental == null) {
                throw new RentalNotFoundException("Rental not found.");
            }
            if (rental.getStatus().equalsIgnoreCase("CANCELED")) {
                throw new RentalAlreadyCanceledException("Error. Rental already canceled.");
            }
            if (rental.getStatus().equalsIgnoreCase("COMPLETED")) {
                throw new RentalAlreadyCompletedException("Error. Rental already completed, can`t be canceled.");
            }
            Transaction transaction = session.beginTransaction();
            try {
                Customer customer = rental.getCustomer();
                customer.setActiveRental(null);
                for (Car car : rental.getCarList()) {
                    car.setActiveRental(null);
                }
                rental.changeStatus("CANCELED");
                transaction.commit();
                return 1; // SUCCESS
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    public int completeRental(int rentalId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Rental rental = rentalDAO.findRental(session, rentalId);
            if (rental == null) {
                throw new RentalNotFoundException("Rental not found.");
            }
            if (!rental.getStatus().equalsIgnoreCase("ACTIVE")) {
                throw new RentalNotActiveException("Error. Rental must be ACTIVE in order to completed");
            }
            if (!rental.getReturnDate().equals(LocalDate.now())) {
                throw new NotRentalReturnDateException("Today is not the rental original return date. " +
                        "Please change return date and it will " +
                        "automatically adjust the total price before completing the rental");
            }
            Transaction transaction = session.beginTransaction();
            try {
                Customer customer = rental.getCustomer();
                List<Car> carList = rental.getCarList();
                customer.setActiveRental(null);
                for (Car car : carList) {
                    car.setActiveRental(null);
                }
                rental.changeStatus("COMPLETED");
                session.flush();
                transaction.commit();
                return 1;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    public List<Rental> searchRentalByRegistDate(LocalDate date) {
        LocalDateTime startDate = date.atStartOfDay();
        LocalDateTime endDate = date.plusDays(1).atStartOfDay();
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return rentalDAO.findRentalByRegistDay(session, startDate, endDate);
        }
    }

    public CarRequestResponse searchCar(String plate) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Car car = carDAO.findCar(session, plate.toUpperCase());
            if (car == null) {
                throw new CarNotFoundException("Car not found.");
            }
            Integer rentalId = car.getActiveRental() != null ? car.getActiveRental().getRentalId() : null;
            return new CarRequestResponse(car.getPlate(), car.getBrand(), car.getModel(),
                    car.getDailyRate(), rentalId);
        }
    }

    // ONLY FOR NEW RENTALS, ALREADY ACTIVE / RESERVED RENTALS WILL KEEP THE SAME TOTAL PRICE;
    public int updateDailyRate(String plate, BigDecimal newDailyRate) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Car car = session.find(Car.class, plate);
            if (car == null) {
                return -1; // CAR NOT FOUND
            }
            if (car.getDailyRate().compareTo(newDailyRate) == 0) {
                return -2; // SAME DAILY RATE
            }
            Transaction transaction = session.beginTransaction();
            try {
                car.setNewDailyRate(newDailyRate);
                transaction.commit();
                return 1; // SUCCESS
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    public RentalResponse searchRental(int rentalId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Rental rental = rentalDAO.findRental(session, rentalId);
            if (rental == null) {
                throw new RentalNotFoundException("Rental not found.");
            }
            List<CarRequestResponse> carList = new ArrayList<>();
            for (Car car : rental.getCarList()) {
                //Car activeRentalCar = session.find(Car.class, car.getPlate());
                Integer activeRental =
                        car.getActiveRental() != null ? car.getActiveRental().getRentalId() : null;
                carList.add(new CarRequestResponse(
                        car.getPlate(), car.getBrand(), car.getModel(), car.getDailyRate(), activeRental));
            }
             return new RentalResponse(
                    rental.getRentalId(), rental.getCustomer().getCpf(), rental.getInitialDate(), rental.getReturnDate(),
                    rental.getTotalDays(), rental.getTotalPrice(), rental.getStatus(), carList);

        }
    }

    public List<RentalResponse> rentalByDate(LocalDate date) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Rental> rentalList = rentalDAO.rentalByDate(session, date);
            List<RentalResponse> responseList = new ArrayList<>();

            for (Rental rental : rentalList) {
                List<CarRequestResponse> carList = new ArrayList<>();
                //for (Car car : rental.getCarList()) {
                List<Car> rentalCarList = rental.getCarList();
                for (Car car : rentalCarList) {
                    Integer activeRental =
                            car.getActiveRental() != null ? car.getActiveRental().getRentalId() : null;
                    carList.add(new CarRequestResponse(
                            car.getPlate(), car.getBrand(), car.getModel(), car.getDailyRate(), activeRental));

                }
                responseList.add(new RentalResponse(
                        rental.getRentalId(), rental.getCustomer().getCpf(), rental.getInitialDate(),
                        rental.getReturnDate(), rental.getTotalDays(), rental.getTotalPrice(), rental.getStatus(),
                        carList));
            }
            return responseList;
        }
    }

    public List<RentalResponse> rentalsByInitialDate(LocalDate initialDate) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Rental> rentalList = rentalDAO.rentalByInitialDate(session, initialDate);
            List<RentalResponse> responseList = new ArrayList<>();

            for (Rental rental : rentalList) {
                List<CarRequestResponse> carList = new ArrayList<>();
                List<Car> rentalCarList = rental.getCarList();
                for (Car car : rentalCarList) {
                    Integer activeRental =
                            car.getActiveRental() != null ? car.getActiveRental().getRentalId() : null;
                    carList.add(new CarRequestResponse(
                            car.getPlate(), car.getBrand(), car.getModel(), car.getDailyRate(), activeRental));

                }

                responseList.add(new RentalResponse(
                        rental.getRentalId(), rental.getCustomer().getCpf(), rental.getInitialDate(),
                        rental.getReturnDate(), rental.getTotalDays(), rental.getTotalPrice(), rental.getStatus(),
                        carList));

            }
            return responseList;
        }
    }

    public List<RentalResponse> rentalsByReturnDate(LocalDate returnDate) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Rental> rentalList = rentalDAO.rentalByReturnDate(session, returnDate);
            List<RentalResponse> responseList = new ArrayList<>();

            for (Rental rental : rentalList) {
                List<CarRequestResponse> carList = new ArrayList<>();
                List<Car> rentalCarList = rental.getCarList();
                for (Car car : rentalCarList) {
                    Integer activeRental = car.getActiveRental() != null ? car.getActiveRental().getRentalId() : null;
                    carList.add(new CarRequestResponse(
                            car.getPlate(), car.getBrand(), car.getModel(), car.getDailyRate(), activeRental));
                }
                responseList.add(new RentalResponse(
                        rental.getRentalId(), rental.getCustomer().getCpf(), rental.getInitialDate(),
                        rental.getReturnDate(), rental.getTotalDays(), rental.getTotalPrice(), rental.getStatus(),
                        carList));
            }
            return responseList;
        }
    }


    public List<RentalResponse> rentalsByStatus(String status) {
        if (!status.equalsIgnoreCase("active") && !status.equalsIgnoreCase("canceled")
        && !status.equalsIgnoreCase("reserved") && !status.equalsIgnoreCase("completed")) {
            return null;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Rental> rentalList = rentalDAO.rentalByStatus(session, status);
            List<RentalResponse> byStatusList = new ArrayList<>();

            for (Rental rental : rentalList) {
                List<Car> carList = rental.getCarList();
                List<CarRequestResponse> rentalCarList = new ArrayList<>();
                for (Car car : carList) {
                    Integer activeRental =
                            car.getActiveRental() != null ? car.getActiveRental().getRentalId() : null;
                    rentalCarList.add(new CarRequestResponse(
                            car.getPlate(), car.getBrand(), car.getModel(), car.getDailyRate(), activeRental));

                }
                byStatusList.add(new RentalResponse(
                        rental.getRentalId(), rental.getCustomer().getCpf(), rental.getInitialDate(),
                        rental.getReturnDate(), rental.getTotalDays(), rental.getTotalPrice(), rental.getStatus(),
                        rentalCarList));
            }
            return byStatusList;
        }
    }

    public BigDecimal avgRentalPrice() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Double avgRentalPrice = rentalDAO.avgRentalPrice(session);

            return BigDecimal.valueOf(avgRentalPrice);
        }
    }

    public Long rentalCount() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return rentalDAO.rentalCount(session);
        }
    }

    public List<RentalResponse> rentalsByCpf(String cpf) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Customer customer = session.find(Customer.class, cpf);
            if (customer == null) {
                throw new CustomerNotFoundException("Customer not found");
            }
            List<Rental> rentalList = rentalDAO.findRentalsByCpf(session, cpf);
            List<RentalResponse> responseList = new ArrayList<>();

            for (Rental rental : rentalList) {
                List<Car> cars = rental.getCarList();
                List<CarRequestResponse> carResponseList = new ArrayList<>();
                for (Car car : cars) {
                    Integer activeRental = car.getActiveRental() != null ? car.getActiveRental().getRentalId() : null;
                    carResponseList.add(new CarRequestResponse(
                            car.getPlate(), car.getBrand(), car.getModel(), car.getDailyRate(), activeRental));
                }

                responseList.add(new RentalResponse(
                        rental.getRentalId(), rental.getCustomer().getCpf(), rental.getInitialDate(),
                        rental.getReturnDate(), rental.getTotalDays(), rental.getTotalPrice(), rental.getStatus(),
                        carResponseList));
            }

            return responseList;
        }
    }

    public List<RentalResponse> rentalsByName(String name) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Rental> rentalList = rentalDAO.findRentalsByName(session, name);

            List<RentalResponse> responseList = new ArrayList<>();

            for (Rental rental : rentalList) {
                List<Car> cars = rental.getCarList();
                List<CarRequestResponse> carResponseList = new ArrayList<>();
                for (Car car : cars) {
                    Integer activeRental = car.getActiveRental() != null ? car.getActiveRental().getRentalId() : null;
                    carResponseList.add(new CarRequestResponse(
                            car.getPlate(), car.getBrand(), car.getModel(), car.getDailyRate(), activeRental));
                }

                responseList.add(new RentalResponse(
                        rental.getRentalId(), rental.getCustomer().getCpf(), rental.getInitialDate(),
                        rental.getReturnDate(), rental.getTotalDays(), rental.getTotalPrice(), rental.getStatus(),
                        carResponseList));
            }

            return responseList;
        }
    }

    public List<Rental> rentalsByPrice() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return rentalDAO.rentalsByPrice(session);
        }
    }

    public Long countRentalsByStatus(String status) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return rentalDAO.countRentalByStatus(session, status);
        }
    }

    public int changeReturnDate(int rentalId, LocalDate newDate) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Rental rental = rentalDAO.findRental(session, rentalId);
            if (rental == null) {
                throw new RentalNotFoundException("Rental not found.");
            }
            if (rental.getStatus().equalsIgnoreCase("CANCELED") ||
                    rental.getStatus().equalsIgnoreCase("COMPLETED")) {
                throw new ReturnDateUpdateCanceledCompletedException(
                        "Can't change return date of CANCELED or COMPLETED rentals.");
            }
            if (rental.getReturnDate().isEqual(newDate)) {
                throw new SameReturnDateException("Error. Same return date.");
            }
            Transaction transaction = session.beginTransaction();
            try {
                rental.changeReturnDate(newDate);
                session.flush();
                List<Car> carList = rental.getCarList();
                BigDecimal newPrice = BigDecimal.ZERO;
                for (Car car : carList) {
                    newPrice = newPrice.add(car.getDailyRate());
                }
                long newBillableDays = rental.getTotalDays();
                newBillableDays++;
                BigDecimal newTotalPrice = newPrice.multiply(BigDecimal.valueOf(newBillableDays));
                rental.changeTotalPrice(newTotalPrice);
                session.flush();
                transaction.commit();
                return rental.getRentalId();
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    public BigDecimal avgRentalPriceByCustomer(String cpf) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Customer customer = session.find(Customer.class, cpf);
            if (customer == null) {
                throw new CustomerNotFoundException("Customer not found.");
            }
            if (customer.getRentalHistory().isEmpty()) {
                return BigDecimal.ZERO;
            }
            return BigDecimal.valueOf(rentalDAO.avgRentalPriceByCustomer(session, cpf));
        }
    }

    public Double avgRentalDays() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return rentalDAO.avgRentalDays(session);
        }
    }

    public Double avgRentalDaysByCustomer(String cpf) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Customer customer = session.find(Customer.class, cpf);
            if (customer == null) {
                throw new CustomerNotFoundException("Customer not found.");
            }
            if (customer.getRentalHistory().isEmpty()) {
                return 0.0; // CUSTOMER HAS NEVER RENTED
            }
            return rentalDAO.avgRentalDaysByCustomer(session, cpf);
        }
    }














}

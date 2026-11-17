package org.example.DAOs;

import org.example.Entities.Car;
import org.example.Entities.Feature;
import org.hibernate.Session;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Repository;
import jakarta.annotation.PostConstruct;

@Repository
public class CarDAO {

    @PostConstruct
    public void initialize() {
        System.out.println("CarDAO has been initialized successfully");
    }

    public void persistCar(Session session, Car car) {
        session.persist(car);
    }

    public int persistFeature(Session session, Feature feature) {
        session.persist(feature);
        return feature.getFeatureId();
    }

    public Car findCar(Session session, String plate) {
        return session.find(Car.class, plate);
    }

    public Feature findFeature(Session session, int featureId) {
        return session.find(Feature.class, featureId);
    }

    public Feature findFeatureByName(Session session, String featureName) {
        return session.createQuery("""
                    FROM Feature
                    WHERE LOWER(feature) = :featureName
                    """, Feature.class)
                    .setParameter("featureName", featureName.toLowerCase())
                    .getSingleResultOrNull();
    }

    public List<Car> findByRegistrationDate(Session session, LocalDateTime startDate, LocalDateTime endDate) {
        return session.createQuery("""
                    FROM Car
                    WHERE registrationTime >= :startDate
                    AND
                    registrationTime <= :endDate
                    """, Car.class)
                    .setParameter("startDate", startDate)
                    .setParameter("endDate", endDate)
                    .getResultList();
    }

}

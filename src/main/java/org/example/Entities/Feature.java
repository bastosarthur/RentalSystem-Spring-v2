package org.example.Entities;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "features", schema = "final_rental")
public class Feature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "feature_id")
    private int featureId;

    @Column(name = "feature", unique = true, updatable = true)
    private String feature;

    @ManyToMany(mappedBy = "carFeatures")
    private List<Car> carsWithFeatureList;

    protected Feature() {}

    public Feature(String feature) {
        this.feature = feature;
    }

    public int getFeatureId() {
        return featureId;
    }

    public void setFeatureId(int featureId) {
        this.featureId = featureId;
    }

    public String getFeature() {
        return feature;
    }

    public void setFeature(String feature) {
        this.feature = feature;
    }
}

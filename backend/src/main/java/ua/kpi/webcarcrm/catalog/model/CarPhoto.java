package ua.kpi.webcarcrm.catalog.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Photo of a car, referenced by URL. {@code position} 0 is the main photo. Table {@code car_photos}. */
@Entity
@Table(name = "car_photos")
public class CarPhoto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "car_id", nullable = false)
    private Car car;

    @Column(nullable = false, length = 1000)
    private String url;

    @Column(nullable = false)
    private int position;

    protected CarPhoto() {
    }

    CarPhoto(Car car, String url, int position) {
        this.car = car;
        this.url = url;
        this.position = position;
    }

    public Long getId() {
        return id;
    }

    public String getUrl() {
        return url;
    }

    public int getPosition() {
        return position;
    }
}

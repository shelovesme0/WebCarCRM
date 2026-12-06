-- Restrict car dictionary columns to the values of the Java enums
-- (catalog.model.BodyType, FuelType, Transmission).
ALTER TABLE cars
    ADD CONSTRAINT ck_cars_body_type
        CHECK (body_type IN ('SEDAN', 'HATCHBACK', 'WAGON', 'SUV', 'COUPE', 'CONVERTIBLE', 'MINIVAN', 'PICKUP')),
    ADD CONSTRAINT ck_cars_fuel_type
        CHECK (fuel_type IN ('PETROL', 'DIESEL', 'HYBRID', 'ELECTRIC', 'GAS')),
    ADD CONSTRAINT ck_cars_transmission
        CHECK (transmission IN ('MANUAL', 'AUTOMATIC', 'ROBOT', 'CVT'));

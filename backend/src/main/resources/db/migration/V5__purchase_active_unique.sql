-- At most one active (NEW or IN_PROGRESS) purchase request per car.
-- The service already refuses a second request with 409; this index is the database-level guarantee.
CREATE UNIQUE INDEX uq_purchase_requests_active_car
    ON purchase_requests (car_id)
    WHERE status IN ('NEW', 'IN_PROGRESS');

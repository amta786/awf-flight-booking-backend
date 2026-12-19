CREATE TABLE users (
  id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  email       VARCHAR(255) NOT NULL UNIQUE,
  full_name   VARCHAR(200) NOT NULL,
  phone       VARCHAR(30),
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE bookings (
  id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id        UUID NOT NULL REFERENCES users(id),
  origin         CHAR(3) NOT NULL,
  destination    CHAR(3) NOT NULL,
  departure_date DATE NOT NULL,
  airline        VARCHAR(10),
  total_price    NUMERIC(12,2) NOT NULL,
  currency       CHAR(3) NOT NULL,
  status         VARCHAR(20) NOT NULL,         -- PENDING, CONFIRMED, CANCELLED
  offer_json     JSONB NOT NULL,               -- raw Amadeus flight offer
  created_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_bookings_user ON bookings(user_id);

CREATE TABLE payments (
  id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  booking_id    UUID NOT NULL REFERENCES bookings(id),
  amount        NUMERIC(12,2) NOT NULL,
  currency      CHAR(3) NOT NULL,
  status        VARCHAR(20) NOT NULL,          -- INITIATED, SUCCESS, FAILED, REFUNDED
  provider_ref  VARCHAR(100),
  created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_payments_booking ON payments(booking_id);

CREATE TABLE refunds (
  id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  payment_id    UUID NOT NULL REFERENCES payments(id),
  amount        NUMERIC(12,2) NOT NULL,
  status        VARCHAR(20) NOT NULL,          -- REQUESTED, PROCESSED, REJECTED
  reason        VARCHAR(500),
  created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
  processed_at  TIMESTAMPTZ
);
CREATE INDEX idx_refunds_payment ON refunds(payment_id);

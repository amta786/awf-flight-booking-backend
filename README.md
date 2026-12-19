# Flight Backend (Spring Boot + Amadeus + PostgreSQL)

## Run
1. `createdb flights` (PostgreSQL 13+; tables are created by Flyway on startup)
2. Get keys from https://developers.amadeus.com
3. ```
   export AMADEUS_CLIENT_ID=xxx AMADEUS_CLIENT_SECRET=yyy DB_USER=postgres DB_PASSWORD=postgres
   mvn spring-boot:run
   ```

## Flow
```
GET  /api/flights/search?origin=HYD&destination=DEL&date=2027-01-15&adults=1
POST /api/users                      {"email":"a@b.com","fullName":"Ravi","phone":"9999999999"}
POST /api/bookings                   {"userId":"<id>","flightOffer":{ ...one object from data[] ... }}
POST /api/bookings/{id}/pay          {"success":true,"providerRef":"pay_123"}
POST /api/bookings/{id}/cancel       {"reason":"Plans changed"}   -> creates refund (REQUESTED) if paid
POST /api/refunds/{id}/resolve       {"approved":true}            -> PROCESSED, payment -> REFUNDED
GET  /api/users/{id}/bookings | /api/bookings/{id}/payments | /api/bookings/{id}/refunds
```

## Added for the mobile app
```
GET /api/users/lookup?email=a@b.com    -> user (404 if not found)
```
CORS is enabled for /api/** (see CorsConfig.java).

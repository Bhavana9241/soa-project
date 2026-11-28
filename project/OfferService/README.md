# OfferService – Festival Offers & Discounts

New microservice added to the CraveDash SOA project. Nothing in the existing
services or the gateway was changed.

| Setting            | Value                                       |
|--------------------|---------------------------------------------|
| Port               | 8006                                        |
| Eureka name        | OfferService                                |
| Database           | same PostgreSQL (`localhost:5433/project`)  |
| Tables (auto)      | `offers`, `offer_redemptions`               |

## Endpoints

| Method | URL                                 | Purpose                                   |
|--------|-------------------------------------|-------------------------------------------|
| POST   | /api/offers                         | Create festival offer                     |
| GET    | /api/offers                         | All offers (admin)                        |
| GET    | /api/offers/{id}                    | One offer (direct only, not via gateway)  |
| PUT    | /api/offers/{id}                    | Update offer                              |
| DELETE | /api/offers/{id}                    | Deactivate offer (kill switch)            |
| GET    | /api/activeoffers[?restaurantId=]   | Offers usable right now                   |
| POST   | /api/validateoffer                  | Preview discount, uses nothing            |
| POST   | /api/applyoffer                     | Redeem offer for an order                 |
| GET    | /api/redemptions[?userId=]          | Redemption history / audit                |

Through the gateway: `http://localhost:8000/gateway/OfferService/<operation>`
(the `?restaurantId=` / `?userId=` filters and GET-by-id only work directly on 8006,
because the existing gateway controller does not forward query strings or GET /{id}).

## Reliability features for festival traffic

1. **No overselling** – a coupon's use is claimed with one atomic SQL
   `UPDATE ... SET usedCount = usedCount + 1 WHERE usedCount < usageLimit`,
   so even with many simultaneous orders the limit is never exceeded.
2. **Idempotent apply** – `orderId` is unique in `offer_redemptions`. A retried
   request (timeout, double click, network retry) returns the original result
   instead of discounting twice.
3. **One offer per order** – a second, different code on the same order is
   rejected (no stacking).
4. **All-or-nothing** – claiming the use and saving the redemption run in one
   transaction; if either fails both roll back.
5. **Time-boxed offers** – each offer has a start/end date, so festival offers
   switch on and off by themselves.
6. **Limits** – total `usageLimit`, `perUserLimit`, `minOrderAmount`,
   `maxDiscount` cap, and optional single-restaurant offers.
7. **Kill switch** – DELETE deactivates instantly but keeps history for audit.
8. **Safe amounts** – discount never exceeds the order amount; rounded to 2 dp.
9. **Admin cannot tamper with usage** – `usedCount` is ignored on create/update.

## Typical flow

1. `POST /api/orders` (order service) → get `orderId`
2. `GET /api/activeoffers` → show the customer the festival offers
3. `POST /api/validateoffer` → show the discount before checkout
4. `POST /api/applyoffer` → get `finalAmount`
5. `POST /api/payments` (payment service) with `amount = finalAmount`

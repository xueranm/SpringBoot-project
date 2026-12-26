# Order API · Spring Boot

Practice · six intentional defects. Fix the implementation without editing the seven tests. [Compare the other framework](https://github.com/xueranm/Django-project/tree/practice)

## Local setup

JDK 17 or 21 and Maven 3.8+. H2 resets on restart.

~~~sh
mvn test
mvn -Dtest=OrderTests#partial test
mvn spring-boot:run
~~~

Trace OrderTests → OrderController → OrderRepository → Order.

## Contract

Local exercise only. No authentication. Use trailing slashes. GET /api/orders/ returns a newest-first JSON array, optionally filtered by ?status=pending or completed. POST returns 201 with an id. Product is required (1–100 characters), quantity a positive integer, price a nonnegative decimal string with two places. Status defaults to pending. Invalid data returns 400. GET and PATCH /api/orders/{id}/ return 200. PATCH preserves omitted fields. DELETE returns 204. Unknown ids return 404. Error bodies are framework-specific.

~~~sh
url=http://127.0.0.1:8080/api/orders/
curl -i -H 'Content-Type: application/json' -d '{"product":"Tea","quantity":2,"price":"1.50"}' "$url"
curl -i "$url?status=pending"
# Replace 1 with the returned id.
curl -i -X PATCH -H 'Content-Type: application/json' -d '{"quantity":3}' "${url}1/"
~~~

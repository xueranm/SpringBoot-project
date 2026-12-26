# MovieDB · 60-minute debugging lab

Original single-user practice API. Local use only. Start one stack at a time. JDK 17, Maven 3.8+, H2 and Python 3 for HTTP tests.

~~~sh
mvn -B package
java -jar target/movies-1.jar
~~~

In another terminal run **python3 check_api.py** from this folder. Tests reset demo entries 1 and 2. Stop the server before switching branches.

## Acceptance criteria

1. GET /api/movies/?q=moon returns a JSON array of id, title and year sorted by id. Trim whitespace and ignore case for substring matching.
2. Combine optional min_year and max_year with title. Include both endpoints (0–9999).
3. Reject reversed or nonnumeric ranges with 400.
4. POST /api/watchlist/999/ returns 404 for unknown movies.
5. POST /api/watchlist/1/ returns 201, then GET /api/watchlist/ includes 1 in sorted ids. Repeat POST returns 409.
6. DELETE /api/watchlist/1/ returns 204, then 404 if repeated. Never delete the movie itself.

Spend 5 minutes reproducing, 40 fixing and 15 checking edge cases. Keep the tests unchanged. Compare movie-solution after finishing.

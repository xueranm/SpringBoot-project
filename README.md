# MovieDB · Reference solution

## Practice → solution

[Compare both branch tips on GitHub](https://github.com/xueranm/SpringBoot-project/compare/movie-practice..movie-solution) · [Practice source](https://github.com/xueranm/SpringBoot-project/tree/movie-practice/src/main/java/demo/) · [Solution source](src/main/java/demo/)

Red lines are practice code. Green lines are the fix. Use two dots to compare the snapshots directly. A three-dot comparison starts at the common ancestor and may include unrelated files.

From the repository root, with no branch switch required:

~~~bash
git fetch origin
# Implementation only
git diff origin/movie-practice..origin/movie-solution -- src/main/java/demo/
# One file
git diff origin/movie-practice..origin/movie-solution -- src/main/java/demo/Catalog.java
# Compare your current local files to the answer, including unstaged edits
git diff -R origin/movie-solution -- src/main/java/demo/
~~~

Start the server using the setup instructions below. Run checks from a second terminal in the same repository. The tests reset watchlist entries 1 and 2.

### Six fixes · [check_api.py](check_api.py)

Run `python3 check_api.py`.

| Test | What changed |
|---|---|
| test_search | Lowercase both SQL operands before LOCATE so mixed-case fragments match. |
| test_bounds | Include the lower bound. A range of 2010 to 2010 must include 2010. |
| test_invalid | Reject reversed year ranges with 400 before querying. |
| test_missing | Query the catalog for existence. Positive IDs can also be unknown. |
| test_save | INSERT the entry so the next GET sees it and a duplicate hits the unique constraint (409). |
| test_remove | Return 204 without a body after deletion. A second deletion returns 404. |

### Catalog.java

[Before](https://github.com/xueranm/SpringBoot-project/blob/movie-practice/src/main/java/demo/Catalog.java#L22) · [After](src/main/java/demo/Catalog.java#L22)

~~~diff
@@ -21,4 +21,4 @@
             SELECT id, title, released FROM movie
-            WHERE LOCATE(?, title) > 0
+            WHERE LOCATE(LOWER(?), LOWER(title)) > 0
-              AND released > ? AND released <= ?
+              AND released >= ? AND released <= ?
             ORDER BY id
@@ -37,3 +37,3 @@
     public void add(int id) {
-        exists(id);
+        db.update("INSERT INTO entry VALUES (?)", id);
     }
~~~

### MovieController.java

[Before](https://github.com/xueranm/SpringBoot-project/blob/movie-practice/src/main/java/demo/MovieController.java#L24) · [After](src/main/java/demo/MovieController.java#L24)

~~~diff
@@ -23,3 +23,3 @@
             @RequestParam(name = "max_year", defaultValue = "9999") int max) {
-        if (min < 0 || max > 9999) {
+        if (min < 0 || max > 9999 || min > max) {
             throw new ResponseStatusException(BAD_REQUEST);
@@ -36,3 +36,3 @@
     public ResponseEntity<Void> add(@PathVariable int id) {
-        if (id < 0) return ResponseEntity.notFound().build();
+        if (!catalog.exists(id)) return ResponseEntity.notFound().build();
         try {
@@ -48,3 +48,3 @@
         if (catalog.remove(id) == 0) return ResponseEntity.notFound().build();
-        return ResponseEntity.ok().build();
+        return ResponseEntity.noContent().build();
     }
~~~

## Setup and original exercise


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
